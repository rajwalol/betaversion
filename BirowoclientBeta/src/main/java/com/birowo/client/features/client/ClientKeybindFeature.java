package com.birowo.client.features.client;

import java.util.Objects;
import java.util.function.IntConsumer;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.util.InputUtil;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Configures the key that opens the client interface.
 */
public final class ClientKeybindFeature extends Feature {
	private final ConfigValue<Integer> menuKey = setting(
			ConfigValues.ofInt("menu_key", GLFW.GLFW_KEY_R, 0, 348));
	private final IntConsumer applyKey;
	private int appliedKey = Integer.MIN_VALUE;

	public ClientKeybindFeature(IntConsumer applyKey) {
		super("client-keybind", "Client Keybind", "Selects the key that opens the client interface.",
				FeatureCategory.CLIENT);
		this.applyKey = Objects.requireNonNull(applyKey, "applyKey");
		menuKey.format(key -> InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString());
	}

	@Override
	protected boolean canChangeEnabledState(boolean enabled) {
		return enabled;
	}

	@Override
	public void onTick() {
		updateBinding();
	}

	private void updateBinding() {
		int key = menuKey.value();
		if (key != appliedKey) {
			applyKey.accept(key);
			appliedKey = key;
		}
	}
}
