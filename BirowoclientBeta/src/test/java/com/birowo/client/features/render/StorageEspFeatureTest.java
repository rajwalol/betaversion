package com.birowo.client.features.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.minecraft.util.DyeColor;

class StorageEspFeatureTest {
	@Test
	void usesTheShulkerDyeColourWhenEnabled() {
		assertEquals(0xFF000000 | DyeColor.RED.getEntityColor() & 0x00FFFFFF,
				StorageEspFeature.shulkerColor(DyeColor.RED, 0xFF123456, true));
	}

	@Test
	void usesTheConfiguredColourWhenShulkerDyesAreDisabled() {
		assertEquals(0xFF123456, StorageEspFeature.shulkerColor(DyeColor.RED, 0xFF123456, false));
	}

	@Test
	void usesTheConfiguredColourWhenShulkerHasNoDye() {
		assertEquals(0xFF123456, StorageEspFeature.shulkerColor(null, 0xFF123456, true));
	}
}
