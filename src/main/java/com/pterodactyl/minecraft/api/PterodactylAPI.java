package com.pterodactyl.minecraft.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class PterodactylAPI {
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

    private final String baseUrl;
    private final String apiKey;

    public PterodactylAPI(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.apiKey = apiKey;
    }

    private Request.Builder getDefaultBuilder() {
        return new Request.Builder()
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
    }

    public ServerList getServers() throws IOException {
        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
            String body = response.body().string();
            return new ServerList(JsonParser.parseString(body).getAsJsonObject());
        }
    }

    public ServerStatus getServerStatus(String serverId) throws IOException {
        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client/servers/" + serverId)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
            JsonObject data = JsonParser.parseString(response.body().string())
                    .getAsJsonObject()
                    .getAsJsonObject("attributes");
            return new ServerStatus(data);
        }
    }

    public void sendCommand(String serverId, String command) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("command", command);

        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client/servers/" + serverId + "/command")
                .post(RequestBody.create(body.toString(), MediaType.get("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
        }
    }

    public void startServer(String serverId) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("signal", "start");

        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client/servers/" + serverId + "/power")
                .post(RequestBody.create(body.toString(), MediaType.get("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
        }
    }

    public void stopServer(String serverId) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("signal", "stop");

        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client/servers/" + serverId + "/power")
                .post(RequestBody.create(body.toString(), MediaType.get("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
        }
    }

    public void restartServer(String serverId) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("signal", "restart");

        Request request = getDefaultBuilder()
                .url(baseUrl + "/api/client/servers/" + serverId + "/power")
                .post(RequestBody.create(body.toString(), MediaType.get("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed: " + response.code());
            }
        }
    }
}
