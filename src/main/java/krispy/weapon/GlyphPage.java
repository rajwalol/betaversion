package krispy.weapon;

import krispy.weapon.Counter;
import krispy.weapon.Sansserif;

public final class GlyphPage {
    public final int px;
    public final Counter tex;
    final int[] x;
    final int[] y;
    final int[] w;
    final int[] h;
    final int[] ox;
    final int[] oy;
    final float[] adv;

    GlyphPage(int n, Counter counter, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, int[] nArray5, int[] nArray6, float[] fArray) {
        this.px = n;
        this.tex = counter;
        this.x = nArray;
        this.y = nArray2;
        this.w = nArray3;
        this.h = nArray4;
        this.ox = nArray5;
        this.oy = nArray6;
        this.adv = fArray;
    }

    int index(char c) {
        int n = Sansserif.CHARS.indexOf(c);
        return n < 0 ? Sansserif.CHARS.indexOf(63) : n;
    }
}
