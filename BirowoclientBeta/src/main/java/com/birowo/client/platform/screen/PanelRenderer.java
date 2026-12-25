package com.birowo.client.platform.screen;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import com.birowo.client.core.gui.GuiHost;
import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.core.gui.FeatureVisual;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.features.client.ClientHudFeature;

/**
 * Draws the panels of the interface.
 *
 * <p>The renderer holds no state of its own: everything it needs is passed in, so that a frame is
 * a pure function of the state of the client.
 */
public final class PanelRenderer {
	private static final long CARET_BLINK_NANOS = 530_000_000L;
	private static final String NO_FEATURES = "No features";

	private final DrawContext context;
	private final TextRenderer textRenderer;
	private final GuiHost host;
	private final ClientHudFeature clientHud;
	private final double mouseX;
	private final double mouseY;

	/**
	 * @param context      the draw context of the current frame
	 * @param textRenderer the font of the client
	 * @param host         the source of the features and of their appearance
	 * @param mouseX       the horizontal position of the cursor, in scaled GUI pixels
	 * @param mouseY       the vertical position of the cursor, in scaled GUI pixels
	 */
	public PanelRenderer(DrawContext context, TextRenderer textRenderer, GuiHost host, double mouseX, double mouseY) {
		this.context = context;
		this.textRenderer = textRenderer;
		this.host = host;
		this.clientHud = host.features().stream()
				.filter(ClientHudFeature.class::isInstance)
				.map(ClientHudFeature.class::cast)
				.findFirst()
				.orElse(null);
		this.mouseX = mouseX;
		this.mouseY = mouseY;
	}

	/**
	 * Draws a category panel and its contents.
	 *
	 * @param box the panel to draw
	 */
	public void drawCategoryPanel(PanelBox box, Feature settingsFeature,
			PanelBox settingsOwner, int settingsHeight) {
		float alpha = box.open();
		int headerHeight = box.sw(GuiTheme.PANEL_HEADER_HEIGHT);
		drawPanelFrame(box);

		int iconSize = box.sw(GuiTheme.CATEGORY_ICON_SIZE);
		int iconY = box.y() + (headerHeight - iconSize) / 2;
		int titleColor = headerColor(box, headerHeight);
		int padding = box.sw(GuiTheme.PANEL_PADDING);
		int panelWidth = box.sw(box.width());

		int chevronX = box.x() + box.sw(box.width() - GuiTheme.PANEL_PADDING - GuiTheme.ICON_SIZE);
		int categoryIconX = chevronX - box.sw(GuiTheme.ICON_GAP + GuiTheme.CATEGORY_ICON_SIZE);
		CategoryIcons.draw(context, box.category(), categoryIconX, iconY, box.scale(), alpha);
		int titleX = box.x() + padding;
		int titleRight = categoryIconX - box.sw(GuiTheme.ICON_GAP);
		int titleWidth = Math.max(0, titleRight - titleX);
		String categoryName = box.category().displayName().toUpperCase(Locale.ROOT);
		String title = textRenderer.trimToWidth(categoryName, titleWidth);
		if (!title.equals(categoryName) && titleWidth >= textRenderer.getWidth("...")) {
			title = textRenderer.trimToWidth(categoryName,
					titleWidth - textRenderer.getWidth("...")) + "...";
		}
		context.drawTextWithShadow(textRenderer, Text.literal(title).formatted(Formatting.BOLD),
				titleX,
				box.y() + (headerHeight - textRenderer.fontHeight) / 2, titleColor);

		GuiIcon chevron = box.state().collapseAmount() > 0.5F ? GuiIcon.COLLAPSED : GuiIcon.EXPANDED;
		int chevronY = box.y() + (headerHeight - box.sw(GuiTheme.ICON_SIZE)) / 2;
		chevron.draw(context, chevronX, chevronY, titleColor);

		if (box.bodyHeight() <= 0) {
			return;
		}

		int bodyTop = box.y() + headerHeight + 1;
		int bodyBottom = bodyTop + box.sw(box.bodyHeight());
		int rowHeight = box.sw(GuiTheme.ROW_HEIGHT);
		int scroll = Math.round(box.state().scroll() * box.scale());
		int settingsIndex = box == settingsOwner ? box.features().indexOf(settingsFeature) : -1;
		int scaledSettingsHeight = box.sw(settingsHeight);

		context.enableScissor(box.x() + 1, bodyTop, box.x() + panelWidth - 1, bodyBottom);

		List<Feature> features = box.features();

		// A row that is scrolled out of sight is not under the cursor any more, so its highlight
		// has to be taken away.
		for (Feature feature : features) {
			host.visualFor(feature).setHovered(false);
		}

		for (int index = 0; index < features.size(); index++) {
			int rowTop = bodyTop + index * rowHeight
					+ (settingsIndex >= 0 && index > settingsIndex ? scaledSettingsHeight : 0) - scroll;

			if (rowTop + rowHeight <= bodyTop || rowTop >= bodyBottom) {
				continue;
			}

			Feature feature = features.get(index);
			drawFeatureRowControls(box, feature, rowTop, rowHeight, alpha, feature == settingsFeature);
			drawFeatureRowLabel(box, feature, rowTop, rowHeight, alpha);
		}

		context.disableScissor();
		GuiShapes.strokeRounded(context, box.x(), box.y(), panelWidth, box.sw(box.height()),
				box.sw(GuiTheme.PANEL_RADIUS),
				GuiColors.withAlpha(box.contains(mouseX, mouseY) ? GuiTheme.PANEL_BORDER_ACTIVE
						: GuiTheme.PANEL_BORDER, alpha));

		if (features.isEmpty()) {
			context.drawTextWithShadow(textRenderer, Text.literal(NO_FEATURES),
					box.x() + (panelWidth - textRenderer.getWidth(NO_FEATURES)) / 2,
					bodyTop + box.sw(GuiTheme.PANEL_PADDING), GuiColors.withAlpha(GuiTheme.PLACEHOLDER, alpha));
		}
	}

	/**
	 * Draws the search panel and its contents.
	 *
	 * @param box          the panel to draw
	 * @param query        the text that has been typed into the search field
	 * @param cursor       the position of the caret within the text
	 * @param focused      whether the search field has focus
	 * @param results      the features that match the query
	 * @param resultsAlpha the animated opacity of the result list
	 */
	public void drawSearchPanel(PanelBox box, String query, int cursor, boolean focused, List<Feature> results,
			float resultsAlpha) {
		float alpha = box.open();
		if (alpha <= 0.001F) {
			return;
		}
		drawPanelFrame(box);
		int headerHeight = box.sw(GuiTheme.PANEL_HEADER_HEIGHT);

		int iconSize = box.sw(GuiTheme.ICON_SIZE);
		int titleColor = headerColor(box, headerHeight);

		GuiIcon.SEARCH.draw(context, box.x() + box.sw(GuiTheme.PANEL_PADDING),
				box.y() + (headerHeight - iconSize) / 2, titleColor);
		context.drawTextWithShadow(textRenderer, Text.literal("Search"),
				box.x() + box.sw(GuiTheme.PANEL_PADDING) + iconSize + box.sw(GuiTheme.ICON_GAP),
				box.y() + (headerHeight - textRenderer.fontHeight) / 2, titleColor);

		if (box.bodyHeight() <= 0) {
			return;
		}

		int bodyTop = box.y() + headerHeight + 1;
		int bodyBottom = bodyTop + box.sw(box.bodyHeight());
		int padding = box.sw(GuiTheme.PANEL_PADDING);
		int panelWidth = box.sw(box.width());
		int fieldTop = bodyTop + padding;
		int fieldHeight = box.sw(GuiTheme.SEARCH_FIELD_HEIGHT);

		context.enableScissor(box.x() + 1, bodyTop, box.x() + panelWidth - 1, bodyBottom);

		drawSearchField(box.x() + padding, fieldTop, panelWidth - padding * 2,
				fieldHeight, query, cursor, focused, alpha);

		int listTop = fieldTop + fieldHeight + padding;
		int rowHeight = box.sw(GuiTheme.SEARCH_ROW_HEIGHT);

		for (int index = 0; index < results.size(); index++) {
			int rowTop = listTop + index * rowHeight;

			if (rowTop + rowHeight > bodyBottom) {
				break;
			}

			Feature feature = results.get(index);
			if (box.contains(mouseX, mouseY) && mouseY >= rowTop && mouseY < rowTop + rowHeight) {
				GuiShapes.fillHorizontalGradient(context, box.x() + 1, rowTop, panelWidth - 2, rowHeight,
						GuiColors.withAlpha(GuiTheme.ROW_HOVER, resultsAlpha * alpha),
						GuiColors.withAlpha(GuiTheme.ROW_HOVER, 0.0F));
			}

			int textColor = GuiColors.lerp(GuiTheme.SECONDARY_TEXT, GuiTheme.ACCENT,
					host.visualFor(feature).toggleAmount());
			textColor = GuiColors.withAlpha(textColor, resultsAlpha * alpha);

			int categoryColor = GuiColors.withAlpha(GuiTheme.PLACEHOLDER, resultsAlpha * alpha);
			int textY = rowTop + (rowHeight - textRenderer.fontHeight) / 2;

			String category = feature.category().displayName();
			int categoryWidth = textRenderer.getWidth(category);
			Text name = GuiFonts.moduleName(feature.displayName(), textRenderer,
					Math.max(0, panelWidth - padding * 2 - categoryWidth - box.sw(GuiTheme.PANEL_GAP)));
			context.drawTextWithShadow(textRenderer, name,
					box.x() + padding, textY, textColor);
			context.drawTextWithShadow(textRenderer, Text.literal(category),
					box.x() + panelWidth - padding - categoryWidth, textY, categoryColor);
		}

		context.disableScissor();
		GuiShapes.strokeRounded(context, box.x(), box.y(), panelWidth, box.sw(box.height()),
				box.sw(GuiTheme.PANEL_RADIUS), GuiColors.withAlpha(GuiTheme.PANEL_BORDER, alpha));
	}

	private void drawPanelFrame(PanelBox box) {
		int width = box.sw(box.width());
		int height = box.sw(box.height());
		int radius = box.sw(GuiTheme.PANEL_RADIUS);
		GuiShapes.softShadow(context, box.x(), box.y(), width, height, radius,
				GuiTheme.PANEL_SHADOW, GuiShapes.SHADOW_LAYERS, box.sw(2));
		GuiShapes.fillRounded(context, box.x(), box.y(), width, height,
				radius, GuiTheme.PANEL_BACKGROUND);
		GuiShapes.fillRoundedTopGradient(context, box.x(), box.y(), width,
				box.sw(GuiTheme.PANEL_HEADER_HEIGHT), radius,
				GuiTheme.PANEL_HEADER_TOP, GuiTheme.PANEL_HEADER_BOTTOM);
	}

	private void drawFeatureRowControls(PanelBox box, Feature feature, int y, int height,
			float alpha, boolean selected) {
		FeatureVisual visual = host.visualFor(feature);
		float toggleAmount = visual.toggleAmount();
		int x = box.x();
		int width = box.sw(box.width());
		int radius = box.sw(GuiTheme.CORNER_RADIUS);

		if (toggleAmount > 0.01F) {
			GuiShapes.fillRounded(context, x + 4, y + 2, width - 8, height - 4,
					radius, GuiColors.withAlpha(GuiTheme.MODULE_ACTIVE_FILL, toggleAmount * alpha));
		}
		float hoverAmount = Math.max(visual.hoverAmount(), selected ? 0.55F : 0.0F);
		if (hoverAmount > 0.01F) {
			GuiShapes.fillRounded(context, x + 3, y + 2, width - 6, height - 4,
					radius, GuiColors.withAlpha(GuiTheme.ROW_HOVER, hoverAmount * alpha));
		}

		if (clientHud != null && clientHud.moduleRowGlow() && toggleAmount > 0.01F) {
			GuiShapes.glowRounded(context, x + 3, y + 2, width - 6, height - 4,
					radius, GuiColors.withAlpha(0xFF000000 | clientHud.moduleRowGlowColour() & 0x00FFFFFF,
							toggleAmount * alpha), GuiShapes.SHADOW_LAYERS);
		}

		int toggleWidth = box.sw(GuiTheme.TOGGLE_WIDTH);
		int toggleHeight = box.sw(GuiTheme.TOGGLE_HEIGHT);
		int toggleX = x + width - box.sw(GuiTheme.PANEL_PADDING) - toggleWidth;
		int toggleY = y + (height - toggleHeight) / 2;
		int indicatorHeight = Math.max(4, Math.round((height - 8) * toggleAmount));
		GuiShapes.fillRounded(context, x + 3,
				y + (height - indicatorHeight) / 2, 2, indicatorHeight,
				1, GuiColors.withAlpha(GuiTheme.ACCENT, toggleAmount * alpha));

		int dotsColor = GuiColors.withAlpha(
				visual.hoverAmount() > 0.01F || selected ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT, alpha);
		for (int index = 0; index < 3; index++) {
			GuiShapes.fillCircle(context,
					toggleX - box.sw(GuiTheme.MODULE_OPTIONS_WIDTH) + index * box.sw(3),
					y + height / 2, 1, dotsColor);
		}

		int inset = Math.max(1, (toggleHeight - box.sw(GuiTheme.TOGGLE_KNOB)) / 2);
		int trackHeight = toggleHeight - inset * 2;
		int trackColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF_TRACK, GuiTheme.TOGGLE_ON_TRACK, toggleAmount);
		GuiShapes.fillRounded(context, toggleX, toggleY + inset,
				toggleWidth, trackHeight, trackHeight / 2,
				GuiColors.withAlpha(trackColor, alpha));
		int knobSize = box.sw(GuiTheme.TOGGLE_KNOB);
		int travel = Math.max(0, toggleWidth - knobSize - inset * 2);
		int knobX = toggleX + inset + Math.round(travel * toggleAmount);
		int knobColor = GuiColors.lerp(GuiTheme.TOGGLE_OFF, GuiTheme.PRIMARY_TEXT, toggleAmount);
		GuiShapes.fillCircle(context, knobX + knobSize / 2, y + height / 2, knobSize / 2,
				GuiColors.withAlpha(knobColor, alpha));
	}

	private int headerColor(PanelBox box, int headerHeight) {
		boolean hovered = box.contains(mouseX, mouseY) && mouseY < box.y() + headerHeight;
		return GuiColors.withAlpha(hovered ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT, box.open());
	}

	private void drawFeatureRowLabel(PanelBox box, Feature feature, int rowTop, int rowHeight, float alpha) {
		FeatureVisual visual = host.visualFor(feature);
		boolean hovered = box.contains(mouseX, mouseY) && mouseY >= rowTop && mouseY < rowTop + rowHeight;

		visual.setHovered(hovered);

		float textProgress = Math.max(visual.toggleAmount() * 0.85F, visual.hoverAmount() * 0.45F);
		int textColor = GuiColors.lerp(GuiTheme.SECONDARY_TEXT, GuiTheme.ACCENT_BRIGHT, textProgress);
		textColor = GuiColors.withAlpha(textColor, alpha);

		int textX = box.x() + box.sw(GuiTheme.PANEL_PADDING + 4);
		int textY = rowTop + (rowHeight - textRenderer.fontHeight) / 2;
		int availableWidth = box.sw(box.width()) - box.sw(GuiTheme.PANEL_PADDING * 2 + 4 + GuiTheme.TOGGLE_WIDTH
				+ GuiTheme.MODULE_OPTIONS_WIDTH + 4);
		Text name = GuiFonts.moduleName(feature.displayName(), textRenderer, Math.max(1, availableWidth));
		context.drawTextWithShadow(textRenderer, name,
				textX, textY, textColor);

	}

	private void drawSearchField(int x, int y, int width, int height, String query, int cursor,
			boolean focused, float alpha) {
		if (focused) {
			GuiShapes.glowRounded(context, x, y, width, height, GuiTheme.CORNER_RADIUS,
					GuiColors.withAlpha(GuiTheme.ACCENT, alpha * 0.45F), 2);
		}
		GuiShapes.fillRounded(context, x, y, width, height, GuiTheme.CORNER_RADIUS,
				GuiColors.withAlpha(GuiTheme.TOGGLE_OFF_TRACK, alpha));
		GuiShapes.strokeRounded(context, x, y, width, height, GuiTheme.CORNER_RADIUS,
				GuiColors.withAlpha(focused ? GuiTheme.FOCUS_BORDER : GuiTheme.PANEL_BORDER, alpha));
		int textX = x + 5;
		int textY = y + (height - textRenderer.fontHeight) / 2;
		int textColor = GuiColors.withAlpha(focused ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT, alpha);

		if (query.isEmpty()) {
			context.drawTextWithShadow(textRenderer, Text.literal("Search features..."), textX, textY,
					GuiColors.withAlpha(GuiTheme.PLACEHOLDER, alpha));
		} else {
			context.drawTextWithShadow(textRenderer, Text.literal(query), textX, textY, textColor);
		}

		if (!focused || !caretVisible()) {
			return;
		}

		int caretX = textX + textRenderer.getWidth(query.substring(0, Math.min(cursor, query.length())));
		GuiShapes.fillRect(context, caretX, textY, 1, textRenderer.fontHeight, textColor);
	}

	private boolean caretVisible() {
		return (System.nanoTime() / CARET_BLINK_NANOS) % 2L == 0L;
	}
}
