package com.birowo.client.features.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.birowo.client.core.gui.GuiTheme;

class ThemeFeatureTest {
	@Test
	void appliesConfiguredAccentAndRestoresTheBasePaletteWhenDisabled() {
		ThemeFeature theme = new ThemeFeature();
		try {
			theme.setEnabled(true);
			theme.settingValues().stream()
					.filter(setting -> setting.key().equals("color"))
					.findFirst()
					.orElseThrow()
					.setColor(0xFF123456);
			theme.onTick();

			assertEquals(0xFF123456, GuiTheme.ACCENT);

			theme.setEnabled(false);
			assertEquals(0xFF35C8E8, GuiTheme.ACCENT);
			assertEquals(8, GuiTheme.CORNER_RADIUS);
		} finally {
			theme.setEnabled(false);
		}
	}
}
