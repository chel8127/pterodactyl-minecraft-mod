package com.pterodactyl.minecraft.api;

import com.google.gson.JsonObject;

public class ServerStatus {
    public String status;
    public String platform;
    public String egg;
    public double cpuUsage;
    public long memoryUsage;
    public long memoryLimit;
    public long diskUsage;
    public long diskLimit;
    public int playerCount;
    public int playerLimit;
    public boolean isInstalling;
    public boolean isSuspended;

    public ServerStatus(JsonObject json) {
        this.status = getStringOrDefault(json, "status", "offline");
        this.platform = getStringOrDefault(json, "egg_image", "N/A");
        this.egg = getStringOrDefault(json, "egg", "N/A");
        this.cpuUsage = getDoubleOrDefault(json, "cpu_absolute", 0.0);
        this.memoryUsage = getLongOrDefault(json, "memory_bytes", 0);
        this.memoryLimit = getLongOrDefault(json, "memory_limit_bytes", 0);
        this.diskUsage = getLongOrDefault(json, "disk_bytes", 0);
        this.diskLimit = getLongOrDefault(json, "disk_limit_bytes", 0);
        this.isInstalling = json.has("is_installing") && json.get("is_installing").getAsBoolean();
        this.isSuspended = json.has("is_suspended") && json.get("is_suspended").getAsBoolean();
        
        // Placeholder для игроков
        this.playerCount = 0;
        this.playerLimit = 0;
    }

    private static String getStringOrDefault(JsonObject json, String key, String defaultValue) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : defaultValue;
    }

    private static double getDoubleOrDefault(JsonObject json, String key, double defaultValue) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsDouble() : defaultValue;
    }

    private static long getLongOrDefault(JsonObject json, String key, long defaultValue) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsLong() : defaultValue;
    }
}
