package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.render.SkyRendering;

import com.birowo.client.features.render.AmbianceFeature;

@Mixin(SkyRendering.class)
public abstract class SkyRenderingMixin {
	@Inject(method = "renderTopSky", at = @At("HEAD"), cancellable = true,
			require = 1, expect = 1)
	private void birowo$hideVanillaSky(CallbackInfo info) {
		if (AmbianceFeature.hideVanillaSky()) {
			info.cancel();
		}
	}

	@Inject(method = "renderStars", at = @At("HEAD"), cancellable = true,
			require = 1, expect = 1)
	private void birowo$hideStars(CallbackInfo info) {
		if (AmbianceFeature.hideCelestial()) {
			info.cancel();
		}
	}

	@Inject(method = "renderCelestialBodies", at = @At("HEAD"), cancellable = true,
			require = 1, expect = 1)
	private void birowo$hideCelestial(CallbackInfo info) {
		if (AmbianceFeature.hideCelestial()) {
			info.cancel();
		}
	}
}
