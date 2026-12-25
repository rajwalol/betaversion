package com.birowo.client.features.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.gui.GuiTheme;
import com.birowo.client.platform.render.HudRenderable;
import com.birowo.client.platform.render.ShapeRenderer;
import com.birowo.client.platform.render.WorldLayers;
import com.birowo.client.platform.render.WorldRenderable;
import com.birowo.client.platform.world.ChunkScanScheduler;

public final class SusChunkFinderFeature extends Feature implements WorldRenderable, HudRenderable {
	private static final Logger LOGGER = LoggerFactory.getLogger("BirowoClient/SusChunkFinder");
	private static final int MAX_GEODE_SEEDS_PER_CHUNK = 64;
	private static final int MAX_CLUSTER_BLOCKS_PER_CHUNK = 400;
	private static final int MAX_RENDERED_CLUSTER_BLOCKS = 2_000;
	private static final int MAX_RENDERED_CANDIDATE_CHUNKS = 128;
	private static final int MAX_ALERTS_PER_MINUTE = 5;
	private static final long RESCAN_INTERVAL_MILLIS = 12_000L;
	private static final long ALERT_COOLDOWN_MILLIS = 300_000L;
	private static final int MAX_CHUNK_RADIUS = 32;
	private static final double MARKER_HEIGHT = 0.3D;

	private final MinecraftClient client = MinecraftClient.getInstance();
	private final FeatureToast notificationToast = new FeatureToast();
	private final FeatureSetting<Integer> sensitivity;
	private final FeatureSetting<Boolean> growthEnabled;
	private final FeatureSetting<Boolean> clustersEnabled;
	private final FeatureSetting<Boolean> vinesEnabled;
	private final FeatureSetting<Boolean> caveVinesEnabled;
	private final FeatureSetting<Boolean> kelpEnabled;
	private final FeatureSetting<Boolean> bambooEnabled;
	private final FeatureSetting<Boolean> beehivesEnabled;
	private final FeatureSetting<Boolean> overlayEnabled;
	private final FeatureSetting<Boolean> showClusters;
	private final FeatureSetting<FinderNotificationMode> notifications;
	private final FeatureSetting<Boolean> soundAlerts;
	private final FeatureSetting<Integer> alpha;
	private final FeatureSetting<Integer> simulationDistance;
	private final FeatureSetting<Double> renderHeight;
	private final FeatureSetting<Boolean> debugEnabled;
	private final ChunkScanScheduler chunkScanner = new ChunkScanScheduler();
	private final Map<Long, ChunkFinding> findings = new HashMap<>();
	private final Map<Long, Long> alertTimesByChunk = new HashMap<>();
	private final ArrayDeque<Long> recentAlertTimes = new ArrayDeque<>();
	private final Set<Long> previousCandidateChunks = new HashSet<>();
	private ClientWorld lastWorld;
	private List<Long> candidateChunks = List.of();
	private boolean candidatesDirty = true;
	private int cachedSettingsSignature = Integer.MIN_VALUE;
	private boolean cachedDebugEnabled;
	private int tickCounter;
	private int lastCandidateChunkX = Integer.MIN_VALUE;
	private int lastCandidateChunkZ = Integer.MIN_VALUE;

	public SusChunkFinderFeature() {
		super("sus-chunk-finder", "Sus Chunk Finder",
				"Finds suspicious chunks from growth buildup and nearby amethyst geodes.",
				FeatureCategory.RENDER);
		sensitivity = FeatureSetting.integer(this, "Sensitivity", 1, 1, 20);
		growthEnabled = FeatureSetting.bool(this, "Growth", true);
		clustersEnabled = FeatureSetting.bool(this, "Clusters", true);
		vinesEnabled = FeatureSetting.bool(this, "Vines", true);
		caveVinesEnabled = FeatureSetting.bool(this, "Cave Vines", true);
		kelpEnabled = FeatureSetting.bool(this, "Kelp", true);
		bambooEnabled = FeatureSetting.bool(this, "Bamboo", true);
		beehivesEnabled = FeatureSetting.bool(this, "Beehives", true);
		overlayEnabled = FeatureSetting.bool(this, "Overlay", true);
		showClusters = FeatureSetting.bool(this, "Show Clusters", true);
		notifications = FeatureSetting.choice(this, "Notifications", FinderNotificationMode.Both);
		soundAlerts = FeatureSetting.bool(this, "Sound Alerts", true);
		alpha = FeatureSetting.integer(this, "Alpha", 50, 10, 255);
		simulationDistance = FeatureSetting.integer(this, "Sim Distance", 4, 2, 12);
		renderHeight = FeatureSetting.decimal(this, "Render Height", 64.0, -64.0, 320.0, 0.1);
		debugEnabled = FeatureSetting.bool(this, "Debug", false);
	}

	@Override
	protected void onEnable() {
		clearState();
		lastWorld = client.world;
	}

	@Override
	protected void onDisable() {
		clearState();
		lastWorld = null;
	}

	@Override
	public void onTick() {
		if (lastWorld != client.world) {
			clearState();
			lastWorld = client.world;
		}
		if (client.world == null || client.player == null) {
			return;
		}

		int radius = Math.min(client.options.getViewDistance().getValue() + 1, MAX_CHUNK_RADIUS);
		ChunkPos playerChunk = client.player.getChunkPos();
		if (playerChunk.x != lastCandidateChunkX || playerChunk.z != lastCandidateChunkZ) {
			lastCandidateChunkX = playerChunk.x;
			lastCandidateChunkZ = playerChunk.z;
			candidatesDirty = true;
		}
		chunkScanner.scanChunks(client.world, playerChunk.x, playerChunk.z,
				radius, RESCAN_INTERVAL_MILLIS, ChunkScanScheduler.getFpsScaledBudgetNanos(600),
				this::scanChunk);

		int settingsSignature = settingsSignature();
		if (settingsSignature != cachedSettingsSignature) {
			cachedSettingsSignature = settingsSignature;
			candidatesDirty = true;
		}
		if (debugEnabled.isEnabled() != cachedDebugEnabled) {
			cachedDebugEnabled = debugEnabled.isEnabled();
			if (cachedDebugEnabled) {
				logExistingFindings();
			}
		}

		if (++tickCounter % 40 == 0) {
			int pruneRadius = radius + 6;
			int oldSize = findings.size();
			findings.keySet().removeIf(key -> Math.max(
					Math.abs(SusChunkFinderAnalysis.chunkX(key) - playerChunk.x),
					Math.abs(SusChunkFinderAnalysis.chunkZ(key) - playerChunk.z)) > pruneRadius);
			chunkScanner.removeFarChunks(playerChunk.x, playerChunk.z, pruneRadius);
			previousCandidateChunks.removeIf(key -> Math.max(
					Math.abs(SusChunkFinderAnalysis.chunkX(key) - playerChunk.x),
					Math.abs(SusChunkFinderAnalysis.chunkZ(key) - playerChunk.z)) > pruneRadius);
			alertTimesByChunk.keySet().removeIf(key -> Math.max(
					Math.abs(SusChunkFinderAnalysis.chunkX(key) - playerChunk.x),
					Math.abs(SusChunkFinderAnalysis.chunkZ(key) - playerChunk.z)) > pruneRadius);
			if (findings.size() != oldSize) {
				candidatesDirty = true;
			}
		}

		if (candidatesDirty && tickCounter % 10 == 0) {
			rebuildCandidates(playerChunk);
		}
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		if (client.world == null || client.player == null) {
			return;
		}

		Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
		MatrixStack.Entry matrices = context.matrices().peek();
		int opacity = alpha.getValue();
		double y = renderHeight.getValue() - camera.y;
		boolean renderOverlay = overlayEnabled.isEnabled();
		boolean renderClusters = clustersEnabled.isEnabled() && showClusters.isEnabled();
		List<ChunkFinding> orderedFindings = renderClusters
				? findings.values().stream()
						.filter(finding -> !finding.clusterPositions().isEmpty())
						.sorted(Comparator.comparingLong(
								finding -> chunkDistanceSquared(finding.chunkKey(), client.player.getChunkPos())))
						.toList()
				: List.of();

		if (renderOverlay || renderClusters) {
			VertexConsumer fills = context.consumers().getBuffer(WorldLayers.filledBoxNoDepth());
			if (renderOverlay) {
				int candidateFill = opacity << 24 | 0x00FF2020;
				for (long key : candidateChunks) {
					double minX = (double) SusChunkFinderAnalysis.chunkX(key) * 16.0D - camera.x;
					double minZ = (double) SusChunkFinderAnalysis.chunkZ(key) * 16.0D - camera.z;
					ShapeRenderer.drawBoxFill(fills, matrices, minX, y, minZ,
							minX + 16.0D, y + MARKER_HEIGHT, minZ + 16.0D, candidateFill, candidateFill);
				}
			}

			if (renderClusters) {
				int renderedClusters = 0;
				int clusterFill = (opacity / 2) << 24 | 0x00FF2020;
				for (ChunkFinding finding : orderedFindings) {
					for (BlockPos pos : finding.clusterPositions()) {
						if (renderedClusters++ >= MAX_RENDERED_CLUSTER_BLOCKS) {
							break;
						}
						double minX = pos.getX() - camera.x;
						double minY = pos.getY() - camera.y;
						double minZ = pos.getZ() - camera.z;
						ShapeRenderer.drawBoxFill(fills, matrices, minX, minY, minZ,
								minX + 1.0D, minY + 1.0D, minZ + 1.0D, clusterFill, clusterFill);
					}
					if (renderedClusters >= MAX_RENDERED_CLUSTER_BLOCKS) {
						break;
					}
				}
			}
		}
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		notificationToast.render(context, () -> GuiTheme.ACCENT);
	}

	private void scanChunk(WorldChunk chunk, long scannerChunkKey) {
		long chunkKey = SusChunkFinderAnalysis.chunkKey(
				ChunkPos.getPackedX(scannerChunkKey), ChunkPos.getPackedZ(scannerChunkKey));
		ChunkFinding finding = scanChunkData(chunk, chunkKey);
		ChunkFinding previous;
		boolean changed;
		if (finding.hasSignals()) {
			previous = findings.put(chunkKey, finding);
			changed = !finding.equals(previous);
		} else {
			previous = findings.remove(chunkKey);
			changed = previous != null;
		}
		if (changed) {
			candidatesDirty = true;
			if (debugEnabled.isEnabled() && finding.hasSignals()) {
				logFinding(finding);
			}
		}
	}

	private static ChunkFinding scanChunkData(WorldChunk chunk, long chunkKey) {
		int vines = 0;
		int caveVines = 0;
		int kelp = 0;
		int bamboo = 0;
		int beehives = 0;
		List<SusChunkFinderAnalysis.GeodePoint> geodeSeeds = new ArrayList<>();
		List<BlockPos> clusterPositions = new ArrayList<>();
		ChunkSection[] sections = chunk.getSectionArray();
		ChunkPos chunkPos = chunk.getPos();

		for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
			ChunkSection section = sections[sectionIndex];
			if (section == null || section.isEmpty() || !section.hasAny(SusChunkFinderFeature::isRelevantBlock)) {
				continue;
			}

			int sectionY = chunk.getBottomY() + sectionIndex * 16;
			for (int localY = 0; localY < 16; localY++) {
				int y = sectionY + localY;
				for (int localX = 0; localX < 16; localX++) {
					int x = chunkPos.getStartX() + localX;
					for (int localZ = 0; localZ < 16; localZ++) {
						BlockState state = section.getBlockState(localX, localY, localZ);
						Block block = state.getBlock();
						if (block == Blocks.VINE) {
							vines++;
						} else if (block == Blocks.CAVE_VINES || block == Blocks.CAVE_VINES_PLANT) {
							caveVines++;
						} else if (block == Blocks.KELP || block == Blocks.KELP_PLANT) {
							kelp++;
						} else if (block == Blocks.BAMBOO || block == Blocks.BAMBOO_SAPLING) {
							bamboo++;
						} else if (block == Blocks.BEEHIVE || block == Blocks.BEE_NEST) {
							beehives++;
						}

						if (isAmethystBlock(block)) {
							if (clusterPositions.size() < MAX_CLUSTER_BLOCKS_PER_CHUNK) {
								clusterPositions.add(new BlockPos(x, y, chunkPos.getStartZ() + localZ));
							}
							if (block == Blocks.BUDDING_AMETHYST
									&& geodeSeeds.size() < MAX_GEODE_SEEDS_PER_CHUNK) {
								geodeSeeds.add(new SusChunkFinderAnalysis.GeodePoint(
										x, y, chunkPos.getStartZ() + localZ));
							}
						}
					}
				}
			}
		}

		return new ChunkFinding(chunkKey,
				new SusChunkFinderAnalysis.GrowthCounts(vines, caveVines, kelp, bamboo, beehives),
				geodeSeeds, clusterPositions);
	}

	private void rebuildCandidates(ChunkPos playerChunk) {
		Set<Long> candidates = new HashSet<>();
		Map<Long, Integer> growthScores = new HashMap<>();
		Set<Long> clusterChunks = Set.of();
		if (growthEnabled.isEnabled()) {
			for (ChunkFinding finding : findings.values()) {
				int score = growthScore(finding);
				if (SusChunkFinderAnalysis.qualifiesGrowth(score)) {
					candidates.add(finding.chunkKey());
					growthScores.put(finding.chunkKey(), score);
				}
			}
		}

		if (clustersEnabled.isEnabled()) {
			List<SusChunkFinderAnalysis.GeodePoint> geodePoints = findings.values().stream()
					.flatMap(finding -> finding.geodeSeeds().stream())
					.toList();
			clusterChunks = SusChunkFinderAnalysis.geodeClusterChunks(
					geodePoints, simulationDistance.getValue(), sensitivity.getValue());
			candidates.addAll(clusterChunks);
			if (debugEnabled.isEnabled()) {
				LOGGER.info("Geode cluster analysis: seeds={}, highlightedChunks={}, sensitivity={}, simDistance={}",
						geodePoints.size(), clusterChunks.size(), sensitivity.getValue(),
						simulationDistance.getValue());
			}
		}

		List<Long> orderedCandidates = candidates.stream()
				.sorted(Comparator.comparingLong(key -> chunkDistanceSquared(key, playerChunk)))
				.toList();
		for (long key : orderedCandidates) {
			if (!previousCandidateChunks.contains(key)) {
				announceCandidate(key, growthScores.get(key), clusterChunks.contains(key));
			}
		}
		previousCandidateChunks.clear();
		previousCandidateChunks.addAll(candidates);
		candidateChunks = orderedCandidates.stream().limit(MAX_RENDERED_CANDIDATE_CHUNKS).toList();
		candidatesDirty = false;
	}

	private void logExistingFindings() {
		findings.values().forEach(this::logFinding);
	}

	private void logFinding(ChunkFinding finding) {
		LOGGER.info("Scan chunk {}: growth={}, vines={}, caveVines={}, kelp={}, bamboo={}, beehives={}, geodeSeeds={}",
				chunkCoordinates(finding.chunkKey()), growthScore(finding), finding.growthCounts().vines(),
				finding.growthCounts().caveVines(), finding.growthCounts().kelp(),
				finding.growthCounts().bamboo(), finding.growthCounts().beehives(),
				finding.geodeSeeds().size());
	}

	private int growthScore(ChunkFinding finding) {
		return growthScore(finding, vinesEnabled.isEnabled(), caveVinesEnabled.isEnabled(),
				kelpEnabled.isEnabled(), bambooEnabled.isEnabled(), beehivesEnabled.isEnabled());
	}

	private static int growthScore(ChunkFinding finding, boolean vines, boolean caveVines,
			boolean kelp, boolean bamboo, boolean beehives) {
		return SusChunkFinderAnalysis.growthScore(
				finding.growthCounts(), vines, caveVines, kelp, bamboo, beehives);
	}

	private void announceCandidate(long key, Integer growthScore, boolean geodeCluster) {
		long now = System.currentTimeMillis();
		while (!recentAlertTimes.isEmpty() && now - recentAlertTimes.peekFirst() > 60_000L) {
			recentAlertTimes.removeFirst();
		}
		long lastAlert = alertTimesByChunk.getOrDefault(key, Long.MIN_VALUE);
		if (recentAlertTimes.size() >= MAX_ALERTS_PER_MINUTE
				|| lastAlert != Long.MIN_VALUE && now - lastAlert < ALERT_COOLDOWN_MILLIS) {
			return;
		}

		String mode = notifications.getCurrentOption();
		boolean playSound = soundAlerts.isEnabled();
		if (mode.equals("Off") && !playSound) {
			return;
		}

		int chunkX = SusChunkFinderAnalysis.chunkX(key);
		int chunkZ = SusChunkFinderAnalysis.chunkZ(key);
		String reason = growthScore != null && geodeCluster
				? String.format("Growth score %d + geode cluster", growthScore)
				: growthScore != null ? String.format("Growth score %d", growthScore)
						: "Geode cluster";
		String message = String.format("SusChunkFinder [X %d, Z %d] - %s",
				chunkX * 16 + 8, chunkZ * 16 + 8, reason);
		if ((mode.equals("Chat") || mode.equals("Both")) && client.player != null) {
			client.player.sendMessage(Text.literal(message), false);
		}
		if ((mode.equals("Toast") || mode.equals("Both")) && client.player != null) {
			notificationToast.show("SusChunkFinder", message);
		}
		if (playSound) {
			client.getSoundManager().play(
					PositionedSoundInstance.ui(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.5F, 1.0F));
		}
		recentAlertTimes.addLast(now);
		alertTimesByChunk.put(key, now);
	}

	private int settingsSignature() {
		int flags = (growthEnabled.isEnabled() ? 1 : 0)
				| (clustersEnabled.isEnabled() ? 1 << 1 : 0)
				| (vinesEnabled.isEnabled() ? 1 << 2 : 0)
				| (caveVinesEnabled.isEnabled() ? 1 << 3 : 0)
				| (kelpEnabled.isEnabled() ? 1 << 4 : 0)
				| (bambooEnabled.isEnabled() ? 1 << 5 : 0)
				| (beehivesEnabled.isEnabled() ? 1 << 6 : 0);
		return flags | sensitivity.getValue() << 8 | simulationDistance.getValue() << 16;
	}

	private static boolean isRelevantBlock(BlockState state) {
		Block block = state.getBlock();
		return block == Blocks.VINE
				|| block == Blocks.CAVE_VINES
				|| block == Blocks.CAVE_VINES_PLANT
				|| block == Blocks.KELP
				|| block == Blocks.KELP_PLANT
				|| block == Blocks.BAMBOO
				|| block == Blocks.BAMBOO_SAPLING
				|| block == Blocks.BEEHIVE
				|| block == Blocks.BEE_NEST
				|| isAmethystBlock(block);
	}

	private static boolean isAmethystBlock(Block block) {
		return block == Blocks.AMETHYST_BLOCK
				|| block == Blocks.BUDDING_AMETHYST
				|| block == Blocks.AMETHYST_CLUSTER
				|| block == Blocks.LARGE_AMETHYST_BUD
				|| block == Blocks.MEDIUM_AMETHYST_BUD
				|| block == Blocks.SMALL_AMETHYST_BUD;
	}

	private void clearState() {
		chunkScanner.clearScannedChunks();
		findings.clear();
		alertTimesByChunk.clear();
		recentAlertTimes.clear();
		previousCandidateChunks.clear();
		candidateChunks = List.of();
		candidatesDirty = true;
		cachedSettingsSignature = Integer.MIN_VALUE;
		cachedDebugEnabled = false;
		tickCounter = 0;
		lastCandidateChunkX = Integer.MIN_VALUE;
		lastCandidateChunkZ = Integer.MIN_VALUE;
	}

	private static String chunkCoordinates(long key) {
		return SusChunkFinderAnalysis.chunkX(key) + "," + SusChunkFinderAnalysis.chunkZ(key);
	}

	private static long chunkDistanceSquared(long key, ChunkPos center) {
		long deltaX = (long) SusChunkFinderAnalysis.chunkX(key) - center.x;
		long deltaZ = (long) SusChunkFinderAnalysis.chunkZ(key) - center.z;
		return deltaX * deltaX + deltaZ * deltaZ;
	}

	private record ChunkFinding(long chunkKey, SusChunkFinderAnalysis.GrowthCounts growthCounts,
			List<SusChunkFinderAnalysis.GeodePoint> geodeSeeds, List<BlockPos> clusterPositions) {
		private ChunkFinding {
			geodeSeeds = List.copyOf(geodeSeeds);
			clusterPositions = List.copyOf(clusterPositions);
		}

		private boolean hasSignals() {
			return growthCounts.vines() + growthCounts.caveVines() + growthCounts.kelp()
					+ growthCounts.bamboo() + growthCounts.beehives() > 0
					|| !geodeSeeds.isEmpty() || !clusterPositions.isEmpty();
		}
	}
}
