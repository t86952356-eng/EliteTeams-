import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * A best-effort local syntax and internal-consistency check for the mod
 * sources: compiles every source file with the system compiler WITHOUT
 * the Minecraft classpath (the full build happens in the cloud), then
 * classifies the diagnostics:
 *
 * - Real internal problems (the tool fails on those): syntax errors,
 *   duplicated members, wrong argument counts or types between our own
 *   classes, and "cannot find symbol" hits whose receiver or owner is
 *   one of our classes (a missing field, method or class name inside
 *   our own code - exactly the class of error that otherwise only
 *   surfaces on the CI runner).
 *
 * - Absent-library noise (expected, listed for review): the missing
 *   external packages and the members of the classes we could not see
 *   here (javac names our classes fully qualified in the location line
 *   but leaves unresolved external types by their simple name, which is
 *   how the two classes are told apart).
 *
 * The error cap is raised high on purpose: with the default limit the
 * diagnostics stop long before the deep attribution errors of the big
 * screens, which once hid a missing-theme-field error until the cloud
 * build failed.
 */
public class SyntaxCheck {

    // External package prefixes whose absence is expected here
    private static final String[] EXTERNAL_PREFIXES = {
            "net.minecraft", "net.neoforged", "com.mojang",
            "org.slf4j", "com.google", "org.apache", "io.netty",
            "org.joml", "org.lwjgl"
    };

    private static boolean isExternal(String qualified) {
        for (String prefix : EXTERNAL_PREFIXES) {
            if (qualified.equals(prefix) || qualified.startsWith(prefix + ".")) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        Path sourceRoot = Path.of(args.length > 0 ? args[0]
                : "src/main/java");
        List<Path> files;
        try (Stream<Path> stream = Files.walk(sourceRoot)) {
            files = stream.filter(p -> p.toString().endsWith(".java")).toList();
        }
        System.out.println("Checking " + files.size() + " source files ...");

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<File> fileObjects = files.stream().map(Path::toFile).toList();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(
                diagnostics, Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8)) {
            List<String> options = List.of(
                    "-proc:none", "-nowarn", "-Xmaxerrs", "10000",
                    "-sourcepath", sourceRoot.toString(),
                    "-d", Files.createTempDirectory("eliteteams-check").toString());
            compiler.getTask(null, manager, diagnostics, options, null,
                    manager.getJavaFileObjectsFromFiles(fileObjects)).call();
        }

        // Build the set of simple class names whose import failed - those
        // and their inherited members are expected to be unresolvable here
        Set<String> expectedMissing = new HashSet<>();
        for (Path file : files) {
            for (String line : Files.readAllLines(file)) {
                line = line.trim();
                if (line.startsWith("import ") && line.endsWith(";")) {
                    String qualified = line.substring(7, line.length() - 1);
                    if (isExternal(qualified)) {
                        int lastDot = qualified.lastIndexOf('.');
                        expectedMissing.add(lastDot >= 0
                                ? qualified.substring(lastDot + 1) : qualified);
                    }
                }
            }
        }

        // Classes whose inheritance chain touches an absent external
        // type: an unresolved member on their instances may simply be
        // inherited from the invisible base (active, setFocused ...),
        // so those stay review items instead of hard errors.
        Map<String, Set<String>> supersOf = new HashMap<>();
        Pattern extendsPattern = Pattern.compile("\\bextends\\s+([A-Za-z_][\\w.]*)");
        Pattern implementsPattern = Pattern.compile("\\bimplements\\s+([\\w.,\\s]+)");
        for (Path file : files) {
            String className = file.getFileName().toString()
                    .substring(0, file.getFileName().toString().length() - 5);
            String text = Files.readString(file);
            Set<String> supers = new HashSet<>();
            Matcher matcher = extendsPattern.matcher(text);
            while (matcher.find()) {
                supers.add(simpleName(matcher.group(1)));
            }
            matcher = implementsPattern.matcher(text);
            while (matcher.find()) {
                for (String item : matcher.group(1).split(",")) {
                    String name = simpleName(item.trim());
                    if (!name.isEmpty()) {
                        supers.add(name);
                    }
                }
            }
            supersOf.put(className, supers);
        }
        Set<String> tainted = new HashSet<>();
        for (boolean changed = true; changed; ) {
            changed = false;
            for (Map.Entry<String, Set<String>> entry : supersOf.entrySet()) {
                if (tainted.contains(entry.getKey())) {
                    continue;
                }
                for (String sup : entry.getValue()) {
                    if (expectedMissing.contains(sup)
                            || (supersOf.containsKey(sup) && tainted.contains(sup))) {
                        tainted.add(entry.getKey());
                        changed = true;
                        break;
                    }
                }
            }
        }

        int real = 0;
        int noise = 0;
        int overrideCandidates = 0;
        List<String> overrides = new ArrayList<>();
        List<String> realProblems = new ArrayList<>();
        List<String> noiseItems = new ArrayList<>();
        for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
            if (d.getKind() != Diagnostic.Kind.ERROR) {
                continue;
            }
            String message = d.getMessage(Locale.ROOT).trim();
            String source = d.getSource() != null ? d.getSource().getName() : "?";
            if (message.startsWith("package ") && message.contains(" does not exist")) {
                String pkg = message.substring("package ".length(),
                        message.indexOf(" does not exist")).trim();
                // Either a known absent external package, or a qualified
                // path rooted at the simple name of a failed external
                // import (e.g. ScreenEvent.Init.Minecraft when the import
                // of ScreenEvent itself could not resolve)
                if (isExternal(pkg) || expectedMissing.contains(pkg)
                        || hasMissingRoot(pkg, expectedMissing)) {
                    continue;
                }
                realProblems.add("[" + source + ":" + d.getLineNumber() + "] " + message);
                real++;
                continue;
            }
            if (message.contains("does not override or implement a method from a supertype")) {
                overrideCandidates++;
                overrides.add(source + ":" + d.getLineNumber());
                continue;
            }
            if (message.startsWith("cannot find symbol")) {
                String symbol = extractSymbol(message);
                if (symbol != null && expectedMissing.contains(symbol)) {
                    continue; // an external class we cannot see here
                }
                // A receiver whose type is one of OUR untainted classes
                // can only be resolved from our own sources, so a missing
                // member on it is a genuine internal inconsistency (a
                // missing theme field once traveled all the way to the
                // cloud build exactly like this). Receivers of our widget
                // classes with an absent base stay review items: the
                // member may simply be inherited from the invisible base.
                String location = extractLocation(message);
                String receiver = ourReceiverType(location);
                if (receiver != null && !tainted.contains(receiver)) {
                    realProblems.add("[" + source + ":" + d.getLineNumber() + "] "
                            + firstLine(message) + " - " + location);
                    real++;
                } else if (receiver != null) {
                    // possibly inherited from an absent base - flagged for
                    // review because it can still be a real mistake
                    noiseItems.add("! [" + source + ":" + d.getLineNumber() + "] "
                            + firstLine(message) + " - " + location);
                    noise++;
                } else {
                    noiseItems.add("[" + source + ":" + d.getLineNumber() + "] "
                            + firstLine(message));
                    noise++;
                }
                continue;
            }
            // everything else (syntax, duplicate, bad types between our
            // classes, wrong argument counts, ...) is a real problem
            real++;
            realProblems.add("[" + source + ":" + d.getLineNumber() + "] " + firstLine(message));
        }

        System.out.println();
        System.out.println("Real internal problems (must be ZERO before pushing): "
                + realProblems.size());
        for (String problem : realProblems) {
            System.out.println("  " + problem);
        }
        System.out.println();
        System.out.println("Override checks (expected: only methods of the absent "
                + "Minecraft base classes):");
        for (String override : overrides) {
            System.out.println("  " + override);
        }
        System.out.println();
        System.out.println("Absent-library noise (expected here, no classpath; lines"
                + " marked ! sit on one of our widget classes and deserve a skim): "
                + noiseItems.size() + " items"
                + (noiseItems.size() > 30 ? " - first 30" : ""));
        for (int i = 0; i < Math.min(noiseItems.size(), 30); i++) {
            System.out.println("  " + noiseItems.get(i));
        }
        System.out.println();
        System.out.println("Unresolved-import class count: " + expectedMissing.size()
                + " (expected, no classpath here)");
        System.out.println("Summary: real problems " + realProblems.size()
                + " (must be 0), noise " + noiseItems.size()
                + ", override candidates " + overrideCandidates);
        if (real > 0) {
            System.exit(1);
        }
    }

    private static String simpleName(String qualified) {
        int lastDot = qualified.lastIndexOf('.');
        return lastDot >= 0 ? qualified.substring(lastDot + 1) : qualified;
    }

    /**
     * Whether a qualified "package" path is rooted at the simple name of
     * one of the failed external imports (ScreenEvent.Init -> ScreenEvent).
     */
    private static boolean hasMissingRoot(String path, Set<String> expectedMissing) {
        for (String root : expectedMissing) {
            if (path.equals(root) || path.startsWith(root + ".")) {
                return true;
            }
        }
        return false;
    }

    /**
     * The simple class name when the location line of a "cannot find
     * symbol" message names a receiver of one of our types (e.g.
     * "variable theme of type com.elitaha...ChatTheme"), else null.
     */
    private static String ourReceiverType(String location) {
        if (location == null) {
            return null;
        }
        int index = location.indexOf("of type com.elitaha.");
        if (index < 0) {
            return null;
        }
        String qualified = location.substring(index + "of type ".length()).trim();
        int generic = qualified.indexOf('<');
        if (generic >= 0) {
            qualified = qualified.substring(0, generic);
        }
        return simpleName(qualified.trim());
    }

    private static String extractSymbol(String message) {
        int index = message.indexOf("symbol:");
        if (index < 0) {
            return null;
        }
        String tail = message.substring(index + 7).trim();
        // e.g. "class GuiGraphics", "variable minecraft", "method getX()"
        String[] parts = tail.split("\\s+", 3);
        if (parts.length >= 2) {
            String name = parts[1];
            int paren = name.indexOf('(');
            return paren >= 0 ? name.substring(0, paren) : name;
        }
        return null;
    }

    private static String extractLocation(String message) {
        int index = message.indexOf("location:");
        if (index < 0) {
            return null;
        }
        String tail = message.substring(index + 9).trim();
        int newline = tail.indexOf('\n');
        return newline >= 0 ? tail.substring(0, newline).trim() : tail;
    }

    private static String firstLine(String message) {
        int newline = message.indexOf('\n');
        return newline >= 0 ? message.substring(0, newline) : message;
    }
}
