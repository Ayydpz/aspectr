package com.ayydpz.aspectr.mixin;

import com.ayydpz.aspectr.AspectrMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.Map;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Mutable
    @Shadow
    @Final
    public KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void aspectr$registerKeyMapping(CallbackInfo ci) {
        Map<String, Integer> sortOrder = KeyMappingAccessor.aspectr$getCategorySortOrder();
        if (!sortOrder.containsKey("Aspectr")) {
            int nextOrder = sortOrder.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
            sortOrder.put("Aspectr", nextOrder);
        }

        for (KeyMapping existing : this.keyMappings) {
            if (existing == AspectrMod.OPEN_GUI_KEY) {
                return;
            }
        }
        KeyMapping[] expanded = Arrays.copyOf(this.keyMappings, this.keyMappings.length + 1);
        expanded[expanded.length - 1] = AspectrMod.OPEN_GUI_KEY;
        this.keyMappings = expanded;
    }
}
