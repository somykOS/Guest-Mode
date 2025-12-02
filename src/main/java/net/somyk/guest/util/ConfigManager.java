package net.somyk.guest.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

import static net.somyk.guest.GuestMode.MOD_ID;
import static net.somyk.guest.GuestMode.LOGGER;

public class ConfigManager {
    private static final String CONFIG_FILE_NAME = MOD_ID + ".json";
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();
    private static final File CONFIG_FILE = CONFIG_DIR.resolve(CONFIG_FILE_NAME).toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ModConfig load() {
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            return GSON.fromJson(reader, ModConfig.class);
        } catch (IOException e) {
            ModConfig config = new ModConfig();
            save(config);
            return config;
        }
    }

    public static void save(ModConfig config) {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(config, writer);
        } catch (IOException e) {
            LOGGER.error("Error saving config for {}: {}", MOD_ID, e.getMessage());
        }
    }
}
