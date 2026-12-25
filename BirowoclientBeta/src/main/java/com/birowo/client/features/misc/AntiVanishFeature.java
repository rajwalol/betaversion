package com.birowo.client.features.misc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.platform.render.HudRenderable;

/**
 * Corz-style Anti-Vanish using manually configured staff names.
 */
public final class AntiVanishFeature extends Feature implements HudRenderable {
	private static final long ROSTER_GRACE_MS = 2_000L;
	private static final long CHAT_LEAVE_WINDOW_MS = 8_000L;
	private static final long EVIDENCE_WINDOW_MS = 15_000L;
	private static final long ALERT_COOLDOWN_MS = 12_000L;
	private static final int ALERT_SCORE = 70;
	private static final long VANISH_CONFIRM_NANOS = 1_000_000_000L;
	private static final long TAB_HIDE_CONFIRM_NANOS = 1_000_000_000L;
	private static AntiVanishFeature singleton;

	private final ConfigValue<String> staffNames = setting(
			ConfigValues.ofString("player_names", "Owner,Admin"));
	private final ConfigValue<Integer> maxDistance = setting(
			ConfigValues.ofInt("max_distance", 64, 0, 256));

	private final Map<UUID, SeenPlayer> seenPlayers = new HashMap<>();
	private final Set<UUID> previousPlayerIds = new HashSet<>();
	private final Map<Clue, Evidence> evidence = new HashMap<>();
	private final ConcurrentLinkedQueue<Input> pendingInputs = new ConcurrentLinkedQueue<>();
	private final ArrayDeque<ChatLine> recentChatLines = new ArrayDeque<>();
	private final Map<String, Long> reportTimes = new HashMap<>();
	private final Map<UUID, Long> packetDepartures = new HashMap<>();
	private final Map<UUID, Long> tabHides = new HashMap<>();
	private long lastAlertMs;
	private long lastSeenMs;
	private int tickCounter;

	public AntiVanishFeature() {
		super("antivanish", "Anti-Vanish",
				"Detects vanished staff from manually configured names.",
				FeatureCategory.MISC);
		maxDistance.format(value -> value == 0 ? "Off (unlimited)" : value + " blocks");
		staffNames.format(value -> {
			int count = parseNames(value).size();
			return count == 0 ? "None selected" : count + (count == 1 ? " staff" : " staff");
		});
		singleton = this;
	}

	public ConfigValue<String> playerNamesSetting() {
		return staffNames;
	}

	public String configuredPlayerNames() {
		return staffNames.value();
	}

	public void setConfiguredPlayerNames(String names) {
		if (!staffNames.setText(names)) {
			throw new IllegalStateException("Anti-Vanish staff names setting is not text");
		}
	}

	public static void observePlayerListPacket(PlayerListS2CPacket packet) {
		if (packet == null) {
			return;
		}
		AntiVanishFeature feature = instance();
		if (feature == null) {
			return;
		}

		if (packet.getActions().contains(PlayerListS2CPacket.Action.UPDATE_LISTED)) {
			long now = System.currentTimeMillis();
			for (PlayerListS2CPacket.Entry entry : packet.getEntries()) {
				if (entry != null && !entry.listed()) {
					String name = entry.profile() == null ? null : entry.profile().name();
					if (name != null && !name.isBlank()) {
						feature.tabHides.put(entry.profileId(), now);
					}
				} else if (entry != null && entry.listed()) {
					feature.tabHides.remove(entry.profileId());
				}
			}
		}

		if (packet.getActions().contains(PlayerListS2CPacket.Action.UPDATE_GAME_MODE)) {
			for (PlayerListS2CPacket.Entry entry : packet.getEntries()) {
				if (entry.gameMode() != null) {
					feature.pendingInputs.offer(Input.forPlayer(Kind.GAME_MODE,
							entry.profileId(), entry.gameMode().getId()));
				}
			}
		}
	}

	public static void observePlayerRemovePacket(net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket packet) {
		if (packet == null) {
			return;
		}
		AntiVanishFeature feature = instance();
		if (feature == null) {
			return;
		}

		long until = System.currentTimeMillis() + 5_000L;
		for (UUID uuid : packet.profileIds()) {
			feature.packetDepartures.put(uuid, until);
			feature.tabHides.remove(uuid);
		}
	}

	public static void observePacket(Packet<?> packet) {
		AntiVanishFeature feature = instance();
		if (feature == null) {
			return;
		}
		if (packet instanceof EntityTrackerUpdateS2CPacket update) {
			feature.pendingInputs.offer(Input.forEntity(Kind.ENTITY_METADATA, update.id(), ""));
		} else if (packet instanceof PlaySoundFromEntityS2CPacket sound) {
			feature.pendingInputs.offer(Input.forEntity(Kind.ENTITY_SOUND, sound.getEntityId(),
					soundId(sound.getSound().value())));
		} else if (packet instanceof PlaySoundS2CPacket sound) {
			feature.pendingInputs.offer(Input.atPosition(Kind.WORLD_SOUND,
					sound.getX(), sound.getY(), sound.getZ(), soundId(sound.getSound().value())));
		} else if (packet instanceof ParticleS2CPacket particle) {
			Identifier id = Registries.PARTICLE_TYPE.getId(particle.getParameters().getType());
			feature.pendingInputs.offer(Input.atPosition(Kind.PARTICLE,
					particle.getX(), particle.getY(), particle.getZ(),
					id == null ? "" : id.toString()));
		} else if (packet instanceof GameMessageS2CPacket message) {
			String detail = message.content() == null ? "" : message.content().getString();
			if (!detail.isBlank()) {
				feature.pendingInputs.offer(Input.ofText(Kind.CHAT, detail));
			}

			UUID left = leftPlayerUuid(message.content());
			if (left != null) {
				feature.pendingInputs.offer(Input.forPlayer(Kind.CONFIRMED_LEAVE, left, ""));
			}
		}
	}

	private static AntiVanishFeature instance() {
		return singleton;
	}

	@Override
	protected void onEnable() {
		resetState();
	}

	@Override
	protected void onDisable() {
		resetState();
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.getNetworkHandler() == null) {
			resetState();
			return;
		}

		updateRoster(client);
		drainInputs(client);
		tickCounter++;

		if (tickCounter % 5 == 0) {
			checkInvisibleStaff(client);
		}

		expireEvidence();
	}

	private void updateRoster(MinecraftClient client) {
		Set<UUID> priorIds = Set.copyOf(previousPlayerIds);
		Set<UUID> current = new HashSet<>();
		Set<String> staff = parseNames(staffNames.value());
		long now = System.currentTimeMillis();

		for (PlayerListEntry entry : client.getNetworkHandler().getListedPlayerListEntries()) {
			if (entry == null || entry.getProfile() == null || entry.getProfile().id() == null
					|| entry.getProfile().id().equals(client.player.getUuid())) {
				continue;
			}

			UUID uuid = entry.getProfile().id();
			String name = entry.getProfile().name();
			current.add(uuid);
			SeenPlayer seen = seenPlayers.get(uuid);
			boolean isStaff = staff.contains(normalize(name))
					|| seen != null && seen.staff;
			seenPlayers.put(uuid, new SeenPlayer(name, seen == null ? now : seen.firstSeenMs, isStaff));
		}

		checkDepartures(priorIds);
		previousPlayerIds.clear();
		previousPlayerIds.addAll(current);
		seenPlayers.keySet().retainAll(current);
		lastSeenMs = now;
	}

	private void checkDepartures(Set<UUID> priorIds) {
		long now = System.currentTimeMillis();
		for (UUID uuid : priorIds) {
			SeenPlayer seen = seenPlayers.get(uuid);
			if (seen != null && seen.staff && now - seen.firstSeenMs >= ROSTER_GRACE_MS
					&& !hasRecentLeaveMessage(seen.name)) {
				reportEvidence(uuid, seen.name, Clue.ROSTER_LOSS, "Roster presence ended");
			}
		}
	}

	private void checkInvisibleStaff(MinecraftClient client) {
		for (PlayerEntity player : client.world.getPlayers()) {
			if (player != client.player && player.isInvisible()
					&& player.squaredDistanceTo(client.player) <= maxDistanceSquared()
					&& isStaff(player.getUuid())) {
				reportEvidence(player.getUuid(), knownName(player.getUuid()),
						Clue.INVISIBLE_BODY, "Invisible staff body nearby");
			}
		}
	}

	private void drainInputs(MinecraftClient client) {
		for (int count = 0; count < 384; count++) {
			Input input = pendingInputs.poll();
			if (input == null) {
				break;
			}

			switch (input.kind) {
				case GAME_MODE -> checkSpectator(input.playerId, input.detail);
				case ENTITY_METADATA -> checkInvisibleMetadata(client, input.entityId);
				case ENTITY_SOUND -> checkInvisibleSound(client, input.entityId, input.detail);
				case WORLD_SOUND -> checkWorldSound(client, input.position(), input.detail);
				case PARTICLE -> checkParticle(client, input.position(), input.detail);
				case CHAT -> addChatLine(input.detail);
				case CONFIRMED_LEAVE -> evidence.clear();
			}
		}
	}

	private void checkSpectator(UUID uuid, String gameMode) {
		if (uuid != null && isStaff(uuid) && GameMode.SPECTATOR.getId().equals(gameMode)) {
			reportEvidence(uuid, knownName(uuid), Clue.SPECTATOR_SWITCH,
					"Staff switched to spectator");
		}
	}

	private void checkInvisibleMetadata(MinecraftClient client, int entityId) {
		if (client.world.getEntityById(entityId) instanceof PlayerEntity player
				&& player != client.player && player.isInvisible()
				&& player.squaredDistanceTo(client.player) <= maxDistanceSquared()
				&& isStaff(player.getUuid())) {
			reportEvidence(player.getUuid(), knownName(player.getUuid()),
					Clue.INVISIBLE_BODY, "Invisible state confirmed by metadata");
		}
	}

	private void checkInvisibleSound(MinecraftClient client, int entityId, String sound) {
		if (!isInteractableSound(sound)) {
			return;
		}

		if (client.world.getEntityById(entityId) instanceof PlayerEntity player
				&& player != client.player && player.isInvisible() && isStaff(player.getUuid())) {
			reportEvidence(player.getUuid(), knownName(player.getUuid()),
					Clue.ENTITY_SOUND, "Interaction sound from invisible staff");
		}
	}

	private void checkWorldSound(MinecraftClient client, Vec3d position, String sound) {
		if (isInteractableSound(sound) && !explainedByNearbyEntity(client, position)) {
			reportEvidence(null, "Nearby", Clue.WORLD_SOUND,
					"Unexplained interaction sound");
		}
	}

	private void checkParticle(MinecraftClient client, Vec3d position, String particle) {
		String lower = stripNamespace(particle);
		if ((lower.contains("crit") || lower.contains("enchanted_hit")
				|| lower.contains("damage_indicator") || lower.contains("smoke"))
				&& !explainedByNearbyEntity(client, position)
				&& !hasHeatSource(client, position)) {
			reportEvidence(null, "Nearby", Clue.PARTICLE_TRACE,
					"Unexplained player-like particles");
		}
	}

	private boolean explainedByNearbyEntity(MinecraftClient client, Vec3d position) {
		if (position == null || position.squaredDistanceTo(client.player.getEntityPos()) > 4096.0D) {
			return true;
		}

		for (Entity entity : client.world.getEntities()) {
			if (entity == client.player) {
				continue;
			}
			if (entity instanceof PlayerEntity player && !player.isInvisible()
					&& entity.getEntityPos().squaredDistanceTo(position) <= 16.0D) {
				return true;
			}
			if (entity instanceof ProjectileEntity
					&& entity.getEntityPos().squaredDistanceTo(position) <= 16.0D) {
				return true;
			}
		}
		return false;
	}

	private boolean hasHeatSource(MinecraftClient client, Vec3d position) {
		BlockPos center = BlockPos.ofFloored(position);
		for (int x = -2; x <= 2; x++) {
			for (int y = -2; y <= 2; y++) {
				for (int z = -2; z <= 2; z++) {
					String id = Registries.BLOCK.getId(
							client.world.getBlockState(center.add(x, y, z)).getBlock()).toString();
					if (id.contains("fire") || id.contains("torch") || id.contains("furnace")
							|| id.contains("smoker") || id.contains("candle")) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private void reportEvidence(UUID uuid, String subject, Clue clue, String detail) {
		long now = System.currentTimeMillis();
		String key = uuid == null ? "area:" + subject : "player:" + uuid;
		Evidence current = evidence.get(clue);
		if (current != null && now - current.lastReportMs < clue.throttleMs) {
			return;
		}

		evidence.put(clue, new Evidence(clue.weight, detail, now + EVIDENCE_WINDOW_MS, now));
		int score = evidence.values().stream()
				.filter(item -> item.expiresAt > now)
				.mapToInt(item -> item.weight)
				.sum();

		if (score >= ALERT_SCORE && now - lastAlertMs >= ALERT_COOLDOWN_MS) {
			lastAlertMs = now;
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.player != null) {
				client.player.sendMessage(Text.literal(
						"AntiVanish · " + subject + " - " + detail + " (confidence " + score + ")"),
						false);
				client.player.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 1.0F, 1.0F);
			}
		}
	}

	private void expireEvidence() {
		long now = System.currentTimeMillis();
		evidence.entrySet().removeIf(entry -> entry.getValue().expiresAt <= now);
		while (!recentChatLines.isEmpty()
				&& now - recentChatLines.peekFirst().timeMs > CHAT_LEAVE_WINDOW_MS) {
			recentChatLines.removeFirst();
		}
	}

	private void addChatLine(String text) {
		recentChatLines.addLast(new ChatLine(text, System.currentTimeMillis()));
		while (recentChatLines.size() > 48) {
			recentChatLines.removeFirst();
		}
	}

	private boolean hasRecentLeaveMessage(String name) {
		String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
		long now = System.currentTimeMillis();
		return recentChatLines.stream().anyMatch(line ->
				now - line.timeMs < CHAT_LEAVE_WINDOW_MS
						&& line.text.toLowerCase(Locale.ROOT).contains(lower)
						&& (line.text.toLowerCase(Locale.ROOT).contains("left")
						|| line.text.toLowerCase(Locale.ROOT).contains("quit")
						|| line.text.toLowerCase(Locale.ROOT).contains("disconnect")));
	}

	private boolean isStaff(UUID uuid) {
		SeenPlayer seen = seenPlayers.get(uuid);
		return seen != null && seen.staff;
	}

	private String knownName(UUID uuid) {
		SeenPlayer seen = seenPlayers.get(uuid);
		return seen == null ? "Staff" : seen.name;
	}

	private double maxDistanceSquared() {
		int distance = maxDistance.value();
		return distance <= 0 ? Double.MAX_VALUE : (double) distance * distance;
	}

	private void resetState() {
		seenPlayers.clear();
		previousPlayerIds.clear();
		evidence.clear();
		pendingInputs.clear();
		recentChatLines.clear();
		reportTimes.clear();
		packetDepartures.clear();
		tabHides.clear();
		lastAlertMs = 0L;
		lastSeenMs = 0L;
		tickCounter = 0;
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || evidence.isEmpty()) {
			return;
		}

		int y = 8;
		for (Evidence item : evidence.values()) {
			context.drawTextWithShadow(client.textRenderer,
					Text.literal(item.detail), 8, y, GuiTheme.ACCENT_BRIGHT);
			y += 12;
		}
	}

	private static Set<String> parseNames(String value) {
		Set<String> names = new HashSet<>();
		for (String name : value.split("[,;\\r\\n]")) {
			String clean = name.trim();
			if (!clean.isEmpty()) {
				names.add(normalize(clean));
			}
		}
		return names;
	}

	private static String normalize(String name) {
		return name == null ? "" : name.toLowerCase(Locale.ROOT);
	}

	static boolean isTabVanishConfirmed(boolean previouslyListed, boolean currentlyListed,
			boolean entityPresent, long lastListedNanos, long now) {
		return previouslyListed && !currentlyListed && entityPresent
				&& now - lastListedNanos >= VANISH_CONFIRM_NANOS;
	}

	static boolean isPluginVanishConfirmed(boolean tabHidden, long hiddenAtNanos, long now) {
		return tabHidden && now - hiddenAtNanos >= TAB_HIDE_CONFIRM_NANOS;
	}

	static boolean isWithinMaxDistance(Vec3d playerPosition, Vec3d targetPosition,
			int maximumDistance) {
		return targetPosition != null && (maximumDistance <= 0
				|| playerPosition.squaredDistanceTo(targetPosition)
						<= (double) maximumDistance * maximumDistance);
	}

	private static boolean isInteractableSound(String sound) {
		String lower = stripNamespace(sound);
		return (lower.contains("chest") || lower.contains("barrel")
				|| lower.contains("shulker_box") || lower.contains("door")
				|| lower.contains("fence_gate") || lower.contains("button")
				|| lower.contains("lever"))
				&& (lower.contains("open") || lower.contains("close")
				|| lower.contains("click") || lower.contains("locked"));
	}

	private static String stripNamespace(String value) {
		if (value == null) {
			return "";
		}
		int colon = value.indexOf(':');
		return (colon < 0 ? value : value.substring(colon + 1)).toLowerCase(Locale.ROOT);
	}

	private static String soundId(net.minecraft.sound.SoundEvent sound) {
		return sound == null || sound.id() == null ? "" : sound.id().toString();
	}

	private static UUID leftPlayerUuid(Text text) {
		if (text == null || !(text.getContent() instanceof TranslatableTextContent translated)
				|| !"multiplayer.player.left".equals(translated.getKey())
				|| translated.getArgs().length == 0) {
			return null;
		}

		Object arg = translated.getArgs()[0];
		String name = arg instanceof Text playerText ? playerText.getString() : String.valueOf(arg);
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.getNetworkHandler() == null) {
			return null;
		}
		for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
			if (entry.getProfile().name().equalsIgnoreCase(name)) {
				return entry.getProfile().id();
			}
		}
		return null;
	}

	private enum Kind {
		GAME_MODE, ENTITY_METADATA, ENTITY_SOUND, WORLD_SOUND, PARTICLE, CHAT, CONFIRMED_LEAVE
	}

	private record Input(Kind kind, UUID playerId, int entityId, double x, double y, double z,
			String detail) {
		static Input forEntity(Kind kind, int entityId, String detail) {
			return new Input(kind, null, entityId, 0.0D, 0.0D, 0.0D, detail);
		}

		static Input forPlayer(Kind kind, UUID playerId, String detail) {
			return new Input(kind, playerId, -1, 0.0D, 0.0D, 0.0D, detail);
		}

		static Input atPosition(Kind kind, double x, double y, double z, String detail) {
			return new Input(kind, null, -1, x, y, z, detail);
		}

		static Input ofText(Kind kind, String detail) {
			return new Input(kind, null, -1, 0.0D, 0.0D, 0.0D, detail);
		}

		Vec3d position() {
			return new Vec3d(x, y, z);
		}
	}

	private record SeenPlayer(String name, long firstSeenMs, boolean staff) {
	}

	private record ChatLine(String text, long timeMs) {
	}

	private record Evidence(int weight, String detail, long expiresAt, long lastReportMs) {
	}

	private enum Clue {
		ROSTER_LOSS(45, 4_000L),
		SPECTATOR_SWITCH(90, 4_000L),
		INVISIBLE_BODY(80, 4_000L),
		ENTITY_SOUND(35, 4_000L),
		WORLD_SOUND(25, 4_000L),
		PARTICLE_TRACE(25, 4_000L);

		final int weight;
		final long throttleMs;

		Clue(int weight, long throttleMs) {
			this.weight = weight;
			this.throttleMs = throttleMs;
		}
	}
}
