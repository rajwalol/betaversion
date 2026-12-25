package com.birowo.client.platform.mixin;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.world.dimension.DimensionType;

import com.birowo.client.features.render.AmbianceFeature;
import com.birowo.client.features.render.FullBrightFeature;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
	@Shadow
	private boolean dirty;
	private boolean birowo$lastCustomWorldLightColor;
	private boolean birowo$lastFullbright;

	@Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
			at = @At("HEAD"), cancellable = true, require = 1, expect = 1)
	private static void birowo$fullDimensionBrightness(DimensionType dimension, int lightLevel,
			CallbackInfoReturnable<Float> callback) {
		if (FullBrightFeature.isEnabled()) {
			callback.setReturnValue(1.0F);
		}
	}

	@Inject(method = "getBrightness(FI)F", at = @At("HEAD"),
			cancellable = true, require = 1, expect = 1)
	private static void birowo$fullBrightness(float ambientLight, int lightLevel,
			CallbackInfoReturnable<Float> callback) {
		if (FullBrightFeature.isEnabled()) {
			callback.setReturnValue(1.0F);
		}
	}

	@Inject(method = "tick", at = @At("HEAD"), require = 1, expect = 1)
	private void birowo$keepLightmapDirty(CallbackInfo info) {
		boolean customWorldLightColor = AmbianceFeature.customWorldLightColor();
		boolean fullbright = FullBrightFeature.isEnabled();
		if (customWorldLightColor || customWorldLightColor != birowo$lastCustomWorldLightColor
				|| fullbright != birowo$lastFullbright) {
			dirty = true;
		}
		birowo$lastCustomWorldLightColor = customWorldLightColor;
		birowo$lastFullbright = fullbright;
	}

	@ModifyVariable(method = "update", at = @At("STORE"), ordinal = 0,
			require = 1, expect = 1)
	private Vector3f birowo$tintLightmap(Vector3f original) {
		if (!AmbianceFeature.customWorldLightColor()) {
			return original;
		}

		int color = AmbianceFeature.customWorldTint();
		return new Vector3f(
				(color >> 16 & 0xFF) / 255.0F,
				(color >> 8 & 0xFF) / 255.0F,
				(color & 0xFF) / 255.0F);
	}

	@ModifyArg(method = "update",
			at = @At(value = "INVOKE",
					target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
					ordinal = 3),
			index = 0, require = 1, expect = 1)
	private float birowo$fullbrightNightVision(float original) {
		return FullBrightFeature.isEnabled() ? 1.0F : original;
	}

	@ModifyArg(method = "update",
			at = @At(value = "INVOKE",
					target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
					ordinal = 4),
			index = 0, require = 1, expect = 1)
	private float birowo$removeDarkness(float original) {
		return FullBrightFeature.isEnabled() ? 0.0F : original;
	}

	@ModifyArg(method = "update",
			at = @At(value = "INVOKE",
					target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
					ordinal = 5),
			index = 0, require = 1, expect = 1)
	private float birowo$removeSkyDarkness(float original) {
		return FullBrightFeature.isEnabled() ? 0.0F : original;
	}

	@ModifyArg(method = "update",
			at = @At(value = "INVOKE",
					target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
					ordinal = 6),
			index = 0, require = 1, expect = 1)
	private float birowo$fullGamma(float original) {
		return FullBrightFeature.isEnabled() ? 1.0F : original;
	}
}
