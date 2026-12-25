package com.betaversion.antiesp;

final class HeightmapDecoder {
    private static final int COLUMN_COUNT = 16 * 16;

    private HeightmapDecoder() {
    }

    static int[] decode(long[] packed, int minY, int worldHeight) {
        if (packed == null || worldHeight <= 0) {
            return null;
        }

        int bitsPerValue = Integer.SIZE - Integer.numberOfLeadingZeros(worldHeight);
        int valuesPerLong = Long.SIZE / bitsPerValue;
        long valueMask = (1L << bitsPerValue) - 1;
        int requiredLongs = (COLUMN_COUNT + valuesPerLong - 1) / valuesPerLong;
        if (packed.length < requiredLongs) {
            return null;
        }

        int[] heights = new int[COLUMN_COUNT];
        for (int index = 0; index < heights.length; index++) {
            int longIndex = index / valuesPerLong;
            int bitOffset = (index % valuesPerLong) * bitsPerValue;
            heights[index] = minY + (int) ((packed[longIndex] >>> bitOffset) & valueMask);
        }
        return heights;
    }
}
