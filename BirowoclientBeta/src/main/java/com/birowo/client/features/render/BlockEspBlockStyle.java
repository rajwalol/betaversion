package com.birowo.client.features.render;

import com.birowo.client.core.config.EspShape;

public record BlockEspBlockStyle(int color) {
	public static final BlockEspBlockStyle DEFAULT = new BlockEspBlockStyle(0xFF00FFC8);
}
