package com.birowo.client.platform.spotify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;

class SpotifyPlaybackClientTest {
	@Test
	void createsThePkceChallengeFromTheVerifier() throws Exception {
		String verifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";

		assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
				SpotifyPlaybackClient.createCodeChallenge(verifier));
		assertTrue(SpotifyPlaybackClient.createCodeVerifier().length() >= 43);
	}

	@Test
	void parsesTrackPlaybackAndProgress() {
		String response = """
				{
				  "is_playing": true,
				  "progress_ms": 45000,
				  "item": {
				    "type": "track",
				    "name": "Example song",
				    "duration_ms": 180000,
				    "artists": [{"name": "First artist"}, {"name": "Second artist"}],
				    "album": {
				      "name": "Example album",
				      "images": [{"url": "https://i.scdn.co/image/example"}]
				    }
				  }
				}
				""";

		SpotifyPlayback playback = SpotifyPlaybackClient.parsePlayback(response);

		assertNotNull(playback);
		assertEquals("Example song", playback.title());
		assertEquals("First artist, Second artist", playback.artist());
		assertEquals("Example album", playback.album());
		assertEquals("https://i.scdn.co/image/example", playback.artworkUrl());
		assertEquals(180000L, playback.durationMillis());
		assertEquals(45000L, playback.progressMillis());
		assertTrue(playback.playing());
	}

	@Test
	void parsesEpisodeShowAndPausedState() {
		String response = """
				{
				  "is_playing": false,
				  "progress_ms": 12000,
				  "item": {
				    "type": "episode",
				    "name": "Example episode",
				    "duration_ms": 90000,
				    "show": {"name": "Example show"}
				  }
				}
				""";

		SpotifyPlayback playback = SpotifyPlaybackClient.parsePlayback(response);

		assertNotNull(playback);
		assertEquals("Example show", playback.artist());
		assertFalse(playback.playing());
	}

	@Test
	void returnsNoPlaybackWhenSpotifyHasNoCurrentItem() {
		assertNull(SpotifyPlaybackClient.parsePlayback("{\"is_playing\":false,\"item\":null}"));
	}

	@Test
	void parsesZyronStyleLocalMediaSessionOutput() {
		String title = Base64.getEncoder().encodeToString("Example song".getBytes(StandardCharsets.UTF_8));
		String artist = Base64.getEncoder().encodeToString("Example artist".getBytes(StandardCharsets.UTF_8));
		String album = Base64.getEncoder().encodeToString("Example album".getBytes(StandardCharsets.UTF_8));
		String state = Base64.getEncoder().encodeToString("Playing".getBytes(StandardCharsets.UTF_8));
		byte[] artwork = { 1, 2, 3 };
		String response = "OK\t" + title + "\t" + artist + "\t" + album + "\t" + state
				+ "\t45000\t180000\t" + Base64.getEncoder().encodeToString(artwork);

		SpotifyPlayback playback = SpotifyLocalPlaybackClient.parseMediaOutput(response);

		assertNotNull(playback);
		assertEquals("Example song", playback.title());
		assertEquals("Example artist", playback.artist());
		assertEquals("Example album", playback.album());
		assertEquals(180000L, playback.durationMillis());
		assertEquals(45000L, playback.progressMillis());
		assertTrue(playback.playing());
		assertEquals(3, playback.artworkBytes().length);
		assertNull(SpotifyLocalPlaybackClient.parseMediaOutput("NONE"));
	}
}
