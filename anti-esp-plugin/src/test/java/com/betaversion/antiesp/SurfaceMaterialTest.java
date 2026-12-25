package com.betaversion.antiesp;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SurfaceMaterialTest {
    @Test
    void doesNotUseIceOrSnowCapsAsOceanFloor() {
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.SNOW));
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.SNOW_BLOCK));
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.POWDER_SNOW));
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.ICE));
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.PACKED_ICE));
        assertFalse(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.BLUE_ICE));
        assertTrue(NaturalSurfaceMaterials.isNaturalSurfaceBlock(Material.STONE));
    }
}
