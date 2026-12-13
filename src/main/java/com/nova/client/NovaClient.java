package com.nova.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nova.client.mixin.OptionInstanceAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    public static final String ID = "novaclient";

    private static KeyMapping menuKey;
    public static KeyMapping zoomKey;

    private boolean sprinting;
    private Double oldGamma;

    @Override
    public void onInitializeClient() {
        Modules.load();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.novaclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.novaclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            restoreGamma(mc);
            Modules.save();
        });

        HudElementRegistry.addLast(id("hud"), (g, delta) -> drawHud(g));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, delta) -> {
            if (Modules.CROSSHAIR.enabled) drawCrosshair(g);
            else vanilla.render(g, delta);
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new ModMenuScreen());
        }

        // Oyunun kendi "koşma: aç/kapa" ayarı açıksa tuşa dokunmuyoruz.
        boolean wantSprint = Modules.SPRINT.enabled && mc.player != null && mc.screen == null
                && !mc.options.toggleSprint().get();
        if (wantSprint) {
            mc.options.keySprint.setDown(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.keySprint.setDown(false);
            sprinting = false;
        }

        if (Modules.FULLBRIGHT.enabled) {
            if (oldGamma == null) oldGamma = mc.options.gamma().get();
            setGamma(mc, 16.0);
        } else {
            restoreGamma(mc);
        }
    }

    // gamma().set() 1.0 üstünü reddettiği için değeri doğrudan yazıyoruz.
    private void setGamma(Minecraft mc, Double value) {
        ((OptionInstanceAccessor) (Object) mc.options.gamma()).nova$setValue(value);
    }

    private void restoreGamma(Minecraft mc) {
        if (oldGamma != null) {
            setGamma(mc, oldGamma);
            oldGamma = null;
        }
    }

    private void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Hud.trackClicks(mc);
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()
                || mc.screen instanceof HudEditScreen) {
            return;
        }
        drawModules(g, mc);
    }

    static void drawModules(GuiGraphics g, Minecraft mc) {
        for (Module m : Modules.ALL) {
            if (!m.isHud() || !m.enabled) continue;
            g.pose().pushMatrix();
            g.pose().translate(left(m, g, mc), top(m, g, mc));
            g.pose().scale(m.scale, m.scale);
            m.draw(g, mc, Modules.color());
            g.pose().popMatrix();
        }
    }

    static int left(Module m, GuiGraphics g, Minecraft mc) {
        int max = g.guiWidth() - (int) (m.width(mc) * m.scale);
        return Math.max(0, Math.min((int) (m.x * g.guiWidth()), max));
    }

    static int top(Module m, GuiGraphics g, Minecraft mc) {
        int max = g.guiHeight() - (int) (m.height(mc) * m.scale);
        return Math.max(0, Math.min((int) (m.y * g.guiHeight()), max));
    }

    private static void drawCrosshair(GuiGraphics g) {
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        int c = Modules.color();
        switch (Modules.CROSSHAIR.choice) {
            case 1 -> g.fill(cx - 1, cy - 1, cx + 1, cy + 1, c);
            case 2 -> {
                g.fill(cx - 3, cy - 3, cx + 4, cy - 2, c);
                g.fill(cx - 3, cy + 3, cx + 4, cy + 4, c);
                g.fill(cx - 3, cy - 2, cx - 2, cy + 3, c);
                g.fill(cx + 3, cy - 2, cx + 4, cy + 3, c);
            }
            default -> {
                g.fill(cx - 5, cy, cx - 1, cy + 1, c);
                g.fill(cx + 2, cy, cx + 6, cy + 1, c);
                g.fill(cx, cy - 5, cx + 1, cy - 1, c);
                g.fill(cx, cy + 2, cx + 1, cy + 6, c);
            }
        }
    }
}
