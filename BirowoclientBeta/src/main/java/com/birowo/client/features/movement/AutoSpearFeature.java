package com.birowo.client.features.movement;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PiercingWeaponComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Executes one spear lunge and optionally swaps back to the previous hotbar slot.
 */
public final class AutoSpearFeature extends Feature {
	private final ConfigValue<Integer> spearSlot = setting(
			ConfigValues.ofInt("spear_slot", 1, 1, 9));
	private final ConfigValue<Boolean> jump = setting(
			ConfigValues.ofBoolean("jump", true));
	private final ConfigValue<Boolean> swapBack = setting(
			ConfigValues.ofBoolean("swap_back", true));

	private int selectedSlot = -1;
	private int phase;

	public AutoSpearFeature() {
		super("autospear", "Auto Spear",
				"Jump and lunge with your spear instantly, then swap back.",
				FeatureCategory.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		selectedSlot = -1;
		phase = 0;
	}

	@Override
	protected void onDisable() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.options != null) {
			client.options.jumpKey.setPressed(false);
		}

		if (swapBack.value() && selectedSlot != -1 && client.player != null
				&& client.player.networkHandler != null) {
			client.player.getInventory().setSelectedSlot(selectedSlot);
		}
		selectedSlot = -1;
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

		if (phase == 0) {
			int spearIndex = spearSlot.value() - 1;
			selectedSlot = client.player.getInventory().getSelectedSlot();
			if (jump.value() && client.player.isOnGround()) {
				client.options.jumpKey.setPressed(true);
			}

			if (selectedSlot != spearIndex) {
				client.player.getInventory().setSelectedSlot(spearIndex);
			}

			ItemStack stack = client.player.getMainHandStack();
			PiercingWeaponComponent piercing = stack.get(DataComponentTypes.PIERCING_WEAPON);
			if (piercing != null) {
				client.interactionManager.attackWithPiercingWeapon(piercing);
				client.player.swingHand(Hand.MAIN_HAND);
			}
			phase = 1;
			return;
		}

		client.options.jumpKey.setPressed(false);
		if (swapBack.value() && selectedSlot != -1) {
			client.player.getInventory().setSelectedSlot(selectedSlot);
		}
		selectedSlot = -1;
		setEnabled(false);
	}
}
