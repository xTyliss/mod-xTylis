package com.nova.client;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final int BG = 0x80000000;

    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftWas;
    private static boolean rightWas;

    private Hud() {
    }

    /** Her karede çağrılır; fare tuşunun yeni basılışlarını sayar. */
    static void trackClicks(Minecraft mc) {
        long window = mc.getWindow().handle();
        boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (mc.screen == null) {
            if (left && !leftWas) LEFT.add(now);
            if (right && !rightWas) RIGHT.add(now);
        }
        leftWas = left;
        rightWas = right;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    /** Bir veya birkaç satırlık yazı kutusu. */
    private static final class Text extends Module {
        private final Function<Minecraft, String> text;

        Text(String id, String name, boolean on, float x, float y, Function<Minecraft, String> text) {
            super(id, name, "HUD", on);
            this.x = x;
            this.y = y;
            this.text = text;
        }

        private String[] lines(Minecraft mc) {
            return text.apply(mc).split("\n");
        }

        @Override
        public boolean isHud() {
            return true;
        }

        @Override
        public int width(Minecraft mc) {
            int w = 0;
            for (String line : lines(mc)) w = Math.max(w, mc.font.width(line));
            return w + 8;
        }

        @Override
        public int height(Minecraft mc) {
            return lines(mc).length * 10 + 5;
        }

        @Override
        public void draw(GuiGraphics g, Minecraft mc, int color) {
            // Etki yokken iksir kutusu sadece düzenleme ekranında görünür.
            if (id.equals("potions") && !(mc.screen instanceof HudEditScreen)
                    && (mc.player == null || mc.player.getActiveEffects().isEmpty())) {
                return;
            }
            g.fill(0, 0, width(mc), height(mc), BG);
            int ly = 3;
            for (String line : lines(mc)) {
                g.drawString(mc.font, line, 4, ly, color, true);
                ly += 10;
            }
        }
    }

    private static final class Keystrokes extends Module {
        Keystrokes() {
            super("keys", "Tuş vuruşları", "HUD", true);
            x = 0.01f;
            y = 0.62f;
        }

        @Override
        public boolean isHud() {
            return true;
        }

        @Override
        public int width(Minecraft mc) {
            return 64;
        }

        @Override
        public int height(Minecraft mc) {
            return 78;
        }

        @Override
        public void draw(GuiGraphics g, Minecraft mc, int color) {
            key(g, mc, mc.options.keyUp, "W", 22, 0, 20, color);
            key(g, mc, mc.options.keyLeft, "A", 0, 22, 20, color);
            key(g, mc, mc.options.keyDown, "S", 22, 22, 20, color);
            key(g, mc, mc.options.keyRight, "D", 44, 22, 20, color);
            key(g, mc, mc.options.keyAttack, "LMB", 0, 44, 31, color);
            key(g, mc, mc.options.keyUse, "RMB", 33, 44, 31, color);
            boolean space = mc.options.keyJump.isDown();
            g.fill(0, 66, 64, 78, space ? 0xC0FFFFFF : BG);
            g.fill(18, 71, 46, 73, space ? 0xFF000000 : color);
        }

        private void key(GuiGraphics g, Minecraft mc, KeyMapping key, String label,
                         int kx, int ky, int w, int color) {
            boolean down = key.isDown();
            g.fill(kx, ky, kx + w, ky + 20, down ? 0xC0FFFFFF : BG);
            g.drawString(mc.font, label, kx + (w - mc.font.width(label)) / 2, ky + 6,
                    down ? 0xFF000000 : color, false);
        }
    }

    private static final class Armor extends Module {
        private static final EquipmentSlot[] SLOTS = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND
        };

        Armor() {
            super("armor", "Zırh durumu", "HUD", true);
            x = 0.92f;
            y = 0.55f;
        }

        @Override
        public boolean isHud() {
            return true;
        }

        @Override
        public int width(Minecraft mc) {
            return 46;
        }

        @Override
        public int height(Minecraft mc) {
            return SLOTS.length * 18;
        }

        @Override
        public void draw(GuiGraphics g, Minecraft mc, int color) {
            if (mc.player == null) return;
            int row = 0;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.renderItem(stack, 0, row);
                    g.renderItemDecorations(mc.font, stack, 0, row);
                    if (stack.isDamageableItem()) {
                        String left = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
                        g.drawString(mc.font, left, 19, row + 5, color, true);
                    }
                }
                row += 18;
            }
        }
    }

    static List<Module> create() {
        List<Module> list = new ArrayList<>();
        list.add(new Text("fps", "FPS", true, 0.01f, 0.02f, mc -> mc.getFps() + " FPS"));
        list.add(new Text("cps", "CPS", true, 0.01f, 0.08f,
                mc -> LEFT.size() + " | " + RIGHT.size() + " CPS"));
        list.add(new Text("coords", "Koordinat", true, 0.01f, 0.14f, mc -> {
            if (mc.player == null) return "XYZ";
            return String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f (%s)",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    mc.player.getDirection().getName());
        }));
        list.add(new Text("ping", "Ping", true, 0.01f, 0.20f, mc -> {
            if (mc.player == null || mc.getConnection() == null) return "0 ms";
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return (info == null ? 0 : info.getLatency()) + " ms";
        }));
        list.add(new Text("speed", "Hız", false, 0.01f, 0.26f, mc -> {
            if (mc.player == null) return "0.0 blok/sn";
            double dx = mc.player.getX() - mc.player.xo;
            double dz = mc.player.getZ() - mc.player.zo;
            return String.format(Locale.ROOT, "%.1f blok/sn", Math.sqrt(dx * dx + dz * dz) * 20);
        }));
        list.add(new Text("clock", "Saat", false, 0.01f, 0.32f,
                mc -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))));
        list.add(new Text("server", "Sunucu adresi", false, 0.01f, 0.38f,
                mc -> mc.getCurrentServer() == null ? "Tek oyunculu" : mc.getCurrentServer().ip));
        list.add(new Text("potions", "İksir süreleri", true, 0.75f, 0.02f, mc -> {
            if (mc.player == null || mc.player.getActiveEffects().isEmpty()) return "Etki yok";
            StringBuilder out = new StringBuilder();
            for (MobEffectInstance e : mc.player.getActiveEffects()) {
                int s = e.getDuration() / 20;
                out.append(e.getEffect().value().getDisplayName().getString())
                        .append(' ').append(e.getAmplifier() + 1).append("  ")
                        .append(e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", s / 60, s % 60))
                        .append('\n');
            }
            return out.toString();
        }));
        list.add(new Keystrokes());
        list.add(new Armor());
        return list;
    }
}
