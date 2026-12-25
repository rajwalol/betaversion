package com.birowo.client.platform.screen;

import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.features.misc.AntiVanishFeature;
import com.birowo.client.platform.render.HudRenderable;

/**
 * Draws a feature's settings inline beneath its row in the category panel.
 */
public final class SettingsPanel {
	public static final int INLINE_HEADER_HEIGHT = 14;

	/**
	 * The height of a setting row, in scaled GUI pixels.
	 */
	public static final int ROW_HEIGHT = 16;

	/**
	 * The padding inside the panel, in scaled GUI pixels.
	 */
	public static final int PADDING = 5;

	private static final int COLOR_SWATCH_SIZE = 8;
	private static final int COLOR_SWATCH_GAP = 3;
	private static final int[] COLOR_PALETTE = {
			0x35C8E8, 0x4D9BFF, 0x8B6CFF, 0xE56CFF, 0xFF657A, 0xF4B942
	};

	/**
	 * The height of the track of a slider, in scaled GUI pixels.
	 */
	public static final int SLIDER_HEIGHT = 3;

	/**
	 * The diameter of the knob of a slider, in scaled GUI pixels.
	 */
	public static final int SLIDER_KNOB = 5;

	private SettingsPanel() {
	}

	public static int rowCount(Feature feature, int settingCount) {
		return settingCount + (feature instanceof HudRenderable ? 1 : 0);
	}

	public static int inlineHeight(Feature feature, int settingCount) {
		int rows = rowCount(feature, settingCount) + 1;
		return INLINE_HEADER_HEIGHT + PADDING + rows * ROW_HEIGHT + PADDING;
	}

	public static int inlineListTop(int y) {
		return y + INLINE_HEADER_HEIGHT + PADDING;
	}

	/**
	 * @param x the left edge of the panel, in scaled GUI pixels
	 * @return the left end of the track of a slider, in scaled GUI pixels
	 */
	public static int sliderLeft(int x) {
		return x + PADDING;
	}

	public static int sliderRight(int x, int panelWidth) {
		return x + panelWidth - PADDING;
	}

	/**
	 * @param rowTop the top edge of the row the slider is in, in scaled GUI pixels
	 * @return the top edge of the track of a slider, in scaled GUI pixels
	 */
	public static int sliderTop(int rowTop) {
		return rowTop + ROW_HEIGHT - SLIDER_HEIGHT - 2;
	}

	public static boolean onSlider(int x, int rowTop, double mouseX, double mouseY, int panelWidth) {
		int top = sliderTop(rowTop);
		int bottom = top + SLIDER_HEIGHT;

		return mouseX >= sliderLeft(x) && mouseX <= sliderRight(x, panelWidth)
				&& mouseY >= top - 1 && mouseY <= bottom + 1;
	}

	public static double sliderFraction(int x, double mouseX, int panelWidth) {
		int left = sliderLeft(x);
		int right = sliderRight(x, panelWidth);

		if (right <= left) {
			return 0.0D;
		}

		return Math.min(1.0D, Math.max(0.0D, (mouseX - left) / (double) (right - left)));
	}

	public static int colorSwatchX(int x, int panelWidth, int index) {
		int paletteWidth = COLOR_PALETTE.length * COLOR_SWATCH_SIZE
				+ (COLOR_PALETTE.length - 1) * COLOR_SWATCH_GAP;
		return x + panelWidth - PADDING - paletteWidth
				+ index * (COLOR_SWATCH_SIZE + COLOR_SWATCH_GAP);
	}

	public static int colorSwatchCount() {
		return COLOR_PALETTE.length;
	}

	public static int colorAt(int index) {
		return COLOR_PALETTE[index];
	}

	public static int dropdownHeight(int optionCount) {
		return optionCount * ROW_HEIGHT;
	}

	public static int dropdownTop(int rowTop, int panelTop, int panelHeight, int optionCount) {
		int bottom = panelTop + panelHeight;
		int menuHeight = dropdownHeight(optionCount);
		return rowTop + ROW_HEIGHT + menuHeight <= bottom
				? rowTop + ROW_HEIGHT
				: Math.max(panelTop + INLINE_HEADER_HEIGHT, rowTop - menuHeight);
	}

	/**
	 * Draws a feature's settings in the category panel under its module row.
	 */
	public static void drawInline(DrawContext context, TextRenderer textRenderer, Feature feature,
			List<ConfigValue<?>> settings, String keyBinding, boolean listeningForKey,
			ConfigValue<?> editingSetting, String editingText, ConfigValue<?> dropdownSetting,
			ToDoubleFunction<ConfigValue<?>> toggleAmount,
			int x, int y, int panelWidth, int visibleHeight, int scroll,
			double mouseX, double mouseY, float alpha) {
		int fullHeight = inlineHeight(feature, settings.size());
		int top = y;
		int closeX = x + panelWidth - PADDING - textRenderer.getWidth("x");
		int titleWidth = Math.max(0, closeX - x - PADDING * 2);
		Text title = GuiFonts.moduleName("SETTINGS / " + feature.displayName().toUpperCase(Locale.ROOT),
				textRenderer, titleWidth);
		context.drawTextWithShadow(textRenderer, title, x + PADDING,
				top + (INLINE_HEADER_HEIGHT - textRenderer.fontHeight) / 2,
				GuiColors.withAlpha(GuiTheme.PRIMARY_TEXT, alpha));
		context.drawTextWithShadow(textRenderer, Text.literal("x"), closeX,
				top + (INLINE_HEADER_HEIGHT - textRenderer.fontHeight) / 2,
				GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
		int dividerY = top + INLINE_HEADER_HEIGHT + PADDING / 2;
		GuiShapes.fillRect(context, x + PADDING, dividerY, panelWidth - PADDING * 2, 1,
				GuiColors.withAlpha(GuiTheme.SEPARATOR, alpha));

		int listTop = inlineListTop(top);
		int listBottom = top + Math.min(fullHeight, Math.max(0, visibleHeight));
		context.enableScissor(x + 1, listTop, x + panelWidth - 1, Math.max(listTop, listBottom));

		for (int index = 0; index < settings.size(); index++) {
			ConfigValue<?> setting = settings.get(index);
			int rowTop = listTop + index * ROW_HEIGHT - scroll;

			boolean hovered = mouseY >= rowTop && mouseY < rowTop + ROW_HEIGHT
					&& mouseX >= x && mouseX < x + panelWidth;
			GuiShapes.fillRounded(context, x + 3, rowTop + 1, panelWidth - 6, ROW_HEIGHT - 2,
					GuiTheme.CORNER_RADIUS,
					GuiColors.withAlpha(hovered ? GuiTheme.ROW_HOVER : GuiTheme.PANEL_HEADER_BOTTOM,
							hovered ? alpha : alpha * 0.48F));

			int textY = rowTop + (ROW_HEIGHT - textRenderer.fontHeight) / 2;
			String value = (setting == editingSetting ? editingText : setting.display()).toUpperCase(Locale.ROOT);
			String label = settingLabel(feature, setting.key()).toUpperCase(Locale.ROOT);
			int labelWidth = panelWidth - PADDING * 2 - 28;
			if (setting.colorSetting()) {
				int paletteWidth = colorSwatchCount() * COLOR_SWATCH_SIZE
						+ (colorSwatchCount() - 1) * COLOR_SWATCH_GAP;
				labelWidth = panelWidth - PADDING * 2 - paletteWidth - 8;
			}
			label = textRenderer.trimToWidth(label, Math.max(10, labelWidth));
			int availableValueWidth = Math.max(10,
					panelWidth - PADDING * 3 - textRenderer.getWidth(label) - 12);
			value = textRenderer.trimToWidth(value, availableValueWidth);

			context.drawTextWithShadow(textRenderer, Text.literal(label), x + PADDING, textY,
					GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));

			if (setting.colorSetting() && setting.value() instanceof Integer colour) {
				String shownColour = String.format("#%06X", colour & 0xFFFFFF);
				int paletteWidth = colorSwatchCount() * COLOR_SWATCH_SIZE
						+ (colorSwatchCount() - 1) * COLOR_SWATCH_GAP;
				int paletteLeft = x + panelWidth - PADDING - paletteWidth;
				context.drawTextWithShadow(textRenderer, Text.literal(shownColour),
						paletteLeft - textRenderer.getWidth(shownColour) - 5, textY,
						GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
				for (int swatch = 0; swatch < colorSwatchCount(); swatch++) {
					int swatchX = colorSwatchX(x, panelWidth, swatch);
					int swatchY = rowTop + (ROW_HEIGHT - COLOR_SWATCH_SIZE) / 2;
					if (colour == colorAt(swatch)) {
						GuiShapes.strokeRounded(context, swatchX - 1, swatchY - 1,
								COLOR_SWATCH_SIZE + 2, COLOR_SWATCH_SIZE + 2, 2,
								GuiColors.withAlpha(GuiTheme.PRIMARY_TEXT, alpha));
					}
					GuiShapes.fillRounded(context, swatchX, swatchY, COLOR_SWATCH_SIZE,
							COLOR_SWATCH_SIZE, 2, GuiColors.withAlpha(0xFF000000 | colorAt(swatch), alpha));
				}
				continue;
			}

			if (setting.enumSetting()) {
				int valueWidth = textRenderer.getWidth(value);
				int valueX = x + panelWidth - PADDING - valueWidth - 10;
				GuiShapes.fillRounded(context, valueX - 4, rowTop + 3, valueWidth + 18, ROW_HEIGHT - 6,
						GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));
				context.drawTextWithShadow(textRenderer, Text.literal(value), valueX, textY,
						GuiColors.withAlpha(GuiTheme.ACCENT, alpha));
				GuiIcon.EXPANDED.draw(context, x + panelWidth - PADDING - 7,
						rowTop + (ROW_HEIGHT - GuiTheme.ICON_SIZE) / 2,
						GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
				continue;
			}

			// A setting that is either on or off is shown as a switch, because a word cannot say
			// as clearly at a glance as a switch can.
			if (setting.value() instanceof Boolean flag) {
				int switchWidth = GuiTheme.TOGGLE_WIDTH;
				int switchHeight = GuiTheme.TOGGLE_HEIGHT;
				int switchX = x + panelWidth - PADDING - switchWidth;
				int switchY = rowTop + (ROW_HEIGHT - switchHeight) / 2;

				ToggleSwitch.draw(context, switchX, switchY, (float) toggleAmount.applyAsDouble(setting),
						switchWidth, switchHeight, alpha);
				continue;
			}

			int valueWidth = textRenderer.getWidth(value);
			int valueX = x + panelWidth - PADDING - valueWidth;
			GuiShapes.fillRounded(context, valueX - 4, rowTop + 3, valueWidth + 8, ROW_HEIGHT - 6,
					GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));
			context.drawTextWithShadow(textRenderer, Text.literal(value), valueX, textY,
					GuiColors.withAlpha(GuiTheme.ACCENT, alpha));

			// A setting with a range is moved with a slider, so that it may be set to the exact
			// value it is to have rather than to the nearest whole step.
			if (setting.slider()) {
				drawSlider(context, setting, x, panelWidth, rowTop, alpha);
			}
		}

		int actionRowTop = listTop + settings.size() * ROW_HEIGHT - scroll;
		if (feature instanceof HudRenderable) {
			if (mouseY >= actionRowTop && mouseY < actionRowTop + ROW_HEIGHT
					&& mouseX >= x && mouseX < x + panelWidth) {
				GuiShapes.fillRounded(context, x + 3, actionRowTop + 1, panelWidth - 6, ROW_HEIGHT - 2,
						GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.ROW_HOVER, alpha));
			}
			context.drawTextWithShadow(textRenderer, Text.literal("Drag HUD"), x + PADDING,
					actionRowTop + (ROW_HEIGHT - textRenderer.fontHeight) / 2,
					GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
			int buttonWidth = textRenderer.getWidth("OPEN") + 12;
			int buttonX = x + panelWidth - PADDING - buttonWidth;
			GuiShapes.fillRounded(context, buttonX, actionRowTop + 3, buttonWidth, ROW_HEIGHT - 6,
					GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));
			context.drawCenteredTextWithShadow(textRenderer, Text.literal("OPEN"),
					buttonX + buttonWidth / 2,
					actionRowTop + (ROW_HEIGHT - textRenderer.fontHeight) / 2,
					GuiColors.withAlpha(GuiTheme.ACCENT_BRIGHT, alpha));
		}

		int keyRowTop = actionRowTop + (feature instanceof HudRenderable ? ROW_HEIGHT : 0);
		if (mouseY >= keyRowTop && mouseY < keyRowTop + ROW_HEIGHT
				&& mouseX >= x && mouseX < x + panelWidth) {
			GuiShapes.fillRect(context, x + 1, keyRowTop, panelWidth - 2, ROW_HEIGHT,
					GuiColors.withAlpha(GuiTheme.ROW_HOVER, alpha));
		}

		int keyTextY = keyRowTop + (ROW_HEIGHT - textRenderer.fontHeight) / 2;
		context.drawTextWithShadow(textRenderer, Text.literal("Keybind"), x + PADDING, keyTextY,
				GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
		String shownBinding = listeningForKey ? "Press a key..." : keyBinding;
		shownBinding = textRenderer.trimToWidth(shownBinding,
				panelWidth - PADDING * 3 - textRenderer.getWidth("Keybind"));
		int keyWidth = textRenderer.getWidth(shownBinding);
		int keyX = x + panelWidth - PADDING - keyWidth;
		GuiShapes.fillRounded(context, keyX - 4, keyRowTop + 3, keyWidth + 8, ROW_HEIGHT - 6,
				GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));
		context.drawTextWithShadow(textRenderer, Text.literal(shownBinding),
				keyX, keyTextY,
				GuiColors.withAlpha(listeningForKey ? GuiTheme.PRIMARY_TEXT : GuiTheme.ACCENT, alpha));

		context.disableScissor();

		drawEnumDropdown(context, textRenderer, settings, dropdownSetting, x, top, panelWidth,
				Math.min(fullHeight, visibleHeight),
				listTop, scroll, mouseX, mouseY, alpha);

	}

	private static void drawEnumDropdown(DrawContext context, TextRenderer textRenderer,
			List<ConfigValue<?>> settings, ConfigValue<?> dropdownSetting, int x, int panelTop,
			int panelWidth, int panelHeight, int listTop, int scroll, double mouseX, double mouseY, float alpha) {
		if (dropdownSetting == null || !dropdownSetting.enumSetting()) {
			return;
		}
		int index = settings.indexOf(dropdownSetting);
		if (index < 0 || !(dropdownSetting.value() instanceof Enum<?> selected)) {
			return;
		}
		Object[] options = selected.getDeclaringClass().getEnumConstants();
		int rowTop = listTop + index * ROW_HEIGHT - scroll;
		if (rowTop + ROW_HEIGHT <= listTop || rowTop >= panelTop + panelHeight) {
			return;
		}
		int menuTop = dropdownTop(rowTop, panelTop, panelHeight, options.length);
		int menuHeight = dropdownHeight(options.length);
		GuiShapes.softShadow(context, x + PADDING, menuTop, panelWidth - PADDING * 2, menuHeight,
				GuiTheme.CORNER_RADIUS, GuiTheme.PANEL_SHADOW, 2, 1);
		GuiShapes.fillRounded(context, x + PADDING, menuTop, panelWidth - PADDING * 2, menuHeight,
				GuiTheme.CORNER_RADIUS, GuiTheme.PANEL_BACKGROUND);
		GuiShapes.strokeRounded(context, x + PADDING, menuTop, panelWidth - PADDING * 2, menuHeight,
				GuiTheme.CORNER_RADIUS, GuiColors.withAlpha(GuiTheme.PANEL_BORDER_ACTIVE, alpha));
		for (int option = 0; option < options.length; option++) {
			int optionTop = menuTop + option * ROW_HEIGHT;
			boolean hovered = mouseX >= x + PADDING && mouseX < x + panelWidth - PADDING
					&& mouseY >= optionTop && mouseY < optionTop + ROW_HEIGHT;
			Enum<?> value = (Enum<?>) options[option];
			if (value == selected || hovered) {
				GuiShapes.fillRounded(context, x + PADDING + 2, optionTop + 1,
						panelWidth - PADDING * 2 - 4, ROW_HEIGHT - 2, GuiTheme.CORNER_RADIUS,
						GuiColors.withAlpha(GuiTheme.ROW_HOVER, value == selected ? 1.0F : 0.6F));
			}
			String label = value.name().replace('_', ' ');
			context.drawTextWithShadow(textRenderer, Text.literal(label),
					x + PADDING + 7, optionTop + (ROW_HEIGHT - textRenderer.fontHeight) / 2,
					GuiColors.withAlpha(value == selected ? GuiTheme.ACCENT_BRIGHT
							: GuiTheme.PRIMARY_TEXT, alpha));
		}
	}

	private static String settingLabel(Feature feature, String key) {
		if (feature.id().equals("blockesp") && key.equals("block_opacity")) {
			return "Fill Opacity";
		}
		if (feature instanceof AntiVanishFeature && key.equals("player_names")) {
			return "Staff Names";
		}
		return settingLabel(key);
	}

	private static String settingLabel(String key) {
		StringBuilder label = new StringBuilder(key.length());
		boolean capitalize = true;

		for (int index = 0; index < key.length(); index++) {
			char character = key.charAt(index);
			if (character == '_' || character == '-') {
				label.append(' ');
				capitalize = true;
			} else {
				label.append(capitalize ? Character.toUpperCase(character) : character);
				capitalize = false;
			}
		}

		return label.toString();
	}

	/**
	 * Draws the slider of a setting that has a range.
	 *
	 * <p>The track is a line, the part of it that is already set is filled with the accent
	 * colour, and the knob shows where the value sits.
	 *
	 * @param context      the draw context of the current frame
	 * @param setting      the setting the slider belongs to
	 * @param x            the left edge of the panel, in scaled GUI pixels
	 * @param rowTop       the top edge of the row the slider is in, in scaled GUI pixels
	 * @param alpha        the opacity of the panel, from {@code 0} to {@code 1}
	 */
	private static void drawSlider(DrawContext context, ConfigValue<?> setting, int x, int panelWidth,
			int rowTop, float alpha) {
		int left = sliderLeft(x);
		int right = sliderRight(x, panelWidth);
		int top = sliderTop(rowTop);
		int middle = top + SLIDER_HEIGHT / 2;

		GuiShapes.fillRounded(context, left, middle - 1, right - left, 2, 1,
				GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));

		double fraction = setting.sliderFraction();
		int filled = left + (int) Math.round((right - left) * fraction);

		if (filled > left) {
			GuiShapes.fillRounded(context, left, middle - 1, filled - left, 2, 1,
					GuiColors.withAlpha(GuiTheme.ACCENT, alpha));
		}

		int knobX = left + (int) Math.round((right - left) * fraction);
		int knobY = middle - SLIDER_KNOB / 2;

		GuiShapes.fillRounded(context, knobX - SLIDER_KNOB / 2, knobY, SLIDER_KNOB, SLIDER_KNOB,
				SLIDER_KNOB / 2, GuiColors.withAlpha(GuiTheme.PRIMARY_TEXT, alpha));
	}
}
