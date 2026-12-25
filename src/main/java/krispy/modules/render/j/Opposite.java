package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Opposite {
    public static Opposite WORLD;
    private static final float AMBIENT = 0.4f;
    private static final float POWER = 0.6f;
    private static final float FLAT_0 = 0.853f;
    private static final float FLAT_1 = 0.273f;
    private static final float FLAT_2 = -0.126f;
    public final float x0;
    public final float y0;
    public final float z0;
    public final float x1;
    public final float y1;
    public final float z1;
    private final float dx;
    private final float dy;
    private final float dz;
    private final boolean opposite;
    private static String a;

    public Opposite(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = Opposite.q(f, f2, f3);
        float f8 = Opposite.q(f4, f5, f6);
        if (f7 < 1.0E-6f || f8 < 1.0E-6f) {
            throw new IllegalArgumentException(a);
        }
        this.x0 = f / f7;
        this.y0 = f2 / f7;
        this.z0 = f3 / f7;
        this.x1 = f4 / f8;
        this.y1 = f5 / f8;
        this.z1 = f6 / f8;
        float f9 = this.x0 + this.x1;
        float f10 = this.y0 + this.y1;
        float f11 = this.z0 + this.z1;
        float f12 = Opposite.q(f9, f10, f11);
        this.opposite = f12 < 0.25f;
        this.dx = this.opposite ? this.x0 : f9 / f12;
        this.dy = this.opposite ? this.y0 : f10 / f12;
        this.dz = this.opposite ? this.z0 : f11 / f12;
    }

    public Opposite b(float f) {
        double d = Math.toRadians(f);
        float f2 = (float)Math.cos(d);
        float f3 = (float)Math.sin(d);
        return new Opposite(f2 * this.x0 + f3 * this.z0, this.y0, f2 * this.z0 - f3 * this.x0, f2 * this.x1 + f3 * this.z1, this.y1, f2 * this.z1 - f3 * this.x1);
    }

    public float d(float f, float f2, float f3) {
        float f4 = Math.max(0.0f, this.x0 * f + this.y0 * f2 + this.z0 * f3);
        float f5 = Math.max(0.0f, this.x1 * f + this.y1 * f2 + this.z1 * f3);
        return Math.min(1.0f, (f4 + f5) * 0.6f + 0.4f);
    }

    public void Z(float[] fArray, int n, float f) {
        if (!(f > 0.0f)) return;
        float f2 = Math.min(1.0f, f);
        float f3 = fArray[n];
        float f4 = fArray[n + 1];
        float f5 = fArray[n + 2];
        float f6 = this.dx;
        float f7 = this.dy;
        float f8 = this.dz;
        float f9 = f3 * f6 + f4 * f7 + f5 * f8;
        if (this.opposite && f9 < 0.0f) {
            f6 = -f6;
            f7 = -f7;
            f8 = -f8;
            f9 = -f9;
        }
        float f10 = f9 + f2 * (0.853f + (0.273f + -0.126f * f9) * f9 - f9);
        float f11 = f3 - f9 * f6;
        float f12 = f4 - f9 * f7;
        float f13 = f5 - f9 * f8;
        float f14 = f11 * f11 + f12 * f12 + f13 * f13;
        if (f14 < 1.0E-10f) {
            if (f9 > 0.0f) {
                return;
            }
            if (Math.abs(f6) < 0.9f) {
                f11 = 0.0f;
                f12 = f8;
                f13 = -f7;
            } else {
                f11 = f7;
                f12 = -f6;
                f13 = 0.0f;
            }
            f14 = f11 * f11 + f12 * f12 + f13 * f13;
        }
        float f15 = (float)Math.sqrt(Math.max(0.0f, 1.0f - f10 * f10) / f14);
        fArray[n] = f6 * f10 + f11 * f15;
        fArray[n + 1] = f7 * f10 + f12 * f15;
        fArray[n + 2] = f8 * f10 + f13 * f15;
    }

    private static float q(float f, float f2, float f3) {
        return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
    }

    static {
        a = Opposite.a(82, Opposite.a("\r+1Q\fK*\b03Z\f\u0002!\u000f1vT\r\u0018:A,9MX\t+A83K\u0017"));
        WORLD = new Opposite(0.2f, 1.0f, -0.7f, -0.2f, 1.0f, 0.7f);
    }

    private static char[] a(String string) {
        char[] cArray = string.toCharArray();
        if (cArray.length >= 2) return cArray;
        cArray = cArray;
        cArray[0] = (char)(cArray[0] ^ 0x1C);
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
                    case 0 -> 51;
                    case 1 -> 16;
                    case 2 -> 4;
                    case 3 -> 107;
                    case 4 -> 42;
                    case 5 -> 57;
                    default -> 28;
                })));
                ++n2;
                n3 = n3;
            } while (n3 > n2);
        }
        return new String(cArray2).intern();
    }
}
