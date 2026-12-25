package com.birowo.client.features.render;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerChunkConfidenceTest {
	@Test
	void aSingleSignalCannotPassTheDefaultEvidenceGate() {
		assertFalse(PlayerChunkConfidence.qualifies(20, 1, 14, 2));
	}

	@Test
	void scoreAndIndependentEvidenceMustBothMeetTheirThresholds() {
		assertFalse(PlayerChunkConfidence.qualifies(13, 2, 14, 2));
		assertFalse(PlayerChunkConfidence.qualifies(20, 1, 14, 2));
		assertTrue(PlayerChunkConfidence.qualifies(14, 2, 14, 2));
	}
}
