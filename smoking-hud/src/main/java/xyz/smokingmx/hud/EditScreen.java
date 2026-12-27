package xyz.smokingmx.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.*;

/** Drag every HUD element on its own. */
public class EditScreen extends Screen {
    private final Map<Module, int[]> sizes = new EnumMap<>(Module.class);
    private Module held;
    private int offX, offY;

    static boolean open;

    public EditScreen() { super(Component.literal("Edit Layout")); }

    @Override
    protected void init() { open = true; }

    @Override
    public void removed() { open = false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        for (Module m : Module.values()) {
            Config.Entry e = Config.get(m);
            if (!e.on) continue;
            int[] s = Hud.draw(c, m, e.x, e.y);
            sizes.put(m, s);
            c.outline(e.x - 1, e.y - 1, s[0] + 2, s[1] + 2, m == held ? Theme.ICE : 0x80FFFFFF);
        }
        Theme.logo(c, width / 2 - 16, height / 2 - 42, 32);
        c.centeredText(font, "Drag to move  |  ESC to save", width / 2, height / 2, Theme.TEXT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        held = null;
        for (var entry : sizes.entrySet()) {
            Config.Entry e = Config.get(entry.getKey());
            int[] s = entry.getValue();
            if (e.on && mx >= e.x && mx < e.x + s[0] && my >= e.y && my < e.y + s[1]) {
                held = entry.getKey();
                offX = (int) mx - e.x;
                offY = (int) my - e.y;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x(), my = event.y();
        if (held == null) return false;
        Config.Entry e = Config.get(held);
        int[] s = sizes.get(held);
        e.x = Math.max(0, Math.min(width - s[0], (int) mx - offX));
        e.y = Math.max(0, Math.min(height - s[1], (int) my - offY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) { held = null; return true; }

    @Override
    public void onClose() { Config.save(); minecraft.gui.setScreen(new MenuScreen()); }

    @Override
    public boolean isPauseScreen() { return false; }
}
