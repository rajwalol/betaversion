package com.birowo.client.platform.screen;

import net.minecraft.client.gui.DrawContext;

import com.birowo.client.core.gui.Easing;
import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiTheme;

/**
 * The animated enabled-state indicator for a boolean setting.
 */
public final class ToggleSwitch {
	public static final int WIDTH = GuiTheme.TOGGLE_WIDTH;
	public static final int HEIGHT = GuiTheme.TOGGLE_HEIGHT;

	private ToggleSwitch() {
	}

	/**
	 * Draws the indicator of a boolean setting.
	 *
	 * @param context the draw context of the current frame
	 * @param x       the left edge of the indicator area, in scaled GUI pixels
	 * @param y       the top edge of the indicator area, in scaled GUI pixels
	 * @param amount  how far the switch is turned on, between zero and one
	 * @param width   the width of the switch, in scaled GUI pixels
	 * @param height  the height of the switch, in scaled GUI pixels
	 * @param alpha   the opacity of the indicator, between zero and one
	 */
	public static void draw(DrawContext context, int x, int y, float amount, int width, int height, float alpha) {
		float progress = Easing.clamp01(amount);
		int size = Math.min(GuiTheme.TOGGLE_KNOB, Math.min(width, height));
		int inset = Math.max(1, (height - size) / 2);
		int trackColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF_TRACK, GuiTheme.TOGGLE_ON_TRACK, progress);
		GuiShapes.fillRounded(context, x, y + inset, width, height - inset * 2,
				(height - inset * 2) / 2, GuiColors.withAlpha(trackColor, alpha));
		int travel = Math.max(0, width - size - inset * 2);
		int left = x + inset + Math.round(travel * progress);
		int top = y + (height - size) / 2;
		int knobColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF, GuiTheme.PRIMARY_TEXT, progress);
		GuiShapes.fillRounded(context, left, top, size, size, size / 2,
				GuiColors.withAlpha(knobColor, alpha));
	}

	/**
	 * Draws the indicator at the size the theme asks for.
	 *
	 * @param context the draw context of the current frame
	 * @param x       the left edge of the indicator area, in scaled GUI pixels
	 * @param y       the top edge of the indicator area, in scaled GUI pixels
	 * @param amount  how far the switch is turned on, between zero and one
	 * @param alpha   the opacity of the indicator, between zero and one
	 */
	public static void draw(DrawContext context, int x, int y, float amount, float alpha) {
		draw(context, x, y, amount, GuiTheme.TOGGLE_WIDTH, GuiTheme.TOGGLE_HEIGHT, alpha);
	}
}
