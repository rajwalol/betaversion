package krispy.util;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.class_1923;

public final class ChunkSetBuilder {
    private ChunkSetBuilder() {
    }

    public static LongOpenHashSet build(long[] lArray, int n) {
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        int n2 = lArray.length;
        int n3 = Math.max(2, n * 2);
        int n4 = n3 + 1;
        boolean[] blArray = new boolean[n2];
        Long2ObjectOpenHashMap long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
        for (int i = 0; i < n2; ++i) {
            long l = class_1923.method_8331((int)Math.floorDiv(class_1923.method_8325((long)lArray[i]), n4), (int)Math.floorDiv(class_1923.method_8332((long)lArray[i]), n4));
            ((IntArrayList)long2ObjectOpenHashMap.computeIfAbsent(l, ChunkSetBuilder::lmbd$build$0)).add(i);
        }
        IntArrayFIFOQueue intArrayFIFOQueue = new IntArrayFIFOQueue();
        IntArrayList intArrayList = new IntArrayList();
        IntArrayList intArrayList2 = new IntArrayList();
        for (int i = 0; i < n2; ++i) {
            int n5;
            if (blArray[i]) continue;
            intArrayList.clear();
            intArrayFIFOQueue.enqueue(i);
            blArray[i] = true;
            while (!intArrayFIFOQueue.isEmpty()) {
                int n6;
                int n7;
                int n8 = intArrayFIFOQueue.dequeueInt();
                intArrayList.add(n8);
                n5 = class_1923.method_8325((long)lArray[n8]);
                int n9 = class_1923.method_8332((long)lArray[n8]);
                int n10 = Math.floorDiv(n5, n4);
                int n11 = Math.floorDiv(n9, n4);
                intArrayList2.clear();
                for (n7 = -1; n7 <= 1; ++n7) {
                    for (n6 = -1; n6 <= 1; ++n6) {
                        IntArrayList intArrayList3 = (IntArrayList)long2ObjectOpenHashMap.get(class_1923.method_8331((int)(n10 + n7), (int)(n11 + n6)));
                        if (intArrayList3 == null) continue;
                        for (int j = 0; j < intArrayList3.size(); ++j) {
                            int n12 = intArrayList3.getInt(j);
                            if (blArray[n12] || Math.max(Math.abs(n5 - class_1923.method_8325((long)lArray[n12])), Math.abs(n9 - class_1923.method_8332((long)lArray[n12]))) > n3) continue;
                            intArrayList2.add(n12);
                        }
                    }
                }
                intArrayList2.sort(null);
                for (n7 = 0; n7 < intArrayList2.size(); ++n7) {
                    n6 = intArrayList2.getInt(n7);
                    blArray[n6] = true;
                    intArrayFIFOQueue.enqueue(n6);
                }
            }
            long[] lArray2 = new long[intArrayList.size()];
            for (n5 = 0; n5 < lArray2.length; ++n5) {
                lArray2[n5] = lArray[intArrayList.getInt(n5)];
            }
            ChunkSetBuilder.connected(longOpenHashSet, lArray2);
        }
        return longOpenHashSet;
    }

    private static void connected(LongOpenHashSet longOpenHashSet, long[] lArray) {
        int n;
        LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet(lArray);
        int n2 = lArray.length;
        if (n2 < 2) {
            longOpenHashSet.addAll((LongCollection)longOpenHashSet2);
            return;
        }
        int[] nArray = new int[n2];
        int[] nArray2 = new int[n2];
        boolean[] blArray = new boolean[n2];
        Arrays.fill(nArray, Integer.MAX_VALUE);
        Arrays.fill(nArray2, -1);
        blArray[0] = true;
        int n3 = 0;
        for (int i = 1; i < n2; ++i) {
            int n4 = -1;
            for (int j = 0; j < n2; ++j) {
                int n5;
                if (blArray[j]) continue;
                n = class_1923.method_8325((long)lArray[n3]) - class_1923.method_8325((long)lArray[j]);
                int n6 = n * n + (n5 = class_1923.method_8332((long)lArray[n3]) - class_1923.method_8332((long)lArray[j])) * n5;
                if (n6 < nArray[j] || n6 == nArray[j] && (nArray2[j] < 0 || n3 < nArray2[j])) {
                    nArray[j] = n6;
                    nArray2[j] = n3;
                }
                if (n4 >= 0 && nArray[j] >= nArray[n4] && (nArray[j] != nArray[n4] || nArray2[j] >= nArray2[n4] && (nArray2[j] != nArray2[n4] || j >= n4))) continue;
                n4 = j;
            }
            if (n4 < 0) break;
            long l = lArray[nArray2[n4]];
            long l2 = lArray[n4];
            ChunkSetBuilder.rectangle(longOpenHashSet2, Math.min(class_1923.method_8325((long)l), class_1923.method_8325((long)l2)), Math.min(class_1923.method_8332((long)l), class_1923.method_8332((long)l2)), Math.max(class_1923.method_8325((long)l), class_1923.method_8325((long)l2)), Math.max(class_1923.method_8332((long)l), class_1923.method_8332((long)l2)));
            blArray[n4] = true;
            n3 = n4;
        }
        longOpenHashSet.addAll((LongCollection)longOpenHashSet2);
        LongIterator longIterator = longOpenHashSet2.iterator();
        while (longIterator.hasNext()) {
            long l = (Long)longIterator.next();
            n = class_1923.method_8325((long)l);
            int n7 = class_1923.method_8332((long)l);
            ChunkSetBuilder.rectangle(longOpenHashSet, n - 1, n7 - 1, n + 1, n7 + 1);
        }
    }

    private static void rectangle(LongOpenHashSet longOpenHashSet, int n, int n2, int n3, int n4) {
        for (int i = n; i <= n3; ++i) {
            for (int j = n2; j <= n4; ++j) {
                longOpenHashSet.add(class_1923.method_8331((int)i, (int)j));
            }
        }
    }

    private static IntArrayList lmbd$build$0(long l) {
        return new IntArrayList();
    }
}
