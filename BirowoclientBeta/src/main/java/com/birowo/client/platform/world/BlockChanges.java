package com.birowo.client.platform.world;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

/**
 * Tells the client that a block of the world has changed.
 *
 * <p>The game does not say anything when a block is broken or placed; it only changes the block
 * and goes on. The overlay of the blocks has to know about it all the same, so that a block that
 * is mined disappears at once and a block that is placed appears at once.
 *
 * <p>The telling is done through a hook rather than through the features themselves, because the
 * change is seen in a mixin, which is not allowed to know about the features.
 */
public final class BlockChanges {
	private static final CopyOnWriteArrayList<BiConsumer<BlockPos, BlockState>> listeners =
			new CopyOnWriteArrayList<>();

	private BlockChanges() {
	}

	/**
	 * Asks to be told when a block changes.
	 *
	 * @param listener what is told
	 * @return a handle that removes this listener
	 */
	public static Subscription listen(BiConsumer<BlockPos, BlockState> listener) {
		BiConsumer<BlockPos, BlockState> registered = Objects.requireNonNull(listener, "listener");
		listeners.add(registered);
		return () -> listeners.remove(registered);
	}

	/**
	 * Says that a block has changed.
	 *
	 * @param pos   the place of the block
	 * @param state the state the block has now
	 */
	public static void changed(BlockPos pos, BlockState state) {
		BlockPos stablePos = pos.toImmutable();
		for (BiConsumer<BlockPos, BlockState> listener : listeners) {
			listener.accept(stablePos, state);
		}
	}

	@FunctionalInterface
	public interface Subscription extends AutoCloseable {
		@Override
		void close();
	}
}
