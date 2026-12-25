package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.World;

import com.birowo.client.features.render.AmbianceFeature;

@Mixin(World.class)
public abstract class WorldWeatherMixin {
	@Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true, require = 1, expect = 1)
	private void birowo$customRainGradient(float tickDelta,
			CallbackInfoReturnable<Float> info) {
		float gradient = AmbianceFeature.customRainGradient();
		if (gradient >= 0.0F) {
			info.setReturnValue(gradient);
		}
	}

	@Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true,
			require = 1, expect = 1)
	private void birowo$customThunderGradient(float tickDelta,
			CallbackInfoReturnable<Float> info) {
		float gradient = AmbianceFeature.customThunderGradient();
		if (gradient >= 0.0F) {
			info.setReturnValue(gradient);
		}
	}
}
