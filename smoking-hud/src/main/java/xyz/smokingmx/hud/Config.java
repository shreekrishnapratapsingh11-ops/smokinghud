package xyz.smokingmx.hud;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static class Entry { public boolean on; public int x, y; }
    private static class Data { Map<String, Entry> modules = new HashMap<>(); }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("smokinghud.json");
    private static Data data = new Data();

    public static Entry get(Module m) {
        return data.modules.computeIfAbsent(m.name(), k -> {
            Entry e = new Entry();
            int i = m.ordinal();
            e.on = i < 4;
            e.x = i < 9 ? 6 : 130;
            e.y = 6 + (i % 9) * 18;
            return e;
        });
    }

    public static void load() {
        try {
            Data d = new Gson().fromJson(Files.readString(FILE), Data.class);
            if (d != null && d.modules != null) data = d;
        } catch (Exception ignored) { /* first launch or broken file: use defaults */ }
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { System.err.println("Smoking HUD: could not save config: " + e); }
    }
}
