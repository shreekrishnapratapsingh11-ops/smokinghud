package xyz.smokingmx.hud;

/** One HUD element: its own switch and its own position. */
public enum Module {
    FPS("FPS", "Info"), CPS("CPS", "PvP"), PING("Ping", "Info"), SERVER("Server IP", "Info"),
    COORDS("Coordinates", "World"), DIRECTION("Direction", "World"), BIOME("Biome", "World"),
    DAY("Day Counter", "World"), CLOCK("Clock", "Info"), MEMORY("Memory", "Info"),
    SPEED("Speed", "Player"), SATURATION("Saturation", "Player"), ARMOR("Armor Status", "PvP"),
    HELD("Held Item", "Player"), POTIONS("Potions", "PvP"), KEYS("Keystrokes", "PvP");

    public final String title, category;
    Module(String title, String category) { this.title = title; this.category = category; }
}
