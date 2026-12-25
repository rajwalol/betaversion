package krispy.util;

import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import krispy.util.BottomSectionY;
import krispy.util.EmptyMask;
import net.minecraft.class_1923;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_6606;

public final class FlaggedSnapshot {
    private static final Map<Long, BottomSectionY> SNAPSHOTS = new HashMap<Long, BottomSectionY>();
    private static final Set<Long> FLAGGED = new HashSet<Long>();
    private static volatile Set<Long> flaggedSnapshot = Set.of();
    private static class_638 world;

    private FlaggedSnapshot() {
    }

    public static synchronized void ingest(int n, int n2, class_6606 class_66062) {
        class_310 class_3102 = class_310.method_1551();
        class_638 class_6382 = class_3102.field_1687;
        if (class_6382 == null || class_66062 == null) {
            return;
        }
        if (world != class_6382) {
            SNAPSHOTS.clear();
            FLAGGED.clear();
            flaggedSnapshot = Set.of();
            world = class_6382;
        }
        int n3 = class_6382.method_32890();
        int n4 = class_6382.method_32891();
        long l = class_1923.method_8331((int)n, (int)n2);
        BottomSectionY bottomSectionY = SNAPSHOTS.get(l);
        if (bottomSectionY == null || bottomSectionY.sky.length != n3 + 2 || bottomSectionY.bottomSectionY != n4) {
            bottomSectionY = new BottomSectionY(n3, n4);
            SNAPSHOTS.put(l, bottomSectionY);
        }
        FlaggedSnapshot.applyTrack(class_66062.method_38601(), class_66062.method_38604(), class_66062.method_38606(), bottomSectionY.sky);
        for (int i = 1; i < bottomSectionY.sky.length - 1; ++i) {
            int n5 = (n4 + i - 1) * 16;
            int n6 = n5 + 15;
            if (n6 < -64 || n5 > 184 || n6 >= 62 || bottomSectionY.sky[i] != EmptyMask.ZEROED_PRESENT) continue;
            if (!FLAGGED.add(l)) return;
            flaggedSnapshot = Set.copyOf(FLAGGED);
            return;
        }
    }

    public static synchronized void unload(int n, int n2) {
        long l = class_1923.method_8331((int)n, (int)n2);
        SNAPSHOTS.remove(l);
        if (!FLAGGED.remove(l)) return;
        flaggedSnapshot = Set.copyOf(FLAGGED);
    }

    public static Set<Long> getFlaggedChunks() {
        return flaggedSnapshot;
    }

    private static void applyTrack(BitSet bitSet, BitSet bitSet2, List<byte[]> list, EmptyMask[] emptyMaskArray) {
        int n = 0;
        for (int i = 0; i < emptyMaskArray.length; ++i) {
            if (bitSet.get(i)) {
                byte[] byArray = n < list.size() ? list.get(n) : null;
                ++n;
                emptyMaskArray[i] = FlaggedSnapshot.classify(byArray);
                continue;
            }
            if (!bitSet2.get(i)) continue;
            emptyMaskArray[i] = EmptyMask.EMPTY_MASK;
        }
    }

    private static EmptyMask classify(byte[] byArray) {
        if (byArray == null || byArray.length != 2048) {
            return EmptyMask.UNKNOWN;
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
            return EmptyMask.NORMAL;
        }
        if (bl) {
            return EmptyMask.ZEROED_PRESENT;
        }
        if (!bl2) return EmptyMask.NORMAL;
        return EmptyMask.UNIFORM_MAX;
    }
}
