package com.elitaha.eliteteams.client.modern;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws real vanilla Minecraft item textures (16x16 sprites from the
 * default resource pack) at any UI size, used for the item icons of the
 * members navigation and the message levels.
 */
public final class ItemIcons {
    private ItemIcons() {
    }

    public static final ResourceLocation GLOW_INK_SAC =
            ResourceLocation.withDefaultNamespace("textures/item/glow_ink_sac.png");
    public static final ResourceLocation BOOK_AND_QUILL =
            ResourceLocation.withDefaultNamespace("textures/item/writable_book.png");

    /**
     * Draws a vanilla 16x16 item sprite stretched to the given square
     * size. When dimmed is true a translucent dark rounded overlay is
     * drawn on top so the icon reads as disabled, matching the greyscale
     * look of the inactive line icons.
     */
    public static void draw(GuiGraphics graphics, ResourceLocation texture,
                            float x, float y, float size, boolean dimmed) {
        int px = Math.round(x);
        int py = Math.round(y);
        int ps = Math.max(1, Math.round(size));
        graphics.blit(texture, px, py, ps, ps, 0.0F, 0.0F, 16, 16, 16, 16);
        if (dimmed) {
            ModernGraphics.fillRoundRect(graphics, x, y, size, size, size * 0.2F, 0x991C1F26);
        }
    }
}
