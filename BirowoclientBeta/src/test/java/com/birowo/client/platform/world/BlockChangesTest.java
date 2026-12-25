package com.birowo.client.platform.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import net.minecraft.util.math.BlockPos;

class BlockChangesTest {
	@Test
	void notifiesEveryListenerAndRemovesOnlyTheClosedSubscription() {
		AtomicInteger firstCalls = new AtomicInteger();
		AtomicInteger secondCalls = new AtomicInteger();
		BlockChanges.Subscription first = BlockChanges.listen((pos, state) -> firstCalls.incrementAndGet());
		BlockChanges.Subscription second = BlockChanges.listen((pos, state) -> secondCalls.incrementAndGet());

		try {
			BlockChanges.changed(BlockPos.ORIGIN, null);
			first.close();
			BlockChanges.changed(BlockPos.ORIGIN, null);
		} finally {
			first.close();
			second.close();
		}

		assertEquals(1, firstCalls.get());
		assertEquals(2, secondCalls.get());
	}
}
