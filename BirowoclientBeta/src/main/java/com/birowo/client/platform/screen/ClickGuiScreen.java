package com.birowo.client.platform.screen;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.text.Text;

import com.birowo.client.core.config.ItemListSetting;
import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.gui.GuiHost;
import com.birowo.client.core.gui.GuiColors;
import com.birowo.client.core.gui.GuiPanelIds;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.core.gui.FeatureVisual;
import com.birowo.client.core.gui.PanelState;
import com.birowo.client.core.gui.Tween;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.features.client.ClientHudFeature;
import com.birowo.client.features.misc.AntiVanishFeature;
import com.birowo.client.features.render.BlockEspFeature;
import com.birowo.client.platform.keybind.KeyBindManager;
import com.birowo.client.platform.render.HudRenderable;
import com.birowo.client.platform.sound.FeatureToggleSound;

/**
 * The interface of the client.
 *
 * <p>The screen owns nothing that must outlive it: the category expansion state and features are
 * reached through the host. Every animation is driven by elapsed time, so the interface looks the
 * same at any frame rate.
 */
public final class ClickGuiScreen extends Screen {
	private static final String TITLE = "Birowo";

	/**
	 * The longest frame the animations may be advanced by, in seconds. A long stall must not make
	 * the interface jump.
	 */
	private static final float MAX_FRAME_SECONDS = 0.1F;

	/**
	 * The narrowest dropdown used when the available screen width is unusually small.
	 */
	private static final int MIN_PANEL_WIDTH = 88;
	private static final int MAX_PANEL_WIDTH = GuiTheme.PANEL_WIDTH;

	/**
	 * The gap between two dropdowns.
	 */
	private static final int DROPDOWN_GAP = 6;

	private static final int TOOLBAR_HEIGHT = 24;
	private static final int TOOLBAR_GAP = 6;
	private static final int TOOLBAR_BUTTON_GAP = 6;
	private static final int SEARCH_BUTTON_WIDTH = 76;
	private static final int RESET_BUTTON_WIDTH = 70;
	private static final int MAIN_LEFT = GuiTheme.EDGE_MARGIN;
	private static final int MAIN_TOP = GuiTheme.EDGE_MARGIN + TOOLBAR_HEIGHT + TOOLBAR_GAP;

	/**
	 * How close a panel has to be to invisible before the interface is taken down.
	 */
	private static final float CLOSED_THRESHOLD = 0.001F;

	/**
	 * The padding inside the tooltip, in scaled GUI pixels.
	 */
	private static final int TOOLTIP_PADDING = 5;

	private final GuiHost host;
	private final KeyBindManager keyBindManager;
	private final ClientHudFeature clientHud;
	private final Map<FeatureCategory, PanelBox> categoryBoxes = new EnumMap<>(FeatureCategory.class);
	private final List<PanelBox> panelOrder = new ArrayList<>();
	private final Map<PanelBox, Integer> rowBodyLimits = new java.util.IdentityHashMap<>();
	private final PanelBox searchBox;
	private final Map<ConfigValue<?>, Tween> settingToggleAnimations = new IdentityHashMap<>();

	private final StringBuilder query = new StringBuilder();
	private final List<Feature> results = new ArrayList<>();
	private final List<Feature> matches = new ArrayList<>();
	private final Tween resultsAlpha = new Tween(0.0F);
	private final Tween settingsAlpha = new Tween(0.0F);
	private final Tween screenScale = new Tween(0.88F);

	private boolean queryFocused;
	private boolean searchOpen;
	private int queryCursor;
	private boolean resultsDirty = true;
	private Feature settingsFeature;
	private PanelBox settingsOwner;
	private Feature listeningForKey;
	private ConfigValue<?> dropdownSetting;
	private ConfigValue<?> editingSetting;
	private float settingsScroll;
	private final StringBuilder editingText = new StringBuilder();

	/**
	 * The setting whose slider is being dragged, if one is.
	 */
	private ConfigValue<?> draggedSlider;

	private double mouseX;
	private double mouseY;
	private Feature hoveredModule;
	private PanelBox draggingPanel;
	private double dragOffsetX;
	private double dragOffsetY;
	private boolean panelMoved;
	private long previousFrameNanos;
	private boolean closing;
	private boolean opened;

	private final Tween menuScroll = new Tween(0.0F);
	private int menuWidth;
	private int menuContentHeight;
	private int searchBodyLimit = Integer.MAX_VALUE;

	/**
	 * @param client the client the interface is drawn for
	 * @param host   the source of the features and of the panel layout
	 */
	public ClickGuiScreen(MinecraftClient client, GuiHost host, KeyBindManager keyBindManager) {
		super(client, client.textRenderer, Text.literal(TITLE));
		this.host = host;
		this.keyBindManager = keyBindManager;
		this.clientHud = host.features().stream()
				.filter(ClientHudFeature.class::isInstance)
				.map(ClientHudFeature.class::cast)
				.findFirst()
				.orElse(null);

		for (FeatureCategory category : FeatureCategory.values()) {
			PanelBox box = new PanelBox(panelFor(GuiPanelIds.forCategory(category)), category);
			categoryBoxes.put(category, box);
			panelOrder.add(box);
			if (!box.state().visible()) {
				box.state().setCollapsed(true);
			}
			box.state().setVisible(true);
		}

		searchBox = new PanelBox(panelFor(GuiPanelIds.SEARCH), null);

		for (Feature feature : host.features()) {
			PanelBox box = categoryBoxes.get(feature.category());

			if (box != null) {
				box.features().add(feature);
			}
		}
	}

	private PanelState panelFor(String id) {
		for (PanelState panel : host.panels()) {
			if (panel.id().equals(id)) {
				return panel;
			}
		}

		throw new IllegalStateException("The interface has no panel with the identifier " + id);
	}

	@Override
	public void init() {
		releaseMovementKeys();
		screenScale.target(1.0F);
		layout();
		for (PanelBox box : categoryBoxes.values()) {
			box.state().restartOpen();
		}
		searchBox.state().close();
		host.onGuiLayoutChanged();
	}

	/**
	 * Leaves the world visible without drawing Minecraft's dimmed in-game screen background.
	 */
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		if (client.world == null) {
			renderPanoramaBackground(context, delta);
		}
	}

	/**
	 * Lets go of the keys that move the player.
	 *
	 * <p>The game keeps running while the interface is open, so a key that is held down would
	 * walk the player away while they are looking at the interface.
	 */
	private void releaseMovementKeys() {
		GameOptions options = client.options;

		options.forwardKey.setPressed(false);
		options.backKey.setPressed(false);
		options.leftKey.setPressed(false);
		options.rightKey.setPressed(false);
		options.jumpKey.setPressed(false);
		options.sneakKey.setPressed(false);
		options.sprintKey.setPressed(false);
	}

	/**
	 * Arranges unplaced categories as a responsive, scrollable grid.
	 *
	 * <p>Panels with a saved or dragged position remain independent of the default layout.
	 */
	private void layout() {
		int availableWidth = Math.max(MIN_PANEL_WIDTH, width - MAIN_LEFT - GuiTheme.EDGE_MARGIN);
		int longestFeatureName = host.features().stream()
				.mapToInt(feature -> textRenderer.getWidth(feature.displayName()))
				.max()
				.orElse(0);
		int widthForFeatureNames = longestFeatureName
				+ GuiTheme.PANEL_PADDING * 2 + 4 + GuiTheme.TOGGLE_WIDTH
				+ GuiTheme.MODULE_OPTIONS_WIDTH + 4;
		menuWidth = Math.max(MIN_PANEL_WIDTH,
				Math.min(Math.min(Math.max(GuiTheme.PANEL_WIDTH, widthForFeatureNames), MAX_PANEL_WIDTH),
						availableWidth));
		rowBodyLimits.clear();

		if (searchOpen) {
			searchBodyLimit = Math.max(0, height - MAIN_TOP - GuiTheme.EDGE_MARGIN
					- GuiTheme.PANEL_HEADER_HEIGHT);
			searchBox.state().snapTo(MAIN_LEFT, MAIN_TOP - Math.round(menuScroll.value()));
			menuContentHeight = GuiTheme.PANEL_HEADER_HEIGHT + searchBodyLimit;
		} else {
			int panelCount = categoryBoxes.size();
			int panelsPerRow = Math.max(1, Math.min(panelCount,
					(availableWidth + GuiTheme.PANEL_GAP) / (menuWidth + GuiTheme.PANEL_GAP)));
			int rowCount = (panelCount + panelsPerRow - 1) / panelsPerRow;
			int[] rowHeights = new int[rowCount];
			List<PanelBox> boxes = new ArrayList<>(categoryBoxes.values());

			for (int index = 0; index < boxes.size(); index++) {
				PanelBox box = boxes.get(index);
				int bodyContentHeight = Math.max(0, contentHeight(box) - GuiTheme.PANEL_HEADER_HEIGHT);
				int visibleHeight = bodyContentHeight;
				rowBodyLimits.put(box, visibleHeight);
				int animatedBodyHeight = Math.round(visibleHeight * (1.0F - box.state().collapseAmount()));
				int row = index / panelsPerRow;
				rowHeights[row] = Math.max(rowHeights[row], GuiTheme.PANEL_HEADER_HEIGHT + animatedBodyHeight);
			}

			int top = MAIN_TOP;
			for (int row = 0; row < rowCount; row++) {
				for (int column = 0; column < panelsPerRow; column++) {
					int index = row * panelsPerRow + column;
					if (index >= boxes.size()) {
						break;
					}

					PanelBox box = boxes.get(index);
					box.state().layoutToDefault(
							MAIN_LEFT + column * (menuWidth + GuiTheme.PANEL_GAP),
							top - Math.round(menuScroll.value()));
				}

				top += rowHeights[row] + GuiTheme.PANEL_GAP;
			}

			menuContentHeight = Math.max(0, top - GuiTheme.EDGE_MARGIN - GuiTheme.PANEL_GAP);
		}

		int viewportHeight = Math.max(0, height - GuiTheme.EDGE_MARGIN * 2);
		float maximumScroll = Math.max(0, menuContentHeight - viewportHeight);
		menuScroll.target(clamp(menuScroll.target(), 0.0F, maximumScroll));

		// The panels are only seen to appear when the interface is opened for the first time. A
		// window that is resized later keeps its expanded categories.
		if (!opened) {
			opened = true;

			for (PanelBox box : categoryBoxes.values()) {
				box.state().restartOpen();
			}
		}
	}

	/**
	 * @param box the panel to measure
	 * @return the height of the content of the panel, in scaled GUI pixels
	 */
	private int contentHeight(PanelBox box) {
		if (box == searchBox) {
			return GuiTheme.PANEL_HEADER_HEIGHT + GuiTheme.PANEL_PADDING * 2 + GuiTheme.SEARCH_FIELD_HEIGHT;
		}

		return GuiTheme.PANEL_HEADER_HEIGHT + GuiTheme.PANEL_PADDING * 2
				+ box.features().size() * GuiTheme.ROW_HEIGHT + inlineSettingsHeight(box);
	}

	private int inlineSettingsHeight(PanelBox box) {
		if (settingsFeature == null || settingsOwner != box) {
			return 0;
		}
		return Math.round(SettingsPanel.inlineHeight(settingsFeature, settingsFeature.visibleSettingValues().size())
				* settingsAlpha.value());
	}

	private int inlineSettingsVisibleHeight(PanelBox box) {
		int index = box.features().indexOf(settingsFeature);
		if (index < 0) {
			return 0;
		}
		int top = GuiTheme.PANEL_HEADER_HEIGHT + 1
				+ (index + 1) * GuiTheme.ROW_HEIGHT - Math.round(box.state().scroll());
		int bodyBottom = GuiTheme.PANEL_HEADER_HEIGHT + 1 + box.bodyHeight();
		return Math.min(inlineSettingsHeight(box), Math.max(0, bodyBottom - top));
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = System.nanoTime();
		float elapsed = previousFrameNanos == 0L ? 0.0F : (now - previousFrameNanos) / 1_000_000_000.0F;
		previousFrameNanos = now;

		this.mouseX = mouseX;
		this.mouseY = mouseY;

		advance(Math.min(elapsed, MAX_FRAME_SECONDS));
		layout();

		float scale = screenScale.value();
		var matrices = context.getMatrices();
		matrices.pushMatrix();
		matrices.translate(width / 2.0F * (1.0F - scale), height / 2.0F * (1.0F - scale));
		matrices.scale(scale, scale);
		try {
			drawPanels(context);
			drawToolbar(context, toolbarRevealAmount());
		} finally {
			matrices.popMatrix();
		}

		if (closing && allClosed()) {
			host.onGuiClosed();
			super.close();
		}
	}

	private void drawPanels(DrawContext context) {
		List<PanelBox> visiblePanels = new ArrayList<>();

		for (PanelBox box : panelOrder) {
			if (searchOpen) {
				continue;
			}
			prepareCategory(box);
			visiblePanels.add(box);
		}

		PanelRenderer renderer = new PanelRenderer(context, textRenderer, host, mouseX, mouseY);
		for (PanelBox box : visiblePanels) {
			renderer.drawCategoryPanel(box, settingsFeature, settingsOwner, inlineSettingsHeight(box));
		}
		drawInlineSettings(context);

		if (searchOpen) {
			prepareSearch();
			renderer.drawSearchPanel(searchBox, query.toString(), queryCursor, queryFocused, results,
					resultsAlpha.value());
		}

		updateHoveredModule();
		drawTooltip(context);
	}

	private void updateHoveredModule() {
		Feature hovered = null;
		if (searchOpen) {
			hovered = searchResultAt(searchBox, mouseX, mouseY);
		} else if (settingsFeature == null) {
			PanelBox box = boxAt(mouseX, mouseY);
			if (box != null) {
				hovered = featureAt(box, mouseX, mouseY);
			}
		}

		if (hovered != hoveredModule && hovered != null) {
			FeatureToggleSound.playModuleHover();
		}
		hoveredModule = hovered;
	}

	private void drawInlineSettings(DrawContext context) {
		if (settingsFeature == null || settingsOwner == null || searchOpen) {
			return;
		}

		int featureIndex = settingsOwner.features().indexOf(settingsFeature);
		if (featureIndex < 0) {
			return;
		}

		int scroll = Math.round(settingsOwner.state().scroll());
		int topOffset = GuiTheme.PANEL_HEADER_HEIGHT + 1
				+ (featureIndex + 1) * GuiTheme.ROW_HEIGHT - scroll;
		int top = settingsOwner.y() + settingsOwner.sw(topOffset);
		int height = inlineSettingsVisibleHeight(settingsOwner);
		int visibleHeight = inlineSettingsVisibleHeight(settingsOwner);
		if (visibleHeight < SettingsPanel.INLINE_HEADER_HEIGHT) {
			return;
		}

		var matrices = context.getMatrices();
		matrices.pushMatrix();
		matrices.translate(0.0F, settingsOwner.y());
		matrices.scale(1.0F, settingsOwner.scale());
		try {
			SettingsPanel.drawInline(context, textRenderer, settingsFeature,
					settingsFeature.visibleSettingValues(),
					keyBindManager.featureBindingName(settingsFeature), listeningForKey == settingsFeature,
					editingSetting, editingText.toString(), dropdownSetting, this::settingToggleAmount,
					settingsOwner.x(), topOffset, settingsOwner.width(), visibleHeight, Math.round(settingsScroll),
					mouseX, (mouseY - settingsOwner.y()) / settingsOwner.scale(), settingsAlpha.value());
		} finally {
			matrices.popMatrix();
		}
	}

	private void drawToolbar(DrawContext context, float alpha) {
		int buttonY = GuiTheme.EDGE_MARGIN;
		drawToolbarButton(context, MAIN_LEFT, buttonY, SEARCH_BUTTON_WIDTH, "Search", GuiIcon.SEARCH,
				searchOpen, isToolbarButtonHovered(MAIN_LEFT, buttonY, SEARCH_BUTTON_WIDTH), alpha);
		int resetX = MAIN_LEFT + SEARCH_BUTTON_WIDTH + TOOLBAR_BUTTON_GAP;
		drawToolbarButton(context, resetX, buttonY, RESET_BUTTON_WIDTH, "Reset", GuiIcon.REFRESH,
				false, isToolbarButtonHovered(resetX, buttonY, RESET_BUTTON_WIDTH), alpha);
	}

	private void drawToolbarButton(DrawContext context, int x, int y, int buttonWidth, String label,
			GuiIcon icon, boolean selected, boolean hovered, float alpha) {
		int background = selected ? GuiTheme.ROW_HOVER
				: hovered ? GuiTheme.PANEL_HEADER_BOTTOM : GuiTheme.PANEL_BACKGROUND;
		int border = selected || hovered ? GuiTheme.PANEL_BORDER_ACTIVE : GuiTheme.PANEL_BORDER;
		GuiShapes.fillRounded(context, x, y, buttonWidth, TOOLBAR_HEIGHT, GuiTheme.CORNER_RADIUS,
				GuiColors.withAlpha(background, alpha));
		GuiShapes.strokeRounded(context, x, y, buttonWidth, TOOLBAR_HEIGHT, GuiTheme.CORNER_RADIUS,
				GuiColors.withAlpha(border, alpha));
		int color = selected || hovered ? GuiTheme.PRIMARY_TEXT : GuiTheme.SECONDARY_TEXT;
		icon.draw(context, x + 9, y + (TOOLBAR_HEIGHT - GuiTheme.ICON_SIZE) / 2,
				GuiColors.withAlpha(color, alpha));
		context.drawTextWithShadow(textRenderer, Text.literal(label),
				x + 9 + GuiTheme.ICON_SIZE + 6, y + (TOOLBAR_HEIGHT - textRenderer.fontHeight) / 2,
				GuiColors.withAlpha(color, alpha));
	}

	private float toolbarRevealAmount() {
		float amount = 1.0F;
		for (PanelBox box : categoryBoxes.values()) {
			amount = Math.min(amount, box.state().openAmount());
		}
		return amount;
	}

	private boolean isToolbarButtonHovered(int x, int y, int buttonWidth) {
		return mouseX >= x && mouseX < x + buttonWidth && mouseY >= y && mouseY < y + TOOLBAR_HEIGHT;
	}

	private void toggleSearch() {
		searchOpen = !searchOpen;
		queryFocused = searchOpen;
		if (searchOpen) {
			closeSettings();
			searchBox.state().open();
		} else {
			searchBox.state().close();
		}
		layout();
	}

	private void resetLayout() {
		for (PanelBox box : categoryBoxes.values()) {
			box.state().clearPlacement();
			box.state().setVisible(true);
			box.state().setCollapsed(false);
			box.state().restartOpen();
		}
		searchBox.state().clearPlacement();
		closeSettings();
		searchOpen = false;
		queryFocused = false;
		searchBox.state().close();
		opened = false;
		layout();
		host.onGuiLayoutChanged();
	}


	/**
	 * Draws the description of the feature the cursor is over, next to the cursor.
	 *
	 * @param context the draw context of the current frame
	 */
	private void drawTooltip(DrawContext context) {
		Feature feature = hoveredFeature();

		if (feature == null) {
			return;
		}

		float alpha = host.visualFor(feature).hoverAmount();

		if (alpha < 0.05F) {
			return;
		}

		String description = feature.description();

		if (description.isEmpty()) {
			return;
		}

		int textWidth = textRenderer.getWidth(description);
		int boxWidth = textWidth + TOOLTIP_PADDING * 2;
		int boxHeight = textRenderer.fontHeight + TOOLTIP_PADDING;
		int x = (int) mouseX + 12;
		int y = (int) mouseY + 12;

		if (x + boxWidth > width - GuiTheme.EDGE_MARGIN) {
			x = (int) mouseX - boxWidth - 8;
		}

		if (y + boxHeight > height - GuiTheme.EDGE_MARGIN) {
			y = (int) mouseY - boxHeight - 8;
		}

		x = Math.max(GuiTheme.EDGE_MARGIN, x);
		y = Math.max(GuiTheme.EDGE_MARGIN, y);

		GuiShapes.fillRounded(context, x, y, boxWidth, boxHeight, 4,
				GuiColors.withAlpha(GuiTheme.TOOLTIP_BACKGROUND, alpha));
		GuiShapes.strokeRounded(context, x, y, boxWidth, boxHeight, 4,
				GuiColors.withAlpha(GuiTheme.TOOLTIP_BORDER, alpha));
		context.drawTextWithShadow(textRenderer, Text.literal(description), x + TOOLTIP_PADDING,
				y + TOOLTIP_PADDING / 2, GuiColors.withAlpha(GuiTheme.SECONDARY_TEXT, alpha));
	}

	/**
	 * @return the feature the cursor is over, or {@code null} if the cursor is over nothing
	 */
	private Feature hoveredFeature() {
		for (int index = panelOrder.size() - 1; index >= 0; index--) {
			PanelBox box = panelOrder.get(index);
			if (searchOpen) {
				continue;
			}

			Feature feature = featureAt(box, mouseX, mouseY);

			if (feature != null) {
				return feature;
			}
		}

		return searchResultAt(searchBox, mouseX, mouseY);
	}

	private void prepareCategory(PanelBox box) {
		int rows = box.features().size();
		int contentHeight = GuiTheme.PANEL_PADDING + rows * GuiTheme.ROW_HEIGHT + GuiTheme.PANEL_PADDING
				+ inlineSettingsHeight(box);
		int visibleHeight = Math.min(contentHeight, rowBodyLimits.getOrDefault(box, GuiTheme.MAX_BODY_HEIGHT));
		int bodyHeight = Math.round(visibleHeight * (1.0F - box.state().collapseAmount()));

		box.prepare(menuWidth, GuiTheme.PANEL_HEADER_HEIGHT + bodyHeight, contentHeight, visibleHeight,
				bodyHeight, box.state().openAmount());
	}

	private void prepareSearch() {
		int resultsHeight = results.isEmpty() ? 0 : results.size() * GuiTheme.SEARCH_ROW_HEIGHT;
		int contentHeight = GuiTheme.PANEL_PADDING + GuiTheme.SEARCH_FIELD_HEIGHT + GuiTheme.PANEL_PADDING
				+ resultsHeight + GuiTheme.PANEL_PADDING;
		int limit = searchBodyLimit;
		int visibleHeight = Math.min(contentHeight, limit);
		int bodyHeight = Math.round(visibleHeight * (1.0F - searchBox.state().collapseAmount()));

		searchBox.prepare(menuWidth, GuiTheme.PANEL_HEADER_HEIGHT + bodyHeight, contentHeight,
				visibleHeight, bodyHeight, searchBox.state().openAmount());
	}

	private void advance(float elapsed) {
		menuScroll.update(elapsed, 14.0F);
		screenScale.update(elapsed, 26.0F);

		for (PanelBox box : categoryBoxes.values()) {
			box.state().update(elapsed);
		}

		searchBox.state().update(elapsed);

		for (Feature feature : host.features()) {
			FeatureVisual visual = host.visualFor(feature);
			visual.setEnabled(feature.enabled());
			visual.update(elapsed);
		}

		if (settingsFeature != null) {
			for (ConfigValue<?> setting : settingsFeature.visibleSettingValues()) {
				if (setting.value() instanceof Boolean enabled) {
					Tween animation = settingToggleAnimations.computeIfAbsent(setting,
							value -> new Tween(enabled ? 1.0F : 0.0F));
					animation.target(enabled ? 1.0F : 0.0F);
					animation.update(elapsed, 15.0F);
				}
			}
		}

		resultsAlpha.update(elapsed);
		settingsAlpha.update(elapsed);

		// The inline settings stay expanded until their closing animation has finished.
		if (settingsFeature != null && settingsAlpha.target() <= 0.0F && settingsAlpha.settled()) {
			settingsFeature = null;
			settingsOwner = null;
		}

		if (resultsDirty && resultsAlpha.settled()) {
			refreshResults();
		}

		if (resultsAlpha.settled() && resultsAlpha.value() <= 0.0F && !results.isEmpty()) {
			results.clear();
		}
	}

	private boolean allClosed() {
		if (!screenScale.settled()) {
			return false;
		}

		for (PanelBox box : categoryBoxes.values()) {
			if (!box.state().openSettled() || box.state().openAmount() > CLOSED_THRESHOLD) {
				return false;
			}
		}

		return searchBox.state().openSettled() && searchBox.state().openAmount() <= CLOSED_THRESHOLD;
	}

	private void refreshResults() {
		matches.clear();

		String needle = query.toString().toLowerCase(Locale.ROOT);

		if (!needle.isEmpty()) {
			for (Feature feature : host.features()) {
				if (feature.displayName().toLowerCase(Locale.ROOT).contains(needle)
						|| feature.id().toLowerCase(Locale.ROOT).contains(needle)) {
					matches.add(feature);
				}
			}
		}

		resultsDirty = false;

		if (matches.isEmpty()) {
			// The list that is on screen fades away before it is taken down.
			resultsAlpha.target(0.0F);
			return;
		}

		results.clear();
		results.addAll(matches);
		resultsAlpha.set(0.0F);
		resultsAlpha.target(1.0F);
	}

	// Input ------------------------------------------------------------------------------------

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (!screenScale.settled()) {
			return true;
		}

		double x = click.x();
		double y = click.y();

		int toolbarY = GuiTheme.EDGE_MARGIN;
		if (y >= toolbarY && y < toolbarY + TOOLBAR_HEIGHT
				&& x >= MAIN_LEFT && x < MAIN_LEFT + SEARCH_BUTTON_WIDTH) {
			toggleSearch();
			return true;
		}
		int resetX = MAIN_LEFT + SEARCH_BUTTON_WIDTH + TOOLBAR_BUTTON_GAP;
		if (y >= toolbarY && y < toolbarY + TOOLBAR_HEIGHT
				&& x >= resetX && x < resetX + RESET_BUTTON_WIDTH) {
			resetLayout();
			return true;
		}

		if (settingsFeature != null) {
			if (listeningForKey == settingsFeature) {
				keyBindManager.bindFeatureMouse(settingsFeature, click.button());
				listeningForKey = null;
				return true;
			}

			if (inlineSettingsContains(x, y)) {
				return clickSetting(click);
			}
		}

		PanelBox box = boxAt(x, y);

		if (box == null) {
			queryFocused = false;

			// The interface covers the whole screen, so a click that lands on nothing is still
			// a click on the interface and not on the game.
			return true;
		}

		if (box == searchBox) {
			if (inSearchField(box, x, y)) {
				queryFocused = true;
				queryCursor = cursorAt(box, x);
				return true;
			}

			Feature result = searchResultAt(box, x, y);

			if (result != null) {
				handleFeatureClick(result, click.button(), doubled, box);
				return true;
			}
			if (inHeader(box, y)) {
				box.state().toggleCollapsed();
				layout();
				host.onGuiLayoutChanged();
				return true;
			}
		} else {
			if (inHeader(box, y)) {
				if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
					draggingPanel = box;
					dragOffsetX = box.state().x() - x;
					dragOffsetY = box.state().y() - y;
					panelMoved = false;
					panelOrder.remove(box);
					panelOrder.add(box);
				} else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
					if (box == settingsOwner) {
						closeSettings();
					}
					box.state().toggleCollapsed();
					layout();
					host.onGuiLayoutChanged();
				}
				return true;
			}

			Feature feature = featureAt(box, x, y);

			if (feature != null) {
				if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && featureOptionsAt(box, x, y)) {
					openSettings(feature, box);
					return true;
				}
				handleFeatureClick(feature, click.button(), doubled, box);
				return true;
			}
		}

		queryFocused = false;
		return true;
	}

	private int inlineSettingsTop() {
		if (settingsOwner == null || settingsFeature == null) {
			return 0;
		}
		int index = settingsOwner.features().indexOf(settingsFeature);
		if (index < 0) {
			return 0;
		}
		int offset = GuiTheme.PANEL_HEADER_HEIGHT + 1 + (index + 1) * GuiTheme.ROW_HEIGHT
				- Math.round(settingsOwner.state().scroll());
		return settingsOwner.y() + settingsOwner.sw(offset);
	}

	private int inlineSettingsTopLocal() {
		if (settingsOwner == null || settingsFeature == null) {
			return 0;
		}
		int index = settingsOwner.features().indexOf(settingsFeature);
		if (index < 0) {
			return 0;
		}
		return GuiTheme.PANEL_HEADER_HEIGHT + 1 + (index + 1) * GuiTheme.ROW_HEIGHT
				- Math.round(settingsOwner.state().scroll());
	}

	private boolean inlineSettingsContains(double x, double y) {
		if (settingsOwner == null || settingsFeature == null) {
			return false;
		}
		if (dropdownSetting != null && dropdownSetting.value() instanceof Enum<?> selected) {
			int index = settingsFeature.visibleSettingValues().indexOf(dropdownSetting);
			if (index >= 0) {
				int panelTop = inlineSettingsTopLocal();
				int listTop = SettingsPanel.inlineListTop(panelTop);
				int rowTop = listTop + index * SettingsPanel.ROW_HEIGHT - Math.round(settingsScroll);
				int menuTop = SettingsPanel.dropdownTop(rowTop, panelTop,
						inlineSettingsVisibleHeight(settingsOwner),
						selected.getDeclaringClass().getEnumConstants().length);
				double localY = (y - settingsOwner.y()) / settingsOwner.scale();
				int menuHeight = SettingsPanel.dropdownHeight(selected.getDeclaringClass().getEnumConstants().length);
				if (x >= settingsOwner.x() + SettingsPanel.PADDING
						&& x < settingsOwner.x() + settingsOwner.width() - SettingsPanel.PADDING
						&& localY >= menuTop && localY < menuTop + menuHeight) {
					return true;
				}
			}
		}
		int height = inlineSettingsHeight(settingsOwner);
		int top = inlineSettingsTop();
		return x >= settingsOwner.x() && x < settingsOwner.x() + settingsOwner.width()
				&& y >= top && y < top + settingsOwner.sw(height);
	}

	@Override
	public boolean mouseReleased(Click click) {
		draggedSlider = null;
		if (draggingPanel != null && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			if (panelMoved) {
				host.onGuiLayoutChanged();
			}
			draggingPanel = null;
			panelMoved = false;
		}
		return true;
	}

	@Override
	public boolean mouseDragged(Click click, double deltaX, double deltaY) {
		if (!screenScale.settled()) {
			return true;
		}

		if (draggingPanel != null && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			int maxX = Math.max(GuiTheme.EDGE_MARGIN, width - draggingPanel.width() - GuiTheme.EDGE_MARGIN);
			int panelHeight = GuiTheme.PANEL_HEADER_HEIGHT + draggingPanel.visibleHeight();
			int maxY = Math.max(GuiTheme.EDGE_MARGIN, height - panelHeight - GuiTheme.EDGE_MARGIN);
			int x = clamp((int) Math.round(click.x() + dragOffsetX), GuiTheme.EDGE_MARGIN, maxX);
			int y = clamp((int) Math.round(click.y() + dragOffsetY), GuiTheme.EDGE_MARGIN, maxY);
			draggingPanel.state().moveTo(x, y);
			panelMoved = true;
			return true;
		}

		// A slider that is being dragged follows the cursor.
		if (draggedSlider != null) {
			slideTo(draggedSlider, settingsOwner.x(), click.x());
			return true;
		}

		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (!screenScale.settled()) {
			return true;
		}

		if (inlineSettingsContains(mouseX, mouseY)) {
			settingsScroll = clamp(settingsScroll - (float) vertical * SettingsPanel.ROW_HEIGHT,
					0.0F, maxSettingsScroll());
			return true;
		}

		float maximumScroll = Math.max(0, menuContentHeight - Math.max(0, height - GuiTheme.EDGE_MARGIN * 2));
		menuScroll.target(clamp(menuScroll.target() - (float) vertical * GuiTheme.ROW_HEIGHT,
				0.0F, maximumScroll));
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput key) {
		if (key.isEscape()) {
			if (editingSetting != null) {
				cancelTextEdit();
				return true;
			}

			if (listeningForKey != null) {
				listeningForKey = null;
				return true;
			}

			if (settingsFeature != null) {
				closeSettings();
				return true;
			}

			requestClose();
			return true;
		}

		if (listeningForKey != null) {
			if (key.getKeycode() == GLFW.GLFW_KEY_BACKSPACE) {
				keyBindManager.clearFeatureBinding(listeningForKey);
			} else {
				keyBindManager.bindFeatureKey(listeningForKey, key);
			}
			listeningForKey = null;
			return true;
		}

		if (editingSetting != null) {
			int code = key.getKeycode();
			if (code == GLFW.GLFW_KEY_ENTER || code == GLFW.GLFW_KEY_KP_ENTER) {
				commitTextEdit();
			} else if (code == GLFW.GLFW_KEY_BACKSPACE) {
				if (!editingText.isEmpty()) {
					editingText.deleteCharAt(editingText.length() - 1);
				}
			} else if (key.isPaste()) {
				String clipboard = client.keyboard.getClipboard();
				if (clipboard != null) {
					editingText.append(clipboard.replace('\n', ',').replace('\r', ','));
				}
			}
			return true;
		}

		if (!queryFocused) {
			// The keys that move the player are swallowed while the interface is open, so that
			// the player does not walk away while they are looking at it.
			return swallowsMovement(key);
		}

		int code = key.getKeycode();

		if (code == GLFW.GLFW_KEY_BACKSPACE) {
			deleteBeforeCursor();
			return true;
		}

		if (code == GLFW.GLFW_KEY_DELETE) {
			deleteAtCursor();
			return true;
		}

		if (code == GLFW.GLFW_KEY_LEFT) {
			queryCursor = Math.max(0, queryCursor - 1);
			return true;
		}

		if (code == GLFW.GLFW_KEY_RIGHT) {
			queryCursor = Math.min(query.length(), queryCursor + 1);
			return true;
		}

		if (code == GLFW.GLFW_KEY_HOME) {
			queryCursor = 0;
			return true;
		}

		if (code == GLFW.GLFW_KEY_END) {
			queryCursor = query.length();
			return true;
		}

		if (key.isPaste()) {
			paste();
			return true;
		}

		// Every other key belongs to the search field while it has focus.
		return true;
	}

	/**
	 * @param key the key that was pressed
	 * @return whether the key is one of the keys that move the player
	 */
	private boolean swallowsMovement(KeyInput key) {
		GameOptions options = client.options;

		return options.forwardKey.matchesKey(key) || options.backKey.matchesKey(key)
				|| options.leftKey.matchesKey(key) || options.rightKey.matchesKey(key)
				|| options.jumpKey.matchesKey(key) || options.sneakKey.matchesKey(key)
				|| options.sprintKey.matchesKey(key);
	}

	@Override
	public boolean charTyped(CharInput charInput) {
		if (editingSetting != null) {
			if (charInput.isValidChar()) {
				editingText.append(charInput.asString());
			}
			return true;
		}

		if (!queryFocused || !charInput.isValidChar()) {
			return false;
		}

		String typed = charInput.asString();

		if (typed.isEmpty()) {
			return false;
		}

		query.insert(queryCursor, typed);
		queryCursor += typed.length();
		resultsDirty = true;
		return true;
	}

	@Override
	public void close() {
		requestClose();
	}

	@Override
	public void removed() {
		super.removed();
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	/**
	 * Starts the closing animation. The interface is taken down once every panel has faded out.
	 */
	public void requestClose() {
		if (closing) {
			return;
		}

		closing = true;
		screenScale.target(0.88F);

		for (PanelBox box : categoryBoxes.values()) {
			box.state().close();
		}

		searchBox.state().close();
	}

	// Hit testing ------------------------------------------------------------------------------

	private PanelBox boxAt(double x, double y) {
		if (searchOpen && searchBox.contains(x, y)) {
			return searchBox;
		}

		for (int index = panelOrder.size() - 1; index >= 0; index--) {
			PanelBox box = panelOrder.get(index);
			if (box.contains(x, y)) {
				if (!searchOpen) {
					return box;
				}
			}
		}

		return null;
	}

	private boolean inHeader(PanelBox box, double y) {
		return box.localY(y) < GuiTheme.PANEL_HEADER_HEIGHT;
	}

	private boolean inSearchField(PanelBox box, double x, double y) {
		int localY = box.localY(y);
		int fieldTop = GuiTheme.PANEL_HEADER_HEIGHT + 1 + GuiTheme.PANEL_PADDING;

		if (localY < fieldTop || localY > fieldTop + GuiTheme.SEARCH_FIELD_HEIGHT) {
			return false;
		}

		int localX = box.localX(x);
		return localX >= GuiTheme.PANEL_PADDING && localX <= box.width() - GuiTheme.PANEL_PADDING;
	}

	private Feature featureAt(PanelBox box, double x, double y) {
		if (!box.contains(x, y)) {
			return null;
		}

		int localY = box.localY(y);
		int bodyTop = GuiTheme.PANEL_HEADER_HEIGHT + 1;

		if (localY < bodyTop || localY > bodyTop + box.visibleHeight()) {
			return null;
		}

		int contentY = localY - bodyTop + Math.round(box.state().scroll());
		if (box == settingsOwner && settingsFeature != null) {
			int settingsIndex = box.features().indexOf(settingsFeature);
			int settingsStart = (settingsIndex + 1) * GuiTheme.ROW_HEIGHT;
			int expansionHeight = inlineSettingsHeight(box);
			if (settingsIndex >= 0 && contentY >= settingsStart
					&& contentY < settingsStart + expansionHeight) {
				return null;
			}
			if (settingsIndex >= 0 && contentY >= settingsStart + expansionHeight) {
				contentY -= expansionHeight;
			}
		}

		int index = contentY / GuiTheme.ROW_HEIGHT;

		if (index < 0 || index >= box.features().size()) {
			return null;
		}

		return box.features().get(index);
	}

	private boolean featureOptionsAt(PanelBox box, double x, double y) {
		int toggleStart = box.width() - GuiTheme.PANEL_PADDING - GuiTheme.TOGGLE_WIDTH;
		int optionsStart = toggleStart - GuiTheme.MODULE_OPTIONS_WIDTH - 2;
		int localX = box.localX(x);
		return localX >= optionsStart && localX < toggleStart - 2;
	}

	private Feature searchResultAt(PanelBox box, double x, double y) {
		if (!box.contains(x, y)) {
			return null;
		}

		int localY = box.localY(y);
		int bodyTop = GuiTheme.PANEL_HEADER_HEIGHT + 1;
		int listTop = bodyTop + GuiTheme.PANEL_PADDING + GuiTheme.SEARCH_FIELD_HEIGHT + GuiTheme.PANEL_PADDING;

		if (localY < listTop || localY > bodyTop + box.visibleHeight()) {
			return null;
		}

		int index = (localY - listTop) / GuiTheme.SEARCH_ROW_HEIGHT;

		if (index < 0 || index >= results.size()) {
			return null;
		}

		return results.get(index);
	}

	private int cursorAt(PanelBox box, double x) {
		int offset = box.localX(x) - GuiTheme.PANEL_PADDING - 5;

		if (offset <= 0) {
			return 0;
		}

		int index = 0;
		int width = 0;

		while (index < query.length()) {
			int next = width + textRenderer.getWidth(String.valueOf(query.charAt(index)));

			if (next > offset) {
				break;
			}

			width = next;
			index++;
		}

		return index;
	}

	// Actions ----------------------------------------------------------------------------------

	private void handleFeatureClick(Feature feature, int button, boolean doubled, PanelBox box) {
		if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			openSettings(feature, box);
			return;
		}

		// The second click of a double click is ignored, so that the feature is switched once and
		// not twice.
		if (doubled) {
			return;
		}

		host.toggleFeature(feature);
	}

	/**
	 * Handles a click while the settings of a feature are open.
	 *
	 * @param click the click that was made
	 * @return always {@code true}, because the click belongs to the interface
	 */
	private boolean clickSetting(Click click) {
		if (editingSetting != null) {
			commitTextEdit();
		}

		int panelHeight = inlineSettingsVisibleHeight(settingsOwner);
		int x = settingsOwner.x();
		int y = inlineSettingsTopLocal();
		double clickY = (click.y() - settingsOwner.y()) / settingsOwner.scale();
		int listTop = SettingsPanel.inlineListTop(y);
		int panelWidth = settingsOwner.width();
		List<ConfigValue<?>> settings = settingsFeature.visibleSettingValues();

		if (click.x() >= x + panelWidth - SettingsPanel.PADDING - 8
				&& click.x() < x + panelWidth
				&& clickY >= y && clickY < y + SettingsPanel.INLINE_HEADER_HEIGHT) {
			closeSettings();
			return true;
		}

		if (dropdownSetting != null && dropdownSetting.value() instanceof Enum<?> selected) {
			int settingIndex = settings.indexOf(dropdownSetting);
			Object[] options = selected.getDeclaringClass().getEnumConstants();
			if (settingIndex >= 0) {
				int rowTop = listTop + settingIndex * SettingsPanel.ROW_HEIGHT - Math.round(settingsScroll);
				int menuTop = SettingsPanel.dropdownTop(rowTop, y, panelHeight, options.length);
				if (click.x() >= x + SettingsPanel.PADDING
						&& click.x() < x + panelWidth - SettingsPanel.PADDING
						&& clickY >= menuTop
						&& clickY < menuTop + SettingsPanel.dropdownHeight(options.length)) {
					int optionIndex = (int) (clickY - menuTop) / SettingsPanel.ROW_HEIGHT;
					if (optionIndex >= 0 && optionIndex < options.length) {
						Object previousValue = dropdownSetting.value();
						dropdownSetting.selectEnum((Enum<?>) options[optionIndex]);
						saveSettingsIfChanged(previousValue, dropdownSetting.value());
					}
					dropdownSetting = null;
					return true;
				}
			}
			dropdownSetting = null;
		}

		for (int index = 0; index < settings.size(); index++) {
			int rowTop = listTop + index * SettingsPanel.ROW_HEIGHT;

			if (clickY < rowTop || clickY >= rowTop + SettingsPanel.ROW_HEIGHT) {
				continue;
			}

			if (click.x() < x || click.x() >= x + panelWidth) {
				break;
			}

			ConfigValue<?> setting = settings.get(index);

			if (settingsFeature instanceof BlockEspFeature blockEsp
					&& setting == blockEsp.blockListSetting()) {
				client.setScreen(new BlockPickerScreen(this, blockEsp));
				return true;
			}

			if (setting instanceof ItemListSetting itemList) {
				client.setScreen(new BlockPickerScreen(this, itemList));
				return true;
			}

			if (settingsFeature instanceof AntiVanishFeature antiVanish
					&& setting == antiVanish.playerNamesSetting()) {
				client.setScreen(new PlayerPickerScreen(this, antiVanish));
				return true;
			}

			if (setting.colorSetting()) {
				for (int swatch = 0; swatch < SettingsPanel.colorSwatchCount(); swatch++) {
					int swatchX = SettingsPanel.colorSwatchX(x, panelWidth, swatch);
					if (click.x() >= swatchX && click.x() < swatchX + 8) {
						Object previousValue = setting.value();
						setting.setColor(SettingsPanel.colorAt(swatch));
						saveSettingsIfChanged(previousValue, setting.value());
						return true;
					}
				}
				return true;
			}

			if (setting.enumSetting() && click.button() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
				dropdownSetting = setting;
				return true;
			}

			if (setting.value() instanceof String text) {
				editingSetting = setting;
				editingText.setLength(0);
				editingText.append(text);
				return true;
			}

			// A setting with a range is moved by its slider: a press on the track puts the knob
			// where the cursor is, and the knob follows the cursor from then on.
			if (setting.slider() && SettingsPanel.onSlider(x, rowTop, click.x(), clickY, panelWidth)) {
				draggedSlider = setting;
				slideTo(setting, x, click.x());
				return true;
			}

			int direction = click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT ? -1 : 1;
			int steps = (click.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0 ? 5 : 1;

			Object previousValue = setting.value();
			setting.shift(direction, steps);
			saveSettingsIfChanged(previousValue, setting.value());
			return true;
		}

		int actionRowTop = listTop + settings.size() * SettingsPanel.ROW_HEIGHT
				- Math.round(settingsScroll);
		if (settingsFeature instanceof HudRenderable
				&& click.x() >= x && click.x() < x + panelWidth
				&& clickY >= actionRowTop && clickY < actionRowTop + SettingsPanel.ROW_HEIGHT
				&& clickY < y + panelHeight) {
			client.setScreen(new HudLayoutScreen(this, settingsFeature, host.features()));
			return true;
		}

		int keybindTop = actionRowTop
				+ (settingsFeature instanceof HudRenderable ? SettingsPanel.ROW_HEIGHT : 0);
		if (click.x() >= x && click.x() < x + panelWidth
				&& clickY >= keybindTop && clickY < keybindTop + SettingsPanel.ROW_HEIGHT) {
			if (keyBindManager.hasFeatureBinding(settingsFeature)) {
				listeningForKey = settingsFeature;
			}
			return true;
		}

		return true;
	}

	/**
	 * Puts the knob of a slider where the cursor is.
	 *
	 * @param setting the setting the slider belongs to
	 * @param x       the left edge of the panel, in scaled GUI pixels
	 * @param mouseX  the horizontal position of the cursor, in scaled GUI pixels
	 */
	private void slideTo(ConfigValue<?> setting, int x, double mouseX) {
		if (setting.slideTo(SettingsPanel.sliderFraction(x, mouseX, settingsOwner.width()))) {
			saveSettings();
		}
	}

	/**
	 * Opens the settings of a feature.
	 *
	 * @param feature the feature whose settings are shown
	 */
	private void openSettings(Feature feature, PanelBox sourceBox) {
		PanelBox owner = sourceBox == searchBox ? categoryBoxes.get(feature.category()) : sourceBox;
		if (owner == null) {
			return;
		}
		if (settingsFeature == feature && settingsOwner == owner) {
			closeSettings();
			return;
		}

		listeningForKey = null;
		dropdownSetting = null;
		cancelTextEdit();
		settingsFeature = feature;
		settingsOwner = owner;
		settingsScroll = 0.0F;
		settingsAlpha.set(0.0F);
		settingsAlpha.target(1.0F);

		if (sourceBox == searchBox) {
			searchOpen = false;
			queryFocused = false;
			searchBox.state().close();
			int index = owner.features().indexOf(feature);
			if (index >= 0) {
				owner.state().scrollTo(Math.max(0.0F,
						index * GuiTheme.ROW_HEIGHT - GuiTheme.MAX_BODY_HEIGHT / 2.0F));
			}
		}
		layout();
	}

	/**
	 * Closes the settings of a feature. The panel fades away first and is taken down afterwards.
	 */
	private void closeSettings() {
		listeningForKey = null;
		dropdownSetting = null;
		settingsScroll = 0.0F;
		cancelTextEdit();
		settingsAlpha.target(0.0F);
	}

	private float maxSettingsScroll() {
		if (settingsFeature == null || settingsOwner == null) {
			return 0.0F;
		}
		int fullHeight = SettingsPanel.inlineHeight(settingsFeature, settingsFeature.visibleSettingValues().size());
		return Math.max(0, fullHeight - inlineSettingsVisibleHeight(settingsOwner));
	}

	private float settingToggleAmount(ConfigValue<?> setting) {
		boolean enabled = Boolean.TRUE.equals(setting.value());
		Tween animation = settingToggleAnimations.computeIfAbsent(setting,
				value -> new Tween(enabled ? 1.0F : 0.0F));
		return animation.value();
	}

	private void commitTextEdit() {
		if (editingSetting != null) {
			Object previousValue = editingSetting.value();
			editingSetting.setText(editingText.toString());
			saveSettingsIfChanged(previousValue, editingSetting.value());
		}
		cancelTextEdit();
	}

	private void saveSettingsIfChanged(Object previousValue, Object value) {
		if (!Objects.equals(previousValue, value)) {
			saveSettings();
		}
	}

	private void saveSettings() {
		if (settingsFeature != null) {
			settingsFeature.saveSettings();
		}
	}

	private void cancelTextEdit() {
		editingSetting = null;
		editingText.setLength(0);
	}

	private void deleteBeforeCursor() {
		if (queryCursor <= 0) {
			return;
		}

		query.deleteCharAt(queryCursor - 1);
		queryCursor--;
		resultsDirty = true;
	}

	private void deleteAtCursor() {
		if (queryCursor >= query.length()) {
			return;
		}

		query.deleteCharAt(queryCursor);
		resultsDirty = true;
	}

	private void paste() {
		String clipboard = client.keyboard.getClipboard();

		if (clipboard == null || clipboard.isEmpty()) {
			return;
		}

		query.insert(queryCursor, clipboard);
		queryCursor += clipboard.length();
		resultsDirty = true;
	}

	private static int clamp(int value, int minimum, int maximum) {
		return Math.max(minimum, Math.min(value, maximum));
	}

	private static float clamp(float value, float minimum, float maximum) {
		return Math.max(minimum, Math.min(value, maximum));
	}
}
