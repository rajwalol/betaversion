package com.birowo.client.platform.spotify;

/**
 * The track or episode currently reported by Spotify.
 */
public record SpotifyPlayback(
		String title,
		String artist,
		String album,
		String artworkUrl,
		long durationMillis,
		long progressMillis,
		boolean playing,
		long receivedAtMillis,
		byte[] artworkBytes) {

	public SpotifyPlayback {
		artworkBytes = artworkBytes == null ? new byte[0] : artworkBytes.clone();
	}
}
