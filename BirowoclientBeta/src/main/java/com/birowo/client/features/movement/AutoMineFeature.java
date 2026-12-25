package com.birowo.client.features.movement;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

/**
 * Corz-style automatic mining along the player's initial direction.
 */
public final class AutoMineFeature extends Feature {
	private final ConfigValue<Double> pitch = setting(
			ConfigValues.ofDouble("pitch", 0.0D, -90.0D, 90.0D, 1.0D));
	private final ConfigValue<Boolean> lockPitch = setting(
			ConfigValues.ofBoolean("lock_pitch", true));
	private final ConfigValue<Boolean> lockYaw = setting(
			ConfigValues.ofBoolean("lock_yaw", true));
	private final ConfigValue<Boolean> autoForward = setting(
			ConfigValues.ofBoolean("auto_forward", true));
	private final ConfigValue<Boolean> autoBreak = setting(
			ConfigValues.ofBoolean("auto_break", true));
	private final ConfigValue<Boolean> avoidLava = setting(
			ConfigValues.ofBoolean("avoid_lava", true));
	private final ConfigValue<Integer> scanRange = setting(
			ConfigValues.ofInt("scan_range", 4, 1, 8));

	private float yaw;
	private int avoidTicksRemaining;
	private Direction avoidDirection;
	private boolean autoMining;

	public AutoMineFeature() {
		super("automine", "Auto Mine",
				"Automatically mines ahead and reroutes around lava.",
				FeatureCategory.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null) {
			yaw = client.player.getYaw();
		}
		avoidTicksRemaining = 0;
		avoidDirection = null;
		autoMining = false;
	}

	@Override
	protected void onDisable() {
		MinecraftClient client = MinecraftClient.getInstance();
		stopMining(client);
		if (client.options != null) {
			client.options.forwardKey.setPressed(false);
			client.options.leftKey.setPressed(false);
			client.options.rightKey.setPressed(false);
			client.options.attackKey.setPressed(false);
		}
		avoidTicksRemaining = 0;
		avoidDirection = null;
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.interactionManager == null) {
			stopMining(client);
			return;
		}

		if (lockPitch.value()) {
			client.player.setPitch(pitch.value().floatValue());
		}
		if (lockYaw.value()) {
			client.player.setYaw(yaw);
		}

		if (avoidLava.value()) {
			if (avoidTicksRemaining > 0) {
				applyAvoidanceMovement(client);
				return;
			}

			Direction hazard = hazardAhead(client);
			if (hazard != null) {
				avoidDirection = saferSide(client);
				avoidTicksRemaining = 8;
				applyAvoidanceMovement(client);
				return;
			}
		}

		releaseStrafeKeys(client);
		client.options.forwardKey.setPressed(autoForward.value());
		if (autoBreak.value()) {
			mineCrosshairBlock(client);
		} else {
			stopMining(client);
		}
	}

	private void mineCrosshairBlock(MinecraftClient client) {
		if (client.currentScreen != null || client.player.isSpectator()
				|| !(client.crosshairTarget instanceof BlockHitResult hit)) {
			stopMining(client);
			return;
		}

		BlockPos pos = hit.getBlockPos();
		BlockState state = client.world.getBlockState(pos);
		if (!isBreakableBlock(client, state, pos)) {
			stopMining(client);
			return;
		}

		if (!client.interactionManager.updateBlockBreakingProgress(pos, hit.getSide())) {
			client.interactionManager.attackBlock(pos, hit.getSide());
		}
		client.player.swingHand(Hand.MAIN_HAND);
		autoMining = true;
		client.options.attackKey.setPressed(false);
	}

	private void stopMining(MinecraftClient client) {
		if (autoMining && client.interactionManager != null
				&& client.interactionManager.isBreakingBlock()) {
			client.interactionManager.cancelBlockBreaking();
		}
		autoMining = false;
		if (client.options != null) {
			client.options.attackKey.setPressed(false);
		}
	}

	private void applyAvoidanceMovement(MinecraftClient client) {
		avoidTicksRemaining--;
		if (lockPitch.value()) {
			client.player.setPitch(pitch.value().floatValue());
		}
		if (lockYaw.value()) {
			client.player.setYaw(yaw);
		}

		Direction forward = Direction.fromHorizontalDegrees(yaw);
		Direction left = forward.rotateYCounterclockwise();
		boolean strafeLeft = avoidDirection == left;
		client.options.leftKey.setPressed(strafeLeft);
		client.options.rightKey.setPressed(!strafeLeft);
		client.options.forwardKey.setPressed(autoForward.value());
		if (autoBreak.value()) {
			mineCrosshairBlock(client);
		} else {
			stopMining(client);
		}

		if (avoidTicksRemaining <= 0) {
			releaseStrafeKeys(client);
			avoidDirection = null;
		}
	}

	private void releaseStrafeKeys(MinecraftClient client) {
		client.options.leftKey.setPressed(false);
		client.options.rightKey.setPressed(false);
	}

	private Direction hazardAhead(MinecraftClient client) {
		BlockPos origin = client.player.getBlockPos();
		Direction forward = Direction.fromHorizontalDegrees(yaw);
		Direction left = forward.rotateYCounterclockwise();
		Direction right = forward.rotateYClockwise();

		for (int distance = 1; distance <= scanRange.value(); distance++) {
			BlockPos ahead = origin.offset(forward, distance);
			for (int height = -1; height <= 2; height++) {
				if (isFireOrLava(client, ahead.up(height))) {
					return forward;
				}
				if (isFireOrLava(client, ahead.offset(left).up(height))
						|| isFireOrLava(client, ahead.offset(right).up(height))) {
					return forward;
				}
			}
		}
		return null;
	}

	private Direction saferSide(MinecraftClient client) {
		Direction forward = Direction.fromHorizontalDegrees(yaw);
		Direction left = forward.rotateYCounterclockwise();
		Direction right = forward.rotateYClockwise();
		return hazardsOnSide(client, left) <= hazardsOnSide(client, right) ? left : right;
	}

	private int hazardsOnSide(MinecraftClient client, Direction side) {
		BlockPos origin = client.player.getBlockPos();
		Direction forward = Direction.fromHorizontalDegrees(yaw);
		int hazards = 0;

		for (int distance = 0; distance <= scanRange.value(); distance++) {
			BlockPos ahead = origin.offset(forward, distance).offset(side, 2);
			for (int height = -1; height <= 2; height++) {
				if (isFireOrLava(client, ahead.up(height))) {
					hazards++;
				}
			}
		}
		return hazards;
	}

	private static boolean isFireOrLava(MinecraftClient client, BlockPos pos) {
		Block block = client.world.getBlockState(pos).getBlock();
		return block == Blocks.LAVA || block == Blocks.FIRE || block == Blocks.SOUL_FIRE;
	}

	private static boolean isBreakableBlock(MinecraftClient client, BlockState state,
			BlockPos pos) {
		return !state.isAir() && !isLiquidBlock(state)
				&& state.getHardness(client.world, pos) >= 0.0F;
	}

	private static boolean isLiquidBlock(BlockState state) {
		Block block = state.getBlock();
		return block == Blocks.WATER || block == Blocks.LAVA;
	}
}
