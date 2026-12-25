package com.birowo.client.platform.command;

import java.io.IOException;
import java.security.GeneralSecurityException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.birowo.client.core.command.Command;
import com.birowo.client.features.client.SpotifyHudFeature;
import com.birowo.client.platform.spotify.SpotifyPlaybackClient.ConnectResult;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Starts the local Spotify authorization flow.
 */
public final class SpotifyCommand implements Command {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/SpotifyCommand");

	private final SpotifyHudFeature spotifyHud;

	public SpotifyCommand(SpotifyHudFeature spotifyHud) {
		this.spotifyHud = spotifyHud;
	}

	@Override
	public String name() {
		return "spotify";
	}

	@Override
	public String description() {
		return "Connects Spotify to the Spotify HUD";
	}

	@Override
	public String usage() {
		return "connect";
	}

	@Override
	public boolean execute(String[] args) {
		if (args.length != 1 || !args[0].equalsIgnoreCase("connect")) {
			reply("Usage: .birowo spotify connect");
			return false;
		}

		try {
			ConnectResult result = spotifyHud.connect();
			reply(result.browserOpened()
					? "Spotify authorization opened in your browser."
					: "Open this Spotify authorization URL in your browser: " + result.authorizationUri());
			return true;
		} catch (IllegalStateException exception) {
			reply(exception.getMessage());
			return false;
		} catch (IOException | GeneralSecurityException exception) {
			LOGGER.warn("Spotify authorization could not be started", exception);
			reply("Spotify authorization could not be started: " + exception.getMessage());
			return false;
		}
	}

	private static void reply(String message) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null) {
			client.player.sendMessage(Text.literal("[Birowo] " + message), false);
		}
	}
}
