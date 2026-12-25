package com.birowo.client.features.movement;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.platform.camera.FreeLook;

/**
 * Rotates a third-person camera without changing the player's rotation.
 */
public final class FreeLookFeature extends Feature {
	private final ConfigValue<Double> distance = setting(
			ConfigValues.ofDouble("distance", 4.0D, 1.0D, 15.0D, 0.1D));
	private final ConfigValue<Double> sensitivity = setting(
			ConfigValues.ofDouble("sensitivity", 1.0D, 0.1D, 3.0D, 0.1D));
	private final ConfigValue<Boolean> throughWalls = setting(
			ConfigValues.ofBoolean("through_walls", false));
	private final ConfigValue<Boolean> invertY = setting(
			ConfigValues.ofBoolean("invert_y", false));

	private Perspective savedPerspective;
	private boolean savedSmoothCamera;

	public FreeLookFeature() {
		super("freelook", "FreeLook", "Rotates a third-person camera without changing player rotation.",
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
		client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		client.options.smoothCameraEnabled = false;
		FreeLook.activate(client.player.getYaw(), client.player.getPitch(),
				distance.value().floatValue(), sensitivity.value().floatValue(),
				throughWalls.value(), invertY.value());
	}

	@Override
	protected void onDisable() {
		FreeLook.deactivate();
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.options != null) {
			if (savedPerspective != null) {
				client.options.setPerspective(savedPerspective);
			}
			client.options.smoothCameraEnabled = savedSmoothCamera;
		}
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.options == null) {
			setEnabled(false);
			return;
		}

		FreeLook.configure(distance.value().floatValue(), sensitivity.value().floatValue(),
				throughWalls.value(), invertY.value());
	}
}
