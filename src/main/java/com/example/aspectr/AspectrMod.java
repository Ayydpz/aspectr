package com.ayydpz.aspectr;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class AspectrMod implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("aspectr", "main")
    );

    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping(
            "Open Aspect Ratio Menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_APOSTROPHE,
            CATEGORY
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

    public static void scaleProjection(Matrix4f matrix) {
        Minecraft client = Minecraft.getInstance();
        if (matrix == null || AspectrConfig.isNative() || client == null) {
            return;
        }

        Window window = client.getWindow();
        if (window == null || window.getHeight() <= 0) {
            return;
        }

        float nativeRatio = (float) window.getWidth() / (float) window.getHeight();
        float targetRatio = AspectrConfig.getAspectRatio();
        matrix.m00(matrix.m00() * (nativeRatio / targetRatio));
    }
}
