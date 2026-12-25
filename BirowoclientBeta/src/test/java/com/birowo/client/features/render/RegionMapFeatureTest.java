package com.birowo.client.features.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RegionMapFeatureTest {
	@Test
	void mapsCoordinatesToCorrectDonutRegionAndGridBoundary() {
		assertEquals(82, RegionMapFeature.regionNumberAt(-225_000.0D, -225_000.0D));
		assertEquals(5, RegionMapFeature.regionNumberAt(-25_000.0D, -25_000.0D));
		assertEquals(-1, RegionMapFeature.regionNumberAt(225_000.0D, 0.0D));
	}
}
