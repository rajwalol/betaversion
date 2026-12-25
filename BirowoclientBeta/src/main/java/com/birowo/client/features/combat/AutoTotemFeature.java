package com.birowo.client.features.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.platform.combat.AutoInventoryTotemController;

/**
 * Moves a totem from the inventory into an empty offhand at low health.
 */
public final class AutoTotemFeature extends Feature {
	private final ConfigValue<Double> health = setting(ConfigValues.ofDouble("health", 20.0D, 1.0D, 20.0D, 0.5D));
	private final ConfigValue<Integer> delay = setting(ConfigValues.ofInt("delay", 1, 0, 20));
	private int tickCounter;

	public AutoTotemFeature() {
		super("auto-totem", "Auto Totem", "Equips a totem in the offhand when health is low.",
				FeatureCategory.COMBAT);
		health.format(value -> String.format("%.1f", value));
		delay.format(value -> value + " ticks");
	}

	@Override
	protected void onEnable() {
		tickCounter = 0;
	}

	@Override
	public void onTick() {
		if (AutoInventoryTotemFeature.isEnabled()) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.interactionManager == null || client.currentScreen != null) {
			return;
		}

		if (tickCounter++ < delay.value()) {
			return;
		}
		tickCounter = 0;

		if (client.player.getHealth() + client.player.getAbsorptionAmount() > health.value()
				|| !client.player.getOffHandStack().isEmpty()) {
			return;
		}

		for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
			if (!client.player.getInventory().getStack(inventorySlot).isOf(Items.TOTEM_OF_UNDYING)) {
				continue;
			}

			int handlerSlot = inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
			if (handlerSlot >= 0) {
				client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId,
						handlerSlot, 40, SlotActionType.SWAP, client.player);
			}
			return;
		}
	}
}
