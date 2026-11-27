package com.totemsingleton.mixin;

import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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

	@Shadow
	public abstract void stop(SoundInstance soundInstance);

	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void totemsingleton$onlyOwnTotemRestart(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (instance == null || !TOTEM_USE_ID.equals(instance.getIdentifier())) {
			return;
		}

		LocalPlayer player = Minecraft.getInstance().player;
		boolean isOwnTotem = player == null
				|| player.distanceToSqr(instance.getX(), instance.getY(), instance.getZ()) <= 4.0;

		if (!isOwnTotem) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
			return;
		}

		List<SoundInstance> toStop = new ArrayList<>();
		for (SoundInstance active : this.instanceBySource.values()) {
			if (active != null && TOTEM_USE_ID.equals(active.getIdentifier())) {
				toStop.add(active);
			}
		}
		for (SoundInstance active : toStop) {
			this.stop(active);
		}
	}
}
