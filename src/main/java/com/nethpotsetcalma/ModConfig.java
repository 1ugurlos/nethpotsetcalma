package com.nethpotsetcalma;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("nethpotsetcalma.json");

    public boolean watermark = true;
    public boolean setCalma = false;
    public boolean otoAyril = false;
    public boolean otoSpawn = false;
    public String targetPlayer = "";

    public static ModConfig load() {
        if (Files.exists(PATH)) {
            try {
                ModConfig cfg = GSON.fromJson(Files.readString(PATH), ModConfig.class);
                if (cfg != null) {
                    if (cfg.targetPlayer == null) cfg.targetPlayer = "";
                    return cfg;
                }
            } catch (IOException ignored) {
            }
        }
        ModConfig cfg = new ModConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
