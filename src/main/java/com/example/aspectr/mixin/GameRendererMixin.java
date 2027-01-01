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
    // 1.21 - 1.21.1 (remapped by Loom from the 1.21.1 compile classpath)
    @Inject(method = "getProjectionMatrix(D)Lorg/joml/Matrix4f;", at = @At("RETURN"), require = 0)
    private void aspectr$scaleDouble(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectrMod.scaleProjection(cir.getReturnValue());
    }

    // 1.21.2 - 1.21.8 in exported JARs (Intermediary runtime namespace)
    @Inject(method = "method_22973(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), remap = false, require = 0)
    private void aspectr$scaleFloatIntermediary(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectrMod.scaleProjection(cir.getReturnValue());
    }

    // 1.21.2 - 1.21.8 in IDE runClient (Mojang named runtime namespace)
    @Inject(method = "getProjectionMatrix(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), remap = false, require = 0)
    private void aspectr$scaleFloatNamed(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectrMod.scaleProjection(cir.getReturnValue());
    }
}
