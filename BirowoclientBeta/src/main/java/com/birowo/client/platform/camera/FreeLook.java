package com.birowo.client.platform.camera;

import net.minecraft.util.math.MathHelper;

/**
 * Camera state for freelook, independent of the player's rotation.
 */
public final class FreeLook {
	private static boolean active;
	private static float yaw;
	private static float pitch;
	private static float distance = 4.0F;
	private static float sensitivity = 1.0F;
	private static boolean throughWalls;
	private static boolean invertY;

	private FreeLook() {
	}

	public static boolean active() {
		return active && !FreeCam.active();
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}

	public static float distance() {
		return distance;
	}

	public static boolean throughBlocks() {
		return active() && throughWalls;
	}

	public static void activate(float yaw, float pitch, float distance, float sensitivity,
			boolean throughWalls, boolean invertY) {
		FreeLook.yaw = MathHelper.wrapDegrees(yaw);
		FreeLook.pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
		configure(distance, sensitivity, throughWalls, invertY);
		active = true;
	}

	public static void configure(float distance, float sensitivity, boolean throughWalls, boolean invertY) {
		FreeLook.distance = MathHelper.clamp(distance, 1.0F, 15.0F);
		FreeLook.sensitivity = MathHelper.clamp(sensitivity, 0.1F, 3.0F);
		FreeLook.throughWalls = throughWalls;
		FreeLook.invertY = invertY;
	}

	public static void deactivate() {
		active = false;
		throughWalls = false;
		invertY = false;
	}

	public static void look(double deltaX, double deltaY) {
		float turn = 0.15F * sensitivity;
		yaw = MathHelper.wrapDegrees(yaw + (float) deltaX * turn);
		float verticalDirection = invertY ? -1.0F : 1.0F;
		pitch = MathHelper.clamp(pitch + (float) deltaY * turn * verticalDirection, -90.0F, 90.0F);
	}
}
