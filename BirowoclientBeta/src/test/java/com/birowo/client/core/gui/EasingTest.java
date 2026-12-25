package com.birowo.client.core.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EasingTest {
	@Test
	void backOutStartsAndEndsAtItsBounds() {
		assertEquals(0.0F, Easing.backOut(0.0F));
		assertEquals(1.0F, Easing.backOut(1.0F));
	}

	@Test
	void backOutAddsASmallPopNearTheEnd() {
		assertTrue(Easing.backOut(0.7F) > 1.0F);
		assertTrue(Easing.backOut(0.7F) < 1.1F);
	}
}
