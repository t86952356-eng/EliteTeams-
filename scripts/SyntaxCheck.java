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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A best-effort local syntax and internal-consistency check for the mod
 * sources: compiles every source file with the system compiler WITHOUT
 * the Minecraft classpath (the full build happens in the cloud), then
 * filters the diagnostics to the ones that matter here - syntax errors,
 * duplicated members, bad usages between our own classes - while the
 * expected "missing" symbols of the absent external libraries (the
 * Minecraft, NeoForge, Gson and SLF4J classes) are collected into an
 * ignore list built from the failed imports themselves.
 */
public class SyntaxCheck {

    // External package prefixes whose absence is expected here
    private static final String[] EXTERNAL_PREFIXES = {
            "net.minecraft", "net.neoforged", "com.mojang",
            "org.slf4j", "com.google", "org.apache", "io.netty"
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
                    "-proc:none", "-nowarn",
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

        int syntax = 0;
        int real = 0;
        int overrideCandidates = 0;
        List<String> overrides = new ArrayList<>();
        List<String> realProblems = new ArrayList<>();
        for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
            if (d.getKind() != Diagnostic.Kind.ERROR) {
                continue;
            }
            String message = d.getMessage(Locale.ROOT).trim();
            String source = d.getSource() != null ? d.getSource().getName() : "?";
            if (message.startsWith("package ") && message.contains(" does not exist")) {
                String pkg = message.substring("package ".length(),
                        message.indexOf(" does not exist")).trim();
                if (isExternal(pkg)) {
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
                // inherited members of those external classes (getX, pose,
                // minecraft ...) stay unresolvable too - report them in the
                // manual review list instead of failing outright
                realProblems.add("[" + source + ":" + d.getLineNumber() + "] " + firstLine(message));
                real++;
                continue;
            }
            // everything else (syntax, duplicate, bad types between our
            // classes, wrong argument counts, ...) is a real problem
            if (message.startsWith("class, interface, enum, or record expected")
                    || message.startsWith("';' expected")
                    || message.startsWith("illegal start")
                    || message.startsWith("reached end of file")
                    || message.contains("expected")
                    || message.startsWith("duplicate")
                    || message.startsWith("method does not override")) {
                syntax++;
            } else {
                real++;
            }
            realProblems.add("[" + source + ":" + d.getLineNumber() + "] " + firstLine(message));
        }

        System.out.println();
        System.out.println("Diagnostics after filtering:");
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
        System.out.println("Unresolved-import class count: " + expectedMissing.size()
                + " (expected, no classpath here)");
        System.out.println("Filter review items: " + realProblems.size()
                + ", override candidates: " + overrideCandidates);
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

    private static String firstLine(String message) {
        int newline = message.indexOf('\n');
        return newline >= 0 ? message.substring(0, newline) : message;
    }
}
