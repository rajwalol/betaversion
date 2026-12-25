package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Polygon
extends MinX {
    private final float[] v;
    private final int n;
    private static final String a = Polygon.a(87, Polygon.a("]=sa\nF\u0013\r<z}\tZ]L&?t\bH\u000eYrkp\u001fL\u0018\r\"pq\u0003]\u000e\r5vn\bG]L!?`AP]]3vj\u001e"));

    Polygon(float[] fArray) {
        if (fArray.length < 6 || fArray.length % 2 != 0) throw new IllegalArgumentException(a);
        this.v = (float[])fArray.clone();
        this.n = fArray.length / 2;
        float f = 100000.0f;
        float f2 = 100000.0f;
        float f3 = -100000.0f;
        float f4 = -100000.0f;
        for (int i = 0; i < this.n; ++i) {
            f = Math.min(f, this.v[i * 2]);
            f2 = Math.min(f2, this.v[i * 2 + 1]);
            f3 = Math.max(f3, this.v[i * 2]);
            f4 = Math.max(f4, this.v[i * 2 + 1]);
        }
        this.L(f, f2, f3, f4);
    }

    @Override
    public float d(float f, float f2) {
        float f3 = f - this.v[0];
        float f4 = f2 - this.v[1];
        float f5 = f3 * f3 + f4 * f4;
        float f6 = 1.0f;
        int n = 0;
        int n2 = this.n - 1;
        while (n < this.n) {
            boolean bl;
            float f7 = this.v[n2 * 2] - this.v[n * 2];
            float f8 = this.v[n2 * 2 + 1] - this.v[n * 2 + 1];
            float f9 = f - this.v[n * 2];
            float f10 = f2 - this.v[n * 2 + 1];
            float f11 = f7 * f7 + f8 * f8;
            float f12 = f11 > 1.0E-12f ? Polygon.N((f9 * f7 + f10 * f8) / f11) : 0.0f;
            float f13 = f9 - f7 * f12;
            float f14 = f10 - f8 * f12;
            f5 = Math.min(f5, f13 * f13 + f14 * f14);
            boolean bl2 = f2 >= this.v[n * 2 + 1];
            boolean bl3 = f2 < this.v[n2 * 2 + 1];
            boolean bl4 = bl = f7 * f10 > f8 * f9;
            if (bl2 && bl3 && bl || !bl2 && !bl3 && !bl) {
                f6 = -f6;
            }
            n2 = n++;
        }
        return f6 * (float)Math.sqrt(f5);
    }

    private static char[] a(String string) {
        char[] cArray = string.toCharArray();
        if (cArray.length >= 2) return cArray;
        cArray = cArray;
        cArray[0] = (char)(cArray[0] ^ 0x2A);
        return cArray;
    }

    private static String a(int n, char[] cArray) {
        char[] cArray2;
        block11: {
            int n2;
            int n3;
            int n4;
            block10: {
                n4 = n;
                cArray2 = cArray;
                n3 = cArray.length;
                n2 = 0;
                if (!true) break block10;
                n3 = n3;
                if (n3 <= n2) break block11;
            }
            do {
                n4 = n4;
                cArray2 = cArray2;
                int n5 = n2;
                cArray2[n5] = (char)(cArray2[n5] ^ (n4 ^ (switch (n2 % 7) {
                    case 0 -> 122;
                    case 1 -> 5;
                    case 2 -> 72;
                    case 3 -> 79;
                    case 4 -> 58;
                    case 5 -> 126;
                    default -> 42;
                })));
                ++n2;
                n3 = n3;
            } while (n3 > n2);
        }
        return new String(cArray2).intern();
    }
}
