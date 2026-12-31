package com.example.aspectr.mixin;

import com.example.aspectr.AspectrMod;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    private static final FloatBuffer aspectr$proj = BufferUtils.createFloatBuffer(16);

    private static void aspectr$patchProjection() {
        Minecraft mc = Minecraft.getMinecraft();
        float nativeAspect = (float) mc.displayWidth / (float) Math.max(1, mc.displayHeight);
        float targetAspect = AspectrMod.resolveAspect(nativeAspect);

        aspectr$proj.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, aspectr$proj);
        float m11 = aspectr$proj.get(5);
        if (m11 <= 0.0001F) {
            return;
        }

        aspectr$proj.put(0, m11 / targetAspect);
        aspectr$proj.rewind();

        int prevMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadMatrix(aspectr$proj);
        GL11.glMatrixMode(prevMode);
    }

    @Inject(
            method = "setupCameraTransform(FI)V",
            at = @At("RETURN"),
            require = 1
    )
    private void aspectr$applyAfterCameraSetup(float partialTicks, int pass, CallbackInfo ci) {
        aspectr$patchProjection();
    }

    @Inject(
            method = "renderWorldPass(IFJ)V",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/renderer/RenderGlobal;renderBlockLayer(Lnet/minecraft/util/EnumWorldBlockLayer;DILnet/minecraft/entity/Entity;)I",
                            shift = At.Shift.BEFORE
                    ),
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/renderer/RenderGlobal;renderEntities(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;F)V",
                            shift = At.Shift.BEFORE
                    )
            },
            require = 1
    )
    private void aspectr$applyBeforeWorldDraw(CallbackInfo ci) {
        aspectr$patchProjection();
    }
}
