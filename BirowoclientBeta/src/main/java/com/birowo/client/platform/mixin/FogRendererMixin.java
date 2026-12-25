package com.birowo.client.platform.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.ByteBuffer;

import net.minecraft.client.render.fog.FogRenderer;

import com.birowo.client.features.render.AmbianceFeature;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
	@Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 1, expect = 1)
	private void birowo$applyAmbiance(CallbackInfoReturnable<Vector4f> callback) {
		callback.setReturnValue(AmbianceFeature.tintFogColour(callback.getReturnValue()));
	}

	@WrapOperation(method = "applyFog",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/render/fog/FogRenderer;"
							+ "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
			require = 1, expect = 1)
	private void birowo$customFog(
			FogRenderer fogRenderer,
			ByteBuffer buffer,
			int bufferPosition,
			Vector4f fogColor,
			float environmentalStart,
			float environmentalEnd,
			float renderDistanceStart,
			float renderDistanceEnd,
			float skyEnd,
			float cloudEnd,
			Operation<Void> operation) {
		if (!AmbianceFeature.customFogEnabled()) {
			operation.call(fogRenderer, buffer, bufferPosition, fogColor,
					environmentalStart, environmentalEnd, renderDistanceStart,
					renderDistanceEnd, skyEnd, cloudEnd);
			return;
		}

		float start = Math.min(AmbianceFeature.customFogStart(), AmbianceFeature.customFogEnd());
		float end = AmbianceFeature.customFogEnd();
		operation.call(fogRenderer, buffer, bufferPosition, AmbianceFeature.customFogColor(),
				start, end, start, end, end, end);
	}
}
