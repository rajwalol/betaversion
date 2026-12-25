package krispy.util;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.awt.Color;
import krispy.util.Stacks;

public final class ChunkCandidates {
    private ChunkCandidates() {
    }

    public static LongOpenHashSet candidates(Long2IntMap long2IntMap, Long2ObjectMap<Stacks> long2ObjectMap) {
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
        LongArrayFIFOQueue longArrayFIFOQueue = new LongArrayFIFOQueue();
        LongIterator longIterator = long2IntMap.keySet().iterator();
        while (longIterator.hasNext()) {
            long l = (Long)longIterator.next();
            if (long2IntMap.get(l) <= 0 || !longOpenHashSet.add(l)) continue;
            longArrayFIFOQueue.enqueue(l);
            boolean bl = false;
            long l2 = 0L;
            while (!longArrayFIFOQueue.isEmpty()) {
                long l3 = longArrayFIFOQueue.dequeueLong();
                Stacks stacks = (Stacks)long2ObjectMap.get(l3);
                if (stacks != null && stacks.stacks() > 0 && (!bl || ChunkCandidates.better(l3, stacks, l2, (Stacks)long2ObjectMap.get(l2), long2IntMap))) {
                    l2 = l3;
                    bl = true;
                }
                int n = (int)l3;
                int n2 = (int)(l3 >>> 32);
                ChunkCandidates.visit(long2IntMap, (LongSet)longOpenHashSet, longArrayFIFOQueue, ChunkCandidates.pack(n - 1, n2));
                ChunkCandidates.visit(long2IntMap, (LongSet)longOpenHashSet, longArrayFIFOQueue, ChunkCandidates.pack(n + 1, n2));
                ChunkCandidates.visit(long2IntMap, (LongSet)longOpenHashSet, longArrayFIFOQueue, ChunkCandidates.pack(n, n2 - 1));
                ChunkCandidates.visit(long2IntMap, (LongSet)longOpenHashSet, longArrayFIFOQueue, ChunkCandidates.pack(n, n2 + 1));
            }
            if (!bl) continue;
            longOpenHashSet2.add(l2);
        }
        return longOpenHashSet2;
    }

    private static boolean better(long l, Stacks stacks, long l2, Stacks stacks2, Long2IntMap long2IntMap) {
        if (stacks.stacks() != stacks2.stacks()) {
            if (stacks.stacks() <= stacks2.stacks()) return false;
            return true;
        }
        if (stacks.height() != stacks2.height()) {
            if (stacks.height() <= stacks2.height()) return false;
            return true;
        }
        if (long2IntMap.get(l) != long2IntMap.get(l2)) {
            if (long2IntMap.get(l) <= long2IntMap.get(l2)) return false;
            return true;
        }
        int n = (int)(l >>> 32);
        int n2 = (int)(l2 >>> 32);
        if (n != n2) {
            if (n >= n2) return false;
            return true;
        }
        if ((int)l >= (int)l2) return false;
        return true;
    }

    private static void visit(Long2IntMap long2IntMap, LongSet longSet, LongArrayFIFOQueue longArrayFIFOQueue, long l) {
        if (long2IntMap.get(l) <= 0 || !longSet.add(l)) return;
        longArrayFIFOQueue.enqueue(l);
    }

    public static long pack(int n, int n2) {
        return (long)n & 0xFFFFFFFFL | ((long)n2 & 0xFFFFFFFFL) << 32;
    }

    public static int rainbowRgb(long l) {
        float f = (float)Math.floorMod(l / 50000000L, 240L) / 240.0f;
        return Color.HSBtoRGB(f, 0.72f, 1.0f) & 0xFFFFFF;
    }
}
