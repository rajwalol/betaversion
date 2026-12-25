package com.birowo.client.platform.spotify;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Connects to Spotify using PKCE and reads the current playback on a background thread.
 */
public final class SpotifyPlaybackClient implements AutoCloseable {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/Spotify");
	private static final URI REDIRECT_URI = URI.create("http://127.0.0.1:8888/callback");
	private static final String AUTHORIZE_ENDPOINT = "https://accounts.spotify.com/authorize";
	private static final String TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token";
	private static final String PLAYBACK_ENDPOINT = "https://api.spotify.com/v1/me/player/currently-playing";
	private static final long POLL_INTERVAL_SECONDS = 15L;
	private static final Gson JSON = new Gson();

	private final Path tokenFile;
	private final Supplier<String> clientId;
	private final HttpClient http = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(8))
			.build();
	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(task -> {
		Thread thread = new Thread(task, "Birowo Spotify");
		thread.setDaemon(true);
		return thread;
	});

	private volatile Token token;
	private volatile SpotifyPlayback playback;
	private volatile String status = "NOT CONNECTED";
	private volatile HttpServer authorizationServer;
	private volatile ScheduledFuture<?> pollTask;
	private volatile long nextPollAtMillis;

	public SpotifyPlaybackClient(Path tokenFile, Supplier<String> clientId) {
		this.tokenFile = Objects.requireNonNull(tokenFile, "tokenFile");
		this.clientId = Objects.requireNonNull(clientId, "clientId");
		loadToken();
	}

	public String status() {
		return status;
	}

	public SpotifyPlayback playback() {
		return playback;
	}

	public synchronized void startPolling() {
		if (pollTask == null || pollTask.isCancelled()) {
			pollTask = executor.scheduleWithFixedDelay(this::poll, 0L,
					POLL_INTERVAL_SECONDS, TimeUnit.SECONDS);
		}
	}

	public synchronized void stopPolling() {
		if (pollTask != null) {
			pollTask.cancel(false);
			pollTask = null;
		}
	}

	/**
	 * Starts the local PKCE authorization flow. The configured Spotify app must allow the fixed
	 * loopback redirect URI shown in the setup instructions.
	 */
	public synchronized ConnectResult connect() throws IOException, GeneralSecurityException {
		String id = clientId.get().trim();
		if (id.isEmpty()) {
			throw new IllegalStateException("Set the Spotify Client ID in Spotify HUD settings first.");
		}
		if (authorizationServer != null) {
			throw new IllegalStateException("Spotify authorization is already waiting for approval.");
		}

		String verifier = createCodeVerifier();
		String state = randomUrlToken(32);
		String challenge = createCodeChallenge(verifier);
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8888), 0);
		server.createContext("/callback", exchange -> handleCallback(exchange, id, state, verifier, server));
		authorizationServer = server;

		try {
			server.start();
		} catch (RuntimeException exception) {
			authorizationServer = null;
			server.stop(0);
			throw exception;
		}

		URI authorizationUri = URI.create(AUTHORIZE_ENDPOINT
				+ "?client_id=" + encode(id)
				+ "&response_type=code"
				+ "&redirect_uri=" + encode(REDIRECT_URI.toString())
				+ "&scope=" + encode("user-read-currently-playing")
				+ "&state=" + encode(state)
				+ "&code_challenge_method=S256"
				+ "&code_challenge=" + encode(challenge));
		status = "WAITING FOR SPOTIFY APPROVAL";

		boolean browserOpened = false;
		try {
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(authorizationUri);
				browserOpened = true;
			}
		} catch (IOException | UnsupportedOperationException exception) {
			LOGGER.warn("Could not open the Spotify authorization page automatically", exception);
		}

		return new ConnectResult(authorizationUri, browserOpened);
	}

	@Override
	public synchronized void close() {
		stopPolling();
		if (authorizationServer != null) {
			authorizationServer.stop(0);
			authorizationServer = null;
		}
		executor.shutdownNow();
	}

	static String createCodeVerifier() {
		return randomUrlToken(64);
	}

	static String createCodeChallenge(String verifier) throws GeneralSecurityException {
		byte[] digest = MessageDigest.getInstance("SHA-256")
				.digest(verifier.getBytes(StandardCharsets.US_ASCII));
		return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
	}

	static SpotifyPlayback parsePlayback(String body) {
		JsonObject root = JsonParser.parseString(body).getAsJsonObject();
		JsonElement itemElement = root.get("item");
		if (itemElement == null || !itemElement.isJsonObject()) {
			return null;
		}

		JsonObject item = itemElement.getAsJsonObject();
		String type = stringValue(item, "type", "track");
		String title = stringValue(item, "name", "Unknown title");
		String artist = type.equals("episode")
				? nestedString(item, "show", "name", "Unknown show")
				: artistNames(item.getAsJsonArray("artists"));
		JsonObject album = nestedObject(item, "album");
		String albumName = album == null ? "" : stringValue(album, "name", "");
		String artworkUrl = firstImageUrl(album == null ? item.getAsJsonArray("images")
				: album.getAsJsonArray("images"));
		long duration = longValue(item, "duration_ms", 0L);
		long progress = longValue(root, "progress_ms", 0L);
		boolean playing = root.has("is_playing") && root.get("is_playing").getAsBoolean();
		return new SpotifyPlayback(title, artist, albumName, artworkUrl, duration, progress,
				playing, System.currentTimeMillis(), new byte[0]);
	}

	private void handleCallback(HttpExchange exchange, String id, String expectedState,
			String verifier, HttpServer server) throws IOException {
		Map<String, String> parameters;
		try {
			parameters = parseQuery(exchange.getRequestURI().getRawQuery());
		} catch (IllegalArgumentException exception) {
			sendCallback(exchange, 400, "Spotify returned an invalid authorization response.");
			status = "INVALID SPOTIFY RESPONSE";
			return;
		}

		if (!expectedState.equals(parameters.get("state"))) {
			sendCallback(exchange, 400, "Authorization state did not match. Return to Minecraft and reconnect.");
			status = "SPOTIFY STATE CHECK FAILED";
			stopAuthorizationServer(server);
			return;
		}

		String code = parameters.get("code");
		if (code == null || code.isBlank()) {
			sendCallback(exchange, 400, "Spotify authorization was cancelled. Return to Minecraft to retry.");
			status = "SPOTIFY AUTHORIZATION CANCELLED";
			stopAuthorizationServer(server);
			return;
		}

		sendCallback(exchange, 200, "Spotify connected. You can return to Minecraft.");
		status = "CONNECTING TO SPOTIFY";
		stopAuthorizationServer(server);
		executor.execute(() -> exchangeAuthorizationCode(code, id, verifier));
	}

	private void exchangeAuthorizationCode(String code, String id, String verifier) {
		try {
			String form = "grant_type=authorization_code"
					+ "&code=" + encode(code)
					+ "&redirect_uri=" + encode(REDIRECT_URI.toString())
					+ "&client_id=" + encode(id)
					+ "&code_verifier=" + encode(verifier);
			Token response = requestToken(form, null);
			if (response.refreshToken().isBlank()) {
				throw new IOException("Spotify did not return a refresh token.");
			}
			token = response;
			saveToken(response);
			status = "CONNECTED TO SPOTIFY";
			nextPollAtMillis = 0L;
		} catch (IOException exception) {
			status = "SPOTIFY CONNECTION FAILED";
			LOGGER.warn("Spotify authorization could not be completed: {}", exception.getMessage());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			status = "SPOTIFY CONNECTION INTERRUPTED";
			LOGGER.warn("Spotify authorization was interrupted");
		} catch (RuntimeException exception) {
			status = "SPOTIFY CONNECTION FAILED";
			LOGGER.error("Spotify returned an invalid authorization response", exception);
		}
	}

	private void poll() {
		if (System.currentTimeMillis() < nextPollAtMillis) {
			return;
		}

		Token current = token;
		if (current == null) {
			status = clientId.get().isBlank() ? "SET SPOTIFY CLIENT ID" : "RUN .birowo spotify connect";
			playback = null;
			return;
		}

		try {
			if (current.expiresAtMillis() <= System.currentTimeMillis()) {
				current = refreshToken(current);
			}

			HttpResponse<String> response = requestPlayback(current);
			if (response.statusCode() == 401) {
				current = refreshToken(current);
				response = requestPlayback(current);
			}
			handlePlaybackResponse(response);
		} catch (SpotifyAuthorizationException exception) {
			clearToken();
			status = "RECONNECT WITH .birowo spotify connect";
			LOGGER.warn("Spotify authorization expired or was revoked");
		} catch (IOException exception) {
			status = "SPOTIFY NETWORK ERROR";
			LOGGER.warn("Spotify playback request failed: {}", exception.getMessage());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			status = "SPOTIFY REQUEST INTERRUPTED";
			LOGGER.warn("Spotify playback request was interrupted");
		} catch (RuntimeException exception) {
			status = "SPOTIFY DATA ERROR";
			LOGGER.error("Spotify playback response could not be read", exception);
		}
	}

	private Token refreshToken(Token current) throws IOException, InterruptedException {
		String form = "grant_type=refresh_token"
				+ "&refresh_token=" + encode(current.refreshToken())
				+ "&client_id=" + encode(clientId.get().trim());
		Token response = requestToken(form, current.refreshToken());
		token = response;
		saveToken(response);
		return response;
	}

	private Token requestToken(String form, String previousRefreshToken)
			throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(TOKEN_ENDPOINT))
				.timeout(Duration.ofSeconds(12))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(form))
				.build();
		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() == 400 || response.statusCode() == 401) {
			throw new SpotifyAuthorizationException("Spotify rejected the authorization token.");
		}
		if (response.statusCode() != 200) {
			throw new IOException("Spotify token endpoint returned HTTP " + response.statusCode());
		}

		JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
		String accessToken = stringValue(body, "access_token", "");
		String refreshToken = stringValue(body, "refresh_token",
				previousRefreshToken == null ? "" : previousRefreshToken);
		long expiresIn = longValue(body, "expires_in", 0L);
		if (accessToken.isBlank() || expiresIn <= 0L) {
			throw new IOException("Spotify token response was incomplete.");
		}
		return new Token(accessToken, refreshToken,
				System.currentTimeMillis() + Math.max(0L, expiresIn - 60L) * 1000L);
	}

	private HttpResponse<String> requestPlayback(Token current) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(PLAYBACK_ENDPOINT))
				.timeout(Duration.ofSeconds(12))
				.header("Authorization", "Bearer " + current.accessToken())
				.GET()
				.build();
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

	private void handlePlaybackResponse(HttpResponse<String> response) throws IOException {
		if (response.statusCode() == 204) {
			playback = null;
			status = "NOTHING PLAYING";
			return;
		}
		if (response.statusCode() == 429) {
			long retryAfter = response.headers().firstValue("Retry-After")
					.map(value -> parsePositiveLong(value, POLL_INTERVAL_SECONDS))
					.orElse(POLL_INTERVAL_SECONDS);
			nextPollAtMillis = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(retryAfter);
			status = "SPOTIFY RATE LIMITED";
			return;
		}
		if (response.statusCode() != 200) {
			if (response.statusCode() == 401) {
				clearToken();
				status = "RECONNECT WITH .birowo spotify connect";
			} else if (response.statusCode() == 403) {
				status = "SPOTIFY PERMISSION DENIED";
			} else {
				status = "SPOTIFY HTTP " + response.statusCode();
			}
			LOGGER.warn("Spotify playback endpoint returned HTTP {}", response.statusCode());
			return;
		}

		playback = parsePlayback(response.body());
		status = playback == null ? "NOTHING PLAYING" : "CONNECTED TO SPOTIFY";
	}

	private void loadToken() {
		if (!Files.isRegularFile(tokenFile)) {
			return;
		}
		try {
			JsonObject stored = JsonParser.parseString(Files.readString(tokenFile)).getAsJsonObject();
			String access = stringValue(stored, "access_token", "");
			String refresh = stringValue(stored, "refresh_token", "");
			long expires = longValue(stored, "expires_at", 0L);
			if (access.isBlank() || refresh.isBlank() || expires <= 0L) {
				throw new IOException("Spotify token file is incomplete.");
			}
			token = new Token(access, refresh, expires);
		} catch (IOException | JsonParseException | IllegalStateException exception) {
			status = "SPOTIFY TOKEN FILE ERROR";
			LOGGER.warn("Spotify token file {} could not be read", tokenFile, exception);
		}
	}

	private void saveToken(Token value) throws IOException {
		Path parent = tokenFile.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}

		JsonObject stored = new JsonObject();
		stored.addProperty("access_token", value.accessToken());
		stored.addProperty("refresh_token", value.refreshToken());
		stored.addProperty("expires_at", value.expiresAtMillis());
		Path temporary = tokenFile.resolveSibling(tokenFile.getFileName() + ".tmp");
		Files.writeString(temporary, JSON.toJson(stored), StandardCharsets.UTF_8);
		try {
			Files.setPosixFilePermissions(temporary, PosixFilePermissions.fromString("rw-------"));
		} catch (UnsupportedOperationException ignored) {
			// Windows uses the config directory's inherited user permissions.
		}
		try {
			Files.move(temporary, tokenFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException exception) {
			Files.move(temporary, tokenFile, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private void stopAuthorizationServer(HttpServer server) {
		server.stop(0);
		if (authorizationServer == server) {
			authorizationServer = null;
		}
	}

	private void clearToken() {
		token = null;
		playback = null;
		try {
			Files.deleteIfExists(tokenFile);
		} catch (IOException exception) {
			LOGGER.warn("Could not remove invalid Spotify token file {}", tokenFile, exception);
		}
	}

	private static void sendCallback(HttpExchange exchange, int statusCode, String message) throws IOException {
		byte[] body = ("<!doctype html><meta charset=\"utf-8\"><title>Birowo Spotify</title><p>"
				+ message + "</p>").getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
		exchange.getResponseHeaders().set("Cache-Control", "no-store");
		exchange.sendResponseHeaders(statusCode, body.length);
		try (var output = exchange.getResponseBody()) {
			output.write(body);
		}
	}

	private static Map<String, String> parseQuery(String query) {
		Map<String, String> parameters = new HashMap<>();
		if (query == null || query.isEmpty()) {
			return parameters;
		}

		for (String pair : query.split("&")) {
			int separator = pair.indexOf('=');
			String key = separator < 0 ? pair : pair.substring(0, separator);
			String value = separator < 0 ? "" : pair.substring(separator + 1);
			parameters.put(decode(key), decode(value));
		}
		return parameters;
	}

	private static String artistNames(JsonArray artists) {
		if (artists == null || artists.isEmpty()) {
			return "Unknown artist";
		}
		StringBuilder names = new StringBuilder();
		for (JsonElement element : artists) {
			if (!element.isJsonObject()) {
				continue;
			}
			String name = stringValue(element.getAsJsonObject(), "name", "");
			if (name.isBlank()) {
				continue;
			}
			if (names.length() > 0) {
				names.append(", ");
			}
			names.append(name);
		}
		return names.isEmpty() ? "Unknown artist" : names.toString();
	}

	private static String nestedString(JsonObject object, String nestedKey, String valueKey, String fallback) {
		JsonElement nested = object.get(nestedKey);
		return nested != null && nested.isJsonObject()
				? stringValue(nested.getAsJsonObject(), valueKey, fallback)
				: fallback;
	}

	private static JsonObject nestedObject(JsonObject object, String key) {
		JsonElement nested = object.get(key);
		return nested != null && nested.isJsonObject() ? nested.getAsJsonObject() : null;
	}

	private static String firstImageUrl(JsonArray images) {
		if (images == null) {
			return "";
		}
		for (JsonElement image : images) {
			if (image.isJsonObject()) {
				String url = stringValue(image.getAsJsonObject(), "url", "");
				if (!url.isBlank()) {
					return url;
				}
			}
		}
		return "";
	}

	private static String stringValue(JsonObject object, String key, String fallback) {
		JsonElement value = object.get(key);
		return value == null || value.isJsonNull() ? fallback : value.getAsString();
	}

	private static long longValue(JsonObject object, String key, long fallback) {
		JsonElement value = object.get(key);
		if (value == null || value.isJsonNull()) {
			return fallback;
		}
		return value.getAsLong();
	}

	private static long parsePositiveLong(String value, long fallback) {
		try {
			long parsed = Long.parseLong(value);
			return parsed > 0L ? parsed : fallback;
		} catch (NumberFormatException exception) {
			return fallback;
		}
	}

	private static String randomUrlToken(int byteCount) {
		byte[] bytes = new byte[byteCount];
		new SecureRandom().nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private static String decode(String value) {
		return URLDecoder.decode(value, StandardCharsets.UTF_8);
	}

	private record Token(String accessToken, String refreshToken, long expiresAtMillis) {
	}

	public record ConnectResult(URI authorizationUri, boolean browserOpened) {
	}

	private static final class SpotifyAuthorizationException extends IOException {
		private SpotifyAuthorizationException(String message) {
			super(message);
		}
	}
}
