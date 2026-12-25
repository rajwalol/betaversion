package com.birowo.client.platform.camera;

import net.minecraft.client.option.GameOptions;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

/**
 * The detached camera state shared by the feature and camera mixins.
 */
public final class FreeCam {
	private static final float MAX_FRAME_SECONDS = 0.1F;
	private static final float MIN_FRAME_SECONDS = 0.001F;
	private static final float LOOK_SENSITIVITY = 0.5F;

	private static boolean active;
	private static Vec3d position = Vec3d.ZERO;
	private static Vec3d previousPosition = Vec3d.ZERO;
	private static float yaw;
	private static float pitch;
	private static float previousYaw;
	private static float previousPitch;
	private static double currentSpeed = 1.0D;
	private static double scrollSensitivity = 1.0D;
	private static double velocityX;
	private static double velocityY;
	private static double velocityZ;
	private static long lastUpdateTime;
	private static PlayerInput lockedPlayerInput = PlayerInput.DEFAULT;
	private static Vec2f lockedMovementVector = Vec2f.ZERO;
	private static boolean keepWalking;
	private static boolean keepJumping;

	private FreeCam() {
	}

	public static boolean active() {
		return active;
	}

	public static Vec3d position(float tickDelta) {
		return new Vec3d(
				MathHelper.lerp(tickDelta, previousPosition.x, position.x),
				MathHelper.lerp(tickDelta, previousPosition.y, position.y),
				MathHelper.lerp(tickDelta, previousPosition.z, position.z));
	}

	public static float yaw(float tickDelta) {
		return MathHelper.lerpAngleDegrees(tickDelta, previousYaw, yaw);
	}

	public static float pitch(float tickDelta) {
		return MathHelper.lerp(tickDelta, previousPitch, pitch);
	}

	public static PlayerInput playerInput() {
		PlayerInput input = lockedPlayerInput;
		return new PlayerInput(
				keepWalking && input.forward(),
				keepWalking && input.backward(),
				keepWalking && input.left(),
				keepWalking && input.right(),
				keepJumping && input.jump(),
				input.sneak(),
				keepWalking && input.sprint());
	}

	public static Vec2f movementVector() {
		return keepWalking ? lockedMovementVector : Vec2f.ZERO;
	}

	public static PlayerInput lockedPlayerInput() {
		return lockedPlayerInput;
	}

	public static Vec2f lockedMovementVector() {
		return lockedMovementVector;
	}

	public static boolean keepWalking() {
		return keepWalking;
	}

	public static boolean keepJumping() {
		return keepJumping;
	}

	public static boolean lockedSprinting() {
		return lockedPlayerInput.sprint();
	}

	public static void speed(double speed) {
		currentSpeed = MathHelper.clamp(speed, 0.01D, 50.0D);
	}

	public static void scrollSensitivity(double sensitivity) {
		scrollSensitivity = MathHelper.clamp(sensitivity, 0.0D, 5.0D);
	}

	public static void keepWalking(boolean keepWalking) {
		FreeCam.keepWalking = keepWalking;
	}

	public static void keepJumping(boolean keepJumping) {
		FreeCam.keepJumping = keepJumping;
	}

	public static void activate(Vec3d position, float yaw, float pitch,
			PlayerInput lockedPlayerInput, Vec2f lockedMovementVector) {
		FreeCam.position = position;
		FreeCam.previousPosition = position;
		FreeCam.yaw = MathHelper.wrapDegrees(yaw);
		FreeCam.pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
		FreeCam.previousYaw = FreeCam.yaw;
		FreeCam.previousPitch = FreeCam.pitch;
		FreeCam.lockedPlayerInput = lockedPlayerInput;
		FreeCam.lockedMovementVector = lockedMovementVector;
		FreeCam.velocityX = 0.0D;
		FreeCam.velocityY = 0.0D;
		FreeCam.velocityZ = 0.0D;
		FreeCam.lastUpdateTime = System.currentTimeMillis();
		FreeCam.active = true;
	}

	public static void deactivate() {
		active = false;
		velocityX = 0.0D;
		velocityY = 0.0D;
		velocityZ = 0.0D;
		keepWalking = false;
		keepJumping = false;
		lockedPlayerInput = PlayerInput.DEFAULT;
		lockedMovementVector = Vec2f.ZERO;
	}

	public static void look(double deltaX, double deltaY) {
		yaw = MathHelper.wrapDegrees(yaw + (float) deltaX * 0.15F * LOOK_SENSITIVITY);
		pitch = MathHelper.clamp(pitch + (float) deltaY * 0.15F * LOOK_SENSITIVITY, -90.0F, 90.0F);
	}

	public static boolean onScrollWheel(double scroll) {
		if (scrollSensitivity <= 0.0D || scroll == 0.0D) {
			return false;
		}
		currentSpeed = MathHelper.clamp(currentSpeed + scroll * 0.25D * scrollSensitivity, 0.01D, 100.0D);
		return true;
	}

	public static void updateCameraMovement(GameOptions options) {
		previousPosition = position;
		previousYaw = yaw;
		previousPitch = pitch;

		long now = System.currentTimeMillis();
		float elapsed = Math.min(MAX_FRAME_SECONDS, (now - lastUpdateTime) / 1000.0F);
		lastUpdateTime = now;
		if (elapsed < MIN_FRAME_SECONDS) {
			elapsed = 0.016F;
		}

		double forward = pressed(options.forwardKey) - pressed(options.backKey);
		double sideways = pressed(options.rightKey) - pressed(options.leftKey);
		double vertical = pressed(options.jumpKey) - pressed(options.sneakKey);
		if (forward == 0.0D && sideways == 0.0D && vertical == 0.0D) {
			velocityX = 0.0D;
			velocityY = 0.0D;
			velocityZ = 0.0D;
			return;
		}

		double speed = currentSpeed * (options.sprintKey.isPressed() ? 4.0D : 2.0D);
		double yawRadians = Math.toRadians(yaw);
		double frontX = -Math.sin(yawRadians);
		double frontZ = Math.cos(yawRadians);
		double rightX = -Math.cos(yawRadians);
		double rightZ = -Math.sin(yawRadians);
		double desiredX = (frontX * forward + rightX * sideways) * speed * 5.0D;
		double desiredY = vertical * speed * 5.0D;
		double desiredZ = (frontZ * forward + rightZ * sideways) * speed * 5.0D;
		double smoothing = 1.0D - Math.pow(0.001D, elapsed);

		velocityX = MathHelper.lerp(smoothing, velocityX, desiredX);
		velocityY = MathHelper.lerp(smoothing, velocityY, desiredY);
		velocityZ = MathHelper.lerp(smoothing, velocityZ, desiredZ);
		position = new Vec3d(
				position.x + velocityX * elapsed,
				position.y + velocityY * elapsed,
				position.z + velocityZ * elapsed);
	}

	private static double pressed(net.minecraft.client.option.KeyBinding key) {
		return key.isPressed() ? 1.0D : 0.0D;
	}
}
