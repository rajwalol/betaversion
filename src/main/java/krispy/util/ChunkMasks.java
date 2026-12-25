package krispy.util;

import java.util.BitSet;
import java.util.List;
import krispy.util.EmptyMask2;
import krispy.util.ChunkColumnData;
import net.minecraft.class_6606;

public final class ChunkMasks {
    private static final int s = 2048;

    private ChunkMasks() {
    }

    public static EmptyMask2 J(byte[] byArray) {
        if (byArray == null || byArray.length != 2048) {
            return EmptyMask2.UNKNOWN;
        }
        boolean bl = true;
        boolean bl2 = true;
        for (byte by : byArray) {
            if (by != 0) {
                bl = false;
            }
            if (by != -1) {
                bl2 = false;
            }
            if (bl || bl2) continue;
            return EmptyMask2.NORMAL;
        }
        return bl ? EmptyMask2.ZEROED_PRESENT : EmptyMask2.UNIFORM_MAX;
    }

    public static void F(class_6606 class_66062, ChunkColumnData dJ2, long l) {
        ChunkMasks.I(class_66062.method_38608(), class_66062.method_38609(), class_66062.method_38610(), dJ2.F, dJ2.L, l);
        ChunkMasks.I(class_66062.method_38601(), class_66062.method_38604(), class_66062.method_38606(), dJ2.r, dJ2.p, l);
    }

    private static void I(BitSet bitSet, BitSet bitSet2, List<byte[]> list, EmptyMask2[] emptyMask2Array, long[] lArray, long l) {
        int n = 0;
        for (int i = 0; i < emptyMask2Array.length; ++i) {
            if (bitSet.get(i)) {
                byte[] byArray = n < list.size() ? list.get(n) : null;
                ++n;
                emptyMask2Array[i] = ChunkMasks.J(byArray);
                lArray[i] = l;
                continue;
            }
            if (!bitSet2.get(i)) continue;
            emptyMask2Array[i] = EmptyMask2.EMPTY_MASK;
            lArray[i] = l;
        }
    }
}
