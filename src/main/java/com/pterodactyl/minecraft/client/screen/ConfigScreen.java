package com.pterodactyl.minecraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import com.pterodactyl.minecraft.config.Config;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;
    private TextFieldWidget apiKeyField;
    private TextFieldWidget baseUrlField;
    private int selectedKeyIndex = -1;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Pterodactyl Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.clearChildren();

        // Name field
        this.nameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 50, 200, 20, Text.literal("Name"));
        this.nameField.setMaxLength(32);
        this.addDrawableChild(this.nameField);

        // API Key field
        this.apiKeyField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 80, 200, 20, Text.literal("API Key"));
        this.apiKeyField.setMaxLength(256);
        this.addDrawableChild(this.apiKeyField);

        // Base URL field
        this.baseUrlField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 110, 200, 20, Text.literal("Panel URL"));
        this.baseUrlField.setMaxLength(256);
        this.addDrawableChild(this.baseUrlField);

        // Add button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Add Key"),
                button -> this.addKey()
        ).dimensions(this.width / 2 - 155, this.height - 60, 150, 20).build());

        // Back button
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> this.close()
        ).dimensions(this.width / 2 + 5, this.height - 60, 150, 20).build());
    }

    private void addKey() {
        String name = this.nameField.getText();
        String apiKey = this.apiKeyField.getText();
        String baseUrl = this.baseUrlField.getText();

        if (!name.isEmpty() && !apiKey.isEmpty() && !baseUrl.isEmpty()) {
            Config.addPanelKey(new Config.PanelKey(name, apiKey, baseUrl));
            this.nameField.setText("");
            this.apiKeyField.setText("");
            this.baseUrlField.setText("");
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Name:"), this.width / 2 - 100, 37, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("API Key:"), this.width / 2 - 100, 67, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Panel URL:"), this.width / 2 - 100, 97, 0xFFFFFF);

        // List configured keys
        int y = 150;
        Config.ConfigData config = Config.getConfig();
        context.drawTextWithShadow(this.textRenderer, Text.literal("§6Configured Keys: (" + config.panelKeys.size() + "/10)"), 20, y, 0xFFFFFF);
        y += 15;
        for (int i = 0; i < config.panelKeys.size(); i++) {
            Config.PanelKey key = config.panelKeys.get(i);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§f" + (i + 1) + ". " + key.name), 30, y, 0xFFFFFF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("§7" + key.baseUrl), 40, y + 10, 0xAAAAAA);
            y += 25;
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
