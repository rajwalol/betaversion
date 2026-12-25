package com.betaversion.antiesp;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerMaskTest {
    @Test
    void masksAllBlocksBelowY64WithinWorldHeight() {
        AntiEspPlugin.PlayerMask mask = new AntiEspPlugin.PlayerMask(
                UUID.randomUUID(),
                UUID.randomUUID(),
                -64,
                true,
                false
        );

        assertFalse(mask.isMaskableY(-65));
        assertTrue(mask.isMaskableY(-64));
        assertTrue(mask.isMaskableY(63));
        assertFalse(mask.isMaskableY(64));
    }

    @Test
    void revealedSectionIsIdentifiedForLightUpdates() {
        AntiEspPlugin.PlayerMask mask = new AntiEspPlugin.PlayerMask(
                UUID.randomUUID(),
                UUID.randomUUID(),
                -64,
                true,
                false
        );

        assertFalse(mask.hasRevealedInChunkSection(2, -4, -3));
        mask.revealBlock(32, -64, -48);
        assertTrue(mask.hasRevealedInChunkSection(2, -4, -3));
        assertFalse(mask.hasRevealedInChunkSection(2, -3, -3));
        assertFalse(mask.hasRevealedInChunkSection(3, -4, -3));
    }

    @Test
    void revealedBlocksStayVisibleForTheSessionAndCanBeReset() {
        UUID playerId = UUID.randomUUID();
        UUID worldId = UUID.randomUUID();
        AntiEspPlugin.PlayerMask mask = new AntiEspPlugin.PlayerMask(
                playerId,
                worldId,
                -64,
                true,
                false
        );

        assertTrue(mask.revealBlock(32, -64, -48));
        assertTrue(mask.revealBlock(47, 319, -33));
        assertFalse(mask.revealBlock(32, -64, -48));
        assertTrue(mask.isRevealed(32, -64, -48));
        assertTrue(mask.isRevealed(47, 319, -33));
        assertTrue(mask.revealBlock(48, 64, -48));
        assertTrue(mask.isRevealed(48, 64, -48));
        assertFalse(mask.revealBlock(48, 64, -48));
        mask.clearRevealedPositions();
        assertFalse(mask.isRevealed(48, 64, -48));

        AntiEspPlugin.PlayerMask nextSession = new AntiEspPlugin.PlayerMask(
                playerId,
                worldId,
                -64,
                true,
                false
        );
        assertFalse(nextSession.isRevealed(32, -64, -48));
    }

    @Test
    void bypassCanDisableMaskingAndResetIt() {
        AntiEspPlugin.PlayerMask mask = new AntiEspPlugin.PlayerMask(
                UUID.randomUUID(),
                UUID.randomUUID(),
                -64,
                true,
                false
        );

        assertTrue(mask.shouldMask());
        mask.setBypassed(true);
        assertFalse(mask.shouldMask());
        mask.setBypassed(false);
        assertTrue(mask.shouldMask());
    }
}
