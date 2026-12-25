package krispy.util;

import java.util.Arrays;
import krispy.util.EmptyMask2;

public final class ChunkColumnData {
    public final int H;
    public final int s;
    public final EmptyMask2[] F;
    public final EmptyMask2[] r;
    public final long[] L;
    public final long[] p;

    public ChunkColumnData(int n, int n2) {
        this.H = n;
        this.s = n2;
        int n3 = n + 2;
        this.F = new EmptyMask2[n3];
        this.r = new EmptyMask2[n3];
        this.L = new long[n3];
        this.p = new long[n3];
        Arrays.fill((Object[])this.F, (Object)EmptyMask2.UNKNOWN);
        Arrays.fill((Object[])this.r, (Object)EmptyMask2.UNKNOWN);
    }
}
