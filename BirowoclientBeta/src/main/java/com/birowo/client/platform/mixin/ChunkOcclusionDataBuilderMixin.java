package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.util.math.BlockPos;

import com.birowo.client.platform.camera.FreeCam;

/**
 * Keeps chunks visible while the detached free camera is active.
 */
@Mixin(ChunkOcclusionDataBuilder.class)
public abstract class ChunkOcclusionDataBuilderMixin {
	@Inject(method = "markClosed", at = @At("HEAD"), cancellable = true, require = 1, expect = 1)
	private void birowo$keepFreeCamChunksVisible(BlockPos pos, CallbackInfo info) {
		if (FreeCam.active()) {
			info.cancel();
		}
	}
}
