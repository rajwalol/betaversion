package com.birowo.client.features.misc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.platform.render.HudRenderable;

/**
 * Draws a visual-only fake server scoreboard.
 */
public final class FakeStatsFeature extends Feature implements HudRenderable {
	private static final int CARD_WIDTH = 75;
	private static final int CARD_HEIGHT = 58;
	private static final int DARK_BORDER = 0x66000000;
	private static final int LIGHT_BORDER = 0x33000000;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREEN = 0xFF00FF00;
	private static final Identifier SHARDS_ICON = Identifier.of("birowo", "textures/gui/fake_stats_shards.png");
	private static final Identifier KILLS_ICON = Identifier.of("birowo", "textures/gui/fake_stats_kills.png");
	private static final Identifier DEATHS_ICON = Identifier.of("birowo", "textures/gui/fake_stats_deaths.png");
	private static final Identifier PLAYTIME_ICON = Identifier.of("birowo", "textures/gui/fake_stats_playtime.png");

	private final ConfigValue<String> playerName = setting(ConfigValues.ofString("name", "raccoonwater"));
	private final ConfigValue<String> money = setting(ConfigValues.ofString("money", "784m"));
	private final ConfigValue<String> shards = setting(ConfigValues.ofString("shards", "88"));
	private final ConfigValue<String> kills = setting(ConfigValues.ofString("kills", "2"));
	private final ConfigValue<String> deaths = setting(ConfigValues.ofString("deaths", "15"));
	private final ConfigValue<String> playtime = setting(ConfigValues.ofString("playtime", "1d 26m"));

	public FakeStatsFeature() {
		super("fake-stats", "Fake Stats", "Shows a visual-only fake server scoreboard.",
				FeatureCategory.MISC);
	}

	@Override
	public boolean usesFeatureLayoutOffset() {
		return false;
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		int x = context.getScaledWindowWidth() - CARD_WIDTH - 1;
		int y = context.getScaledWindowHeight() / 2 - CARD_HEIGHT - 1;

		context.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, DARK_BORDER);
		context.fill(x, y, x + CARD_WIDTH, y + 1, LIGHT_BORDER);
		context.fill(x, y + 9, x + CARD_WIDTH, y + 30, LIGHT_BORDER);
		context.fill(x, y, x + 1, y + 10, LIGHT_BORDER);
		context.fill(x + 56, y, x + CARD_WIDTH, y + CARD_HEIGHT, LIGHT_BORDER);

		drawText(context, client, playerName.value(), x + 1, y + 2, WHITE, CARD_WIDTH - 2);
		drawMoneyRow(context, client, x, y + 12);
		drawIconRow(context, client, shards.value(), x, y + 21, SHARDS_ICON, 8, 5, 16, 13);
		drawIconRow(context, client, kills.value(), x, y + 30, KILLS_ICON, 9, 8, 17, 15);
		drawIconRow(context, client, deaths.value(), x, y + 39, DEATHS_ICON, 8, 7, 15, 14);
		drawIconRow(context, client, playtime.value(), x, y + 48, PLAYTIME_ICON, 8, 9, 15, 17);
	}

	private void drawMoneyRow(DrawContext context, MinecraftClient client, int x, int y) {
		context.drawText(client.textRenderer, Text.literal("$"), x + 4, y, GREEN, false);
		drawText(context, client, money.value(), x + 16, y, GREEN, CARD_WIDTH - 17);
	}

	private void drawIconRow(DrawContext context, MinecraftClient client, String value, int x, int y,
			Identifier icon, int drawWidth, int drawHeight, int textureWidth, int textureHeight) {
		context.drawTexture(RenderPipelines.GUI_TEXTURED, icon,
				x + 4, y + 1, 0.0F, 0.0F, drawWidth, drawHeight,
				textureWidth, textureHeight, textureWidth, textureHeight);
		drawText(context, client, value, x + 16, y, WHITE, CARD_WIDTH - 17);
	}

	private static void drawText(DrawContext context, MinecraftClient client, String value,
			int x, int y, int color, int maxWidth) {
		String text = value == null || value.isBlank() ? " " : value;
		context.drawText(client.textRenderer,
				Text.literal(client.textRenderer.trimToWidth(text, maxWidth)),
				x, y, color, false);
	}
}
