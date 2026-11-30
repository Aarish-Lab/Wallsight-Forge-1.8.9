package com.darkvenice.wallsight.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public final class WallSightConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(Minecraft.getMinecraft().mcDataDir, "config/wallsight.json");

    public static boolean enabled = true;
    public static boolean players = true;
    public static boolean hostileMobs = true;
    public static boolean containers = true;
    public static int radius = 128;

    private WallSightConfig() {}

    public static void load() {
        try {
            if (!FILE.getParentFile().exists()) FILE.getParentFile().mkdirs();
            if (!FILE.exists()) { save(); return; }
            JsonObject o = GSON.fromJson(new FileReader(FILE), JsonObject.class);
            if (o == null) return;
            if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            if (o.has("players")) players = o.get("players").getAsBoolean();
            if (o.has("hostileMobs")) hostileMobs = o.get("hostileMobs").getAsBoolean();
            if (o.has("containers")) containers = o.get("containers").getAsBoolean();
            if (o.has("radius")) radius = clamp(o.get("radius").getAsInt());
        } catch (Exception ignored) {
            // Keep safe defaults if the config is malformed.
        }
    }

    public static void save() {
        try {
            if (!FILE.getParentFile().exists()) FILE.getParentFile().mkdirs();
            JsonObject o = new JsonObject();
            o.addProperty("enabled", enabled);
            o.addProperty("players", players);
            o.addProperty("hostileMobs", hostileMobs);
            o.addProperty("containers", containers);
            o.addProperty("radius", clamp(radius));
            FileWriter writer = new FileWriter(FILE);
            GSON.toJson(o, writer);
            writer.close();
        } catch (Exception ignored) {}
    }

    public static int clamp(int value) {
        return Math.max(8, Math.min(128, value));
    }
}
