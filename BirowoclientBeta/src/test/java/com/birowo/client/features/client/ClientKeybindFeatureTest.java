package com.birowo.client.features.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

class ClientKeybindFeatureTest {
	@Test
	void appliesConfiguredKeyOnTickInsteadOfDuringInitialization() {
		List<Integer> appliedKeys = new ArrayList<>();
		ClientKeybindFeature feature = new ClientKeybindFeature(appliedKeys::add);
		assertEquals(GLFW.GLFW_KEY_R, feature.settingValues().getFirst().value());
		feature.settingValues().getFirst().shift(1);

		feature.setEnabled(true);
		assertEquals(List.of(), appliedKeys);

		feature.onTick();
		feature.onTick();
		assertEquals(List.of(GLFW.GLFW_KEY_R + 1), appliedKeys);

		feature.settingValues().getFirst().shift(1);
		feature.onTick();
		assertEquals(List.of(GLFW.GLFW_KEY_R + 1, GLFW.GLFW_KEY_R + 2), appliedKeys);
	}
}
