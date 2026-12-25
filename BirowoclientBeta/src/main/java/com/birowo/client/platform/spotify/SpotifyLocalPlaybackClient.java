package com.birowo.client.platform.spotify;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads the current Spotify desktop session through Windows media controls, then falls back to
 * Spotify's own local playback cache when the media session is unavailable.
 */
public final class SpotifyLocalPlaybackClient implements AutoCloseable {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/SpotifyLocal");
	private static final long CACHE_MAX_AGE_MILLIS = TimeUnit.MINUTES.toMillis(2L);
	private static final int MAX_ARTWORK_BYTES = 4 * 1024 * 1024;
	private static final int MAX_PROCESS_OUTPUT_BYTES = 6 * 1024 * 1024;
	private static final Pattern TRACK_PAGE_TITLE = Pattern.compile(
			"(?is)<title>.*?song and lyrics by\\s+(.+?)\\s*\\|\\s*Spotify</title>");
	private static final Pattern TRACK_PAGE_ARTIST = Pattern.compile(
			"(?is)\"artists\"\\s*:\\s*\\[\\s*\\{.{0,700}?\"name\"\\s*:\\s*\"([^\"]+)\"");
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();
	private static final String MEDIA_SCRIPT = """
			$ErrorActionPreference = "Stop"
			[Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
			function E([string] $v) {
			    if ($null -eq $v) { $v = "" }
			    return [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($v))
			}
			try {
			    Add-Type -AssemblyName System.Runtime.WindowsRuntime
			    [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime] > $null
			    [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime] > $null
			    [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime] > $null
			    [Windows.Storage.Streams.DataReader, Windows.Storage.Streams, ContentType = WindowsRuntime] > $null
			    $asTask = [System.WindowsRuntimeSystemExtensions].GetMethods() |
			        Where-Object { $_.Name -eq "AsTask" -and $_.IsGenericMethod -and $_.GetParameters().Count -eq 1 } |
			        Select-Object -First 1
			    function A($op, $type) {
			        $task = $asTask.MakeGenericMethod($type).Invoke($null, @($op))
			        return $task.GetAwaiter().GetResult()
			    }
			    $manager = A ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])
			    $session = $manager.GetSessions() | Where-Object { $_.SourceAppUserModelId -match "Spotify" } | Select-Object -First 1
			    if ($null -eq $session) {
			        Write-Output "NONE"
			        exit 0
			    }
			    $props = A ($session.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
			    $playback = $session.GetPlaybackInfo()
			    $timeline = $session.GetTimelineProperties()
			    $art = ""
			    if ($null -ne $props.Thumbnail) {
			        $stream = A ($props.Thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])
			        if ($null -ne $stream -and $stream.Size -gt 0 -and $stream.Size -lt 4194304) {
			            $reader = [Windows.Storage.Streams.DataReader]::new($stream)
			            $null = A ($reader.LoadAsync([uint32]$stream.Size)) ([uint32])
			            $bytes = [byte[]]::new([int]$stream.Size)
			            $reader.ReadBytes($bytes)
			            $art = [Convert]::ToBase64String($bytes)
			            $reader.Dispose()
			            $stream.Dispose()
			        }
			    }
			    $fields = @("OK", (E $props.Title), (E $props.Artist), (E $props.AlbumTitle),
			        (E $playback.PlaybackStatus.ToString()), ([long]$timeline.Position.TotalMilliseconds),
			        ([long]$timeline.EndTime.TotalMilliseconds), $art)
			    Write-Output ($fields -join "`t")
			} catch {
			    Write-Output "UNAVAILABLE"
			}
			""";

	private final boolean windows = System.getProperty("os.name", "")
			.toLowerCase(Locale.ROOT).contains("win");
	private final ScheduledExecutorService pollExecutor = Executors.newSingleThreadScheduledExecutor(task -> {
		Thread thread = new Thread(task, "Birowo local Spotify");
		thread.setDaemon(true);
		return thread;
	});
	private final ExecutorService metadataExecutor = Executors.newSingleThreadExecutor(task -> {
		Thread thread = new Thread(task, "Birowo Spotify metadata");
		thread.setDaemon(true);
		return thread;
	});
	private volatile SpotifyPlayback playback;
	private volatile String status = "PLAY A SONG IN SPOTIFY";
	private volatile boolean mediaSessionUnavailable;
	private volatile Path cacheFile;
	private volatile String metadataTrackId = "";
	private volatile String metadataArtist = "";
	private volatile byte[] metadataArtwork = new byte[0];
	private volatile ScheduledFuture<?> pollTask;

	public SpotifyPlayback playback() {
		return playback;
	}

	public String status() {
		return status;
	}

	public synchronized void startPolling() {
		if (pollTask == null || pollTask.isCancelled()) {
			mediaSessionUnavailable = false;
			pollTask = pollExecutor.scheduleWithFixedDelay(this::poll, 0L, 1L, TimeUnit.SECONDS);
		}
	}

	public synchronized void stopPolling() {
		if (pollTask != null) {
			pollTask.cancel(false);
			pollTask = null;
		}
		playback = null;
	}

	@Override
	public synchronized void close() {
		stopPolling();
		pollExecutor.shutdownNow();
		metadataExecutor.shutdownNow();
	}

	static SpotifyPlayback parseMediaOutput(String output) {
		if (output == null || output.isBlank()) {
			return null;
		}

		String line = output.lines()
				.map(String::trim)
				.filter(value -> value.startsWith("OK\t") || value.equals("NONE") || value.equals("UNAVAILABLE"))
				.reduce((first, last) -> last)
				.orElse("NONE");
		if (line.equals("NONE") || line.equals("UNAVAILABLE")) {
			return null;
		}

		String[] fields = line.split("\t", -1);
		if (fields.length < 8 || !fields[0].equals("OK")) {
			return null;
		}

		try {
			String title = decodeBase64(fields[1]);
			String artist = decodeBase64(fields[2]);
			String album = decodeBase64(fields[3]);
			boolean playing = "playing".equalsIgnoreCase(decodeBase64(fields[4]));
			long progress = Math.max(0L, Long.parseLong(fields[5]));
			long duration = Math.max(0L, Long.parseLong(fields[6]));
			byte[] artwork = fields[7].isBlank() ? new byte[0] : Base64.getDecoder().decode(fields[7]);
			if (title.isBlank() || artwork.length > MAX_ARTWORK_BYTES) {
				return null;
			}
			return new SpotifyPlayback(title, artist, album, "", duration, progress,
					playing, System.currentTimeMillis(), artwork);
		} catch (IllegalArgumentException exception) {
			return null;
		}
	}

	private void poll() {
		try {
			SpotifyPlayback current = windows && !mediaSessionUnavailable ? pollMediaSession() : null;
			if (current == null) {
				current = pollSpotifyCache();
			}
			playback = current;
			status = current != null
					? current.playing() ? "PLAYING" : "PAUSED"
					: windows ? "PLAY A SONG IN SPOTIFY" : "LOCAL SPOTIFY IS ONLY AVAILABLE ON WINDOWS";
		} catch (IOException exception) {
			status = "LOCAL SPOTIFY READ FAILED";
			LOGGER.debug("Could not read the local Spotify playback state", exception);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			status = "LOCAL SPOTIFY POLLING INTERRUPTED";
			LOGGER.debug("Local Spotify polling was interrupted");
		}
	}

	private SpotifyPlayback pollMediaSession() throws IOException, InterruptedException {
		String encodedScript = Base64.getEncoder()
				.encodeToString(MEDIA_SCRIPT.getBytes(StandardCharsets.UTF_16LE));
		Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive",
				"-ExecutionPolicy", "Bypass", "-EncodedCommand", encodedScript)
				.redirectErrorStream(true)
				.start();
		AtomicReference<byte[]> output = new AtomicReference<>();
		AtomicReference<IOException> readFailure = new AtomicReference<>();
		Thread reader = Thread.ofVirtual().start(() -> {
			try (InputStream stream = process.getInputStream()) {
				output.set(stream.readNBytes(MAX_PROCESS_OUTPUT_BYTES + 1));
			} catch (IOException exception) {
				readFailure.set(exception);
			}
		});

		try {
			if (!process.waitFor(10L, TimeUnit.SECONDS)) {
				process.destroyForcibly();
				reader.join(1_000L);
				throw new IOException("Windows media session query timed out.");
			}
			reader.join(1_000L);
			if (reader.isAlive()) {
				process.destroyForcibly();
				throw new IOException("Windows media session output did not close.");
			}
			if (readFailure.get() != null) {
				throw readFailure.get();
			}

			byte[] bytes = output.get();
			if (bytes == null || bytes.length > MAX_PROCESS_OUTPUT_BYTES) {
				throw new IOException("Windows media session output exceeded its size limit.");
			}
			String text = new String(bytes, StandardCharsets.UTF_8);
			if (text.lines().anyMatch(line -> line.trim().equals("UNAVAILABLE"))) {
				mediaSessionUnavailable = true;
				status = "WINDOWS MEDIA SESSION UNAVAILABLE";
				return null;
			}
			return parseMediaOutput(text);
		} finally {
			process.destroy();
		}
	}

	private SpotifyPlayback pollSpotifyCache() throws IOException {
		Path file = cacheFile;
		if (file == null || !Files.isRegularFile(file)) {
			file = findCacheFile().orElse(null);
			cacheFile = file;
		}
		if (file == null || !isSpotifyRunning()
				|| System.currentTimeMillis() - Files.getLastModifiedTime(file).toMillis() > CACHE_MAX_AGE_MILLIS) {
			return null;
		}

		long fileSize = Files.size(file);
		if (fileSize <= 0L || fileSize > MAX_PROCESS_OUTPUT_BYTES) {
			return null;
		}
		byte[] data = Files.readAllBytes(file);
		int pausedKey = findKeyBytes(data, "kb.is_paused", 0, data.length);
		if (pausedKey < 0 || !"false".equalsIgnoreCase(readValue(data, pausedKey, "kb.is_paused"))) {
			return null;
		}

		byte[] trackPrefix = "spotify:track:".getBytes(StandardCharsets.US_ASCII);
		int trackUri = findLastBytesBefore(data, trackPrefix, pausedKey);
		if (trackUri < 0) {
			return null;
		}
		String trackId = readAsciiUntil(data, trackUri + trackPrefix.length, 22);
		String title = extractStringNear(data, "title", trackUri, pausedKey);
		String album = extractStringNear(data, "album_title", trackUri, pausedKey);
		String image = extractStringNear(data, "image_xlarge_url", trackUri, pausedKey);
		if (image.isBlank()) {
			image = extractStringNear(data, "image_url", trackUri, pausedKey);
		}
		if (title.isBlank()) {
			return null;
		}

		startMetadataFetch(trackId, image);
		return new SpotifyPlayback(title, metadataArtist, album, "", 0L, 0L,
				true, System.currentTimeMillis(), metadataArtwork);
	}

	private void startMetadataFetch(String trackId, String image) {
		if (trackId.isBlank() || trackId.equals(metadataTrackId)) {
			return;
		}
		metadataTrackId = trackId;
		metadataArtist = "";
		metadataArtwork = new byte[0];
		metadataExecutor.execute(() -> fetchMetadata(trackId, image));
	}

	private void fetchMetadata(String trackId, String image) {
		String artist = "";
		byte[] artwork = new byte[0];
		try {
			HttpRequest request = HttpRequest.newBuilder(URI.create("https://open.spotify.com/track/" + trackId))
					.timeout(Duration.ofSeconds(8))
					.header("User-Agent", "Mozilla/5.0 BirowoClient-Spotify")
					.GET()
					.build();
			HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (response.statusCode() == 200) {
				artist = parseTrackArtist(response.body());
			}
		} catch (IOException exception) {
			LOGGER.debug("Spotify track metadata could not be fetched", exception);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			return;
		}

		String imageId = image.startsWith("spotify:image:") ? image.substring("spotify:image:".length()) : "";
		if (imageId.matches("[0-9a-fA-F]{20,64}")) {
			try {
				artwork = downloadSpotifyArtwork(URI.create("https://i.scdn.co/image/" + imageId));
			} catch (IOException exception) {
				LOGGER.debug("Spotify cached album artwork could not be fetched", exception);
			} catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
				return;
			}
		}

		if (trackId.equals(metadataTrackId)) {
			metadataArtist = artist;
			metadataArtwork = artwork;
		}
	}

	private static String parseTrackArtist(String page) {
		Matcher title = TRACK_PAGE_TITLE.matcher(page);
		if (title.find()) {
			return decodeHtmlEntities(title.group(1).trim());
		}
		Matcher artist = TRACK_PAGE_ARTIST.matcher(page);
		return artist.find() ? decodeJsonEscapes(artist.group(1)) : "";
	}

	private static byte[] downloadSpotifyArtwork(URI uri) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(uri)
				.timeout(Duration.ofSeconds(8))
				.header("User-Agent", "BirowoClient-Spotify")
				.GET()
				.build();
		HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
		try (InputStream stream = response.body()) {
			if (response.statusCode() != 200) {
				return new byte[0];
			}
			byte[] bytes = stream.readNBytes(MAX_ARTWORK_BYTES + 1);
			return bytes.length <= MAX_ARTWORK_BYTES ? bytes : new byte[0];
		}
	}

	private static Optional<Path> findCacheFile() {
		String localAppData = System.getenv("LOCALAPPDATA");
		if (localAppData == null || localAppData.isBlank()) {
			return Optional.empty();
		}
		Path[] roots = {
				Path.of(localAppData, "Packages", "SpotifyAB.SpotifyMusic_zpdnekdrzrea0",
						"LocalState", "Spotify", "Users"),
				Path.of(localAppData, "Spotify", "Users")
		};
		for (Path root : roots) {
			if (!Files.isDirectory(root)) {
				continue;
			}
			try (Stream<Path> users = Files.list(root)) {
				Optional<Path> newest = users.map(user -> user.resolve("context_player_state_restore"))
						.filter(Files::isRegularFile)
						.max(Comparator.comparingLong(SpotifyLocalPlaybackClient::lastModified));
				if (newest.isPresent()) {
					return newest;
				}
			} catch (IOException exception) {
				LOGGER.debug("Could not inspect a Spotify local-cache directory", exception);
			}
		}
		return Optional.empty();
	}

	private static boolean isSpotifyRunning() {
		try (Stream<ProcessHandle> processes = ProcessHandle.allProcesses()) {
			return processes.anyMatch(process -> process.info().command()
					.map(command -> command.toLowerCase(Locale.ROOT).endsWith("spotify.exe"))
					.orElse(false));
		}
	}

	private static long lastModified(Path path) {
		try {
			return Files.getLastModifiedTime(path).toMillis();
		} catch (IOException exception) {
			return 0L;
		}
	}

	private static int findKeyBytes(byte[] data, String key, int from, int to) {
		byte[] bytes = key.getBytes(StandardCharsets.US_ASCII);
		int last = Math.min(to, data.length) - bytes.length - 1;
		for (int index = Math.max(2, from); index <= last; index++) {
			if ((data[index - 2] & 0xFF) == 10 && (data[index - 1] & 0xFF) == bytes.length
					&& matches(data, bytes, index) && (data[index + bytes.length] & 0xFF) == 18) {
				return index;
			}
		}
		return -1;
	}

	private static String extractStringNear(byte[] data, String key, int from, int to) {
		int index = findKeyBytes(data, key, from, to);
		return index < 0 ? "" : readValue(data, index, key);
	}

	private static String readValue(byte[] data, int index, String key) {
		int cursor = index + key.getBytes(StandardCharsets.US_ASCII).length;
		if (cursor >= data.length || (data[cursor++] & 0xFF) != 18) {
			return "";
		}
		int length = 0;
		int shift = 0;
		while (cursor < data.length && shift <= 28) {
			int value = data[cursor++] & 0xFF;
			length |= (value & 0x7F) << shift;
			if ((value & 0x80) == 0) {
				return length >= 0 && cursor + length <= data.length
						? new String(data, cursor, length, StandardCharsets.UTF_8)
						: "";
			}
			shift += 7;
		}
		return "";
	}

	private static int findLastBytesBefore(byte[] data, byte[] needle, int before) {
		for (int index = Math.min(before, data.length - needle.length); index >= 0; index--) {
			if (matches(data, needle, index)) {
				return index;
			}
		}
		return -1;
	}

	private static boolean matches(byte[] data, byte[] needle, int index) {
		if (index < 0 || index + needle.length > data.length) {
			return false;
		}
		for (int offset = 0; offset < needle.length; offset++) {
			if (data[index + offset] != needle[offset]) {
				return false;
			}
		}
		return true;
	}

	private static String readAsciiUntil(byte[] data, int start, int maximumLength) {
		int end = Math.min(data.length, start + maximumLength);
		int cursor = start;
		while (cursor < end) {
			int value = data[cursor] & 0xFF;
			if (!((value >= 'a' && value <= 'z') || (value >= 'A' && value <= 'Z')
					|| (value >= '0' && value <= '9'))) {
				break;
			}
			cursor++;
		}
		return new String(data, start, cursor - start, StandardCharsets.US_ASCII);
	}

	private static String decodeBase64(String value) {
		try {
			return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
		} catch (IllegalArgumentException exception) {
			return "";
		}
	}

	private static String decodeHtmlEntities(String value) {
		return value.replace("&amp;", "&").replace("&quot;", "\"")
				.replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">");
	}

	private static String decodeJsonEscapes(String value) {
		return value.replace("\\u0026", "&").replace("\\\"", "\"").replace("\\\\", "\\");
	}
}
