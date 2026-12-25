package com.birowo.client.features.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class SusChunkFinderAnalysisTest {
	@Test
	void growthScoringUsesEnabledSourcesAndTheirWeights() {
		var counts = new SusChunkFinderAnalysis.GrowthCounts(800, 40, 80, 80, 2);

		assertEquals(200, SusChunkFinderAnalysis.growthScore(counts, true, true, true, true, true));
		assertEquals(0, SusChunkFinderAnalysis.growthScore(counts, false, false, false, false, false));
		assertEquals(70, SusChunkFinderAnalysis.growthScore(counts, false, false, false, false, true));
		assertFalse(SusChunkFinderAnalysis.qualifiesGrowth(99));
		assertTrue(SusChunkFinderAnalysis.qualifiesGrowth(100));
	}

	@Test
	void aSingleGeodeVotesAcrossItsConfiguredArea() {
		Set<Long> chunks = SusChunkFinderAnalysis.geodeClusterChunks(List.of(
				new SusChunkFinderAnalysis.GeodePoint(8, 20, 8)), 2, 1);

		assertEquals(25, chunks.size());
		assertTrue(chunks.contains(SusChunkFinderAnalysis.chunkKey(0, 0)));
		assertTrue(chunks.contains(SusChunkFinderAnalysis.chunkKey(2, 2)));
	}

	@Test
	void packedChunkCoordinatesRoundTripAtNegativePositions() {
		long key = SusChunkFinderAnalysis.chunkKey(-12, -31);

		assertEquals(-12, SusChunkFinderAnalysis.chunkX(key));
		assertEquals(-31, SusChunkFinderAnalysis.chunkZ(key));
	}

	@Test
	void geodeSeedsFromOneGeodeAreMergedBeforeVoting() {
		Set<Long> chunks = SusChunkFinderAnalysis.geodeClusterChunks(List.of(
				new SusChunkFinderAnalysis.GeodePoint(8, 20, 8),
				new SusChunkFinderAnalysis.GeodePoint(12, 22, 8)), 2, 2);

		assertTrue(chunks.isEmpty());
	}

	@Test
	void overlappingGeodeVotesHighlightTheSurroundingChunks() {
		Set<Long> chunks = SusChunkFinderAnalysis.geodeClusterChunks(List.of(
				new SusChunkFinderAnalysis.GeodePoint(8, 20, 8),
				new SusChunkFinderAnalysis.GeodePoint(72, 20, 8)), 2, 2);

		assertEquals(5, chunks.size());
		for (int z = -2; z <= 2; z++) {
			assertTrue(chunks.contains(SusChunkFinderAnalysis.chunkKey(2, z)));
		}
	}
}
