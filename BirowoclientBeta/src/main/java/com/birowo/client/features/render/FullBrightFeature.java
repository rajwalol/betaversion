package com.birowo.client.features.render;

import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Removes the world lightmap's darkening while enabled.
 */
public final class FullBrightFeature extends Feature {
	private static FullBrightFeature instance;

	public FullBrightFeature() {
		super("fullbright", "Fullbright", "Makes dark areas fully visible without potion effects.",
				FeatureCategory.RENDER);
		instance = this;
	}

	public static boolean isEnabled() {
		return instance != null && instance.enabled();
	}
}
