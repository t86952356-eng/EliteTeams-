package com.elitaha.eliteteams.client.modern;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * Draws real vanilla Minecraft item textures (16x16 sprites from the
 * default resource pack) at any UI size, used for the item icons of the
 * members navigation, the message levels, the reply bar and the member
 * drawer. Real inventory-style item rendering (3D block models like the
 * heavy core included) is available through drawItem.
 */
public final class ItemIcons {
    private ItemIcons() {
    }

    public static final ResourceLocation GLOW_INK_SAC =
            ResourceLocation.withDefaultNamespace("textures/item/glow_ink_sac.png");
    public static final ResourceLocation BOOK_AND_QUILL =
            ResourceLocation.withDefaultNamespace("textures/item/writable_book.png");
    public static final ResourceLocation FEATHER =
            ResourceLocation.withDefaultNamespace("textures/item/feather.png");
    public static final ResourceLocation PAPER =
            ResourceLocation.withDefaultNamespace("textures/item/paper.png");
    public static final ResourceLocation OAK_DOOR =
            ResourceLocation.withDefaultNamespace("textures/item/oak_door.png");
    public static final ResourceLocation NETHER_STAR =
            ResourceLocation.withDefaultNamespace("textures/item/nether_star.png");
    public static final ResourceLocation ENDER_EYE =
            ResourceLocation.withDefaultNamespace("textures/item/ender_eye.png");
    public static final ResourceLocation DIAMOND_SWORD =
            ResourceLocation.withDefaultNamespace("textures/item/diamond_sword.png");

    /**
     * Draws a vanilla 16x16 item sprite stretched to the given square
     * size. When dimmed is true a translucent dark rounded overlay is
     * drawn on top so the icon reads as disabled, matching the greyscale
     * look of the inactive line icons.
     */
    public static void draw(GuiGraphics graphics, ResourceLocation texture,
                            float x, float y, float size, boolean dimmed) {
        draw(graphics, texture, x, y, size, dimmed, false);
    }

    /**
     * Same as draw, with an optional smooth (linear) filter for draws
     * smaller than the 16x16 source sprite so thin items like the
     * feather stay clean instead of losing rows of pixels.
     */
    public static void draw(GuiGraphics graphics, ResourceLocation texture,
                            float x, float y, float size, boolean dimmed, boolean smooth) {
        int px = Math.round(x);
        int py = Math.round(y);
        int ps = Math.max(1, Math.round(size));
        if (smooth) {
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            graphics.blit(texture, px, py, ps, ps, 0.0F, 0.0F, 16, 16, 16, 16);
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        } else {
            graphics.blit(texture, px, py, ps, ps, 0.0F, 0.0F, 16, 16, 16, 16);
        }
        if (dimmed) {
            ModernGraphics.fillRoundRect(graphics, x, y, size, size, size * 0.2F, 0x991C1F26);
        }
    }

    /**
     * Renders a real inventory-style item icon (exactly like the item
     * looks in a survival inventory slot) at any UI size. Works for flat
     * 2D item sprites as well as full 3D block models such as the heavy
     * core, which has no flat item texture at all. The optional dim
     * overlay disables the depth test around itself because the item is
     * rendered at a higher GUI z level and its depth would otherwise
     * reject the overlay drawn on top of it.
     */
    public static void drawItem(GuiGraphics graphics, ItemStack stack,
                                float x, float y, float size, boolean dimmed) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        float scale = size / 16.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
        if (dimmed) {
            RenderSystem.disableDepthTest();
            ModernGraphics.fillRoundRect(graphics, x, y, size, size, size * 0.2F, 0x991C1F26);
            RenderSystem.enableDepthTest();
        }
    }
}
