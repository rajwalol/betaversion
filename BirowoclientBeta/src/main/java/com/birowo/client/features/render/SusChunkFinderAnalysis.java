package com.birowo.client.features.render;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class SusChunkFinderAnalysis {
	static final int GROWTH_SCORE_THRESHOLD = 100;
	private static final int GEODE_GROUP_DISTANCE = 16;

	private SusChunkFinderAnalysis() {
	}

	static int growthScore(GrowthCounts counts, boolean vines, boolean caveVines, boolean kelp,
			boolean bamboo, boolean beehives) {
		int score = 0;
		if (vines) {
			score += counts.vines() / 8;
		}
		if (caveVines) {
			score += counts.caveVines() / 4;
		}
		if (kelp) {
			score += counts.kelp() / 8;
		}
		if (bamboo) {
			score += counts.bamboo() / 8;
		}
		if (beehives) {
			score += counts.beehives() * 35;
		}
		return score;
	}

	static boolean qualifiesGrowth(int score) {
		return score >= GROWTH_SCORE_THRESHOLD;
	}

	static Set<Long> geodeClusterChunks(Collection<GeodePoint> points, int simulationDistance,
			int sensitivity) {
		List<GeodePoint> centers = geodeCenters(points);
		if (centers.isEmpty()) {
			return Set.of();
		}

		int radius = Math.max(2, Math.min(12, simulationDistance));
		int requiredVotes = Math.max(1, Math.min(20, sensitivity));
		Map<Long, Integer> votes = new HashMap<>();
		for (GeodePoint center : centers) {
			int centerChunkX = Math.floorDiv(center.x(), 16);
			int centerChunkZ = Math.floorDiv(center.z(), 16);
			for (int offsetX = -radius; offsetX <= radius; offsetX++) {
				for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
					votes.merge(chunkKey(centerChunkX + offsetX, centerChunkZ + offsetZ), 1, Integer::sum);
				}
			}
		}

		Set<Long> result = new HashSet<>();
		votes.forEach((key, count) -> {
			if (count >= requiredVotes) {
				result.add(key);
			}
		});
		return Set.copyOf(result);
	}

	static long chunkKey(int x, int z) {
		return (long) x << 32 | z & 0xFFFFFFFFL;
	}

	static int chunkX(long key) {
		return (int) (key >> 32);
	}

	static int chunkZ(long key) {
		return (int) key;
	}

	private static List<GeodePoint> geodeCenters(Collection<GeodePoint> points) {
		List<GeodePoint> values = List.copyOf(points);
		if (values.isEmpty()) {
			return List.of();
		}

		UnionFind components = new UnionFind(values.size());
		Map<Cell, List<Integer>> spatialIndex = new HashMap<>();
		for (int index = 0; index < values.size(); index++) {
			GeodePoint point = values.get(index);
			Cell cell = cellFor(point);
			for (int offsetX = -1; offsetX <= 1; offsetX++) {
				for (int offsetY = -1; offsetY <= 1; offsetY++) {
					for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
						List<Integer> nearby = spatialIndex.get(new Cell(
								cell.x() + offsetX, cell.y() + offsetY, cell.z() + offsetZ));
						if (nearby == null) {
							continue;
						}
						for (int otherIndex : nearby) {
							if (distanceSquared(point, values.get(otherIndex))
									<= GEODE_GROUP_DISTANCE * GEODE_GROUP_DISTANCE) {
								components.union(index, otherIndex);
							}
						}
					}
				}
			}
			spatialIndex.computeIfAbsent(cell, ignored -> new ArrayList<>()).add(index);
		}

		Map<Integer, CenterAccumulator> accumulators = new HashMap<>();
		for (int index = 0; index < values.size(); index++) {
			GeodePoint point = values.get(index);
			accumulators.computeIfAbsent(components.find(index), ignored -> new CenterAccumulator()).add(point);
		}
		return accumulators.values().stream().map(CenterAccumulator::center).toList();
	}

	private static Cell cellFor(GeodePoint point) {
		return new Cell(Math.floorDiv(point.x(), GEODE_GROUP_DISTANCE),
				Math.floorDiv(point.y(), GEODE_GROUP_DISTANCE),
				Math.floorDiv(point.z(), GEODE_GROUP_DISTANCE));
	}

	private static long distanceSquared(GeodePoint first, GeodePoint second) {
		long deltaX = (long) first.x() - second.x();
		long deltaY = (long) first.y() - second.y();
		long deltaZ = (long) first.z() - second.z();
		return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
	}

	record GrowthCounts(int vines, int caveVines, int kelp, int bamboo, int beehives) {
	}

	record GeodePoint(int x, int y, int z) {
	}

	private record Cell(int x, int y, int z) {
	}

	private static final class CenterAccumulator {
		private long x;
		private long y;
		private long z;
		private int count;

		private void add(GeodePoint point) {
			x += point.x();
			y += point.y();
			z += point.z();
			count++;
		}

		private GeodePoint center() {
			return new GeodePoint((int) Math.round((double) x / count),
					(int) Math.round((double) y / count),
					(int) Math.round((double) z / count));
		}
	}

	private static final class UnionFind {
		private final int[] parents;
		private final byte[] ranks;

		private UnionFind(int size) {
			parents = new int[size];
			ranks = new byte[size];
			for (int index = 0; index < size; index++) {
				parents[index] = index;
			}
		}

		private int find(int index) {
			if (parents[index] != index) {
				parents[index] = find(parents[index]);
			}
			return parents[index];
		}

		private void union(int first, int second) {
			int firstRoot = find(first);
			int secondRoot = find(second);
			if (firstRoot == secondRoot) {
				return;
			}
			if (ranks[firstRoot] < ranks[secondRoot]) {
				parents[firstRoot] = secondRoot;
			} else if (ranks[firstRoot] > ranks[secondRoot]) {
				parents[secondRoot] = firstRoot;
			} else {
				parents[secondRoot] = firstRoot;
				ranks[firstRoot]++;
			}
		}
	}
}
