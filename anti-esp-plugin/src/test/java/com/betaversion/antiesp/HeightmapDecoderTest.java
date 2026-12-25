package com.betaversion.antiesp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HeightmapDecoderTest {
    @Test
    void decodesNetherHeightmapsWithNineBitValues() {
        long[] packed = pack(256, 0, 64, 128, 255, 256);

        int[] decoded = HeightmapDecoder.decode(packed, 0, 256);

        assertEquals(256, decoded.length);
        assertEquals(0, decoded[0]);
        assertEquals(64, decoded[1]);
        assertEquals(128, decoded[2]);
        assertEquals(255, decoded[3]);
        assertEquals(256, decoded[4]);
    }

    @Test
    void decodesNegativeOverworldHeights() {
        long[] packed = pack(384, 0, 64, 128, 383);

        int[] decoded = HeightmapDecoder.decode(packed, -64, 384);

        assertEquals(-64, decoded[0]);
        assertEquals(0, decoded[1]);
        assertEquals(64, decoded[2]);
        assertEquals(319, decoded[3]);
    }

    @Test
    void rejectsMissingHeightmapsAndIncompleteData() {
        assertNull(HeightmapDecoder.decode(null, -64, 384));
        assertNull(HeightmapDecoder.decode(new long[1], -64, 384));
    }

    private static long[] pack(int worldHeight, int... values) {
        int bitsPerValue = Integer.SIZE - Integer.numberOfLeadingZeros(worldHeight);
        int valuesPerLong = Long.SIZE / bitsPerValue;
        long[] packed = new long[(256 + valuesPerLong - 1) / valuesPerLong];
        for (int index = 0; index < values.length; index++) {
            packed[index / valuesPerLong] |= (long) values[index]
                    << ((index % valuesPerLong) * bitsPerValue);
        }
        return packed;
    }
}
