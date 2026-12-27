package xyz.smokingmx.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;

public final class Theme {
    public static final int BG = 0xF00B1220, SIDE = 0xFF0E182B, CARD = 0xFF132038, HOVER = 0xFF1A2C4D,
            LINE = 0xFF233657, ICE = 0xFF4FC3F7, RED = 0xFFE5484D, TEXT = 0xFFFFFFFF, DIM = 0xFF8AA0C0;
    public static final Identifier LOGO = Identifier.fromNamespaceAndPath("smokinghud", "icon.png");

    /** Filled box with 2px rounded corners. */
    public static void box(GuiGraphicsExtractor c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        c.fill(x, y + 2, x + w, y + h - 2, color);
        c.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    public static void logo(GuiGraphicsExtractor c, int x, int y, int size) {
        c.blit(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0, 0, size, size, 64, 64, 64, 64);
    }
}
