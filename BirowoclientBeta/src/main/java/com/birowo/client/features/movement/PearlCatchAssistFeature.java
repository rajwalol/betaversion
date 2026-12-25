package com.birowo.client.features.movement;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.util.AngleMath;
import com.birowo.client.platform.rotation.ServerRotation;

/**
 * Throws an ender pearl, then a wind charge at the same launch rotation.
 */
public final class PearlCatchAssistFeature extends Feature {
	private final ConfigValue<Boolean> autoAimUp = setting(
			ConfigValues.ofBoolean("auto_aim_up", true));
	private final ConfigValue<Double> launchPitch = setting(
			ConfigValues.ofDouble("launch_pitch", -80.0D, -90.0D, 0.0D, 1.0D));
	private final ConfigValue<Integer> chargeDelay = setting(
			ConfigValues.ofInt("charge_delay", 2, 0, 20));
	private final ConfigValue<Boolean> swapBack = setting(
			ConfigValues.ofBoolean("swap_back", true));

	private int selectedSlot = -1;
	private boolean pearlThrown;
	private int holdTicksRemaining;
	private boolean aimInitialized;
	private float initialYaw;
	private float targetPitch;
	private float targetYaw;
	private float targetPitchCurrent;

	public PearlCatchAssistFeature() {
		super("pearlcatchassist", "Pearl Catch Assist",
				"Throws a pearl, then a wind charge to catch it.",
				FeatureCategory.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		resetSequence();
	}

	@Override
	protected void onDisable() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (swapBack.value() && selectedSlot != -1 && client.player != null) {
			client.player.getInventory().setSelectedSlot(selectedSlot);
		}
		ServerRotation.clear();
		resetSequence();
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.interactionManager == null || client.world == null
				|| client.player.networkHandler == null) {
			return;
		}

		if (client.currentScreen != null) {
			setEnabled(false);
			return;
		}

		boolean aimReady = true;
		if (autoAimUp.value()) {
			if (!aimInitialized) {
				initialYaw = client.player.getYaw();
				targetPitch = launchPitch.value().floatValue();
				aimInitialized = true;
			}
			aimReady = aimAtLaunch(client);
		} else {
			ServerRotation.clear();
		}

		if (!pearlThrown) {
			int pearlSlot = findHotbarItem(client, Items.ENDER_PEARL);
			int windChargeSlot = findHotbarItem(client, Items.WIND_CHARGE);
			if (pearlSlot < 0 || windChargeSlot < 0) {
				client.player.sendMessage(Text.literal(pearlSlot < 0
						? "Pearl Catch Assist · No ender pearl in hotbar"
						: "Pearl Catch Assist · No wind charge in hotbar"), false);
				setEnabled(false);
				return;
			}

			ItemStack pearl = client.player.getInventory().getStack(pearlSlot);
			if (client.player.getItemCooldownManager().isCoolingDown(pearl)) {
				client.player.sendMessage(Text.literal(
						"Pearl Catch Assist · Ender pearl is on cooldown"), false);
				setEnabled(false);
				return;
			}

			if (autoAimUp.value() && !aimReady) {
				return;
			}

			selectedSlot = client.player.getInventory().getSelectedSlot();
			useHotbarItem(client, pearlSlot);
			pearlThrown = true;
			holdTicksRemaining = chargeDelay.value();
			if (holdTicksRemaining > 0) {
				return;
			}
		} else if (holdTicksRemaining > 0) {
			holdTicksRemaining--;
			if (holdTicksRemaining > 0) {
				return;
			}
		}

		int windChargeSlot = findHotbarItem(client, Items.WIND_CHARGE);
		if (windChargeSlot >= 0) {
			useHotbarItem(client, windChargeSlot);
		}
		setEnabled(false);
	}

	private boolean aimAtLaunch(MinecraftClient client) {
		targetYaw = stepAngleProportional(client.player.getYaw(), initialYaw);
		targetPitchCurrent = MathHelper.clamp(
				stepAngleProportional(client.player.getPitch(), targetPitch), -90.0F, 90.0F);
		client.player.setYaw(targetYaw);
		client.player.setPitch(targetPitchCurrent);
		ServerRotation.set(targetYaw, targetPitchCurrent);
		return AngleMath.distance(initialYaw, targetYaw) <= 0.8F
				&& Math.abs(targetPitch - targetPitchCurrent) <= 0.8F;
	}

	private static float stepAngleProportional(float current, float target) {
		float difference = MathHelper.wrapDegrees(target - current);
		float absolute = Math.abs(difference);
		if (absolute < 0.0001F) {
			return current;
		}

		float step = absolute * 0.5F;
		step = Math.min(step, 60.0F);
		step = Math.max(step, 8.0F);
		step = Math.min(step, absolute);
		return current + Math.copySign(step, difference);
	}

	private static int findHotbarItem(MinecraftClient client, Item item) {
		for (int slot = 0; slot < 9; slot++) {
			if (client.player.getInventory().getStack(slot).isOf(item)) {
				return slot;
			}
		}
		return -1;
	}

	private static void useHotbarItem(MinecraftClient client, int slot) {
		client.player.getInventory().setSelectedSlot(slot);
		client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
		client.player.swingHand(Hand.MAIN_HAND);
	}

	private void resetSequence() {
		selectedSlot = -1;
		pearlThrown = false;
		holdTicksRemaining = 0;
		aimInitialized = false;
		initialYaw = 0.0F;
		targetPitch = 0.0F;
		targetYaw = 0.0F;
		targetPitchCurrent = 0.0F;
	}
}
