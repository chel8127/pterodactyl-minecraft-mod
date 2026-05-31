package com.pterodactyl.minecraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import com.pterodactyl.minecraft.PterodactylMod;
import com.pterodactyl.minecraft.client.screen.PterodactylMainScreen;
import net.minecraft.client.MinecraftClient;

public class PterodactylClientMod implements ClientModInitializer {
    public static KeyBinding openPanelKey;

    @Override
    public void onInitializeClient() {
        openPanelKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.pterodactyl.open_panel",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_P,
                        "category.pterodactyl.main"
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanelKey.wasPressed()) {
                MinecraftClient.getInstance().setScreen(
                        new PterodactylMainScreen(null)
                );
            }
        });

        PterodactylMod.LOGGER.info("Pterodactyl Client Mod initialized!");
    }
}
