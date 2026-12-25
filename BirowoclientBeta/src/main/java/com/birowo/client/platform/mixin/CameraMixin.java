package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;

import com.birowo.client.platform.camera.FreeCam;
import com.birowo.client.platform.camera.FreeLook;

/**
 * Lets the camera leave the player.
 *
 * <p>Freecam detaches the camera completely; freelook repositions it around the player.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void moveBy(float x, float y, float z);

	@Shadow
	private float clipToSpace(float desiredDistance) {
		throw new AssertionError();
	}

	@Inject(method = "update", at = @At("TAIL"), require = 1, expect = 1)
	private void birowo$applyFreeCamera(World world, Entity focusedEntity, boolean thirdPerson,
			boolean inverseView, float tickProgress, CallbackInfo info) {
		Camera camera = (Camera) (Object) this;
		if (FreeCam.active()) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.options == null) {
				return;
			}
			FreeCam.updateCameraMovement(client.options);
			Vec3d position = FreeCam.position(tickProgress);
			camera.setPos(position.x, position.y, position.z);
			camera.setRotation(FreeCam.yaw(tickProgress), FreeCam.pitch(tickProgress));
			return;
		}

		if (!FreeLook.active() || focusedEntity == null) {
			return;
		}

		Vec3d position = focusedEntity.getCameraPosVec(tickProgress);
		camera.setRotation(FreeLook.yaw(), FreeLook.pitch());
		camera.setPos(position.x, position.y, position.z);
		float distance = FreeLook.distance();
		if (!FreeLook.throughBlocks()) {
			distance = clipToSpace(distance);
		}
		moveBy(-distance, 0.0F, 0.0F);
	}

	@Inject(method = "isThirdPerson", at = @At("HEAD"), cancellable = true, require = 1, expect = 1)
	private void birowo$keepDetachedCameraInThirdPerson(CallbackInfoReturnable<Boolean> info) {
		if (FreeCam.active() || FreeLook.active()) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true, require = 1, expect = 1)
	private void birowo$allowFreeLookNoClip(float desiredDistance,
			CallbackInfoReturnable<Float> info) {
		if (FreeLook.throughBlocks()) {
			info.setReturnValue(desiredDistance);
		}
	}
}
