package com.birowo.client.features.movement;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.platform.camera.FreeCam;

/**
 * Detaches the camera while keeping the real player's inputs locked to their activation state.
 */
public final class FreeCamFeature extends Feature {
	private final ConfigValue<Double> speed = setting(
			ConfigValues.ofDouble("speed", 1.0D, 0.01D, 50.0D, 0.1D));
	private final ConfigValue<Double> speedScrollSensitivity = setting(
			ConfigValues.ofDouble("speed_scroll_sensitivity", 1.0D, 0.0D, 5.0D, 0.1D));
	private final ConfigValue<Boolean> keepWalking = setting(
			ConfigValues.ofBoolean("keep_walking", false));
	private final ConfigValue<Boolean> keepJumping = setting(
			ConfigValues.ofBoolean("keep_jumping", false));

	private Perspective savedPerspective;
	private boolean savedSmoothCamera;

	public FreeCamFeature() {
		super("freecam", "FreeCam", "Moves the camera independently from the real player.",
				FeatureCategory.MOVEMENT);
	}

	@Override
	public boolean persistable() {
		return false;
	}

	@Override
	public boolean settingsPersistable() {
		return true;
	}

	@Override
	protected void onEnable() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.options == null) {
			toggle();
			return;
		}

		savedPerspective = client.options.getPerspective();
		savedSmoothCamera = client.options.smoothCameraEnabled;
		client.options.smoothCameraEnabled = false;
		FreeCam.speed(speed.value());
		FreeCam.scrollSensitivity(speedScrollSensitivity.value());
		FreeCam.keepWalking(keepWalking.value());
		FreeCam.keepJumping(keepJumping.value());

		PlayerInput lockedInput = readPlayerInput(client.options);
		FreeCam.activate(client.player.getEyePos(), client.player.getYaw(), client.player.getPitch(),
				lockedInput, movementVector(lockedInput));

		Vec3d velocity = client.player.getVelocity();
		client.player.setVelocityClient(new Vec3d(0.0D, velocity.y, 0.0D));
		if (client.worldRenderer != null) {
			client.worldRenderer.reload();
		}
	}

	@Override
	protected void onDisable() {
		FreeCam.deactivate();
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.options != null) {
			client.options.setPerspective(savedPerspective == null ? Perspective.FIRST_PERSON : savedPerspective);
			client.options.smoothCameraEnabled = savedSmoothCamera;
		}
		if (client.worldRenderer != null) {
			client.worldRenderer.reload();
		}
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.options == null) {
			setEnabled(false);
			return;
		}

		FreeCam.keepWalking(keepWalking.value());
		FreeCam.keepJumping(keepJumping.value());
		FreeCam.scrollSensitivity(speedScrollSensitivity.value());
	}

	private static PlayerInput readPlayerInput(GameOptions options) {
		return new PlayerInput(
				options.forwardKey.isPressed(),
				options.backKey.isPressed(),
				options.leftKey.isPressed(),
				options.rightKey.isPressed(),
				options.jumpKey.isPressed(),
				options.sneakKey.isPressed(),
				options.sprintKey.isPressed());
	}

	private static Vec2f movementVector(PlayerInput input) {
		float x = input.left() == input.right() ? 0.0F : input.left() ? 1.0F : -1.0F;
		float y = input.forward() == input.backward() ? 0.0F : input.forward() ? 1.0F : -1.0F;
		float length = (float) Math.sqrt(x * x + y * y);
		return length > 1.0F ? new Vec2f(x / length, y / length) : new Vec2f(x, y);
	}
}
