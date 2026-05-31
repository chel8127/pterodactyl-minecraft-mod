package com.pterodactyl.minecraft.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public class ServerList {
    public List<Server> servers;

    public static class Server {
        public String id;
        public String uuid;
        public String name;
        public String node;
        public String ip;
        public int port;

        public Server(JsonObject json) {
            JsonObject attributes = json.getAsJsonObject("attributes");
            this.id = attributes.get("identifier").getAsString();
            this.uuid = attributes.get("uuid").getAsString();
            this.name = attributes.get("name").getAsString();
            this.node = attributes.get("node").getAsString();
            this.ip = getStringOrDefault(attributes, "sftp_details", null);
            
            // Попытка получить IP из разных источников
            if (this.ip == null && attributes.has("sftp_details")) {
                JsonObject sftpDetails = attributes.getAsJsonObject("sftp_details");
                this.ip = getStringOrDefault(sftpDetails, "ip", "N/A");
                this.port = sftpDetails.has("port") ? sftpDetails.get("port").getAsInt() : 22;
            } else {
                this.ip = "N/A";
                this.port = 0;
            }
        }

        private static String getStringOrDefault(JsonObject json, String key, String defaultValue) {
            return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : defaultValue;
        }
    }

    public ServerList(JsonObject json) {
        servers = new ArrayList<>();
        JsonArray data = json.getAsJsonArray("data");
        for (int i = 0; i < data.size(); i++) {
            servers.add(new Server(data.get(i).getAsJsonObject()));
        }
    }
}
