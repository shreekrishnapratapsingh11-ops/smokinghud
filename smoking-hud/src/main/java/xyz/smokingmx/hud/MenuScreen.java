package xyz.smokingmx.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.*;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"All", "Enabled", "Info", "World", "Player", "PvP"};
    private String tab = "All";
    private int px, py, pw, ph, scroll;
    private EditBox search;

    public MenuScreen() { super(Component.literal("Smoking HUD Client")); }

    @Override
    protected void init() {
        pw = Math.min(width - 16, 440);
        ph = Math.min(height - 16, 260);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        search = new EditBox(font, px + pw - 126, py + 10, 116, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setResponder(s -> scroll = 0);
        addRenderableWidget(search);
    }

    private List<Module> visible() {
        String q = search.getValue().toLowerCase(Locale.ROOT);
        return Arrays.stream(Module.values())
                .filter(m -> tab.equals("All") || (tab.equals("Enabled") ? Config.get(m).on : m.category.equals(tab)))
                .filter(m -> m.title.toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private int cols() { return Math.max(1, (pw - 112) / 76); }
    private int cardW() { return (pw - 112 - (cols() - 1) * 6) / cols(); }
    private int[] card(int i) {
        return new int[]{px + 104 + (i % cols()) * (cardW() + 6), py + 38 + (i / cols()) * 56 - scroll};
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        Theme.box(c, px, py, pw, ph, Theme.BG);
        Theme.box(c, px, py, 96, ph, Theme.SIDE);
        Theme.logo(c, px + 8, py + 8, 22);
        c.text(font, "SMOKING", px + 34, py + 10, Theme.TEXT, true);
        c.text(font, "HUD CLIENT", px + 34, py + 20, Theme.ICE, false);

        for (int i = 0; i < TABS.length; i++) {
            int y = py + 40 + i * 20;
            boolean on = TABS[i].equals(tab);
            if (on || in(mx, my, px + 6, y, 84, 18)) Theme.box(c, px + 6, y, 84, 18, on ? Theme.HOVER : Theme.CARD);
            if (on) c.fill(px + 6, y + 4, px + 8, y + 14, Theme.ICE);
            c.text(font, TABS[i], px + 14, y + 5, on ? Theme.TEXT : Theme.DIM, false);
        }
        Theme.box(c, px + 6, py + ph - 26, 84, 20, Theme.RED);
        c.centeredText(font, "Edit Layout", px + 48, py + ph - 20, Theme.TEXT);

        long count = Arrays.stream(Module.values()).filter(m -> Config.get(m).on).count();
        c.text(font, "Modules", px + 104, py + 10, Theme.TEXT, true);
        c.text(font, count + " / " + Module.values().length + " on", px + 104, py + 21, Theme.DIM, false);

        c.enableScissor(px + 100, py + 36, px + pw - 4, py + ph - 6);
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int[] at = card(i);
            int w = cardW();
            boolean on = Config.get(m).on;
            Theme.box(c, at[0], at[1], w, 50, in(mx, my, at[0], at[1], w, 50) ? Theme.HOVER : Theme.CARD);
            c.centeredText(font, font.plainSubstrByWidth(m.title, w - 4),
                    at[0] + w / 2, at[1] + 10, Theme.TEXT);
            Theme.box(c, at[0] + 6, at[1] + 30, w - 12, 14, on ? Theme.ICE : Theme.LINE);
            String state = on ? "ON" : "OFF";
            c.text(font, state, at[0] + (w - font.width(state)) / 2, at[1] + 33,
                    on ? Theme.BG : Theme.DIM, false);
        }
        c.disableScissor();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
            for (int i = 0; i < TABS.length; i++) {
                if (in(mx, my, px + 6, py + 40 + i * 20, 84, 18)) { tab = TABS[i]; scroll = 0; return true; }
            }
            if (in(mx, my, px + 6, py + ph - 26, 84, 20)) { minecraft.gui.setScreen(new EditScreen()); return true; }
            if (in(mx, my, px + 100, py + 36, pw - 104, ph - 42)) {
                List<Module> list = visible();
                for (int i = 0; i < list.size(); i++) {
                    int[] at = card(i);
                    if (in(mx, my, at[0], at[1], cardW(), 50)) {
                        Config.Entry e = Config.get(list.get(i));
                        e.on = !e.on;
                        Config.save();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int rows = (visible().size() + cols() - 1) / cols();
        int max = Math.max(0, rows * 56 - (ph - 44));
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 18)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
