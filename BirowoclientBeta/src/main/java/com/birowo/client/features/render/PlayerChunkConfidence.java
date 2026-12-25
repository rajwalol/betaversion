package com.birowo.client.features.render;

final class PlayerChunkConfidence {
	private PlayerChunkConfidence() {
	}

	static boolean qualifies(int score, int evidenceTypes, int minimumScore, int minimumEvidenceTypes) {
		return score >= minimumScore && evidenceTypes >= minimumEvidenceTypes;
	}
}
