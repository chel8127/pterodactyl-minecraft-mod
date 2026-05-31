package com.pterodactyl.minecraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import com.pterodactyl.minecraft.config.Config;
import com.pterodactyl.minecraft.api.PterodactylAPI;
import com.pterodactyl.minecraft.api.ServerList;

public class PterodactylMainScreen extends Screen {
    private final Screen parent;
    private ServerList serverList;
    private boolean loading = true;
    private String errorMessage = null;

    public PterodactylMainScreen(Screen parent) {
        super(Text.literal("Pterodactyl Panel"));
        this.parent = parent;
        loadServers();
    }

    private void loadServers() {
        new Thread(() -> {
            try {
                Config.ConfigData config = Config.getConfig();
                if (!config.panelKeys.isEmpty()) {
                    Config.PanelKey key = config.panelKeys.get(0);
                    PterodactylAPI api = new PterodactylAPI(key.baseUrl, key.apiKey);
                    serverList = api.getServers();
                } else {
                    errorMessage = "No Pterodactyl keys configured!";
                }
                loading = false;
            } catch (Exception e) {
                errorMessage = "Error loading servers: " + e.getMessage();
                loading = false;
            }
        }).start();
    }

    @Override
    protected void init() {
        super.init();
        this.clearChildren();

        // Back button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> this.close()
        ).dimensions(this.width / 2 - 155, this.height - 29, 150, 20).build());

        // Config button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Settings"),
                button -> this.client.setScreen(new ConfigScreen(this))
        ).dimensions(this.width / 2 + 5, this.height - 29, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);

        if (loading) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Loading servers..."), this.width / 2, this.height / 2, 0xAAAAAA);
        } else if (errorMessage != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(errorMessage), this.width / 2, this.height / 2, 0xFF5555);
        } else if (serverList != null && !serverList.servers.isEmpty()) {
            int y = 40;
            for (ServerList.Server server : serverList.servers) {
                context.drawTextWithShadow(this.textRenderer, Text.literal("§6" + server.name), 20, y, 0xFFFFFF);
                context.drawTextWithShadow(this.textRenderer, Text.literal("ID: " + server.id), 30, y + 12, 0xAAAAAA);
                context.drawTextWithShadow(this.textRenderer, Text.literal("IP: " + server.ip), 30, y + 22, 0xAAAAAA);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Node: " + server.node), 30, y + 32, 0xAAAAAA);
                y += 50;
            }
        } else {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("No servers found"), this.width / 2, this.height / 2, 0xAAAAAA);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
