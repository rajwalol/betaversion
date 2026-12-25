package com.birowo.client.features.misc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Reduces the client-side use cooldown for supported items.
 */
public final class FastPlaceFeature extends Feature {
	private static FastPlaceFeature instance;

	private final ConfigValue<Boolean> onlyExperienceBottles = setting(
			ConfigValues.ofBoolean("only_xp", false));
	private final ConfigValue<Boolean> blocks = setting(ConfigValues.ofBoolean("blocks", true));
	private final ConfigValue<Boolean> items = setting(ConfigValues.ofBoolean("items", true));
	private final ConfigValue<Integer> delay = setting(ConfigValues.ofInt("delay", 0, 0, 10));

	public FastPlaceFeature() {
		super("fast-place", "Fast Place", "Reduces the delay between supported item placements.",
				FeatureCategory.MISC);
		instance = this;
		blocks.visibleWhen(() -> !onlyExperienceBottles.value());
		items.visibleWhen(() -> !onlyExperienceBottles.value());
		delay.format(value -> value + " ticks");
	}

	public static int cooldownAfterItemUse(MinecraftClient client) {
		FastPlaceFeature feature = instance;
		if (feature == null || !feature.enabled() || client.player == null) {
			return -1;
		}

		ItemStack mainHand = client.player.getMainHandStack();
		ItemStack offHand = client.player.getOffHandStack();
		boolean usingExperienceBottle = mainHand.isOf(Items.EXPERIENCE_BOTTLE)
				|| offHand.isOf(Items.EXPERIENCE_BOTTLE);
		if (feature.onlyExperienceBottles.value()) {
			return usingExperienceBottle ? feature.delay.value() : -1;
		}

		if (mainHand.getItem() instanceof BlockItem || offHand.getItem() instanceof BlockItem) {
			return feature.blocks.value() ? feature.delay.value() : -1;
		}

		boolean hasUsableItem = !isExcluded(mainHand) && !mainHand.isEmpty()
				|| !isExcluded(offHand) && !offHand.isEmpty();
		return feature.items.value() && hasUsableItem ? feature.delay.value() : -1;
	}

	private static boolean isExcluded(ItemStack stack) {
		return stack.isOf(Items.BOW)
				|| stack.isOf(Items.CROSSBOW)
				|| stack.isOf(Items.TRIDENT)
				|| stack.isOf(Items.FIREWORK_ROCKET)
				|| stack.isOf(Items.ENDER_PEARL)
				|| stack.isOf(Items.END_CRYSTAL);
	}
}
