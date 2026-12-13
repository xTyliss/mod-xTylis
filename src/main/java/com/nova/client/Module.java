package com.nova.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Menüde açılıp kapatılan her özellik. HUD öğeleri ayrıca ekranda çizilir. */
public class Module {
    public final String id;
    public final String name;
    public final String category;
    /** Sağ tıkla değiştirilen seçenekler (boş olabilir). */
    public final String[] choices;

    public boolean enabled;
    public int choice;

    // HUD konumu: ekran boyutuna oranla (0..1), böylece pencere büyüyünce kaymaz.
    public float x;
    public float y;
    public float scale = 1f;

    public Module(String id, String name, String category, boolean enabled, String... choices) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.enabled = enabled;
        this.choices = choices;
    }

    public void cycle() {
        if (choices.length > 0) choice = (choice + 1) % choices.length;
    }

    public String choiceName() {
        return choices.length == 0 ? "" : choices[Math.floorMod(choice, choices.length)];
    }

    /** HUD öğesi olmayan özellikler false döner. */
    public boolean isHud() {
        return false;
    }

    public int width(Minecraft mc) {
        return 0;
    }

    public int height(Minecraft mc) {
        return 0;
    }

    public void draw(GuiGraphics g, Minecraft mc, int color) {
    }
}
