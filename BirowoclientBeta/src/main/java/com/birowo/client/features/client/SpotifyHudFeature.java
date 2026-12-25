package com.birowo.client.features.client;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.platform.render.HudRenderable;
import com.birowo.client.platform.screen.GuiShapes;
import com.birowo.client.platform.spotify.SpotifyPlayback;
import com.birowo.client.platform.spotify.SpotifyPlaybackClient;
import com.birowo.client.platform.spotify.SpotifyLocalPlaybackClient;

/**
 * Shows the current Spotify track in a configurable, animated card.
 */
public final class SpotifyHudFeature extends Feature implements HudRenderable, AutoCloseable {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/SpotifyHud");
	private static final Identifier COVER_TEXTURE = Identifier.of("birowo", "spotify_album_art");
	private static final int CARD_HEIGHT = 62;
	private static final int COVER_SIZE = 40;
	private static final long HIDE_GRACE_PERIOD_MILLIS = 6_000L;
	private static final long TRACK_CHANGE_ANIMATION_MILLIS = 350L;
	private static final int MAX_ARTWORK_BYTES = 4 * 1024 * 1024;
	private static final int MAX_ARTWORK_DIMENSION = 2_048;
	private static final HttpClient ARTWORK_HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(8))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	private final ConfigValue<String> clientId = setting(ConfigValues.ofString("client_id", ""));
	private final ConfigValue<Integer> xPosition = setting(ConfigValues.ofInt("x_position", 0, 0, 100));
	private final ConfigValue<Integer> yPosition = setting(ConfigValues.ofInt("y_position", 100, 0, 100));
	private final ConfigValue<Integer> margin = setting(ConfigValues.ofInt("margin", 12, 0, 64));
	private final ConfigValue<Double> scale = setting(ConfigValues.ofDouble("scale", 1.0D, 0.5D, 1.75D, 0.05D));
	private final ConfigValue<Integer> width = setting(ConfigValues.ofInt("width", 195, 165, 280));
	private final ConfigValue<Integer> backgroundOpacity = setting(ConfigValues.ofInt("background_opacity", 215, 40, 255));
	private final ConfigValue<Integer> accentColor = setting(ConfigValues.ofColor("accent_color", 0xFF1DB954));
	private final ConfigValue<Boolean> showArt = setting(ConfigValues.ofBoolean("album_art", true));
	private final ConfigValue<Boolean> showProgress = setting(ConfigValues.ofBoolean("progress_bar", true));
	private final ConfigValue<Boolean> showWhenPaused = setting(ConfigValues.ofBoolean("show_when_paused", true));
	private final ConfigValue<Boolean> apiFallback = setting(ConfigValues.ofBoolean("spotify_api_fallback", false));
	private final SpotifyPlaybackClient spotify;
	private final SpotifyLocalPlaybackClient localSpotify = new SpotifyLocalPlaybackClient();
	private final ExecutorService artworkExecutor = Executors.newSingleThreadExecutor(task -> {
		Thread thread = new Thread(task, "Birowo Spotify artwork");
		thread.setDaemon(true);
		return thread;
	});

	private volatile String requestedArtworkKey = "";
	private volatile String installedArtworkKey = "";
	private volatile boolean closed;
	private volatile long lastArtworkRequestAtMillis;
	private long enabledAtMillis;
	private long trackChangedAtMillis;
	private long lastProgressFrameNanos;
	private double smoothedProgressMillis = -1.0D;
	private String currentTrackKey = "";
	private boolean apiPolling;

	public SpotifyHudFeature(Path tokenFile) {
		super("spotify-hud", "Spotify HUD", "Shows the current Spotify song in an animated card.",
				FeatureCategory.CLIENT);
		spotify = new SpotifyPlaybackClient(tokenFile, clientId::value);
	}

	@Override
	protected void onEnable() {
		enabledAtMillis = System.currentTimeMillis();
		localSpotify.startPolling();
		syncApiPolling();
	}

	@Override
	protected void onDisable() {
		localSpotify.stopPolling();
		spotify.stopPolling();
		apiPolling = false;
	}

	@Override
	public void onTick() {
		syncApiPolling();
	}

	public SpotifyPlaybackClient.ConnectResult connect()
			throws IOException, GeneralSecurityException {
		SpotifyPlaybackClient.ConnectResult result = spotify.connect();
		apiFallback.set(true);
		saveSettings();
		syncApiPolling();
		return result;
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		SpotifyPlayback playback = localSpotify.playback();
		if (playback == null && apiFallback.value()) {
			playback = spotify.playback();
		}
		if (playback != null && showArt.value()) {
			requestArtwork(playback);
		}

		boolean visiblePlayback = playback != null && (playback.playing() || showWhenPaused.value());
		if (!visiblePlayback) {
			if (System.currentTimeMillis() - enabledAtMillis > HIDE_GRACE_PERIOD_MILLIS) {
				return;
			}
			playback = null;
		}

		int cardWidth = Math.max(165, Math.min(280, width.value()));
		float cardScale = (float) Math.max(0.5D, Math.min(1.75D, scale.value()));
		int screenWidth = context.getScaledWindowWidth();
		int screenHeight = context.getScaledWindowHeight();
		int edge = Math.max(0, Math.min(64, margin.value()));
		float scaledWidth = cardWidth * cardScale;
		float scaledHeight = CARD_HEIGHT * cardScale;
		float x = edge + (screenWidth - scaledWidth - edge * 2.0F)
				* (Math.max(0, Math.min(100, xPosition.value())) / 100.0F);
		float y = edge + (screenHeight - scaledHeight - edge * 2.0F)
				* (Math.max(0, Math.min(100, yPosition.value())) / 100.0F);

		String trackKey = playback == null ? "ready"
				: playback.title() + '\u0000' + playback.artist() + '\u0000' + playback.album();
		long now = System.currentTimeMillis();
		if (!trackKey.equals(currentTrackKey)) {
			currentTrackKey = trackKey;
			trackChangedAtMillis = now;
			smoothedProgressMillis = -1.0D;
			lastProgressFrameNanos = 0L;
		}
		float animation = Math.min(1.0F, Math.max(0.0F,
				(now - trackChangedAtMillis) / (float) TRACK_CHANGE_ANIMATION_MILLIS));
		float eased = animation * animation * (3.0F - 2.0F * animation);

		var matrices = context.getMatrices();
		matrices.pushMatrix();
		matrices.translate(x, y + (1.0F - eased) * 4.0F * cardScale);
		matrices.scale(cardScale, cardScale);
		drawCard(context, client, playback, cardWidth, animation, now);
		matrices.popMatrix();
	}

	@Override
	public void close() {
		closed = true;
		localSpotify.close();
		spotify.close();
		artworkExecutor.shutdownNow();
	}

	private void syncApiPolling() {
		if (!enabled()) {
			spotify.stopPolling();
			apiPolling = false;
			return;
		}
		if (apiFallback.value() && !apiPolling) {
			spotify.startPolling();
			apiPolling = true;
		} else if (!apiFallback.value() && apiPolling) {
			spotify.stopPolling();
			apiPolling = false;
		}
	}

	private void drawCard(DrawContext context, MinecraftClient client, SpotifyPlayback playback,
			int cardWidth, float animation, long now) {
		int opacity = Math.max(0, Math.min(255, backgroundOpacity.value()));
		int accent = 0xFF000000 | accentColor.value() & 0x00FFFFFF;
		int fadedAccent = withAlpha(accent, animation);

		GuiShapes.softGlow(context, -3, -3, cardWidth + 6, CARD_HEIGHT + 6, 11,
				withAlpha(accent, 0.28F * animation), 3);
		GuiShapes.softShadow(context, 0, 0, cardWidth, CARD_HEIGHT, 9, 0xC8000000, 3, 3);
		GuiShapes.fillRoundedGradient(context, 0, 0, cardWidth, CARD_HEIGHT, 9,
				withAlpha(0xFF1B2432, opacity / 255.0F), withAlpha(0xFF0D131D, opacity / 255.0F));
		GuiShapes.strokeRounded(context, 0, 0, cardWidth, CARD_HEIGHT, 9, withAlpha(accent, 0.34F * animation));

		int coverX = 9;
		int coverY = 11;
		if (playback != null && showArt.value() && !artworkKey(playback).isEmpty()
				&& artworkKey(playback).equals(installedArtworkKey)) {
			GuiShapes.fillRounded(context, coverX - 1, coverY - 1, COVER_SIZE + 2, COVER_SIZE + 2,
					5, withAlpha(accent, 0.7F * animation));
			context.drawTexture(RenderPipelines.GUI_TEXTURED, COVER_TEXTURE,
					coverX, coverY, 0.0F, 0.0F, COVER_SIZE, COVER_SIZE, COVER_SIZE, COVER_SIZE);
		} else {
			GuiShapes.fillRoundedGradient(context, coverX, coverY, COVER_SIZE, COVER_SIZE, 5,
					withAlpha(accent, 0.7F), 0xFF172331);
			GuiShapes.fillCircle(context, coverX + COVER_SIZE / 2, coverY + COVER_SIZE / 2,
					11, withAlpha(0xFF07120C, 0.75F));
			context.drawTextWithShadow(client.textRenderer, Text.literal("♪"),
					coverX + 14, coverY + 13, withAlpha(0xFFFFFFFF, animation));
		}

		int labelColor = withAlpha(0xFFCBD4E0, animation);
		boolean playing = playback == null || playback.playing();
		String status = playback == null ? "SPOTIFY HUD" : playing ? "NOW PLAYING" : "PAUSED";
		context.drawTextWithShadow(client.textRenderer, Text.literal(status), 58, 8, labelColor);
		drawEqualizer(context, cardWidth - 37, 8, accent, playing, now, animation);

		String title = playback == null ? "Spotify HUD is ready" : playback.title();
		String artist = playback == null
				? apiFallback.value() ? spotify.status() : localSpotify.status()
				: playback.artist();
		context.drawTextWithShadow(client.textRenderer,
				Text.literal(client.textRenderer.trimToWidth(title, cardWidth - 70)),
				58, 19, withAlpha(0xFFF2F5FA, animation));
		context.drawTextWithShadow(client.textRenderer,
				Text.literal(client.textRenderer.trimToWidth(artist, cardWidth - 70)),
				58, 31, withAlpha(0xFFADB8C7, animation));

		GuiShapes.fillCircle(context, cardWidth - 17, 44, 8, fadedAccent);
		context.drawTextWithShadow(client.textRenderer, Text.literal("S"),
				cardWidth - 20, 39, withAlpha(0xFF07120C, animation));
		context.drawTextWithShadow(client.textRenderer, Text.literal("Spotify"),
				58, 42, withAlpha(0xFFDCE4ED, animation));
		int checkX = 58 + client.textRenderer.getWidth("Spotify") + 3;
		GuiShapes.drawLine(context, checkX, 47, checkX + 2, 49, 1, withAlpha(accent, animation));
		GuiShapes.drawLine(context, checkX + 2, 49, checkX + 6, 44, 1, withAlpha(accent, animation));

		if (showProgress.value() && playback != null && playback.durationMillis() > 0L) {
			drawProgress(context, client, playback, cardWidth, animation, now, accent);
		} else if (playback == null) {
			context.drawTextWithShadow(client.textRenderer, Text.literal("Play a song in Spotify"),
					58, 51, withAlpha(0xFF8794A5, animation));
		}
	}

	private void drawProgress(DrawContext context, MinecraftClient client, SpotifyPlayback playback,
			int cardWidth, float animation, long now, int accent) {
		long elapsed = playback.playing()
				? Math.max(0L, now - playback.receivedAtMillis())
				: 0L;
		long targetPosition = Math.min(playback.durationMillis(),
				Math.max(0L, playback.progressMillis() + elapsed));
		long frameNanos = System.nanoTime();
		double frameSeconds = lastProgressFrameNanos == 0L
				? 0.016D
				: Math.min(0.2D, Math.max(0.0D, (frameNanos - lastProgressFrameNanos) / 1.0E9D));
		if (smoothedProgressMillis < 0.0D
				|| Math.abs(targetPosition - smoothedProgressMillis) > 2_500.0D) {
			smoothedProgressMillis = targetPosition;
		} else {
			smoothedProgressMillis += (targetPosition - smoothedProgressMillis)
					* Math.min(1.0D, frameSeconds * 6.0D);
		}
		lastProgressFrameNanos = frameNanos;
		long position = (long) smoothedProgressMillis;
		float fraction = Math.min(1.0F, Math.max(0.0F, position / (float) playback.durationMillis()));
		int barX = 9;
		int barY = 51;
		int barWidth = cardWidth - 18;
		GuiShapes.fillRounded(context, barX, barY, barWidth, 3, 2, withAlpha(0xFF344052, animation));
		GuiShapes.fillRounded(context, barX, barY, Math.max(2, Math.round(barWidth * fraction)),
				3, 2, withAlpha(accent, animation));
		String elapsedText = formatTime(position);
		String remainingText = "-" + formatTime(Math.max(0L, playback.durationMillis() - position));
		context.drawTextWithShadow(client.textRenderer, Text.literal(elapsedText),
				barX, 55, withAlpha(0xFFADB8C7, animation));
		context.drawTextWithShadow(client.textRenderer, Text.literal(remainingText),
				cardWidth - 9 - client.textRenderer.getWidth(remainingText), 55,
				withAlpha(0xFFADB8C7, animation));
	}

	private void drawEqualizer(DrawContext context, int x, int y, int accent,
			boolean playing, long now, float animation) {
		for (int bar = 0; bar < 3; bar++) {
			int height = playing
					? 2 + Math.round(5.0F * (float) Math.abs(Math.sin(now / 170.0D + bar * 1.9D)))
					: 2;
			GuiShapes.fillRounded(context, x + bar * 5, y + 8 - height, 3, height, 1,
					withAlpha(accent, animation));
		}
	}

	private void requestArtwork(SpotifyPlayback playback) {
		byte[] artworkBytes = playback.artworkBytes();
		String key = artworkKey(playback);
		long now = System.currentTimeMillis();
		if (closed || key.isEmpty()
				|| key.equals(requestedArtworkKey) && now - lastArtworkRequestAtMillis < 3_000L) {
			return;
		}
		requestedArtworkKey = key;
		lastArtworkRequestAtMillis = now;
		if (artworkBytes.length > 0) {
			try {
				artworkExecutor.execute(() -> decodeArtwork(artworkBytes, key));
			} catch (RejectedExecutionException exception) {
				if (!closed) {
					throw exception;
				}
			}
			return;
		}

		URI uri;
		try {
			uri = URI.create(playback.artworkUrl());
		} catch (IllegalArgumentException exception) {
			LOGGER.debug("Spotify returned an invalid album-art URL");
			return;
		}
		if (!"https".equalsIgnoreCase(uri.getScheme()) || !"i.scdn.co".equalsIgnoreCase(uri.getHost())) {
			LOGGER.debug("Spotify returned an album-art URL outside its image host");
			return;
		}
		try {
			artworkExecutor.execute(() -> downloadArtwork(uri, key));
		} catch (RejectedExecutionException exception) {
			if (!closed) {
				throw exception;
			}
		}
	}

	private void downloadArtwork(URI uri, String key) {
		try {
			HttpRequest request = HttpRequest.newBuilder(uri)
					.timeout(Duration.ofSeconds(12))
					.GET()
					.build();
			HttpResponse<InputStream> response = ARTWORK_HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
			byte[] body;
			try (InputStream stream = response.body()) {
				if (response.statusCode() != 200) {
					LOGGER.debug("Spotify album art download returned HTTP {}", response.statusCode());
					return;
				}
				body = stream.readNBytes(MAX_ARTWORK_BYTES + 1);
			}
			if (body.length == 0 || body.length > MAX_ARTWORK_BYTES) {
				LOGGER.debug("Spotify album art exceeded the size limit");
				return;
			}

			decodeArtwork(body, key);
		} catch (IOException exception) {
			LOGGER.debug("Spotify album art could not be downloaded", exception);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			LOGGER.debug("Spotify album art download was interrupted");
		}
	}

	private void decodeArtwork(byte[] bytes, String key) {
		try {
			NativeImage image = NativeImage.read(bytes);
			if (image.getWidth() > MAX_ARTWORK_DIMENSION || image.getHeight() > MAX_ARTWORK_DIMENSION) {
				image.close();
				LOGGER.debug("Spotify album art exceeded the dimension limit");
				return;
			}
			MinecraftClient.getInstance().execute(() -> {
				if (closed || !key.equals(requestedArtworkKey)) {
					image.close();
					return;
				}
				MinecraftClient.getInstance().getTextureManager().registerTexture(COVER_TEXTURE,
						new NativeImageBackedTexture(() -> "Birowo Spotify album art", image));
				installedArtworkKey = key;
			});
		} catch (IOException exception) {
			LOGGER.debug("Spotify album art could not be decoded", exception);
		} catch (RejectedExecutionException exception) {
			if (!closed) {
				throw exception;
			}
		}
	}

	private static String artworkKey(SpotifyPlayback playback) {
		byte[] bytes = playback.artworkBytes();
		if (bytes.length > 0) {
			return "local:" + playback.title() + '\u0000' + playback.artist() + ':' + Arrays.hashCode(bytes);
		}
		String url = playback.artworkUrl();
		return url == null || url.isBlank() ? "" : "url:" + url;
	}

	private static int withAlpha(int color, float alpha) {
		int channel = Math.max(0, Math.min(255, Math.round((color >>> 24) * alpha)));
		return channel << 24 | color & 0x00FFFFFF;
	}

	private static String formatTime(long millis) {
		long seconds = Math.max(0L, millis / 1000L);
		return (seconds / 60L) + ":" + String.format("%02d", seconds % 60L);
	}
}
