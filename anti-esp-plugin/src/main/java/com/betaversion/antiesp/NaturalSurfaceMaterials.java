package com.betaversion.antiesp;

import org.bukkit.Material;

final class NaturalSurfaceMaterials {
    private NaturalSurfaceMaterials() {
    }

    static boolean isNaturalSurfaceBlock(Material material) {
        return switch (material) {
            case STONE, GRANITE, DIORITE, ANDESITE, DEEPSLATE, TUFF, CALCITE, DRIPSTONE_BLOCK,
                    DIRT, GRASS_BLOCK, COARSE_DIRT, ROOTED_DIRT, PODZOL, MYCELIUM, MUD,
                    MUDDY_MANGROVE_ROOTS, CLAY,
                    SAND, RED_SAND, GRAVEL, TERRACOTTA,
                    WHITE_TERRACOTTA, ORANGE_TERRACOTTA, MAGENTA_TERRACOTTA, LIGHT_BLUE_TERRACOTTA,
                    YELLOW_TERRACOTTA, LIME_TERRACOTTA, PINK_TERRACOTTA, GRAY_TERRACOTTA,
                    LIGHT_GRAY_TERRACOTTA, CYAN_TERRACOTTA, PURPLE_TERRACOTTA, BLUE_TERRACOTTA,
                    BROWN_TERRACOTTA, GREEN_TERRACOTTA, RED_TERRACOTTA, BLACK_TERRACOTTA,
                    MOSS_BLOCK -> true;
            default -> false;
        };
    }
}
