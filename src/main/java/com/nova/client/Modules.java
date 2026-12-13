package com.nova.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

/** Özellik listesi ve ayarların diske kaydedilmesi. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>(Hud.create());

    public static final Module SPRINT = add("sprint", "Otomatik koşma", "PvP", true);
    public static final Module ZOOM = add("zoom", "Zoom (C tuşu)", "PvP", true, "3x", "4x", "6x");
    public static final Module FULLBRIGHT = add("fullbright", "Fullbright", "PvP", false);
    public static final Module CROSSHAIR = add("crosshair", "Özel nişangah", "PvP", false,
            "Artı", "Nokta", "Kare");
    public static final Module TIME = add("time", "Saat değiştirici", "Görünüm", false,
            "Gündüz", "Gün batımı", "Gece");
    public static final Module WEATHER = add("weather", "Yağmuru gizle", "Görünüm", false);
    public static final Module CAPE = add("cape", "Pelerin (sadece sen)", "Görünüm", false);
    public static final Module COLOR = add("color", "HUD yazı rengi", "Görünüm", true,
            "Beyaz", "Turkuaz", "Yeşil", "Sarı", "Pembe");

    private static final int[] COLORS = {0xFFFFFFFF, 0xFF55FFFF, 0xFF55FF55, 0xFFFFFF55, 0xFFFF77CC};
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Modules() {
    }

    private static Module add(String id, String name, String category, boolean on, String... choices) {
        Module m = new Module(id, name, category, on, choices);
        ALL.add(m);
        return m;
    }

    public static int color() {
        return COLORS[Math.floorMod(COLOR.choice, COLORS.length)];
    }

    private static final class Saved {
        boolean enabled;
        int choice;
        float x;
        float y;
        float scale;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("novaclient.json");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            Map<String, Saved> data = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8),
                    new TypeToken<Map<String, Saved>>() { }.getType());
            if (data == null) return;
            for (Module m : ALL) {
                Saved s = data.get(m.id);
                if (s == null) continue;
                m.enabled = s.enabled;
                m.choice = s.choice;
                m.x = s.x;
                m.y = s.y;
                m.scale = s.scale <= 0 ? 1f : s.scale;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[NovaClient] Ayarlar okunamadı: " + e.getMessage());
        }
    }

    public static void save() {
        Map<String, Saved> data = new LinkedHashMap<>();
        for (Module m : ALL) {
            Saved s = new Saved();
            s.enabled = m.enabled;
            s.choice = m.choice;
            s.x = m.x;
            s.y = m.y;
            s.scale = m.scale;
            data.put(m.id, s);
        }
        try {
            Files.writeString(file(), GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[NovaClient] Ayarlar kaydedilemedi: " + e.getMessage());
        }
    }
}
