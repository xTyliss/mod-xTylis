package com.nova.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** HUD öğelerini sürükle; fare tekerleğiyle boyutlandır. */
public class HudEditScreen extends Screen {
    private Module dragging;
    private double offsetX;
    private double offsetY;

    public HudEditScreen() {
        super(Component.literal("HUD düzenle"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Bulanıklık olmasın, oyun görünsün.
        g.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        NovaClient.drawModules(g, minecraft);
        g.drawCenteredString(font, "Sürükle: taşı   Tekerlek: boyut   ESC: kaydet",
                width / 2, height / 2 - 20, 0xFFFFFFFF);
    }

    private Module at(double mx, double my) {
        for (Module m : Modules.ALL) {
            if (!m.isHud() || !m.enabled) continue;
            int x = Math.max(0, Math.min((int) (m.x * width), width - (int) (m.width(minecraft) * m.scale)));
            int y = Math.max(0, Math.min((int) (m.y * height), height - (int) (m.height(minecraft) * m.scale)));
            if (mx >= x && my >= y && mx < x + m.width(minecraft) * m.scale
                    && my < y + m.height(minecraft) * m.scale) {
                return m;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        dragging = at(event.x(), event.y());
        if (dragging != null) {
            offsetX = event.x() - dragging.x * width;
            offsetY = event.y() - dragging.y * height;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            dragging.x = (float) Math.max(0, Math.min(1, (event.x() - offsetX) / width));
            dragging.y = (float) Math.max(0, Math.min(1, (event.y() - offsetY) / height));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        Module m = at(mouseX, mouseY);
        if (m != null) {
            m.scale = (float) Math.max(0.5, Math.min(2.0, m.scale + Math.signum(scrollY) * 0.1));
        }
        return true;
    }

    @Override
    public void onClose() {
        Modules.save();
        minecraft.setScreen(new ModMenuScreen());
    }
}
