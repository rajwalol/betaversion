package com.birowo.client.features.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.util.NeighbourFaces;
import com.birowo.client.platform.render.CameraView;
import com.birowo.client.platform.render.ShapeRenderer;
import com.birowo.client.platform.render.WorldLayers;
import com.birowo.client.platform.render.WorldRenderable;

/**
 * Marks storage and utility blocks in chunks that are already loaded by the client.
 */
public final class StorageEspFeature extends Feature implements WorldRenderable {
	private final ConfigValue<Boolean> chests = setting(ConfigValues.ofBoolean("chests", true));
	private final ConfigValue<Boolean> enderChests = setting(ConfigValues.ofBoolean("ender_chests", true));
	private final ConfigValue<Boolean> shulkerBoxes = setting(ConfigValues.ofBoolean("shulker_boxes", true));
	private final ConfigValue<Boolean> useShulkerDyes = setting(ConfigValues.ofBoolean("use_shulker_dyes", true));
	private final ConfigValue<Boolean> barrels = setting(ConfigValues.ofBoolean("barrels", true));
	private final ConfigValue<Boolean> furnaces = setting(ConfigValues.ofBoolean("furnaces", true));
	private final ConfigValue<Boolean> hoppers = setting(ConfigValues.ofBoolean("hoppers", true));
	private final ConfigValue<Boolean> spawners = setting(ConfigValues.ofBoolean("spawners", true));
	private final ConfigValue<Boolean> enchantingTables = setting(ConfigValues.ofBoolean("enchanting_tables", true));
	private final ConfigValue<Boolean> movingPistons = setting(ConfigValues.ofBoolean("moving_pistons", true));
	private final ConfigValue<Boolean> filled = setting(ConfigValues.ofBoolean("filled", true));
	private final ConfigValue<Boolean> tracers = setting(ConfigValues.ofBoolean("tracers", true));
	private final ConfigValue<Integer> range = setting(ConfigValues.ofInt("range", 8, 1, 16));
	private final ConfigValue<Integer> maxRender = setting(ConfigValues.ofInt("max_render", 256, 1, 1024));
	private final ConfigValue<Integer> fillOpacity = setting(ConfigValues.ofInt("fill_opacity", 48, 0, 255));
	private final ConfigValue<Integer> outlineOpacity = setting(ConfigValues.ofInt("outline_opacity", 230, 0, 255));
	private final ConfigValue<Double> tracerWidth = setting(ConfigValues.ofDouble("tracer_width", 1.0D, 0.1D, 5.0D, 0.1D));

	private final ConfigValue<Integer> chestColor = setting(ConfigValues.ofColor("chest_color", 0xFFFFA000));
	private final ConfigValue<Integer> enderChestColor = setting(ConfigValues.ofColor("ender_chest_color", 0xFF9933FF));
	private final ConfigValue<Integer> shulkerColor = setting(ConfigValues.ofColor("shulker_color", 0xFF40C0FF));
	private final ConfigValue<Integer> barrelColor = setting(ConfigValues.ofColor("barrel_color", 0xFFFFB347));
	private final ConfigValue<Integer> furnaceColor = setting(ConfigValues.ofColor("furnace_color", 0xFFB0B0B0));
	private final ConfigValue<Integer> hopperColor = setting(ConfigValues.ofColor("hopper_color", 0xFFAAAAAA));
	private final ConfigValue<Integer> spawnerColor = setting(ConfigValues.ofColor("spawner_color", 0xFFFF4040));
	private final ConfigValue<Integer> enchantingColor = setting(ConfigValues.ofColor("enchanting_color", 0xFFAA55FF));
	private final ConfigValue<Integer> pistonColor = setting(ConfigValues.ofColor("piston_color", 0xFF55DD55));

	private ClientWorld world;
	private List<StorageBlock> visibleBlocks = List.of();
	private int ticksUntilScan;

	public StorageEspFeature() {
		super("storageesp", "Storage ESP",
				"Highlights storage blocks in loaded chunks through terrain.", FeatureCategory.RENDER);
		fillOpacity.format(value -> Math.round(value * 100.0F / 255.0F) + "%");
		outlineOpacity.format(value -> Math.round(value * 100.0F / 255.0F) + "%");
		tracerWidth.format(value -> String.format(java.util.Locale.ROOT, "%.1f px", value));
	}

	@Override
	protected void onEnable() {
		clearScan();
		ticksUntilScan = 0;
	}

	@Override
	protected void onDisable() {
		clearScan();
		ticksUntilScan = 0;
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			clearScan();
			ticksUntilScan = 0;
			return;
		}

		if (world != client.world) {
			clearScan();
			world = client.world;
			ticksUntilScan = 0;
		}

		if (ticksUntilScan-- > 0) {
			return;
		}
		ticksUntilScan = 10;
		scanLoadedChunks(client);
	}

	private void scanLoadedChunks(MinecraftClient client) {
		if (!anyBlockTypeEnabled()) {
			visibleBlocks = List.of();
			return;
		}

		int centreX = client.player.getChunkPos().x;
		int centreZ = client.player.getChunkPos().z;
		int chunkRange = Math.min(range.value(), client.options.getViewDistance().getValue() + 1);
		Map<BlockPos, Block> found = new HashMap<>();

		for (int chunkX = centreX - chunkRange; chunkX <= centreX + chunkRange; chunkX++) {
			for (int chunkZ = centreZ - chunkRange; chunkZ <= centreZ + chunkRange; chunkZ++) {
				if (!world.isChunkLoaded(chunkX, chunkZ)) {
					continue;
				}

				WorldChunk chunk = world.getChunkManager().getWorldChunk(chunkX, chunkZ);
				if (chunk == null) {
					continue;
				}

				for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
					Block block = blockEntity.getCachedState().getBlock();
					if (isEnabledStorageBlock(block)) {
						found.put(blockEntity.getPos().toImmutable(), block);
					}
				}
			}
		}

		double playerX = client.player.getX();
		double playerY = client.player.getY();
		double playerZ = client.player.getZ();
		ArrayList<StorageBlock> sorted = new ArrayList<>(found.size());
		found.forEach((pos, block) -> sorted.add(new StorageBlock(pos, block)));
		sorted.sort(Comparator.comparingDouble(storage ->
				squaredDistance(storage.pos(), playerX, playerY, playerZ)));
		visibleBlocks = List.copyOf(sorted);
	}

	private boolean anyBlockTypeEnabled() {
		return chests.value() || enderChests.value() || shulkerBoxes.value() || barrels.value()
				|| furnaces.value() || hoppers.value() || spawners.value() || enchantingTables.value()
				|| movingPistons.value();
	}

	private boolean isEnabledStorageBlock(Block block) {
		if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
			return chests.value();
		}
		if (block == Blocks.ENDER_CHEST) {
			return enderChests.value();
		}
		if (block instanceof ShulkerBoxBlock) {
			return shulkerBoxes.value();
		}
		if (block == Blocks.BARREL) {
			return barrels.value();
		}
		if (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER) {
			return furnaces.value();
		}
		if (block == Blocks.HOPPER) {
			return hoppers.value();
		}
		if (block == Blocks.SPAWNER) {
			return spawners.value();
		}
		if (block == Blocks.ENCHANTING_TABLE) {
			return enchantingTables.value();
		}
		return block == Blocks.MOVING_PISTON && movingPistons.value();
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null || world != client.world || visibleBlocks.isEmpty()) {
			return;
		}

		Camera camera = client.gameRenderer.getCamera();
		Vec3d eye = camera.getCameraPos();
		var matrices = context.matrices().peek();
		VertexConsumer lines = context.consumers().getBuffer(WorldLayers.linesNoDepth());
		VertexConsumer fills = filled.value() && fillOpacity.value() > 0
				? context.consumers().getBuffer(WorldLayers.filledBoxNoDepth())
				: null;

		int count = Math.min(maxRender.value(), visibleBlocks.size());
		for (int index = 0; index < count; index++) {
			StorageBlock storage = visibleBlocks.get(index);
			BlockPos pos = storage.pos();
			int color = colorFor(storage.block());
			double minX = pos.getX() - eye.x;
			double minY = pos.getY() - eye.y;
			double minZ = pos.getZ() - eye.z;
			double maxX = minX + 1.0D;
			double maxY = minY + 1.0D;
			double maxZ = minZ + 1.0D;

			if (fills != null) {
				int fillColor = withAlpha(color, fillOpacity.value());
				for (int face : NeighbourFaces.ALL) {
					ShapeRenderer.drawBoxFace(fills, matrices, face, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
				}
			}

			ShapeRenderer.drawBoxEdges(lines, matrices, minX, minY, minZ, maxX, maxY, maxZ,
					withAlpha(color, outlineOpacity.value()), 1.0F);

			if (tracers.value()) {
				Vec3d target = new Vec3d(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
				Vec3d start = CameraView.start(camera, target);
				if (start != null) {
					ShapeRenderer.drawSegment(lines, matrices,
							start.x - eye.x, start.y - eye.y, start.z - eye.z,
							target.x - eye.x, target.y - eye.y, target.z - eye.z,
							withAlpha(color, outlineOpacity.value()), tracerWidth.value().floatValue());
				}
			}
		}
	}

	private int colorFor(Block block) {
		if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
			return chestColor.value();
		}
		if (block == Blocks.ENDER_CHEST) {
			return enderChestColor.value();
		}
		if (block instanceof ShulkerBoxBlock) {
			return shulkerColor(((ShulkerBoxBlock) block).getColor(),
					shulkerColor.value(), useShulkerDyes.value());
		}
		if (block == Blocks.BARREL) {
			return barrelColor.value();
		}
		if (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER) {
			return furnaceColor.value();
		}
		if (block == Blocks.HOPPER) {
			return hopperColor.value();
		}
		if (block == Blocks.SPAWNER) {
			return spawnerColor.value();
		}
		if (block == Blocks.ENCHANTING_TABLE) {
			return enchantingColor.value();
		}
		return pistonColor.value();
	}

	static int shulkerColor(DyeColor dye, int fallbackColor, boolean useDyeColor) {
		if (useDyeColor && dye != null) {
			return 0xFF000000 | dye.getEntityColor() & 0x00FFFFFF;
		}
		return fallbackColor;
	}

	private static double squaredDistance(BlockPos pos, double x, double y, double z) {
		double dx = pos.getX() + 0.5D - x;
		double dy = pos.getY() + 0.5D - y;
		double dz = pos.getZ() + 0.5D - z;
		return dx * dx + dy * dy + dz * dz;
	}

	private static int withAlpha(int color, int alpha) {
		return (color & 0x00FFFFFF) | Math.max(0, Math.min(255, alpha)) << 24;
	}

	private void clearScan() {
		world = null;
		visibleBlocks = List.of();
	}

	private record StorageBlock(BlockPos pos, Block block) {
	}
}
