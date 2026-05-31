package com.pterodactyl.minecraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = Paths.get("config", "pterodactyl");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");

    public static class PanelKey {
        public String name;
        public String apiKey;
        public String baseUrl;
        public boolean showWidget;
        public String widgetType; // "players" или "load"

        public PanelKey(String name, String apiKey, String baseUrl) {
            this.name = name;
            this.apiKey = apiKey;
            this.baseUrl = baseUrl;
            this.showWidget = false;
            this.widgetType = "players";
        }
    }

    public static class ConfigData {
        public List<PanelKey> panelKeys = new ArrayList<>();
        public boolean showNotifications = true;
        public int refreshInterval = 60; // seconds
    }

    private static ConfigData currentConfig;

    public static void load() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(CONFIG_FILE)) {
                try (FileReader reader = new FileReader(CONFIG_FILE.toFile())) {
                    currentConfig = GSON.fromJson(reader, ConfigData.class);
                }
            } else {
                currentConfig = new ConfigData();
                save();
            }
        } catch (IOException e) {
            e.printStackTrace();
            currentConfig = new ConfigData();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            try (FileWriter writer = new FileWriter(CONFIG_FILE.toFile())) {
                GSON.toJson(currentConfig, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ConfigData getConfig() {
        if (currentConfig == null) {
            load();
        }
        return currentConfig;
    }

    public static void addPanelKey(PanelKey key) {
        if (getConfig().panelKeys.size() < 10) {
            getConfig().panelKeys.add(key);
            save();
        }
    }

    public static void removePanelKey(int index) {
        if (index >= 0 && index < getConfig().panelKeys.size()) {
            getConfig().panelKeys.remove(index);
            save();
        }
    }
}
