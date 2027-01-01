package com.ayydpz.aspectr.mixin;

import com.ayydpz.aspectr.AspectrMod;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix(D)Lorg/joml/Matrix4f;", at = @At("RETURN"), require = 0)
    private void aspectr$scaleDouble(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectrMod.scaleProjection(cir.getReturnValue());
    }

    @Inject(method = "getProjectionMatrix(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), require = 0)
    private void aspectr$scaleFloat(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectrMod.scaleProjection(cir.getReturnValue());
    }
}
