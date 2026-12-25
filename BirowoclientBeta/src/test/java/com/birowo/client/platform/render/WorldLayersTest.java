package com.birowo.client.platform.render;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class WorldLayersTest {
	@Test
	void renderLayersInitializeBeforeTheClientStartsRendering() {
		assertDoesNotThrow(WorldLayers::initialize);
	}
}
