package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.world.ClientWorld;

import com.birowo.client.features.render.AmbianceFeature;

@Mixin(ClientWorld.Properties.class)
public abstract class ClientWorldPropertiesMixin {
	@Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true, require = 1, expect = 1)
	private void birowo$customTimeOfDay(CallbackInfoReturnable<Long> info) {
		info.setReturnValue(AmbianceFeature.customTimeOfDay(info.getReturnValueJ()));
	}
}
