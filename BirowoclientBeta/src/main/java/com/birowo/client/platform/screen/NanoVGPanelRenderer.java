package com.birowo.client.platform.screen;

import java.util.List;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.system.MemoryStack;

import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.gui.FeatureVisual;
import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiHost;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.features.client.ClientHudFeature;

/**
 * Draws the category cards with NanoVG while Minecraft draws text and item icons.
 */
public final class NanoVGPanelRenderer implements AutoCloseable {
	private long context;
	private float screenScale = 1.0F;
	private float screenTranslateX;
	private float screenTranslateY;

	public void setScreenTransform(float scale, float centerX, float centerY) {
		screenScale = scale;
		screenTranslateX = centerX * (1.0F - scale);
		screenTranslateY = centerY * (1.0F - scale);
	}

	public void render(List<PanelBox> panels, GuiHost host, ClientHudFeature clientHud, Feature settingsFeature,
			PanelBox settingsOwner, int settingsHeight, double mouseX, double mouseY,
			int width, int height, float pixelRatio) {
		if (panels.isEmpty()) {
			return;
		}

		beginFrame(width, height, pixelRatio);

		try (MemoryStack stack = MemoryStack.stackPush()) {
			NVGColor first = NVGColor.malloc(stack);
			NVGColor second = NVGColor.malloc(stack);
			NVGPaint paint = NVGPaint.malloc(stack);

			for (PanelBox panel : panels) {
				drawPanel(panel, host, clientHud, settingsFeature, settingsOwner, settingsHeight,
						mouseX, mouseY, first, second, paint);
			}
		} finally {
			NanoVG.nvgEndFrame(context);
		}
	}

	public void renderSearch(PanelBox box, List<Feature> results, float resultsAlpha, boolean focused,
			double mouseX, double mouseY, int width, int height, float pixelRatio) {
		if (box.open() <= 0.001F) {
			return;
		}

		beginFrame(width, height, pixelRatio);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			NVGColor first = NVGColor.malloc(stack);
			NVGColor second = NVGColor.malloc(stack);
			NVGPaint paint = NVGPaint.malloc(stack);
			float alpha = box.open();
			float x = box.x();
			float y = box.y();
			float panelWidth = box.width();
			float panelHeight = box.height();
			float headerHeight = box.sw(GuiTheme.PANEL_HEADER_HEIGHT);
			drawFrame(x, y, panelWidth, panelHeight, headerHeight, alpha,
					box.contains(mouseX, mouseY), first, second, paint);

			if (box.bodyHeight() <= 0) {
				return;
			}

			float bodyTop = y + headerHeight + 1;
			float bodyBottom = bodyTop + box.sw(box.bodyHeight());
			float padding = box.sw(GuiTheme.PANEL_PADDING);
			float fieldTop = bodyTop + padding;
			float fieldHeight = box.sw(GuiTheme.SEARCH_FIELD_HEIGHT);
			float fieldWidth = panelWidth - padding * 2;
			fillRounded(x + padding, fieldTop, fieldWidth, fieldHeight, GuiTheme.CORNER_RADIUS,
					GuiTheme.TOGGLE_OFF_TRACK, alpha, first);
			strokeRounded(x + padding, fieldTop, fieldWidth, fieldHeight, GuiTheme.CORNER_RADIUS,
					GuiColors.withAlpha(focused ? GuiTheme.FOCUS_BORDER : GuiTheme.PANEL_BORDER, alpha), first);
			if (focused) {
				drawGlow(x + padding, fieldTop, fieldWidth, fieldHeight, GuiTheme.CORNER_RADIUS,
						GuiTheme.ACCENT, alpha * 0.45F, first, second, paint);
			}

			float rowTop = fieldTop + fieldHeight + padding;
			float rowHeight = box.sw(GuiTheme.SEARCH_ROW_HEIGHT);
			NanoVG.nvgSave(context);
			NanoVG.nvgScissor(context, x + 1, bodyTop, panelWidth - 2, bodyBottom - bodyTop);
			for (int index = 0; index < results.size(); index++) {
				float resultY = rowTop + index * rowHeight;
				if (resultY + rowHeight > bodyBottom) {
					break;
				}
				if (box.contains(mouseX, mouseY) && mouseY >= resultY && mouseY < resultY + rowHeight) {
					fillHorizontalGradient(x + 1, resultY, panelWidth - 2, rowHeight,
							GuiColors.withAlpha(GuiTheme.ROW_HOVER, resultsAlpha * alpha),
							GuiColors.withAlpha(GuiTheme.ROW_HOVER, 0.0F), first, second, paint);
				}
			}
			NanoVG.nvgResetScissor(context);
			NanoVG.nvgRestore(context);
		} finally {
			NanoVG.nvgEndFrame(context);
		}
	}

	@Override
	public void close() {
		if (context != 0L) {
			NanoVGGL3.nvgDelete(context);
			context = 0L;
		}
	}

	private void beginFrame(int width, int height, float pixelRatio) {
		if (context == 0L) {
			context = NanoVGGL3.nvgCreate(NanoVGGL3.NVG_ANTIALIAS | NanoVGGL3.NVG_STENCIL_STROKES);
			if (context == 0L) {
				throw new IllegalStateException("NanoVG could not create an OpenGL 3 context");
			}
		}

		NanoVG.nvgBeginFrame(context, width, height, pixelRatio);
		if (screenScale != 1.0F) {
			NanoVG.nvgTransform(context, screenScale, 0.0F, 0.0F, screenScale,
					screenTranslateX, screenTranslateY);
		}
	}

	private void drawPanel(PanelBox box, GuiHost host, ClientHudFeature clientHud, Feature settingsFeature,
			PanelBox settingsOwner, int settingsHeight, double mouseX, double mouseY,
			NVGColor first, NVGColor second, NVGPaint paint) {
		float alpha = box.open();
		if (alpha <= 0.001F) {
			return;
		}

		float x = box.x();
		float y = box.y();
		float width = box.width();
		float height = box.height();
		float headerHeight = box.sw(GuiTheme.PANEL_HEADER_HEIGHT);

		drawFrame(x, y, width, height, headerHeight, alpha,
				box.contains(mouseX, mouseY), first, second, paint);

		if (box.bodyHeight() <= 0) {
			return;
		}

		float bodyTop = y + headerHeight + 1;
		float bodyBottom = bodyTop + box.sw(box.bodyHeight());
		float rowHeight = box.sw(GuiTheme.ROW_HEIGHT);
		float scroll = box.state().scroll() * box.scale();
		int settingsIndex = box == settingsOwner ? box.features().indexOf(settingsFeature) : -1;
		float scaledSettingsHeight = box.sw(settingsHeight);

		NanoVG.nvgSave(context);
		NanoVG.nvgScissor(context, x + 1, bodyTop, width - 2, bodyBottom - bodyTop);

		for (int index = 0; index < box.features().size(); index++) {
			float rowTop = bodyTop + index * rowHeight
					+ (settingsIndex >= 0 && index > settingsIndex ? scaledSettingsHeight : 0.0F) - scroll;
			if (rowTop + rowHeight <= bodyTop || rowTop >= bodyBottom) {
				continue;
			}

			Feature feature = box.features().get(index);
			FeatureVisual visual = host.visualFor(feature);
			boolean hovered = box.contains(mouseX, mouseY) && mouseY >= rowTop && mouseY < rowTop + rowHeight;
			visual.setHovered(hovered);
			drawFeatureRow(box, visual, rowTop, rowHeight, alpha, feature == settingsFeature,
					clientHud, first, second, paint);
		}

		NanoVG.nvgResetScissor(context);
		NanoVG.nvgRestore(context);
	}

	private void drawFrame(float x, float y, float width, float height, float headerHeight, float alpha,
			boolean hovered, NVGColor first, NVGColor second, NVGPaint paint) {
		float radius = GuiTheme.PANEL_RADIUS;
		drawShadow(x, y, width, height, radius, first, second, paint);
		fillRounded(x, y, width, height, radius, GuiTheme.PANEL_BACKGROUND, 1.0F, first);
		fillHeader(x, y, width, headerHeight, radius, 1.0F, first, second, paint);
		strokeRounded(x, y, width, height, radius,
				GuiColors.withAlpha(hovered ? GuiTheme.PANEL_BORDER_ACTIVE : GuiTheme.PANEL_BORDER, alpha), first);
	}

	private void drawFeatureRow(PanelBox box, FeatureVisual visual, float y, float height, float alpha,
			boolean selected, ClientHudFeature clientHud, NVGColor first, NVGColor second, NVGPaint paint) {
		float x = box.x();
		float width = box.width();
		float radius = GuiTheme.CORNER_RADIUS;
		float toggleWidth = box.sw(GuiTheme.TOGGLE_WIDTH);
		float toggleHeight = box.sw(GuiTheme.TOGGLE_HEIGHT);
		float toggleX = x + width - box.sw(GuiTheme.PANEL_PADDING) - toggleWidth;
		float toggleY = y + (height - toggleHeight) / 2.0F;

		if (visual.toggleAmount() > 0.01F) {
			fillRounded(x + 4, y + 2, width - 8, height - 4, radius, GuiTheme.MODULE_ACTIVE_FILL,
					visual.toggleAmount() * alpha, first);
		}

		float hoverAlpha = Math.max(visual.hoverAmount(), selected ? 0.55F : 0.0F);
		if (hoverAlpha > 0.01F) {
			fillRounded(x + 3, y + 2, width - 6, height - 4, radius, GuiTheme.ROW_HOVER,
					hoverAlpha * alpha, first);
		}

		if (clientHud != null && clientHud.moduleRowGlow() && visual.toggleAmount() > 0.01F) {
			drawGlow(x + 3, y + 2, width - 6, height - 4, radius,
					0xFF000000 | clientHud.moduleRowGlowColour() & 0x00FFFFFF,
					visual.toggleAmount() * alpha, first, second, paint);
		}

		float indicatorHeight = Math.max(4, (height - 8) * visual.toggleAmount());
		fillRounded(x + 3, y + (height - indicatorHeight) / 2.0F, 2, indicatorHeight, 1,
				GuiTheme.ACCENT, visual.toggleAmount() * alpha, first);

		int dotsColor = GuiColors.withAlpha(
				visual.hoverAmount() > 0.01F || selected ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT, alpha);
		for (int index = 0; index < 3; index++) {
			fillCircle(toggleX - box.sw(GuiTheme.MODULE_OPTIONS_WIDTH) + index * box.sw(3),
					y + height / 2.0F, 1, dotsColor, first);
		}

		float inset = Math.max(1.0F, (toggleHeight - box.sw(GuiTheme.TOGGLE_KNOB)) / 2.0F);
		float trackHeight = toggleHeight - inset * 2.0F;
		int trackColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF_TRACK, GuiTheme.TOGGLE_ON_TRACK,
				visual.toggleAmount());
		fillRounded(toggleX, toggleY + inset, toggleWidth, trackHeight, trackHeight / 2.0F,
				trackColor, alpha, first);
		float knobSize = box.sw(GuiTheme.TOGGLE_KNOB);
		float travel = Math.max(0.0F, toggleWidth - knobSize - inset * 2.0F);
		float knobX = toggleX + inset + travel * visual.toggleAmount();
		int knobColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF, GuiTheme.PRIMARY_TEXT, visual.toggleAmount());
		fillCircle(knobX + knobSize / 2.0F, toggleY + toggleHeight / 2.0F,
				knobSize / 2.0F, GuiColors.withAlpha(knobColor, alpha), first);
	}

	private void drawShadow(float x, float y, float width, float height, float radius, NVGColor first,
			NVGColor second, NVGPaint paint) {
		setColor(first, GuiTheme.PANEL_SHADOW, 0.8F);
		setColor(second, 0x00000000, 0.0F);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRoundedRect(context, x - 8, y - 4, width + 16, height + 12, radius + 8);
		NanoVG.nvgBoxGradient(context, x - 8, y - 4, width + 16, height + 12,
				radius + 8, 12, first, second, paint);
		NanoVG.nvgFillPaint(context, paint);
		NanoVG.nvgFill(context);
	}

	private void fillHeader(float x, float y, float width, float height, float radius, float alpha,
			NVGColor first, NVGColor second, NVGPaint paint) {
		setColor(first, GuiTheme.PANEL_HEADER_TOP, alpha);
		setColor(second, GuiTheme.PANEL_HEADER_BOTTOM, alpha);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRoundedRectVarying(context, x, y, width, height, radius, radius, 0, 0);
		NanoVG.nvgLinearGradient(context, x, y, x, y + height, first, second, paint);
		NanoVG.nvgFillPaint(context, paint);
		NanoVG.nvgFill(context);
	}

	private void fillHorizontalGradient(float x, float y, float width, float height, int leftColor,
			int rightColor, NVGColor first, NVGColor second, NVGPaint paint) {
		setColor(first, leftColor, 1.0F);
		setColor(second, rightColor, 1.0F);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRect(context, x, y, width, height);
		NanoVG.nvgLinearGradient(context, x, y, x + width, y, first, second, paint);
		NanoVG.nvgFillPaint(context, paint);
		NanoVG.nvgFill(context);
	}

	private void fillRounded(float x, float y, float width, float height, float radius, int color, float alpha,
			NVGColor fillColor) {
		setColor(fillColor, color, alpha);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
		NanoVG.nvgFillColor(context, fillColor);
		NanoVG.nvgFill(context);
	}

	private void strokeRounded(float x, float y, float width, float height, float radius, int color,
			NVGColor strokeColor) {
		setColor(strokeColor, color, 1.0F);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRoundedRect(context, x, y, width, height, radius);
		NanoVG.nvgStrokeColor(context, strokeColor);
		NanoVG.nvgStrokeWidth(context, 1.0F);
		NanoVG.nvgStroke(context);
	}

	private void fillCircle(float x, float y, float radius, int color, NVGColor fillColor) {
		setColor(fillColor, color, 1.0F);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgCircle(context, x, y, radius);
		NanoVG.nvgFillColor(context, fillColor);
		NanoVG.nvgFill(context);
	}

	private void drawGlow(float x, float y, float width, float height, float radius, int color, float alpha,
			NVGColor first, NVGColor second, NVGPaint paint) {
		setColor(first, color, alpha);
		setColor(second, color, 0.0F);
		NanoVG.nvgBeginPath(context);
		NanoVG.nvgRoundedRect(context, x - 4, y - 3, width + 8, height + 6, radius + 3);
		NanoVG.nvgBoxGradient(context, x - 4, y - 3, width + 8, height + 6,
				radius + 3, 10, first, second, paint);
		NanoVG.nvgFillPaint(context, paint);
		NanoVG.nvgFill(context);
	}

	private static void setColor(NVGColor output, int color, float alpha) {
		float opacity = (color >>> 24 & 0xFF) / 255.0F * Math.max(0.0F, Math.min(1.0F, alpha));
		NanoVG.nvgRGBAf((color >>> 16 & 0xFF) / 255.0F, (color >>> 8 & 0xFF) / 255.0F,
				(color & 0xFF) / 255.0F, opacity, output);
	}
}
