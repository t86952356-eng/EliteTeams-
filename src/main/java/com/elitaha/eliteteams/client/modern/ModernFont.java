package com.elitaha.eliteteams.client.modern;

import com.elitaha.eliteteams.EliteTeams;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern TrueType text renderer used only inside EliteTeams GUI screens.
 *
 * This is the same approach Modern UI uses: glyphs are rasterized with
 * Java2D at exact device resolution (font size multiplied by the current
 * GUI scale) and packed into a runtime texture atlas. Text is then drawn
 * 1:1 with device pixels and bilinear filtering, so glyphs look as smooth
 * as a native desktop or web application at every GUI scale, with no
 * pixellation. The vanilla game font is untouched and is only used as a
 * fallback for characters neither font can display.
 *
 * Two fonts are loaded: Inter for Latin text and Noto Sans Arabic for
 * Arabic text. Latin text is always drawn with the classic vanilla
 * Minecraft font (scaled to the same visual size as the smooth metrics),
 * while Arabic runs are shaped the same way Modern UI shapes them:
 * Java2D layoutGlyphVector() performs the contextual letter-form
 * substitution (initial/medial/final/isolated) and reorders the glyphs
 * into right-to-left visual order; the whole shaped run is then baked
 * into the atlas as a single smooth image. Lines that start with Arabic
 * are laid out right-to-left, so Arabic messages read correctly.
 */
public final class ModernFont {
    private static final int ATLAS_SIZE = 1024;
    private static final int PAD = 4;
    private static final int SHAPED_CACHE_LIMIT = 700;
    private static final int MAX_RUN_DEVICE_WIDTH = 220;
    private static final ResourceLocation ATLAS_ID = EliteTeams.id("font_atlas");
    private static final FontRenderContext LAYOUT_FRC = new FontRenderContext(null, true, true);

    private static ModernFont instance;

    private final Font baseFont;
    private final Font arabicFont;
    private final Map<Long, Glyph> glyphs = new HashMap<>();
    private final Map<Integer, Metrics> metrics = new HashMap<>();
    // Shaped (Arabic) run cache: (size, runText) -> baked glyph image.
    private final LinkedHashMap<ShapedKey, Glyph> shapedCache = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ShapedKey, Glyph> eldest) {
            return size() > SHAPED_CACHE_LIMIT;
        }
    };
    private net.minecraft.client.renderer.texture.DynamicTexture atlasTexture;
    private float deviceScale = 1.0F;
    private int atlasX;
    private int atlasY;
    private int rowHeight;

    private ModernFont(Font baseFont, Font arabicFont) {
        this.baseFont = baseFont;
        this.arabicFont = arabicFont;
    }

    public static ModernFont get() {
        ModernFont current = instance;
        if (current == null) {
            Font base = loadFont("font/inter-medium.otf", "Inter");
            Font arabic = loadFont("font/arabic-regular.ttf", "Arabic");
            instance = new ModernFont(base, arabic);
            current = instance;
        }
        current.syncScale();
        return current;
    }

    private static Font loadFont(String path, String label) {
        try (InputStream stream = Minecraft.getInstance().getResourceManager()
                .open(EliteTeams.id(path))) {
            return Font.createFont(Font.TRUETYPE_FONT, stream);
        } catch (Exception exception) {
            EliteTeams.LOGGER.error("Failed to load the {} font, falling back", label, exception);
            return null;
        }
    }

    public boolean isUsable() {
        return baseFont != null;
    }

    private void syncScale() {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        if (scale != deviceScale) {
            deviceScale = scale;
            glyphs.clear();
            metrics.clear();
            shapedCache.clear();
            resetAtlas();
        }
    }

    private net.minecraft.client.renderer.texture.DynamicTexture atlas() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean registered = false;
        if (atlasTexture != null) {
            try {
                registered = minecraft.getTextureManager().getTexture(ATLAS_ID) != null;
            } catch (Exception exception) {
                registered = false;
            }
        }
        if (atlasTexture == null || !registered) {
            atlasTexture = new net.minecraft.client.renderer.texture.DynamicTexture(ATLAS_SIZE, ATLAS_SIZE, true);
            minecraft.getTextureManager().register(ATLAS_ID, atlasTexture);
            atlasX = 0;
            atlasY = 0;
            rowHeight = 0;
        }
        return atlasTexture;
    }

    private void resetAtlas() {
        if (atlasTexture != null) {
            com.mojang.blaze3d.platform.NativeImage pixels = atlasTexture.getPixels();
            if (pixels != null) {
                for (int y = 0; y < ATLAS_SIZE; y++) {
                    for (int x = 0; x < ATLAS_SIZE; x++) {
                        pixels.setPixelRGBA(x, y, 0);
                    }
                }
                atlasTexture.upload();
            }
            atlasX = 0;
            atlasY = 0;
            rowHeight = 0;
        }
    }

    private static long key(float size, int codePoint) {
        return ((long) sizeKey(size) << 21) | (codePoint & 0x1FFFFF);
    }

    private static int sizeKey(float size) {
        return Math.round(size * 4.0F);
    }

    private Font sized(Font font, float size) {
        return font.deriveFont(Math.max(size * deviceScale, 4.0F));
    }

    /**
     * Is the codepoint part of the Arabic script?
     */
    public static boolean isArabicCodePoint(int codePoint) {
        return codePoint >= 0x0600 && codePoint <= 0x06FF
                || codePoint >= 0x0750 && codePoint <= 0x077F
                || codePoint >= 0x08A0 && codePoint <= 0x08FF
                || codePoint >= 0xFB50 && codePoint <= 0xFDFF
                || codePoint >= 0xFE70 && codePoint <= 0xFEFF;
    }

    /**
     * True when the first strongly-directional character is Arabic, so
     * the whole string should be laid out right-to-left.
     */
    public static boolean startsRtl(String text) {
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (isArabicCodePoint(codePoint)) {
                return true;
            }
            if (Character.isLetter(codePoint)) {
                return false;
            }
        }
        return false;
    }

    private Metrics metrics(float size) {
        int id = sizeKey(size);
        Metrics cached = metrics.get(id);
        if (cached != null) {
            return cached;
        }
        Font font = sized(baseFont, size);
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        java.awt.FontMetrics fm = graphics.getFontMetrics(font);
        graphics.dispose();
        Metrics result = new Metrics(
                fm.getAscent() / deviceScale,
                fm.getDescent() / deviceScale,
                (fm.getAscent() + fm.getDescent()) / deviceScale);
        metrics.put(id, result);
        return result;
    }

    public float ascent(float size) {
        if (baseFont == null) {
            return 7.0F;
        }
        return metrics(size).ascent();
    }

    public float descent(float size) {
        if (baseFont == null) {
            return 2.0F;
        }
        return metrics(size).descent();
    }

    public float lineHeight(float size) {
        if (baseFont == null) {
            return 9.0F;
        }
        return metrics(size).height();
    }

    public boolean supports(int codePoint) {
        if (baseFont != null && baseFont.canDisplay(codePoint)) {
            return true;
        }
        return arabicFont != null && isArabicCodePoint(codePoint) && arabicFont.canDisplay(codePoint);
    }

    public float width(String text, float size) {
        syncScale();
        // Latin text is always rendered with the classic Minecraft font;
        // Arabic keeps the smooth shaped renderer because the vanilla
        // font cannot shape connected Arabic letters.
        if (baseFont != null && !containsArabic(text)) {
            return Minecraft.getInstance().font.width(text) * vanillaScale(size);
        }
        if (baseFont == null || arabicFont == null) {
            return widthPlain(text, size);
        }
        float total = 0.0F;
        RunSplitter splitter = new RunSplitter(text);
        while (splitter.hasNext()) {
            if (splitter.arabic()) {
                total += shapedRun(splitter.next(), size).advance();
            } else {
                total += widthPlain(splitter.next(), size);
            }
        }
        return total;
    }

    /**
     * Measures a text that contains no shaped runs, glyph by glyph.
     */
    private float widthPlain(String text, float size) {
        if (baseFont == null) {
            return Minecraft.getInstance().font.width(text);
        }
        float total = 0.0F;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (supports(codePoint)) {
                total += glyph(size, codePoint).advance();
            } else {
                total += Minecraft.getInstance().font.width(String.valueOf(Character.toChars(codePoint)));
            }
        }
        return total;
    }

    private Glyph glyph(float size, int codePoint) {
        Glyph cached = glyphs.get(key(size, codePoint));
        if (cached != null) {
            return cached;
        }
        Glyph created = rasterize(size, codePoint);
        glyphs.put(key(size, codePoint), created);
        return created;
    }

    /**
     * Bakes one shaped Arabic run: layoutGlyphVector performs the
     * contextual forms and the right-to-left visual reordering, then the
     * whole run is rasterized as a single image in the atlas.
     */
    private Glyph shapedRun(String run, float size) {
        ShapedKey cacheKey = new ShapedKey(sizeKey(size), run);
        Glyph cached = shapedCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        Glyph baked = bakeShapedRun(run, size);
        shapedCache.put(cacheKey, baked);
        return baked;
    }

    private Glyph bakeShapedRun(String run, float size) {
        Font font = sized(arabicFont, size);
        char[] chars = run.toCharArray();
        GlyphVector vector = font.layoutGlyphVector(LAYOUT_FRC, chars, 0, chars.length,
                Font.LAYOUT_RIGHT_TO_LEFT);
        Rectangle2D visualBounds = vector.getVisualBounds();
        float advance = (float) vector.getGlyphPosition(vector.getNumGlyphs()).getX() / deviceScale;
        float minX = (float) visualBounds.getMinX();
        float minY = (float) visualBounds.getMinY();
        int width = (int) Math.ceil(visualBounds.getWidth()) + PAD * 2;
        int height = (int) Math.ceil(visualBounds.getHeight()) + PAD * 2;
        if (width <= PAD * 2 || height <= PAD * 2 || width > ATLAS_SIZE || height > ATLAS_SIZE) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        graphics.setFont(font);
        graphics.setColor(Color.WHITE);
        graphics.drawGlyphVector(vector, PAD - minX, PAD - minY);
        graphics.dispose();

        int cropX0 = Integer.MAX_VALUE;
        int cropY0 = Integer.MAX_VALUE;
        int cropX1 = -1;
        int cropY1 = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    if (x < cropX0) {
                        cropX0 = x;
                    }
                    if (x > cropX1) {
                        cropX1 = x;
                    }
                    if (y < cropY0) {
                        cropY0 = y;
                    }
                    if (y > cropY1) {
                        cropY1 = y;
                    }
                }
            }
        }
        if (cropX1 < 0) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        int cropWidth = cropX1 - cropX0 + 1;
        int cropHeight = cropY1 - cropY0 + 1;
        Glyph baked = blitIntoAtlas(image, cropX0, cropY0, cropWidth, cropHeight, advance);
        if (baked == null) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        // Top offset relative to the run baseline.
        float topOffset = (cropY0 - (PAD - minY)) / deviceScale;
        return new Glyph(baked.u0(), baked.v0(), baked.u1(), baked.v1(),
                baked.width(), baked.height(), 0.0F, topOffset, advance);
    }

    /**
     * Copies the given image crop into the texture atlas.
     */
    private Glyph blitIntoAtlas(BufferedImage image, int cropX0, int cropY0,
                                int cropWidth, int cropHeight, float advance) {
        net.minecraft.client.renderer.texture.DynamicTexture atlas = atlas();
        com.mojang.blaze3d.platform.NativeImage pixels = atlas.getPixels();
        if (pixels == null) {
            return null;
        }
        if (atlasX + cropWidth > ATLAS_SIZE) {
            atlasX = 0;
            atlasY += rowHeight + 1;
            rowHeight = 0;
        }
        if (atlasY + cropHeight > ATLAS_SIZE) {
            // Atlas is full: start over. Cached glyphs are dropped too,
            // they would point at overwritten pixels.
            glyphs.clear();
            shapedCache.clear();
            resetAtlas();
            return null;
        }
        for (int y = 0; y < cropHeight; y++) {
            for (int x = 0; x < cropWidth; x++) {
                pixels.setPixelRGBA(atlasX + x, atlasY + y, image.getRGB(cropX0 + x, cropY0 + y));
            }
        }
        atlas.upload();
        if (cropHeight > rowHeight) {
            rowHeight = cropHeight;
        }
        float u0 = (atlasX + 0.25F) / ATLAS_SIZE;
        float v0 = (atlasY + 0.25F) / ATLAS_SIZE;
        float u1 = (atlasX + cropWidth - 0.25F) / ATLAS_SIZE;
        float v1 = (atlasY + cropHeight - 0.25F) / ATLAS_SIZE;
        atlasX += cropWidth + 1;
        return new Glyph(u0, v0, u1, v1,
                cropWidth / deviceScale, cropHeight / deviceScale, 0.0F, 0.0F, advance);
    }

    private Glyph rasterize(float size, int codePoint) {
        Font font = sized(baseFont, size);
        String text = new String(Character.toChars(codePoint));
        GlyphVectorData data = measure(font, text);
        if (data == null) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, spaceAdvance(font, text));
        }
        return bakeGlyph(font, data, text, codePoint);
    }

    private float spaceAdvance(java.awt.Font font, String text) {
        Rectangle2D bounds = font.getStringBounds(text, LAYOUT_FRC);
        return (float) (bounds.getWidth() / deviceScale);
    }

    private GlyphVectorData measure(java.awt.Font font, String text) {
        Rectangle2D bounds = font.getStringBounds(text, LAYOUT_FRC);
        int width = (int) Math.ceil(bounds.getWidth()) + PAD * 2;
        int height = (int) Math.ceil(bounds.getHeight()) + PAD * 2;
        if (width <= PAD * 2 || height <= PAD * 2) {
            return null;
        }
        return new GlyphVectorData((float) bounds.getMinX(), (float) bounds.getMinY(), width, height);
    }

    private Glyph bakeGlyph(java.awt.Font font, GlyphVectorData data, String text, int codePoint) {
        BufferedImage image = new BufferedImage(data.width(), data.height(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        graphics.setFont(font);
        graphics.setColor(Color.WHITE);
        float originX = PAD - data.minX();
        float baselineY = PAD - data.minY();
        graphics.drawString(text, originX, baselineY);
        graphics.dispose();

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < data.height(); y++) {
            for (int x = 0; x < data.width(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }
        float advance = spaceAdvance(font, text);
        if (maxX < 0) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        int cropWidth = maxX - minX + 1;
        int cropHeight = maxY - minY + 1;
        Glyph baked = blitIntoAtlas(image, minX, minY, cropWidth, cropHeight, advance);
        if (baked == null) {
            return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance);
        }
        float leftBearing = (minX - (PAD - data.minX())) / deviceScale;
        float topOffset = (minY - (PAD - data.minY())) / deviceScale;
        return new Glyph(baked.u0(), baked.v0(), baked.u1(), baked.v1(),
                baked.width(), baked.height(), leftBearing, topOffset, advance);
    }

    /**
     * Draws one line of text at the given baseline. Returns the final cursor X.
     * Lines that start with Arabic are laid out right-to-left.
     */
    public float draw(GuiGraphics graphics, String text, float x, float baselineY, float size, int color) {
        syncScale();
        if (baseFont == null) {
            Minecraft minecraft = Minecraft.getInstance();
            graphics.drawString(minecraft.font, text,
                    Math.round(x), Math.round(baselineY - 7), color, false);
            return x + minecraft.font.width(text);
        }
        // The classic Minecraft font at the same visual size as the
        // smooth metrics (the smooth Arabic renderer stays for Arabic).
        if (!containsArabic(text)) {
            return drawVanilla(graphics, text, x, baselineY, size, color);
        }
        boolean anyArabic = containsArabic(text);
        if (!anyArabic || arabicFont == null) {
            return drawLtr(graphics, text, x, baselineY, size, color);
        }
        if (!startsRtl(text)) {
            // Mixed text with a Latin base direction: Arabic runs are
            // shaped images placed at their logical position.
            return drawLtr(graphics, text, x, baselineY, size, color);
        }
        // Arabic base direction: segments flow right-to-left.
        List<Segment> segments = splitSegments(text);
        float total = 0.0F;
        for (Segment segment : segments) {
            total += segmentWidth(segment, size);
        }
        float cursor = x + total;
        for (Segment segment : segments) {
            float segmentWidthValue = segmentWidth(segment, size);
            cursor -= segmentWidthValue;
            drawSegment(graphics, segment, cursor, baselineY, size, color);
        }
        return x + total;
    }

    private record Segment(String text, boolean arabic) {
    }

    private static final class RunSplitter {
        private final String text;
        private int index;
        private boolean currentArabic;

        private RunSplitter(String text) {
            this.text = text;
            this.currentArabic = arabicAt(0);
        }

        private boolean arabicAt(int i) {
            return i < text.length() && isArabicCodePoint(text.codePointAt(i));
        }

        boolean hasNext() {
            return index < text.length();
        }

        boolean arabic() {
            return currentArabic;
        }

        String next() {
            int start = index;
            int current = index;
            while (current < text.length() && arabicAt(current) == currentArabic) {
                current += Character.charCount(text.codePointAt(current));
            }
            index = current;
            String run = text.substring(start, current);
            currentArabic = arabicAt(index);
            return run;
        }
    }

    private List<Segment> splitSegments(String text) {
        List<Segment> segments = new ArrayList<>();
        RunSplitter splitter = new RunSplitter(text);
        while (splitter.hasNext()) {
            boolean arabic = splitter.arabic();
            segments.add(new Segment(splitter.next(), arabic));
        }
        return segments;
    }

    private float segmentWidth(Segment segment, float size) {
        if (segment.arabic()) {
            return shapedRun(segment.text(), size).advance();
        }
        return width(segment.text(), size);
    }

    private void drawSegment(GuiGraphics graphics, Segment segment, float x,
                            float baselineY, float size, int color) {
        if (segment.arabic()) {
            Glyph shaped = shapedRun(segment.text(), size);
            drawAtlasGlyph(graphics, shaped, x, baselineY, color);
        } else {
            drawLtr(graphics, segment.text(), x, baselineY, size, color);
        }
    }

    /**
     * Classic left-to-right per-glyph drawing with vanilla fallback.
     */
    private float drawLtr(GuiGraphics graphics, String text, float x, float baselineY, float size, int color) {
        Matrix4f matrix = graphics.pose().last().pose();
        net.minecraft.client.renderer.texture.DynamicTexture atlas = atlas();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferBuilder buffer = null;
        float cursor = x;
        float lastX = x;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (!supports(codePoint)) {
                if (buffer != null) {
                    BufferUploader.drawWithShader(buffer.buildOrThrow());
                    buffer = null;
                }
                String piece = String.valueOf(Character.toChars(codePoint));
                net.minecraft.client.gui.Font vanilla = Minecraft.getInstance().font;
                graphics.drawString(vanilla, piece,
                        Math.round(cursor), Math.round(baselineY - 7), color, false);
                cursor += vanilla.width(piece);
                lastX = cursor;
                continue;
            }
            Glyph glyph = glyph(size, codePoint);
            float width = glyph.width();
            float height = glyph.height();
            if (width > 0.0F && height > 0.0F) {
                if (buffer == null) {
                    RenderSystem.setShaderTexture(0, ATLAS_ID);
                    RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                    RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                            org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
                    RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
                    buffer = Tesselator.getInstance().begin(
                            VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                }
                float left = cursor + glyph.leftBearing();
                float top = baselineY + glyph.topOffset();
                quad(buffer, matrix, left, top, left + width, top + height,
                        glyph.u0(), glyph.v0(), glyph.u1(), glyph.v1(), color);
            }
            cursor += glyph.advance();
            lastX = cursor;
        }
        if (buffer != null) {
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
        RenderSystem.disableBlend();
        return lastX;
    }

    private void drawAtlasGlyph(GuiGraphics graphics, Glyph glyph, float x,
                               float baselineY, int color) {
        if (glyph.width() <= 0.0F || glyph.height() <= 0.0F) {
            return;
        }
        Matrix4f matrix = graphics.pose().last().pose();
        net.minecraft.client.renderer.texture.DynamicTexture atlas = atlas();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderTexture(0, ATLAS_ID);
        RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
        RenderSystem.texParameter(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float top = baselineY + glyph.topOffset();
        quad(buffer, matrix, x, top, x + glyph.width(), top + glyph.height(),
                glyph.u0(), glyph.v0(), glyph.u1(), glyph.v1(), color);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /**
     * Draws one line with the vanilla Minecraft font (the classic pixel
     * look), scaled to exactly match the smooth font's visual size.
     * Returns the final cursor X.
     */
    private float drawVanilla(GuiGraphics graphics, String text, float x,
                              float baselineY, float size, int color) {
        net.minecraft.client.gui.Font vanilla = Minecraft.getInstance().font;
        float k = vanillaScale(size);
        graphics.pose().pushPose();
        graphics.pose().translate(x, baselineY - 7.0F * k, 0.0F);
        graphics.pose().scale(k, k, 1.0F);
        graphics.drawString(vanilla, text, 0, 0, color, false);
        graphics.pose().popPose();
        return x + vanilla.width(text) * k;
    }

    /**
     * The pose scale that keeps vanilla glyphs visually as tall as the
     * smooth Inter text at the same size.
     */
    private static float vanillaScale(float size) {
        return size / 9.5F;
    }

    private static boolean containsArabic(String text) {
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (isArabicCodePoint(codePoint)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Draws text with the top of the line at the given Y.
     */
    public float drawTop(GuiGraphics graphics, String text, float x, float topY, float size, int color) {
        return draw(graphics, text, x, topY + ascent(size), size, color);
    }

    /**
     * Draws one line of text with the classic pixel drop shadow: the
     * same text shifted one vanilla-font pixel down and to the right in
     * the darkened shadow tone first, then the real text on top. Latin
     * runs keep the vanilla pixel font, shaped Arabic runs keep their
     * smooth renderer - both receive the shadow.
     */
    public float drawWithShadow(GuiGraphics graphics, String text, float x, float baselineY,
                                float size, int color) {
        float offset = vanillaScale(size);
        draw(graphics, text, x + offset, baselineY + offset, size, shadowColor(color));
        return draw(graphics, text, x, baselineY, size, color);
    }

    /**
     * The vanilla drop shadow tone: a quarter of the text brightness
     * with the original alpha kept (the exact formula the classic
     * Minecraft font uses for its shadow).
     */
    public static int shadowColor(int color) {
        return (color & 0xFF000000) | ((color & 0xFCFCFC) >>> 2);
    }

    /**
     * Draws horizontally centered text.
     */
    public void drawCentered(GuiGraphics graphics, String text, float centerX, float baselineY, float size, int color) {
        draw(graphics, text, centerX - width(text, size) * 0.5F, baselineY, size, color);
    }

    /**
     * Splits text into lines that fit into maxWidth at the given size.
     */
    public List<String> splitLines(String text, float maxWidth, float size) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            float lineWidth = 0.0F;
            for (String word : paragraph.split(" ")) {
                float wordWidth = width(word, size);
                float spaceWidth = line.length() == 0 ? 0.0F : width(" ", size);
                if (line.length() > 0 && lineWidth + spaceWidth + wordWidth > maxWidth) {
                    lines.add(line.toString());
                    line = new StringBuilder();
                    lineWidth = 0.0F;
                }
                if (line.length() > 0) {
                    line.append(' ');
                    lineWidth += spaceWidth;
                }
                line.append(word);
                lineWidth += wordWidth;
            }
            lines.add(line.toString());
        }
        return lines;
    }

    private void quad(BufferBuilder buffer, Matrix4f matrix,
                      float x1, float y1, float x2, float y2,
                      float u0, float v0, float u1, float v1, int color) {
        VertexConsumer consumer = buffer.addVertex(matrix, x1, y1, 0.0F);
        consumer.setUv(u0, v0).setColor(color);
        consumer = buffer.addVertex(matrix, x1, y2, 0.0F);
        consumer.setUv(u0, v1).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y2, 0.0F);
        consumer.setUv(u1, v1).setColor(color);
        consumer = buffer.addVertex(matrix, x2, y1, 0.0F);
        consumer.setUv(u1, v0).setColor(color);
    }

    private record GlyphVectorData(float minX, float minY, int width, int height) {
    }

    private record ShapedKey(int size, String run) {
    }

    private record Metrics(float ascent, float descent, float height) {
    }

    private record Glyph(float u0, float v0, float u1, float v1,
                         float width, float height,
                         float leftBearing, float topOffset, float advance) {
    }
}
