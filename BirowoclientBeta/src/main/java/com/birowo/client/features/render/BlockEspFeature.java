package com.birowo.client.features.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.config.EspShape;
import com.birowo.client.core.config.ItemListSetting;
import com.birowo.client.core.config.ItemListValue;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.util.Clusters;
import com.birowo.client.core.util.NeighbourFaces;
import com.birowo.client.platform.render.CameraView;
import com.birowo.client.platform.render.ShapeRenderer;
import com.birowo.client.platform.render.WorldLayers;
import com.birowo.client.platform.render.WorldRenderable;
import com.birowo.client.platform.world.BlockScanner;
import com.birowo.client.platform.world.BlockChanges;
import com.google.gson.reflect.TypeToken;

/**
 * Highlights the selected block types through walls.
 */
public final class BlockEspFeature extends Feature implements WorldRenderable {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/BlockESP");
	private static final TypeToken<Map<String, BlockEspBlockStyle>> BLOCK_CONFIGS_TYPE = new TypeToken<>() {
	};
	private static final Map<String, BlockEspBlockStyle> METEOR_STORAGE_COLORS = Map.ofEntries(
			Map.entry("minecraft:chest", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:trapped_chest", new BlockEspBlockStyle(0xFFFF0000)),
			Map.entry("minecraft:barrel", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:white_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:orange_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:magenta_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:light_blue_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:yellow_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:lime_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:pink_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:gray_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:light_gray_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:cyan_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:purple_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:blue_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:brown_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:green_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:red_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:black_shulker_box", new BlockEspBlockStyle(0xFFFFA000)),
			Map.entry("minecraft:ender_chest", new BlockEspBlockStyle(0xFF7800FF)),
			Map.entry("minecraft:furnace", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:blast_furnace", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:smoker", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:brewing_stand", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:chiseled_bookshelf", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:crafter", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:dispenser", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:dropper", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:decorated_pot", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:hopper", new BlockEspBlockStyle(0xFF8C8C8C)),
			Map.entry("minecraft:piston", new BlockEspBlockStyle(0xFF00FF00)),
			Map.entry("minecraft:sticky_piston", new BlockEspBlockStyle(0xFF00FF00)),
			Map.entry("minecraft:moving_piston", new BlockEspBlockStyle(0xFF00FF00)));

	private final ItemListValue blocks = setting(
			ConfigValues.ofItemList("blocks", List.of("minecraft:diamond_ore")));
	private final ConfigValue<Boolean> tracers = setting(
			ConfigValues.ofBoolean("tracers", false));
	private final ConfigValue<EspShape> defaultShape = setting(
			ConfigValues.ofEnum("default_shape", EspShape.LINES));
	private final ConfigValue<Integer> defaultLineColor = setting(
			ConfigValues.ofColor("default_line_color", 0xFF00FFC8));
	private final ConfigValue<Integer> defaultSideColor = setting(
			ConfigValues.ofColor("default_side_color", 0xFF00FFC8));
	private final ConfigValue<Boolean> defaultTracerEnabled = setting(
			ConfigValues.ofBoolean("default_tracer_enabled", true));
	private final ConfigValue<Integer> tracerOpacity = setting(
			ConfigValues.ofInt("tracer_opacity", 125, 0, 255));
	private final ConfigValue<Integer> blockOpacity = setting(
			ConfigValues.ofInt("block_opacity", 25, 0, 255));
	private final ConfigValue<Double> tracerWidth = setting(
			ConfigValues.ofDouble("tracer_width", 1.0D, 0.5D, 5.0D, 0.1D));
	private final ConfigValue<Map<String, BlockEspBlockStyle>> blockConfigs = setting(
			ConfigValues.ofType("block_configs", Map.of(), BLOCK_CONFIGS_TYPE).hideFromSettings());

	private final List<BlockPos> visibleBlocks = new ArrayList<>();
	private final List<BlockScanner.Found> visibleBlockData = new ArrayList<>();
	private List<TracerGroup> visibleTracerGroups = List.of();
	private final Map<Block, Boolean> fullCubeCache = new HashMap<>();
	private final Map<Block, BlockEspBlockStyle> blockStyleCache = new HashMap<>();
	private Set<Block> selectedBlocks = Set.of();
	private List<String> selectedIdentifiers = List.of();
	private List<String> reportedIdentifiers = List.of();
	private BlockEspBlockStyle cachedDefaultStyle = BlockEspBlockStyle.DEFAULT;
	private BlockChanges.Subscription blockChangeSubscription;

	private volatile ClientWorld world;
	private volatile ScanResult pendingScan;
	private volatile long scanRevision;
	private final AtomicBoolean scanRunning = new AtomicBoolean();
	private ExecutorService worker;
	private boolean scanRequested;
	private int scanDelayTicks;

	public BlockEspFeature() {
		super("blockesp", "BlockESP",
				"Highlights selected blocks through walls in loaded chunks.",
				FeatureCategory.RENDER);
		blocks.format(value -> value.size() + (value.size() == 1 ? " block" : " blocks"));
		tracerOpacity.format(value -> Math.round(value * 100.0F / 255.0F) + "%");
		blockOpacity.format(value -> Math.round(value * 100.0F / 255.0F) + "%");
		tracerWidth.format(value -> String.format(Locale.ROOT, "%.1f px", value));
		ClientChunkEvents.CHUNK_LOAD.register(this::onChunkChanged);
		ClientChunkEvents.CHUNK_UNLOAD.register(this::onChunkChanged);
	}

	public ItemListSetting blockListSetting() {
		return blocks;
	}

	public BlockEspBlockStyle blockStyle(String identifier) {
		BlockEspBlockStyle style = blockConfigs.value().get(identifier);
		if (style == null || style.color() == 0) {
			style = METEOR_STORAGE_COLORS.get(identifier);
			if (style == null) {
				return new BlockEspBlockStyle(defaultLineColor.value());
			}
		}
		return style;
	}

	public void setBlockStyle(String identifier, BlockEspBlockStyle style) {
		Map<String, BlockEspBlockStyle> updated = new LinkedHashMap<>(blockConfigs.value());
		updated.put(identifier, style);
		blockConfigs.set(Map.copyOf(updated));
		blockStyleCache.clear();
		saveSettings();
	}

	@Override
	protected void onEnable() {
		world = null;
		resetScan();
		scanRevision++;
		scanRequested = true;
		scanDelayTicks = 0;
		scanRunning.set(false);
		worker = Executors.newSingleThreadExecutor(task -> {
			Thread thread = new Thread(task, "BirowoClient/BlockESP");
			thread.setDaemon(true);
			return thread;
		});
		blockChangeSubscription = BlockChanges.listen(this::onBlockChanged);
	}

	@Override
	protected void onDisable() {
		if (blockChangeSubscription != null) {
			blockChangeSubscription.close();
			blockChangeSubscription = null;
		}
		resetScan();
		world = null;
		scanRevision++;
		scanRequested = false;
		scanDelayTicks = 0;
		if (worker != null) {
			worker.shutdownNow();
			worker = null;
		}
		scanRunning.set(false);
	}

	private void onBlockChanged(BlockPos pos, BlockState state) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || client.world != world || selectedBlocks.isEmpty()
				|| !client.world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
			return;
		}

		boolean selected = selectedBlocks.contains(state.getBlock());
		boolean existing = visibleBlockData.removeIf(block -> block.pos().equals(pos));
		visibleBlocks.remove(pos);
		if (selected) {
			visibleBlocks.add(pos);
			visibleBlockData.add(BlockScanner.describeAt(world, pos, state, fullCubeCache));
		} else if (existing) {
			visibleBlockData.removeIf(block -> block.pos().equals(pos));
		}
		if (selected || existing) {
			rebuildTracerGroups();
		}
		scanRevision++;
		scanRequested = true;
		scanDelayTicks = 20;
	}

	private void onChunkChanged(ClientWorld chunkWorld, WorldChunk chunk) {
		if (!enabled() || chunkWorld != world) {
			return;
		}

		scanRevision++;
		scanRequested = true;
		scanDelayTicks = 0;
	}

	@Override
	public void onTick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			resetScan();
			world = null;
			scanRequested = false;
			scanDelayTicks = 0;
			return;
		}

		if (world != client.world) {
			world = client.world;
			resetScan();
			scanRevision++;
			scanRequested = true;
			scanDelayTicks = 0;
		}

		refreshSelectedBlocks();
		BlockEspBlockStyle currentDefaultStyle = new BlockEspBlockStyle(defaultLineColor.value());
		if (!cachedDefaultStyle.equals(currentDefaultStyle)) {
			cachedDefaultStyle = currentDefaultStyle;
			blockStyleCache.clear();
		}
		if (selectedBlocks.isEmpty()) {
			resetScan();
			return;
		}

		ScanResult complete = pendingScan;
		if (complete != null && complete.world() == world && complete.revision() == scanRevision) {
			pendingScan = null;
			applyScan(complete.positions());
		} else if (complete != null) {
			pendingScan = null;
		}

		if (scanDelayTicks > 0) {
			scanDelayTicks--;
			return;
		}
		if (scanRequested) {
			startScan(client);
		}
	}

	private void refreshSelectedBlocks() {
		List<String> identifiers = blocks.items();
		if (identifiers.equals(selectedIdentifiers)) {
			return;
		}

		selectedIdentifiers = List.copyOf(identifiers);
		Set<Block> resolved = new LinkedHashSet<>();
		for (String identifier : identifiers) {
			try {
				Identifier id = Identifier.of(identifier);
				if (!Registries.BLOCK.containsId(id)) {
					LOGGER.warn("Ignoring unknown BlockESP block identifier: {}", identifier);
					continue;
				}

				Block block = Registries.BLOCK.get(id);
				if (block != Blocks.AIR) {
					resolved.add(block);
				}
			} catch (IllegalArgumentException exception) {
				LOGGER.warn("Ignoring invalid BlockESP block identifier: {}", identifier, exception);
			}
		}

		if (!resolved.equals(selectedBlocks)) {
			selectedBlocks = Set.copyOf(resolved);
			resetScan();
			reportedIdentifiers = List.of();
			scanRevision++;
			scanRequested = true;
			scanDelayTicks = 0;
		}
	}

	private void startScan(MinecraftClient client) {
		ExecutorService executor = worker;
		if (executor == null || executor.isShutdown() || !scanRunning.compareAndSet(false, true)) {
			return;
		}
		scanRequested = false;

		int radius = client.options.getViewDistance().getValue() + 1;
		ChunkPos centre = client.player.getChunkPos();
		List<WorldChunk> chunks = new ArrayList<>();
		for (int x = centre.x - radius; x <= centre.x + radius; x++) {
			for (int z = centre.z - radius; z <= centre.z + radius; z++) {
				if (client.world.isChunkLoaded(x, z)) {
					chunks.add(client.world.getChunk(x, z));
				}
			}
		}

		ClientWorld capturedWorld = client.world;
		long capturedRevision = scanRevision;
		int capturedBottom = capturedWorld.getBottomY();
		Set<Block> capturedBlocks = selectedBlocks;

		try {
			executor.submit(() -> {
				try {
					List<BlockPos> positions = new ArrayList<>();
					for (WorldChunk chunk : chunks) {
						positions.addAll(BlockScanner.find(chunk, capturedBlocks, capturedBottom));
					}
					if (capturedWorld == world && capturedRevision == scanRevision) {
						pendingScan = new ScanResult(capturedWorld, capturedRevision, List.copyOf(positions));
					}
				} catch (RuntimeException exception) {
					LOGGER.error("Could not scan for BlockESP blocks", exception);
				} finally {
					scanRunning.set(false);
				}
			});
		} catch (RejectedExecutionException exception) {
			scanRunning.set(false);
			LOGGER.warn("BlockESP scan was rejected because its worker is shutting down", exception);
		}
	}

	private void applyScan(List<BlockPos> positions) {
		visibleBlocks.clear();
		visibleBlocks.addAll(positions);
		fullCubeCache.clear();
		if (world != null) {
			visibleBlockData.clear();
			visibleBlockData.addAll(BlockScanner.describe(world, visibleBlocks, fullCubeCache));
			rebuildTracerGroups();
		}
		if (!selectedIdentifiers.equals(reportedIdentifiers)) {
			LOGGER.info("BlockESP scan for {} found {} matching block(s) in loaded chunks",
					selectedIdentifiers, visibleBlocks.size());
			reportedIdentifiers = selectedIdentifiers;
		}
	}

	private void resetScan() {
		visibleBlocks.clear();
		visibleBlockData.clear();
		visibleTracerGroups = List.of();
		pendingScan = null;
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null || visibleBlockData.isEmpty()) {
			return;
		}

		Camera camera = client.gameRenderer.getCamera();
		Vec3d cameraPosition = camera.getCameraPos();

		VertexConsumer fill = context.consumers().getBuffer(WorldLayers.filledBoxNoDepth());
		var matrices = context.matrices().peek();

		for (BlockScanner.Found block : visibleBlockData) {
			BlockEspBlockStyle style = blockStyle(block.block());
			if (!defaultShape.value().sides() && !defaultShape.value().filled()) {
				continue;
			}

			var box = block.box();
			double minX = box.minX - cameraPosition.x;
			double minY = box.minY - cameraPosition.y;
			double minZ = box.minZ - cameraPosition.z;
			double maxX = box.maxX - cameraPosition.x;
			double maxY = box.maxY - cameraPosition.y;
			double maxZ = box.maxZ - cameraPosition.z;

			for (int face : NeighbourFaces.ALL) {
				if (!NeighbourFaces.has(block.faces(), face)) {
					ShapeRenderer.drawBoxFace(fill, matrices, face, minX, minY, minZ,
									maxX, maxY, maxZ, withAlpha(blockSideColor(block.block()), blockOpacity.value()));
				}
			}
		}

		VertexConsumer lines = context.consumers().getBuffer(WorldLayers.linesNoDepth());
		for (BlockScanner.Found block : visibleBlockData) {
			BlockEspBlockStyle style = blockStyle(block.block());
			if (!defaultShape.value().lines()) {
				continue;
			}

			var box = block.box();
			double minX = box.minX - cameraPosition.x;
			double minY = box.minY - cameraPosition.y;
			double minZ = box.minZ - cameraPosition.z;
			double maxX = box.maxX - cameraPosition.x;
			double maxY = box.maxY - cameraPosition.y;
			double maxZ = box.maxZ - cameraPosition.z;

			ShapeRenderer.drawBoxEdges(lines, matrices, minX, minY, minZ,
					maxX, maxY, maxZ, style.color(), 1.0F, block.faces());
		}

		if (tracers.value()) {
			for (TracerGroup group : visibleTracerGroups) {
				BlockEspBlockStyle style = blockStyle(group.block());
				if (!defaultTracerEnabled.value()) {
					continue;
				}

				Vec3d start = CameraView.center(camera);
				ShapeRenderer.drawSegment(lines, matrices,
						start.x - cameraPosition.x, start.y - cameraPosition.y,
						start.z - cameraPosition.z,
						group.centre().x - cameraPosition.x, group.centre().y - cameraPosition.y,
						group.centre().z - cameraPosition.z,
						withAlpha(style.color(), tracerOpacity.value()),
						tracerWidth.value().floatValue());
			}
		}
	}

	private BlockEspBlockStyle blockStyle(Block block) {
		return blockStyleCache.computeIfAbsent(block,
				key -> blockStyle(Registries.BLOCK.getId(key).toString()));
	}

	private int blockSideColor(Block block) {
		String identifier = Registries.BLOCK.getId(block).toString();
		BlockEspBlockStyle style = blockConfigs.value().get(identifier);
		if (style != null && style.color() != 0) {
			return style.color();
		}

		style = METEOR_STORAGE_COLORS.get(identifier);
		return style == null ? defaultSideColor.value() : style.color();
	}

	private static int withAlpha(int color, int alpha) {
		return color & 0x00FFFFFF | Math.max(0, Math.min(255, alpha)) << 24;
	}

	private void rebuildTracerGroups() {
		if (visibleBlockData.isEmpty()) {
			visibleTracerGroups = List.of();
			return;
		}

		List<Clusters.Point> points = new ArrayList<>(visibleBlockData.size());
		Map<Integer, Block> blocksByRawId = new HashMap<>();
		for (BlockScanner.Found block : visibleBlockData) {
			int kind = Registries.BLOCK.getRawId(block.block());
			blocksByRawId.put(kind, block.block());
			points.add(new Clusters.Point(block.pos().getX(), block.pos().getY(), block.pos().getZ(),
					kind, block.faces()));
		}

		visibleTracerGroups = Clusters.of(points).stream()
				.map(cluster -> new TracerGroup(blocksByRawId.get(cluster.kind()),
						new Vec3d(cluster.x(), cluster.y(), cluster.z())))
				.toList();
	}

	private record TracerGroup(Block block, Vec3d centre) {
	}

	private record ScanResult(ClientWorld world, long revision, List<BlockPos> positions) {
	}
}
