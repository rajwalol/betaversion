package com.birowo.client.features.client;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.gui.GuiTheme;

/**
 * Sets the client interface accent palette and corner roundness.
 */
public final class ThemeFeature extends Feature {
	private static final int DEFAULT_ACCENT = 0xFF238BFF;

	private final ConfigValue<Integer> color = setting(ConfigValues.ofColor("color", DEFAULT_ACCENT));
	private final ConfigValue<Boolean> rainbow = setting(ConfigValues.ofBoolean("rainbow", false));
	private final ConfigValue<Integer> roundness = setting(ConfigValues.ofInt("roundness", 8, 0, 20));

	public ThemeFeature() {
		super("theme", "Theme", "Changes the client interface accent color and roundness.",
				FeatureCategory.CLIENT);
	}

	@Override
	protected void onEnable() {
		applyTheme();
	}

	@Override
	protected void onDisable() {
		GuiTheme.PANEL_BORDER_ACTIVE = 0xFF287E91;
		GuiTheme.ACCENT = 0xFF35C8E8;
		GuiTheme.ACCENT_DEEP = 0xFF12697A;
		GuiTheme.ACCENT_BRIGHT = 0xFF8AE8F5;
		GuiTheme.ACCENT_GLOW = 0x5935C8E8;
		GuiTheme.TOGGLE_ON_TRACK = 0xFF145565;
		GuiTheme.ROW_HOVER = 0x2035C8E8;
		GuiTheme.MODULE_ACTIVE_FILL = 0x5035C8E8;
		GuiTheme.FOCUS_BORDER = 0xFF35C8E8;
		GuiTheme.CORNER_RADIUS = 8;
		GuiTheme.PANEL_RADIUS = 10;
	}

	@Override
	public void onTick() {
		applyTheme();
	}

	private void applyTheme() {
		int selected = rainbow.value() ? rainbowColor(System.nanoTime() / 4_000_000_000.0D)
				: color.value() | 0xFF000000;
		applyTheme(selected, roundness.value());
	}

	private void applyTheme(int selected, int cornerRadius) {
		int rgb = selected & 0x00FFFFFF;
		GuiTheme.ACCENT = selected;
		GuiTheme.ACCENT_DEEP = blend(0xFF12697A, selected, 0.55D);
		GuiTheme.ACCENT_BRIGHT = blend(selected, 0xFFFFFFFF, 0.42D);
		GuiTheme.ACCENT_GLOW = 0x59000000 | rgb;
		GuiTheme.PANEL_BORDER_ACTIVE = selected;
		GuiTheme.TOGGLE_ON_TRACK = blend(0xFF145565, selected, 0.55D);
		GuiTheme.ROW_HOVER = 0x20000000 | rgb;
		GuiTheme.MODULE_ACTIVE_FILL = 0x50000000 | rgb;
		GuiTheme.FOCUS_BORDER = selected;
		GuiTheme.CORNER_RADIUS = cornerRadius;
		GuiTheme.PANEL_RADIUS = cornerRadius + 2;
	}

	private static int rainbowColor(double phase) {
		double wave = Math.sin(phase * Math.PI * 2.0D) * 0.5D + 0.5D;
		int red = (int) Math.round(87.0D + (244.0D - 87.0D) * wave);
		int green = (int) Math.round(168.0D + (91.0D - 168.0D) * wave);
		int blue = (int) Math.round(255.0D + (209.0D - 255.0D) * wave);
		return 0xFF000000 | red << 16 | green << 8 | blue;
	}

	private static int blend(int first, int second, double amount) {
		double fraction = Math.max(0.0D, Math.min(1.0D, amount));
		int red = (int) Math.round((first >> 16 & 0xFF) * (1.0D - fraction)
				+ (second >> 16 & 0xFF) * fraction);
		int green = (int) Math.round((first >> 8 & 0xFF) * (1.0D - fraction)
				+ (second >> 8 & 0xFF) * fraction);
		int blue = (int) Math.round((first & 0xFF) * (1.0D - fraction)
				+ (second & 0xFF) * fraction);
		return 0xFF000000 | red << 16 | green << 8 | blue;
	}
}
