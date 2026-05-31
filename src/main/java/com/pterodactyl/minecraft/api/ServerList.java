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

        public Server(JsonObject json) {
            JsonObject attributes = json.getAsJsonObject("attributes");
            this.id = attributes.get("identifier").getAsString();
            this.uuid = attributes.get("uuid").getAsString();
            this.name = attributes.get("name").getAsString();
            this.node = attributes.get("node").getAsString();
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
