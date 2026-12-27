package xyz.smokingmx.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class Hud {
    private static final Deque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static void trackClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.mouseHandler.isLeftPressed();
        boolean r = mc.mouseHandler.isRightPressed();
        if (mc.mouseHandler.isMouseGrabbed()) {
            if (l && !wasLeft) left.add(now);
            if (r && !wasRight) right.add(now);
        }
        wasLeft = l; wasRight = r;
        while (!left.isEmpty() && now - left.peek() > 1000) left.poll();
        while (!right.isEmpty() && now - right.peek() > 1000) right.poll();
    }

    /** Draws one element and returns {width, height}. */
    public static int[] draw(GuiGraphicsExtractor c, Module m, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return new int[]{80, 16};
        var p = mc.player;
        switch (m) {
            case FPS: return label(c, x, y, "FPS", "" + mc.getFps());
            case CPS: return label(c, x, y, "CPS", left.size() + " | " + right.size());
            case PING: {
                PlayerInfo e = mc.getConnection().getPlayerInfo(p.getUUID());
                return label(c, x, y, "Ping", (e == null ? 0 : e.getLatency()) + " ms");
            }
            case SERVER: return label(c, x, y, "IP",
                    mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip);
            case COORDS: return label(c, x, y, "XYZ",
                    p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
            case DIRECTION: return label(c, x, y, "Facing", p.getDirection().getName().toUpperCase(Locale.ROOT));
            case BIOME: return label(c, x, y, "Biome", mc.level.getBiome(p.blockPosition()).unwrapKey()
                    .map(k -> k.identifier().getPath().replace('_', ' ')).orElse("unknown"));
            case DAY: return label(c, x, y, "Day", "" + mc.level.getOverworldClockTime() / 24000L);
            case CLOCK: return label(c, x, y, "Time", LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));
            case MEMORY: {
                Runtime rt = Runtime.getRuntime();
                return label(c, x, y, "RAM", (rt.totalMemory() - rt.freeMemory()) * 100 / rt.maxMemory() + "%");
            }
            case SPEED: {
                double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
                return label(c, x, y, "Speed", String.format(Locale.ROOT, "%.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
            }
            case SATURATION: return label(c, x, y, "Sat",
                    String.format(Locale.ROOT, "%.1f", p.getFoodData().getSaturationLevel()));
            case HELD: return items(c, x, y, List.of(p.getMainHandItem(), p.getOffhandItem()));
            case ARMOR: {
                List<ItemStack> list = new ArrayList<>();
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET}) list.add(p.getItemBySlot(slot));
                return items(c, x, y, list);
            }
            case POTIONS: return potions(c, x, y);
            default: return keys(c, x, y);
        }
    }

    private static int[] label(GuiGraphicsExtractor c, int x, int y, String name, String value) {
        var font = Minecraft.getInstance().font;
        int nameW = font.width(name), w = nameW + font.width(value) + 17;
        Theme.box(c, x, y, w, 16, 0xA00B1220);
        c.fill(x, y + 3, x + 2, y + 13, Theme.ICE);
        c.text(font, name, x + 6, y + 4, Theme.ICE, true);
        c.text(font, value, x + nameW + 11, y + 4, Theme.TEXT, true);
        return new int[]{w, 16};
    }

    private static int[] items(GuiGraphicsExtractor c, int x, int y, List<ItemStack> stacks) {
        var font = Minecraft.getInstance().font;
        int row = 0;
        for (ItemStack s : stacks) {
            if (s.isEmpty()) continue;
            int iy = y + row++ * 18;
            Theme.box(c, x, iy, 52, 17, 0xA00B1220);
            c.item(s, x + 1, iy);
            String text = s.isDamageableItem() ? "" + (s.getMaxDamage() - s.getDamageValue()) : "x" + s.getCount();
            c.text(font, text, x + 21, iy + 5, Theme.TEXT, true);
        }
        return row == 0 ? new int[]{52, 17} : new int[]{52, row * 18};
    }

    private static int[] potions(GuiGraphicsExtractor c, int x, int y) {
        int row = 0, width = 70;
        for (MobEffectInstance e : Minecraft.getInstance().player.getActiveEffects()) {
            String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
            String time = e.isInfiniteDuration() ? "∞"
                    : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
            int[] size = label(c, x, y + row++ * 18, name, time);
            width = Math.max(width, size[0]);
        }
        return new int[]{width, Math.max(1, row) * 18};
    }

    private static int[] keys(GuiGraphicsExtractor c, int x, int y) {
        var o = Minecraft.getInstance().options;
        key(c, x + 21, y, 19, "W", o.keyUp.isDown());
        key(c, x, y + 21, 19, "A", o.keyLeft.isDown());
        key(c, x + 21, y + 21, 19, "S", o.keyDown.isDown());
        key(c, x + 42, y + 21, 19, "D", o.keyRight.isDown());
        key(c, x, y + 42, 30, "LMB", o.keyAttack.isDown());
        key(c, x + 31, y + 42, 30, "RMB", o.keyUse.isDown());
        key(c, x, y + 63, 61, "SPACE", o.keyJump.isDown());
        return new int[]{61, 82};
    }

    private static void key(GuiGraphicsExtractor c, int x, int y, int w, String text, boolean down) {
        var font = Minecraft.getInstance().font;
        Theme.box(c, x, y, w, 19, down ? Theme.ICE : 0xA00B1220);
        c.text(font, text, x + (w - font.width(text)) / 2, y + 6, down ? Theme.BG : Theme.TEXT, false);
    }
}
