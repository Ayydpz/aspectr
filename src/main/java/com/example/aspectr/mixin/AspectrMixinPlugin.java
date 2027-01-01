package com.ayydpz.aspectr.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class AspectrMixinPlugin implements IMixinConfigPlugin {
    private boolean useFloatFov;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            Version mc = FabricLoader.getInstance()
                    .getModContainer("minecraft")
                    .orElseThrow()
                    .getMetadata()
                    .getVersion();
            Version split = Version.parse("1.21.2");
            this.useFloatFov = mc.compareTo(split) >= 0;
        } catch (VersionParsingException e) {
            this.useFloatFov = false;
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".GameRendererDoubleMixin")) {
            return !this.useFloatFov;
        }
        if (mixinClassName.endsWith(".GameRendererFloatMixin")) {
            return this.useFloatFov;
        }
        return true;
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
