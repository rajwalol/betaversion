package com.birowo.client.features.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.birowo.client.core.config.ConfigValue;

class AutoCrystalFeatureTest {
	@Test
	void renderSettingIsVisibleAndFirst() {
		AutoCrystalFeature feature = new AutoCrystalFeature();

		ConfigValue<?> first = feature.visibleSettingValues().getFirst();

		assertEquals("render", first.key());
		assertTrue(first.visibleInSettings());
	}

	@Test
	void renderAnimationDoesNotDependOnColourAlpha() {
		assertEquals(1.0F, AutoCrystalFeature.renderTargetAlpha(true));
		assertEquals(0.0F, AutoCrystalFeature.renderTargetAlpha(false));
	}
}
