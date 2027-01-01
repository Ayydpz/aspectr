package com.ayydpz.aspectr.mixin;

import com.ayydpz.aspectr.AspectrConfig;
import com.ayydpz.aspectr.AspectrMod;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "getProjectionMatrix", at = @At("RETURN"))
	private void aspectr$applyWorldAspectRatio(double fov, CallbackInfoReturnable<Matrix4f> cir) {
		Minecraft client = Minecraft.getInstance();
		AspectrMod.handleHotkey(client);

		if (AspectrConfig.isNative() || client == null) {
			return;
		}

		Window window = client.getWindow();
		if (window == null || window.getHeight() <= 0) {
			return;
		}

		float nativeRatio = (float) window.getWidth() / (float) window.getHeight();
		float targetRatio = AspectrConfig.getAspectRatio();
		Matrix4f matrix = cir.getReturnValue();
		matrix.m00(matrix.m00() * (nativeRatio / targetRatio));
	}
}
