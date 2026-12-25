package com.birowo.client.platform.screen;

import java.util.Locale;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class GuiFonts {
	private static final StyleSpriteSource MODULE_FONT = new StyleSpriteSource.Font(Identifier.of("birowo", "clickgui"));

	private GuiFonts() {
	}

	public static Text moduleName(String name, TextRenderer textRenderer, int maxWidth) {
		if (maxWidth <= 0) {
			return Text.empty();
		}

		String value = name.toUpperCase(Locale.ROOT);
		if (width(textRenderer, value) <= maxWidth) {
			return styled(value);
		}
		if (width(textRenderer, "...") > maxWidth) {
			return Text.empty();
		}

		String shortened = value;
		while (!shortened.isEmpty() && width(textRenderer, shortened + "...") > maxWidth) {
			shortened = shortened.substring(0, shortened.length() - 1);
		}
		return styled(shortened + "...");
	}

	private static int width(TextRenderer textRenderer, String value) {
		return textRenderer.getWidth(styled(value));
	}

	private static Text styled(String value) {
		return Text.literal(value).styled(style -> style.withFont(MODULE_FONT));
	}
}
