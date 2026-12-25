package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.MinecraftClient;

import com.birowo.client.features.misc.FastPlaceFeature;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientFastPlaceMixin {
	@Shadow
	private int itemUseCooldown;

	@Inject(method = "doItemUse", at = @At("RETURN"), require = 1, expect = 1)
	private void birowo$setFastPlaceCooldown(CallbackInfo info) {
		int delay = FastPlaceFeature.cooldownAfterItemUse((MinecraftClient) (Object) this);
		if (delay >= 0) {
			itemUseCooldown = delay;
		}
	}
}
