package com.ayydpz.aspectr;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class AspectrMod implements ClientModInitializer {
    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping(
            "Open Aspect Ratio Menu",
            GLFW.GLFW_KEY_APOSTROPHE,
            "Aspectr"
    );

    @Override
    public void onInitializeClient() {
        AspectrConfig.load();
    }

    public static void handleHotkey(Minecraft client) {
        if (client == null) {
            return;
        }
        while (OPEN_GUI_KEY.consumeClick()) {
            if (client.screen == null) {
                client.setScreen(new AspectrScreen());
            }
        }
    }
}
