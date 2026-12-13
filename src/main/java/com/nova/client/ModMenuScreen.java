package com.nova.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Sol tık: aç/kapat. Sağ tık: seçeneği değiştir. */
public class ModMenuScreen extends Screen {
    private static final String[] CATEGORIES = {"HUD", "PvP", "Görünüm"};
    private static final int COL = 130;
    private static final int ROW = 17;

    public ModMenuScreen() {
        super(Component.literal("Nova Client"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int startX() {
        return (width - COL * CATEGORIES.length) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawCenteredString(font, "NOVA CLIENT", width / 2, 12, 0xFF55FFFF);
        g.drawCenteredString(font, "Sol tık: aç/kapat   Sağ tık: seçenek", width / 2, 24, 0xFFAAAAAA);

        for (int c = 0; c < CATEGORIES.length; c++) {
            int x = startX() + c * COL;
            g.drawCenteredString(font, CATEGORIES[c], x + COL / 2, 40, 0xFFFFFFFF);
            int y = 52;
            for (Module m : Modules.ALL) {
                if (!m.category.equals(CATEGORIES[c])) continue;
                boolean hover = inside(mouseX, mouseY, x + 3, y, COL - 6, ROW - 2);
                int bg = m.enabled ? (hover ? 0xE0238A4E : 0xC01D7A43) : (hover ? 0xE0555555 : 0xC0303030);
                g.fill(x + 3, y, x + COL - 3, y + ROW - 2, bg);
                String label = m.choices.length == 0 ? m.name
                        : m == Modules.COLOR ? "Renk: " + m.choiceName()
                        : m.name + ": " + m.choiceName();
                label = font.plainSubstrByWidth(label, COL - 10);
                g.drawCenteredString(font, label, x + COL / 2, y + 4,
                        m == Modules.COLOR ? Modules.color() : 0xFFFFFFFF);
                y += ROW;
            }
        }

        int bx = width / 2 - 60;
        int by = height - 26;
        g.fill(bx, by, bx + 120, by + 18, inside(mouseX, mouseY, bx, by, 120, 18) ? 0xE0336699 : 0xC0224466);
        g.drawCenteredString(font, "HUD'u düzenle", width / 2, by + 5, 0xFFFFFFFF);
        super.render(g, mouseX, mouseY, delta);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (inside(event.x(), event.y(), width / 2 - 60, height - 26, 120, 18)) {
            minecraft.setScreen(new HudEditScreen());
            return true;
        }
        for (int c = 0; c < CATEGORIES.length; c++) {
            int x = startX() + c * COL;
            int y = 52;
            for (Module m : Modules.ALL) {
                if (!m.category.equals(CATEGORIES[c])) continue;
                if (inside(event.x(), event.y(), x + 3, y, COL - 6, ROW - 2)) {
                    if (event.button() == 1 || m == Modules.COLOR) m.cycle();
                    else m.enabled = !m.enabled;
                    Modules.save();
                    return true;
                }
                y += ROW;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
