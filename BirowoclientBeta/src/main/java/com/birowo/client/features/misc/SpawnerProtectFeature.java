package com.birowo.client.features.misc;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Starts collecting nearby spawners with a Silk Touch pickaxe when another player is nearby.
 */
public final class SpawnerProtectFeature extends Feature {
	private static final int SEARCH_RADIUS = 5;
	private static final long WARNING_INTERVAL_MS = 5_000L;
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/SpawnerProtect");

	private final ConfigValue<Integer> criticalDistance = setting(
			ConfigValues.ofInt("critical_distance", 5, 1, 16));
	private final ConfigValue<Integer> triggerDistance = setting(
			ConfigValues.ofInt("trigger_distance", 32, 8, 128, 4));
	private final ConfigValue<Integer> confirmationDelay = setting(
			ConfigValues.ofInt("confirmation_delay_ms", 1_000, 100, 10_000, 100));
	private final ConfigValue<String> ignoredPlayerNames = setting(
			ConfigValues.ofString("ignored_player_names", "mineprobe"));
	private final ConfigValue<Boolean> storeInEnderChest = setting(
			ConfigValues.ofBoolean("store_in_ender_chest", false));
	private final ConfigValue<String> webhook = setting(ConfigValues.ofString("webhook", ""));

	private BlockPos miningTarget;
	private BlockPos enderChestTarget;
	private int previousSelectedSlot = -1;
	private int startingSpawnerCount;
	private int minedSpawnerCount;
	private int stateTicks;
	private int clickCooldown;
	private long confirmingSince;
	private long lastWarningAt;
	private State state = State.MONITORING;
	private String detectedPlayerName = "unknown";
	private boolean changedMovementKeys;
	private boolean previousForwardPressed;
	private boolean previousSprintPressed;

	public SpawnerProtectFeature() {
		super("spawner-protect", "Spawner Protect",
				"Protects nearby spawners with Silk Touch when another player approaches.",
				FeatureCategory.MISC);
		triggerDistance.format(value -> value + " blocks");
		criticalDistance.format(value -> value + " blocks");
		confirmationDelay.format(value -> value + " ms");
		webhook.format(value -> value.isBlank() ? "Not configured" : "Configured");
	}

	@Override
	protected void onEnable() {
		reset();
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null) {
			startingSpawnerCount = countSpawners(client);
		}
	}

	@Override
	protected void onDisable() {
		stopBreaking();
		stopMoving();
		if (state == State.DEPOSITING
				|| state == State.OPENING_CHEST && isEnderChestOpen(MinecraftClient.getInstance())) {
			closeContainer(MinecraftClient.getInstance());
		}
		restoreSelectedSlot();
		reset();
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.interactionManager == null
				|| client.player.isDead() || client.player.isSpectator()) {
			stopBreaking();
			stopMoving();
			return;
		}

		Threat threat = findThreat(client);
		if (threat != null && threat.distance() <= criticalDistance.value()) {
			finish(client, "Critical threat " + threat.name() + " at "
					+ String.format(Locale.ROOT, "%.1f", threat.distance()) + " blocks.");
			return;
		}

		if (state == State.MONITORING) {
			if (client.currentScreen != null) {
				return;
			}
			if (threat == null) {
				return;
			}
			int silkTouchSlot = findSilkTouchPickaxe(client);
			if (silkTouchSlot < 0) {
				finish(client, "No Silk Touch pickaxe in your hotbar.");
				return;
			}
			detectedPlayerName = threat.name();
			startingSpawnerCount = countSpawners(client);
			minedSpawnerCount = 0;
			miningTarget = findSpawner(client);
			if (miningTarget == null) {
				finish(client, "No spawner is within mining reach.");
				return;
			}
			state = State.MINING;
			info(client, "Player " + detectedPlayerName + " detected; protecting nearby spawners.");
		}

		switch (state) {
			case MINING -> mineNextSpawner(client);
			case CONFIRMING -> confirmInventory(client);
			case GOING_TO_CHEST -> goToEnderChest(client);
			case OPENING_CHEST -> openEnderChest(client);
			case DEPOSITING -> depositSpawners(client);
			case MONITORING -> {
			}
		}
	}

	private void mineNextSpawner(MinecraftClient client) {
		if (client.currentScreen != null) {
			stopBreaking();
			return;
		}
		if (miningTarget == null || !client.world.getBlockState(miningTarget).isOf(Blocks.SPAWNER)) {
			if (miningTarget != null) {
				minedSpawnerCount++;
			}
			miningTarget = findSpawner(client);
			if (miningTarget == null) {
				state = State.CONFIRMING;
				confirmingSince = System.currentTimeMillis();
				stopBreaking();
				return;
			}
		}

		int silkTouchSlot = findSilkTouchPickaxe(client);
		if (silkTouchSlot < 0) {
			finish(client, "The Silk Touch pickaxe is no longer in your hotbar.");
			return;
		}
		if (client.player.getInventory().getSelectedSlot() != silkTouchSlot) {
			if (previousSelectedSlot < 0) {
				previousSelectedSlot = client.player.getInventory().getSelectedSlot();
			}
			client.player.getInventory().setSelectedSlot(silkTouchSlot);
		}

		aimAt(client, miningTarget);
		if (!(client.crosshairTarget instanceof BlockHitResult hit)
				|| !hit.getBlockPos().equals(miningTarget)) {
			stopBreaking();
			return;
		}

		if (!client.interactionManager.updateBlockBreakingProgress(miningTarget, hit.getSide())) {
			client.interactionManager.attackBlock(miningTarget, hit.getSide());
		}
		client.player.swingHand(Hand.MAIN_HAND);
	}

	private void confirmInventory(MinecraftClient client) {
		long now = System.currentTimeMillis();
		if (now - confirmingSince < confirmationDelay.value()) {
			return;
		}
		int collected = countSpawners(client) - startingSpawnerCount;
		if (collected >= minedSpawnerCount) {
			if (storeInEnderChest.value()) {
				enderChestTarget = findEnderChest(client);
				if (enderChestTarget == null) {
					finish(client, "No Ender Chest was found within 16 blocks; spawners remain in inventory.");
					return;
				}
				state = State.GOING_TO_CHEST;
				stateTicks = 0;
			} else {
				finish(client, "Confirmed " + minedSpawnerCount + " spawner(s) in your inventory.");
			}
			return;
		}
		if (now - lastWarningAt >= WARNING_INTERVAL_MS) {
			info(client, "Waiting for mined spawners to enter inventory: "
					+ Math.max(0, collected) + "/" + minedSpawnerCount + " confirmed.");
			lastWarningAt = now;
		}
	}

	private void goToEnderChest(MinecraftClient client) {
		stopBreaking();
		if (client.currentScreen != null) {
			stopMoving();
			return;
		}
		if (enderChestTarget == null || !client.world.getBlockState(enderChestTarget).isOf(Blocks.ENDER_CHEST)) {
			enderChestTarget = findEnderChest(client);
			if (enderChestTarget == null) {
				finish(client, "No nearby Ender Chest remains; spawners are safe in inventory.");
				return;
			}
		}
		stateTicks++;
		if (client.player.squaredDistanceTo(Vec3d.ofCenter(enderChestTarget)) <= 9.0D) {
			stopMoving();
			state = State.OPENING_CHEST;
			stateTicks = 0;
			return;
		}
		if (stateTicks > 400) {
			finish(client, "Could not reach the Ender Chest; spawners remain in inventory.");
			return;
		}

		aimAt(client, enderChestTarget);
		startMoving(client);
	}

	private void openEnderChest(MinecraftClient client) {
		stopMoving();
		if (isEnderChestOpen(client)) {
			state = State.DEPOSITING;
			stateTicks = 0;
			clickCooldown = 0;
			return;
		}
		if (client.currentScreen != null) {
			return;
		}
		if (enderChestTarget == null || !client.world.getBlockState(enderChestTarget).isOf(Blocks.ENDER_CHEST)) {
			finish(client, "The Ender Chest is unavailable; spawners remain in inventory.");
			return;
		}
		if (++stateTicks > 100) {
			finish(client, "The Ender Chest could not be opened; spawners remain in inventory.");
			return;
		}
		if (stateTicks % 5 == 0) {
			aimAt(client, enderChestTarget);
			BlockHitResult hit = new BlockHitResult(
					Vec3d.ofCenter(enderChestTarget), Direction.UP, enderChestTarget, false);
			client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
		}
	}

	private void depositSpawners(MinecraftClient client) {
		if (!isEnderChestOpen(client)
				|| !(client.player.currentScreenHandler instanceof GenericContainerScreenHandler handler)) {
			state = State.OPENING_CHEST;
			stateTicks = 0;
			return;
		}
		if (clickCooldown > 0) {
			clickCooldown--;
			return;
		}

		int containerSlots = handler.slots.size() - 36;
		for (int slot = containerSlots; slot < handler.slots.size(); slot++) {
			if (handler.getSlot(slot).getStack().isOf(Items.SPAWNER)) {
				client.interactionManager.clickSlot(handler.syncId, slot, 0,
						SlotActionType.QUICK_MOVE, client.player);
				clickCooldown = 4;
				stateTicks++;
				if (stateTicks > 200) {
					closeContainer(client);
					finish(client, "The Ender Chest could not accept every spawner.");
				}
				return;
			}
		}

		closeContainer(client);
		finish(client, "Confirmed " + minedSpawnerCount + " spawner(s); spawners stored in the Ender Chest.");
	}

	private BlockPos findEnderChest(MinecraftClient client) {
		BlockPos center = client.player.getBlockPos();
		BlockPos nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (int x = -16; x <= 16; x++) {
			for (int y = -4; y <= 4; y++) {
				for (int z = -16; z <= 16; z++) {
					BlockPos candidate = center.add(x, y, z);
					if (!client.world.getBlockState(candidate).isOf(Blocks.ENDER_CHEST)) {
						continue;
					}
					double distance = client.player.squaredDistanceTo(Vec3d.ofCenter(candidate));
					if (distance < nearestDistance) {
						nearest = candidate.toImmutable();
						nearestDistance = distance;
					}
				}
			}
		}
		return nearest;
	}

	private Threat findThreat(MinecraftClient client) {
		Threat nearest = null;
		double maxDistanceSquared = (double) triggerDistance.value() * triggerDistance.value();
		for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
			if (player == client.player || !player.isAlive() || player.isSpectator()
					|| isIgnored(player.getName().getString())) {
				continue;
			}
			double distanceSquared = client.player.squaredDistanceTo(player);
			if (distanceSquared > maxDistanceSquared) {
				continue;
			}
			double distance = Math.sqrt(distanceSquared);
			if (nearest == null || distance < nearest.distance()) {
				nearest = new Threat(player.getName().getString(), distance);
			}
		}
		return nearest;
	}

	private boolean isIgnored(String name) {
		for (String ignored : ignoredPlayerNames.value().split(",")) {
			if (!ignored.isBlank() && ignored.trim().equalsIgnoreCase(name)) {
				return true;
			}
		}
		return false;
	}

	private BlockPos findSpawner(MinecraftClient client) {
		BlockPos center = client.player.getBlockPos();
		BlockPos nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
			for (int y = -SEARCH_RADIUS; y <= SEARCH_RADIUS; y++) {
				for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
					if (x * x + y * y + z * z > SEARCH_RADIUS * SEARCH_RADIUS) {
						continue;
					}
					BlockPos candidate = center.add(x, y, z);
					if (!client.world.getBlockState(candidate).isOf(Blocks.SPAWNER)
							|| client.player.squaredDistanceTo(Vec3d.ofCenter(candidate)) > 25.0D) {
						continue;
					}
					double distance = client.player.squaredDistanceTo(Vec3d.ofCenter(candidate));
					if (distance < nearestDistance) {
						nearest = candidate.toImmutable();
						nearestDistance = distance;
					}
				}
			}
		}
		return nearest;
	}

	private int findSilkTouchPickaxe(MinecraftClient client) {
		var silkTouch = client.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT)
				.getEntry(Enchantments.SILK_TOUCH.getValue());
		if (silkTouch.isEmpty()) {
			return -1;
		}
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = client.player.getInventory().getStack(slot);
			if (stack.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(stack.getItem())
					.getPath().endsWith("_pickaxe")) {
				continue;
			}
			if (EnchantmentHelper.getLevel(silkTouch.get(), stack) > 0) {
				return slot;
			}
		}
		return -1;
	}

	private void aimAt(MinecraftClient client, BlockPos target) {
		Vec3d direction = Vec3d.ofCenter(target).subtract(client.player.getEyePos());
		double horizontalDistance = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
		float targetYaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
		float targetPitch = (float) -Math.toDegrees(Math.atan2(direction.y, horizontalDistance));
		float yawDelta = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());
		float pitchDelta = targetPitch - client.player.getPitch();
		client.player.setYaw(client.player.getYaw() + MathHelper.clamp(yawDelta, -8.0F, 8.0F));
		client.player.setPitch(client.player.getPitch() + MathHelper.clamp(pitchDelta, -8.0F, 8.0F));
	}

	private void startMoving(MinecraftClient client) {
		if (!changedMovementKeys) {
			previousForwardPressed = client.options.forwardKey.isPressed();
			previousSprintPressed = client.options.sprintKey.isPressed();
			changedMovementKeys = true;
		}
		client.options.forwardKey.setPressed(true);
		client.options.sprintKey.setPressed(true);
	}

	private void stopMoving() {
		if (!changedMovementKeys) {
			return;
		}
		MinecraftClient client = MinecraftClient.getInstance();
		client.options.forwardKey.setPressed(previousForwardPressed);
		client.options.sprintKey.setPressed(previousSprintPressed);
		changedMovementKeys = false;
	}

	private int countSpawners(MinecraftClient client) {
		int count = 0;
		for (int slot = 0; slot < client.player.getInventory().size(); slot++) {
			ItemStack stack = client.player.getInventory().getStack(slot);
			if (stack.isOf(Items.SPAWNER)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	private void finish(MinecraftClient client, String message) {
		info(client, "Spawner Protect: " + message);
		sendWebhook(client, message);
		setEnabled(false);
	}

	private static void info(MinecraftClient client, String message) {
		if (client.player != null) {
			client.player.sendMessage(Text.literal(message), false);
		}
	}

	private void stopBreaking() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.interactionManager != null && client.interactionManager.isBreakingBlock()) {
			client.interactionManager.cancelBlockBreaking();
		}
	}

	private void restoreSelectedSlot() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (previousSelectedSlot >= 0 && client.player != null) {
			client.player.getInventory().setSelectedSlot(previousSelectedSlot);
		}
		previousSelectedSlot = -1;
	}

	private void closeContainer(MinecraftClient client) {
		if (client.player != null && client.player.currentScreenHandler != client.player.playerScreenHandler) {
			client.player.networkHandler.sendPacket(
					new CloseHandledScreenC2SPacket(client.player.currentScreenHandler.syncId));
		}
	}

	private boolean isEnderChestOpen(MinecraftClient client) {
		return client.currentScreen instanceof GenericContainerScreen screen
				&& client.player != null
				&& client.player.currentScreenHandler instanceof GenericContainerScreenHandler handler
				&& handler.slots.size() > 46
				&& screen.getTitle().getString().equals(Text.translatable("container.enderchest").getString());
	}

	private void sendWebhook(MinecraftClient client, String message) {
		String url = webhook.value().trim();
		if (url.isEmpty()) {
			return;
		}
		if (!isValidWebhook(url)) {
			LOGGER.warn("Spawner Protect webhook is not a valid HTTPS webhook URL.");
			return;
		}

		String payload = "{\"content\":\"Spawner Protect: " + escapeJson(message)
				+ "\\nPlayer: " + escapeJson(client.getSession().getUsername())
				+ "\\nDetected player: " + escapeJson(detectedPlayerName)
				+ "\\nMined spawners: " + minedSpawnerCount + "\"}";
		Thread thread = new Thread(() -> {
			try {
				postWebhook(url, payload);
			} catch (IOException | IllegalArgumentException exception) {
				LOGGER.warn("Spawner Protect webhook request failed: {}",
						exception.getClass().getSimpleName());
			}
		}, "birowo-spawner-protect-webhook");
		thread.setDaemon(true);
		thread.start();
	}

	private static void postWebhook(String url, String payload) throws IOException {
		HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
		connection.setConnectTimeout(3_000);
		connection.setReadTimeout(3_000);
		connection.setRequestMethod("POST");
		connection.setRequestProperty("Content-Type", "application/json");
		connection.setDoOutput(true);
		byte[] body = payload.getBytes(StandardCharsets.UTF_8);
		connection.setFixedLengthStreamingMode(body.length);
		try {
			try (OutputStream output = connection.getOutputStream()) {
				output.write(body);
			}
			int status = connection.getResponseCode();
			if (status < 200 || status >= 300) {
				throw new IOException("Webhook returned HTTP " + status);
			}
		} finally {
			connection.disconnect();
		}
	}

	private static boolean isValidWebhook(String url) {
		try {
			URI uri = URI.create(url);
			return "https".equalsIgnoreCase(uri.getScheme())
					&& uri.getHost() != null
					&& uri.getUserInfo() == null
					&& uri.getPath() != null
					&& uri.getPath().contains("/api/webhooks/");
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	private static String escapeJson(String value) {
		return value.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\n", "\\n")
				.replace("\r", "\\r");
	}

	private void reset() {
		miningTarget = null;
		enderChestTarget = null;
		previousSelectedSlot = -1;
		startingSpawnerCount = 0;
		minedSpawnerCount = 0;
		stateTicks = 0;
		clickCooldown = 0;
		confirmingSince = 0L;
		lastWarningAt = 0L;
		state = State.MONITORING;
		detectedPlayerName = "unknown";
		changedMovementKeys = false;
		previousForwardPressed = false;
		previousSprintPressed = false;
	}

	private enum State {
		MONITORING,
		MINING,
		CONFIRMING,
		GOING_TO_CHEST,
		OPENING_CHEST,
		DEPOSITING
	}

	private record Threat(String name, double distance) {
	}
}
