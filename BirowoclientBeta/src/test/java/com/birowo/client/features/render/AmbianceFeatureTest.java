package com.birowo.client.features.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

class AmbianceFeatureTest {
	@Test
	void enabledTintChangesFogRgbAndPreservesAlpha() {
		AmbianceFeature feature = new AmbianceFeature();
		Vector4f original = new Vector4f(0.2F, 0.3F, 0.4F, 0.75F);

		assertSame(original, AmbianceFeature.tintFogColour(original));

		feature.setEnabled(true);
		Vector4f tinted = AmbianceFeature.tintFogColour(original);

		assertEquals(0.2F + (110.0F / 255.0F - 0.2F) * 0.35F, tinted.x(), 0.00001F);
		assertEquals(0.3F + (155.0F / 255.0F - 0.3F) * 0.35F, tinted.y(), 0.00001F);
		assertEquals(0.4F + (200.0F / 255.0F - 0.4F) * 0.35F, tinted.z(), 0.00001F);
		assertEquals(original.w(), tinted.w());

		feature.setEnabled(false);
		assertSame(original, AmbianceFeature.tintFogColour(original));
	}

	@Test
	void customTimePresetsReturnStableDayTimesAndPreserveVanillaWhenUnset() {
		assertEquals(1000L,
				AmbianceFeature.resolveTimeOfDay(12_345L, AmbianceFeature.TimePreset.DAY, 0.0D));
		assertEquals(18_000L,
				AmbianceFeature.resolveTimeOfDay(12_345L, AmbianceFeature.TimePreset.MIDNIGHT, 0.0D));
		assertEquals(12_300L,
				AmbianceFeature.resolveTimeOfDay(12_345L, AmbianceFeature.TimePreset.NIGHT, 0.0D));
		assertEquals(12_345L,
				AmbianceFeature.resolveTimeOfDay(12_345L, AmbianceFeature.TimePreset.NONE, 0.0D));
	}

	@Test
	void customTimeAndWeatherValuesAreClampedToTheirValidRanges() {
		assertEquals(23_999L,
				AmbianceFeature.resolveTimeOfDay(0L, AmbianceFeature.TimePreset.CUSTOM, 30_000.0D));
		assertEquals(0.0F, AmbianceFeature.clamp01(-0.2F));
		assertEquals(1.0F, AmbianceFeature.clamp01(1.4F));
		assertEquals(0.0F, AmbianceFeature.clamp01(Float.NaN));
	}

	@Test
	void replacingEitherSkyAlsoHidesVanillaCelestialBodies() {
		assertTrue(AmbianceFeature.shouldHideCelestial(true, true, false, false));
		assertTrue(AmbianceFeature.shouldHideCelestial(true, false, true, true));
		assertFalse(AmbianceFeature.shouldHideCelestial(true, false, true, false));
		assertFalse(AmbianceFeature.shouldHideCelestial(false, true, true, true));
	}
}
