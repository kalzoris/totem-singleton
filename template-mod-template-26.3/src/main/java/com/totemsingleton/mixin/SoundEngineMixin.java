package com.totemsingleton.mixin;

import com.google.common.collect.Multimap;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

    @Unique
    private static final Identifier TOTEM_USE_ID = Identifier.withDefaultNamespace("item.totem.use");

    @Shadow
    @Final
    private Multimap<SoundSource, SoundInstance> instanceBySource;

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
    private void totemsingleton$blockDuplicateTotemSound(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (instance != null && TOTEM_USE_ID.equals(instance.getLocation())) {
            for (SoundInstance active : this.instanceBySource.values()) {
                if (active != null && TOTEM_USE_ID.equals(active.getLocation())) {
                    cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
                    return;
                }
            }
        }
    }
}
