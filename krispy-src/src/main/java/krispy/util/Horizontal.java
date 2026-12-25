package krispy.util;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.class_1923;

public final class Horizontal {
    private static final long MAX_GRID_CELLS = 0x100000L;
    private int[] grid = new int[0];
    private int[] horizontal = new int[0];
    private int[] maxima = new int[0];
    private int[] deque = new int[0];

    public LongOpenHashSet find(Long2IntOpenHashMap long2IntOpenHashMap, int n) {
        int n2;
        int n3;
        int n4;
        int n5;
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        if (long2IntOpenHashMap.isEmpty()) {
            return longOpenHashSet;
        }
        int n6 = Integer.MAX_VALUE;
        int n7 = Integer.MIN_VALUE;
        int n8 = Integer.MAX_VALUE;
        int n9 = Integer.MIN_VALUE;
        LongIterator longIterator = long2IntOpenHashMap.keySet().iterator();
        while (longIterator.hasNext()) {
            long l = (Long)longIterator.next();
            int n10 = class_1923.method_8325((long)l);
            n5 = class_1923.method_8332((long)l);
            n6 = Math.min(n6, n10);
            n7 = Math.max(n7, n10);
            n8 = Math.min(n8, n5);
            n9 = Math.max(n9, n5);
        }
        long l = (long)n7 - (long)n6 + 1L;
        long l2 = (long)n9 - (long)n8 + 1L;
        if (l > 0x100000L || l2 > 0x100000L || l * l2 > 0x100000L) {
            for (Long2IntMap.Entry entry : long2IntOpenHashMap.long2IntEntrySet()) {
                int n11 = class_1923.method_8325((long)entry.getLongKey());
                int n12 = class_1923.method_8332((long)entry.getLongKey());
                boolean bl = true;
                block2: for (int i = -n; i <= n; ++i) {
                    for (int j = -n; j <= n; ++j) {
                        if (i == 0 && j == 0 || long2IntOpenHashMap.get(class_1923.method_8331((int)(n11 + i), (int)(n12 + j))) <= entry.getIntValue()) continue;
                        bl = false;
                        break block2;
                    }
                }
                if (!bl) continue;
                longOpenHashSet.add(entry.getLongKey());
            }
            return longOpenHashSet;
        }
        n5 = (int)l;
        int n13 = (int)l2;
        int n14 = n5 * n13;
        if (this.grid.length < n14) {
            this.grid = new int[n14];
            this.horizontal = new int[n14];
            this.maxima = new int[n14];
        } else {
            Arrays.fill(this.grid, 0, n14, 0);
        }
        if (this.deque.length < Math.max(n5, n13)) {
            this.deque = new int[Math.max(n5, n13)];
        }
        for (Long2IntMap.Entry entry : long2IntOpenHashMap.long2IntEntrySet()) {
            n4 = class_1923.method_8325((long)entry.getLongKey()) - n6;
            n3 = class_1923.method_8332((long)entry.getLongKey()) - n8;
            this.grid[n3 * n5 + n4] = entry.getIntValue();
        }
        for (n2 = 0; n2 < n13; ++n2) {
            this.window(this.grid, this.horizontal, n2 * n5, 1, n5, n);
        }
        for (n2 = 0; n2 < n5; ++n2) {
            this.window(this.horizontal, this.maxima, n2, n5, n13, n);
        }
        for (Long2IntMap.Entry entry : long2IntOpenHashMap.long2IntEntrySet()) {
            n4 = class_1923.method_8325((long)entry.getLongKey()) - n6;
            n3 = class_1923.method_8332((long)entry.getLongKey()) - n8;
            if (entry.getIntValue() < this.maxima[n3 * n5 + n4]) continue;
            longOpenHashSet.add(entry.getLongKey());
        }
        return longOpenHashSet;
    }

    private void window(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4) {
        int n5 = 0;
        int n6 = 0;
        int n7 = 0;
        for (int i = 0; i < n3; ++i) {
            int n8 = Math.min(n3 - 1, i + n4);
            while (n7 <= n8) {
                int n9 = nArray[n + n7 * n2];
                while (n6 > n5 && nArray[n + this.deque[n6 - 1] * n2] <= n9) {
                    --n6;
                }
                this.deque[n6++] = n7++;
            }
            while (n6 > n5 && this.deque[n5] < i - n4) {
                ++n5;
            }
            nArray2[n + i * n2] = nArray[n + this.deque[n5] * n2];
        }
    }
}
