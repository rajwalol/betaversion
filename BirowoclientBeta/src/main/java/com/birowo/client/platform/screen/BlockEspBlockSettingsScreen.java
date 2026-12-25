package com.birowo.client.platform.screen;

import java.util.Locale;
import java.util.function.Consumer;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.features.render.BlockEspBlockStyle;

/**
 * Edits the color override for one selected block.
 */
public final class BlockEspBlockSettingsScreen extends Screen {
	private static final int WIDTH = 360;
	private static final int HEIGHT = 220;
	private static final int PADDING = 10;
	private static final int HEADER_HEIGHT = 28;
	private static final int BUTTON_HEIGHT = 20;
	private static final int SWATCH_SIZE = 22;
	private static final int SWATCH_GAP = 5;
	private static final int[] PALETTE = {
			0xFFFF453A, 0xFFFF9F0A, 0xFFFFD60A, 0xFF9ED24A, 0xFF30D158, 0xFF00C7BE,
			0xFF64D2FF, 0xFF0A84FF, 0xFF5E5CE6, 0xFFBF5AF2, 0xFFFF375F, 0xFFFF6482,
			0xFF00FFC8, 0xFFFFFFFF, 0xFFB8B8B8, 0xFF6B6B6B, 0xFF3A3A3C, 0xFF000000
	};

	private final Screen previous;
	private final String blockId;
	private final Consumer<BlockEspBlockStyle> onSave;
	private int color;
	private final StringBuilder hex = new StringBuilder(8);
	private boolean hexFocused;

	public BlockEspBlockSettingsScreen(Screen previous, String blockId, BlockEspBlockStyle initial,
			Consumer<BlockEspBlockStyle> onSave) {
		super(Text.literal("Block ESP color"));
		this.previous = previous;
		this.blockId = blockId;
		this.onSave = onSave;
		this.color = initial.color();
		updateHex();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		int x = (width - panelWidth()) / 2;
		int y = (height - panelHeight()) / 2;
		GuiShapes.fillRounded(context, 0, 0, width, height, 0,
				GuiColors.withAlpha(GuiTheme.BACKDROP, 0.85F));
		GuiShapes.softShadow(context, x, y, panelWidth(), panelHeight(), GuiTheme.CORNER_RADIUS,
				GuiTheme.PANEL_SHADOW, GuiShapes.SHADOW_LAYERS, 2);
		GuiShapes.fillRounded(context, x, y, panelWidth(), panelHeight(), GuiTheme.CORNER_RADIUS,
				GuiTheme.PANEL_BACKGROUND);
		GuiShapes.fillRoundedTopGradient(context, x, y, panelWidth(), HEADER_HEIGHT,
				GuiTheme.CORNER_RADIUS, GuiTheme.PANEL_HEADER_TOP, GuiTheme.PANEL_HEADER_BOTTOM);
		GuiShapes.strokeRounded(context, x, y, panelWidth(), panelHeight(), GuiTheme.CORNER_RADIUS,
				GuiTheme.PANEL_BORDER);

		String title = textRenderer.trimToWidth("Block ESP · " + blockId, panelWidth() - PADDING * 2);
		context.drawTextWithShadow(textRenderer, Text.literal(title), x + PADDING,
				y + (HEADER_HEIGHT - textRenderer.fontHeight) / 2, GuiTheme.PRIMARY_TEXT);
		drawPalette(context, x, y);
		drawHex(context, x, y);
		drawFooter(context, x, y);
	}

	private void drawPalette(DrawContext context, int x, int y) {
		int startX = x + PADDING + (panelWidth() - PADDING * 2
				- 6 * SWATCH_SIZE - 5 * SWATCH_GAP) / 2;
		int startY = y + HEADER_HEIGHT + 38;
		for (int index = 0; index < PALETTE.length; index++) {
			int swatchX = startX + index % 6 * (SWATCH_SIZE + SWATCH_GAP);
			int swatchY = startY + index / 6 * (SWATCH_SIZE + SWATCH_GAP);
			int swatchColor = PALETTE[index];
			if ((color & 0x00FFFFFF) == (swatchColor & 0x00FFFFFF)) {
				GuiShapes.strokeRounded(context, swatchX - 2, swatchY - 2,
						SWATCH_SIZE + 4, SWATCH_SIZE + 4, 4, GuiTheme.PRIMARY_TEXT);
			}
			GuiShapes.fillRounded(context, swatchX, swatchY, SWATCH_SIZE, SWATCH_SIZE, 3, swatchColor);
		}
	}

	private void drawHex(DrawContext context, int x, int y) {
		int top = y + HEADER_HEIGHT + 128;
		context.drawTextWithShadow(textRenderer, Text.literal("ARGB"), x + PADDING, top + 4,
				GuiTheme.SECONDARY_TEXT);
		int fieldX = x + PADDING + 42;
		int fieldWidth = panelWidth() - PADDING * 2 - 42;
		GuiShapes.fillRounded(context, fieldX, top, fieldWidth, 20, 4, GuiTheme.TOGGLE_OFF_TRACK);
		GuiShapes.strokeRounded(context, fieldX, top, fieldWidth, 20, 4,
				hexFocused ? GuiTheme.FOCUS_BORDER : GuiTheme.PANEL_BORDER);
		String value = hex.isEmpty() ? "AARRGGBB or RRGGBB" : hex.toString();
		context.drawTextWithShadow(textRenderer, Text.literal(value),
				fieldX + 6, top + (20 - textRenderer.fontHeight) / 2,
				hex.isEmpty() ? GuiTheme.PLACEHOLDER : GuiTheme.PRIMARY_TEXT);
	}

	private void drawFooter(DrawContext context, int x, int y) {
		int buttonY = y + panelHeight() - 29;
		int cancelX = x + panelWidth() - PADDING - 122;
		drawButton(context, cancelX, buttonY, 56, "Cancel", false);
		drawButton(context, cancelX + 62, buttonY, 60, "Save", true);
	}

	private void drawButton(DrawContext context, int x, int y, int width, String label, boolean primary) {
		GuiShapes.fillRounded(context, x, y, width, 20, 4,
				primary ? GuiTheme.TOGGLE_ON_TRACK : GuiTheme.TOGGLE_OFF_TRACK);
		GuiShapes.strokeRounded(context, x, y, width, 20, 4, GuiTheme.PANEL_BORDER);
		context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + width / 2,
				y + (20 - textRenderer.fontHeight) / 2,
				primary ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (doubled) {
			return true;
		}

		int x = (width - panelWidth()) / 2;
		int y = (height - panelHeight()) / 2;
		if (pickPaletteColor(click, x, y)) {
			stopHexEditing();
			return true;
		}

		int hexY = y + HEADER_HEIGHT + 128;
		if (inside(click, x + PADDING, hexY, panelWidth() - PADDING * 2, 20)) {
			hexFocused = true;
			hex.setLength(0);
			return true;
	}

		int buttonY = y + panelHeight() - 29;
		int cancelX = x + panelWidth() - PADDING - 122;
		if (inside(click, cancelX, buttonY, 56, 20)) {
			close();
			return true;
		}
		if (inside(click, cancelX + 62, buttonY, 60, 20)) {
			onSave.accept(new BlockEspBlockStyle(color));
			client.setScreen(previous);
			return true;
		}

		hexFocused = false;
		return true;
	}

	@Override
	public boolean mouseDragged(Click click, double deltaX, double deltaY) {
		if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			int x = (width - panelWidth()) / 2;
			int y = (height - panelHeight()) / 2;
			pickPaletteColor(click, x, y);
		}
		return true;
	}

	private boolean pickPaletteColor(Click click, int x, int y) {
		int startX = x + PADDING + (panelWidth() - PADDING * 2
				- 6 * SWATCH_SIZE - 5 * SWATCH_GAP) / 2;
		int startY = y + HEADER_HEIGHT + 38;
		for (int index = 0; index < PALETTE.length; index++) {
			int swatchX = startX + index % 6 * (SWATCH_SIZE + SWATCH_GAP);
			int swatchY = startY + index / 6 * (SWATCH_SIZE + SWATCH_GAP);
			if (inside(click, swatchX, swatchY, SWATCH_SIZE, SWATCH_SIZE)) {
				color = PALETTE[index];
				updateHex();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean charTyped(CharInput charInput) {
		if (!hexFocused || !charInput.isValidChar()) {
			return false;
		}

		String input = charInput.asString().toUpperCase(Locale.ROOT);
		for (int index = 0; index < input.length(); index++) {
			char character = input.charAt(index);
			if (Character.digit(character, 16) >= 0 && hex.length() < 8) {
				hex.append(character);
			}
		}
		applyHex();
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput key) {
		if (key.isEscape()) {
			close();
			return true;
		}
		if (key.getKeycode() == GLFW.GLFW_KEY_ENTER || key.getKeycode() == GLFW.GLFW_KEY_KP_ENTER) {
			stopHexEditing();
			return true;
		}
		if (!hexFocused) {
			return true;
		}
		if (key.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
			if (!hex.isEmpty()) {
				hex.deleteCharAt(hex.length() - 1);
				applyHex();
			}
			return true;
		}
		if (key.isPaste()) {
			String clipboard = client.keyboard.getClipboard();
			if (clipboard != null) {
				hex.setLength(0);
				String cleaned = clipboard.replaceAll("[^0-9A-Fa-f]", "").toUpperCase(Locale.ROOT);
				hex.append(cleaned, 0, Math.min(cleaned.length(), 8));
				applyHex();
			}
			return true;
		}
		return true;
	}

	private void applyHex() {
		if (hex.length() == 6) {
			color = 0xFF000000 | Integer.parseUnsignedInt(hex.toString(), 16);
		} else if (hex.length() == 8) {
			color = (int) Long.parseLong(hex.toString(), 16);
		}
	}

	private void updateHex() {
		hex.setLength(0);
		hex.append(String.format(Locale.ROOT, "%08X", color));
	}

	private void stopHexEditing() {
		if (hexFocused) {
			hexFocused = false;
			updateHex();
		}
	}

	private int panelWidth() {
		return Math.min(WIDTH, width - 16);
	}

	private int panelHeight() {
		return Math.min(HEIGHT, height - 16);
	}

	private static boolean inside(Click click, int x, int y, int width, int height) {
		return click.x() >= x && click.x() < x + width
				&& click.y() >= y && click.y() < y + height;
	}

	@Override
	public void close() {
		if (client != null) {
			client.setScreen(previous);
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
