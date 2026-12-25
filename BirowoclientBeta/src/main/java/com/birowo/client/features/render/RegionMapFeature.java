package com.birowo.client.features.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.platform.render.HudRenderable;
import com.birowo.client.platform.screen.GuiShapes;

/**
 * Displays the DonutSMP 9 by 9 region grid and the player's position within it.
 */
public final class RegionMapFeature extends Feature implements HudRenderable {
	private static final int GRID_SIZE = 9;
	private static final double REGION_SIZE = 50_000.0D;
	private static final double WORLD_OFFSET = 225_000.0D;
	private static final int[][] REGIONS = {
			{ 82, 5 }, { 100, 3 }, { 101, 3 }, { 102, 3 }, { 103, 2 }, { 104, 2 }, { 105, 2 }, { 106, 2 }, { 91, 2 },
			{ 83, 5 }, { 44, 3 }, { 75, 3 }, { 42, 3 }, { 41, 2 }, { 40, 2 }, { 39, 2 }, { 38, 2 }, { 92, 2 },
			{ 84, 5 }, { 45, 3 }, { 14, 3 }, { 13, 3 }, { 12, 2 }, { 11, 2 }, { 10, 2 }, { 37, 2 }, { 93, 2 },
			{ 85, 5 }, { 46, 5 }, { 74, 5 }, { 3, 3 }, { 2, 2 }, { 1, 2 }, { 25, 2 }, { 36, 2 }, { 94, 2 },
			{ 86, 4 }, { 47, 4 }, { 72, 4 }, { 71, 4 }, { 5, 2 }, { 4, 2 }, { 24, 2 }, { 35, 2 }, { 95, 2 },
			{ 87, 4 }, { 51, 1 }, { 17, 1 }, { 9, 0 }, { 8, 0 }, { 7, 0 }, { 23, 0 }, { 34, 0 }, { 96, 2 },
			{ 88, 4 }, { 54, 1 }, { 18, 1 }, { 61, 0 }, { 62, 0 }, { 21, 0 }, { 22, 0 }, { 33, 0 }, { 97, 0 },
			{ 89, 0 }, { 26, 1 }, { 27, 0 }, { 28, 0 }, { 29, 0 }, { 30, 0 }, { 59, 0 }, { 32, 0 }, { 98, 0 },
			{ 90, 0 }, { 107, 1 }, { 108, 1 }, { 109, 1 }, { 110, 1 }, { 111, 1 }, { 112, 1 }, { 113, 1 }, { 99, 0 }
	};
	private static final String[] REGION_NAMES = {
			"EU Central", "EU West", "NA East", "NA West", "Asia", "Oceania"
	};
	private static final int[] DEFAULT_COLORS = {
			0xFF5C9B72, 0xFF4F83C2, 0xFFC26B67, 0xFF9263B8, 0xFFD19B4C, 0xFF45A5A1
	};

	private final ConfigValue<Integer> xPosition = setting(ConfigValues.ofInt("x_position", 2, 0, 100));
	private final ConfigValue<Integer> yPosition = setting(ConfigValues.ofInt("y_position", 18, 0, 100));
	private final ConfigValue<Double> scale = setting(ConfigValues.ofDouble("scale", 1.0D, 0.5D, 1.35D, 0.05D));
	private final ConfigValue<Integer> cellSize = setting(ConfigValues.ofInt("cell_size", 16, 8, 24));
	private final ConfigValue<Boolean> showCoordinates = setting(ConfigValues.ofBoolean("show_coordinates", true));
	private final ConfigValue<Boolean> showRegionNumbers = setting(ConfigValues.ofBoolean("region_numbers", true));
	private final ConfigValue<Integer> backgroundOpacity = setting(
			ConfigValues.ofInt("background_opacity", 74, 25, 100));
	private final ConfigValue<Integer> euCentral = setting(ConfigValues.ofColor("eu_central", DEFAULT_COLORS[0]));
	private final ConfigValue<Integer> euWest = setting(ConfigValues.ofColor("eu_west", DEFAULT_COLORS[1]));
	private final ConfigValue<Integer> naEast = setting(ConfigValues.ofColor("na_east", DEFAULT_COLORS[2]));
	private final ConfigValue<Integer> naWest = setting(ConfigValues.ofColor("na_west", DEFAULT_COLORS[3]));
	private final ConfigValue<Integer> asia = setting(ConfigValues.ofColor("asia", DEFAULT_COLORS[4]));
	private final ConfigValue<Integer> oceania = setting(ConfigValues.ofColor("oceania", DEFAULT_COLORS[5]));
	public RegionMapFeature() {
		super("region-map", "Region Map", "Shows DonutSMP regions and your exact position.",
				FeatureCategory.RENDER);
		scale.format(value -> String.format("%.2f", value));
		backgroundOpacity.format(value -> value + "%");
		cellSize.format(value -> value + " px");
	}

	@Override
	public boolean usesFeatureLayoutOffset() {
		return false;
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}

		int cell = cellSize.value();
		int gridWidth = GRID_SIZE * cell;
		int panelWidth = gridWidth + 16;
		int panelHeight = gridWidth + 50 + (showCoordinates.value() ? 11 : 0);
		float uiScale = scale.value().floatValue();
		int width = context.getScaledWindowWidth();
		int height = context.getScaledWindowHeight();
		int x = Math.round(Math.max(0, width - Math.round(panelWidth * uiScale))
				* xPosition.value() / 100.0F);
		int y = Math.round(Math.max(0, height - Math.round(panelHeight * uiScale))
				* yPosition.value() / 100.0F);

		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y);
		context.getMatrices().scale(uiScale, uiScale);
		try {
			drawMap(context, client, cell, gridWidth, panelWidth, panelHeight);
		} finally {
			context.getMatrices().popMatrix();
		}
	}

	private void drawMap(DrawContext context, MinecraftClient client, int cell, int gridWidth,
			int panelWidth, int panelHeight) {
		int panel = 0xFF111722;
		int opacity = Math.round(backgroundOpacity.value() * 2.2F);
		GuiShapes.fillRounded(context, 0, 0, panelWidth, panelHeight, 7, panel);
		GuiShapes.fillRounded(context, 1, 1, panelWidth - 2, panelHeight - 2, 6,
				opacity << 24 | 0x00151C28);
		GuiShapes.fillRounded(context, 4, 20, gridWidth + 8, gridWidth + 8, 4, 0xFF090E16);
		context.fill(7, 18, panelWidth - 7, 19, GuiTheme.ACCENT);
		context.drawTextWithShadow(client.textRenderer, "REGION MAP", 8, 6, 0xFFF0F4FA);

		int regionX = regionCoordinate(client.player.getX());
		int regionZ = regionCoordinate(client.player.getZ());
		boolean inBounds = regionX >= 0 && regionX < GRID_SIZE && regionZ >= 0 && regionZ < GRID_SIZE;
		int currentIndex = inBounds ? regionZ * GRID_SIZE + regionX : -1;
		String currentRegion = currentIndex >= 0 ? "#" + REGIONS[currentIndex][0] : "OUT";
		int chipWidth = client.textRenderer.getWidth(currentRegion) + 10;
		GuiShapes.fillRounded(context, panelWidth - chipWidth - 6, 4, chipWidth, 13, 5,
				0x55000000 | GuiTheme.ACCENT & 0x00FFFFFF);
		context.drawTextWithShadow(client.textRenderer, currentRegion,
				panelWidth - chipWidth + 0, 7, GuiTheme.ACCENT_BRIGHT);

		for (int row = 0; row < GRID_SIZE; row++) {
			for (int column = 0; column < GRID_SIZE; column++) {
				int index = row * GRID_SIZE + column;
				int left = 8 + column * cell;
				int top = 22 + row * cell;
				int regionType = REGIONS[index][1];
				int argb = configuredColor(regionType);
				context.fill(left, top, left + cell - 1, top + cell - 1, withAlpha(argb, 80));
				context.fill(left + 1, top + 1, left + cell - 2, top + cell - 2, 0x77131A24);
				if (showRegionNumbers.value()) {
					String number = Integer.toString(REGIONS[index][0]);
					int textX = left + (cell - client.textRenderer.getWidth(number)) / 2;
					int textY = top + Math.max(0, (cell - 8) / 2);
					context.drawText(client.textRenderer, number, textX, textY,
							index == currentIndex ? 0xFFFFFFFF : 0xFFCCD3DE, false);
				}
				if (index == currentIndex) {
					context.fill(left, top, left + cell - 1, top + 1, GuiTheme.ACCENT);
					context.fill(left, top + cell - 2, left + cell - 1, top + cell - 1, GuiTheme.ACCENT);
					context.fill(left, top, left + 1, top + cell - 1, GuiTheme.ACCENT);
					context.fill(left + cell - 2, top, left + cell - 1, top + cell - 1, GuiTheme.ACCENT);
				}
			}
		}

		if (inBounds) {
			double localX = regionCoordinateExact(client.player.getX());
			double localZ = regionCoordinateExact(client.player.getZ());
			int markerX = 8 + regionX * cell + (int) Math.round((localX - Math.floor(localX)) * (cell - 1));
			int markerY = 22 + regionZ * cell + (int) Math.round((localZ - Math.floor(localZ)) * (cell - 1));
			GuiShapes.fillCircle(context, markerX, markerY, 2, 0xFFFFFFFF);
			GuiShapes.fillCircle(context, markerX, markerY, 1, GuiTheme.ACCENT);
		}

		int footerY = 24 + gridWidth;
		if (showCoordinates.value()) {
			context.drawTextWithShadow(client.textRenderer,
					"X " + (int) Math.floor(client.player.getX()) + "   Z "
							+ (int) Math.floor(client.player.getZ()),
					8, footerY, 0xFFCFD6E0);
			footerY += 11;
		}
		String label = currentIndex >= 0 ? REGION_NAMES[REGIONS[currentIndex][1]] : "OUTSIDE MAP";
		int labelX = (panelWidth - client.textRenderer.getWidth(label)) / 2;
		context.drawTextWithShadow(client.textRenderer, label, labelX, footerY, GuiTheme.ACCENT_BRIGHT);
	}

	private static int withAlpha(int color, int alpha) {
		return Math.min(255, Math.max(0, alpha)) << 24 | color & 0x00FFFFFF;
	}

	static int regionNumberAt(double x, double z) {
		int regionX = regionCoordinate(x);
		int regionZ = regionCoordinate(z);
		return regionX < 0 || regionX >= GRID_SIZE || regionZ < 0 || regionZ >= GRID_SIZE
				? -1 : REGIONS[regionZ * GRID_SIZE + regionX][0];
	}

	private int configuredColor(int regionType) {
		ConfigValue<Integer> color = switch (regionType) {
			case 0 -> euCentral;
			case 1 -> euWest;
			case 2 -> naEast;
			case 3 -> naWest;
			case 4 -> asia;
			default -> oceania;
		};
		return color.value() | 0xFF000000;
	}

	private static int regionCoordinate(double coordinate) {
		return (int) Math.floor(regionCoordinateExact(coordinate));
	}

	private static double regionCoordinateExact(double coordinate) {
		return (coordinate + WORLD_OFFSET) / REGION_SIZE;
	}
}
