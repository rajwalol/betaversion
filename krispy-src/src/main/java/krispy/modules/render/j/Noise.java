package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Noise {
    private static int[] PERM;

    private Noise() {
    }

    public static float m(float f, float f2, float f3) {
        int n = Noise.r(f);
        int n2 = Noise.r(f2);
        int n3 = Noise.r(f3);
        float f4 = f - (float)n;
        float f5 = f2 - (float)n2;
        float f6 = f3 - (float)n3;
        int n4 = n & 0xFF;
        int n5 = n2 & 0xFF;
        int n6 = n3 & 0xFF;
        float f7 = Noise.X(f4);
        float f8 = Noise.X(f5);
        float f9 = Noise.X(f6);
        int n7 = PERM[n4] + n5;
        int n8 = PERM[n7] + n6;
        int n9 = PERM[n7 + 1] + n6;
        int n10 = PERM[n4 + 1] + n5;
        int n11 = PERM[n10] + n6;
        int n12 = PERM[n10 + 1] + n6;
        float f10 = Noise.I(Noise.s(PERM[n8], f4, f5, f6), Noise.s(PERM[n11], f4 - 1.0f, f5, f6), f7);
        float f11 = Noise.I(Noise.s(PERM[n9], f4, f5 - 1.0f, f6), Noise.s(PERM[n12], f4 - 1.0f, f5 - 1.0f, f6), f7);
        float f12 = Noise.I(f10, f11, f8);
        float f13 = Noise.I(Noise.s(PERM[n8 + 1], f4, f5, f6 - 1.0f), Noise.s(PERM[n11 + 1], f4 - 1.0f, f5, f6 - 1.0f), f7);
        float f14 = Noise.I(Noise.s(PERM[n9 + 1], f4, f5 - 1.0f, f6 - 1.0f), Noise.s(PERM[n12 + 1], f4 - 1.0f, f5 - 1.0f, f6 - 1.0f), f7);
        return Noise.I(f12, Noise.I(f13, f14, f8), f9);
    }

    public static float q(float f, float f2) {
        return Noise.m(f, f2, 0.37f);
    }

    public static float C(float f, float f2, float f3, int n) {
        float f4 = 0.0f;
        float f5 = 0.5f;
        float f6 = 0.0f;
        for (int i = 0; i < n; ++i) {
            f4 += f5 * Noise.m(f, f2, f3);
            f6 += f5;
            f = f * 2.03f + 17.1f;
            f2 = f2 * 2.03f - 4.7f;
            f3 = f3 * 2.03f + 9.3f;
            f5 *= 0.5f;
        }
        return f4 / f6;
    }

    public static float R(float f, float f2, int n) {
        return Noise.C(f, f2, 0.37f, n);
    }

    public static float M(int n, int n2, int n3) {
        int n4 = n * 0x1F1F1F1F ^ n2 * 1540483477 ^ n3 * 668265263;
        n4 ^= n4 >>> 13;
        n4 *= -2048144789;
        n4 ^= n4 >>> 16;
        return (float)(n4 & 0xFFFF) / 65535.0f;
    }

    private static int r(float f) {
        int n = (int)f;
        return f < (float)n ? n - 1 : n;
    }

    private static float X(float f) {
        return f * f * f * (f * (f * 6.0f - 15.0f) + 10.0f);
    }

    private static float I(float f, float f2, float f3) {
        return f + (f2 - f) * f3;
    }

    private static float s(int n, float f, float f2, float f3) {
        float f4;
        int n2 = n & 0xF;
        float f5 = f4 = n2 < 8 ? f : f2;
        float f6 = n2 < 4 ? f2 : (n2 != 12 && n2 != 14 ? f3 : f);
        return ((n2 & 1) == 0 ? f4 : -f4) + ((n2 & 2) == 0 ? f6 : -f6);
    }

    static {
        int n;
        PERM = new int[512];
        int[] nArray = new int[256];
        int n2 = 0;
        while (n2 < 256) {
            nArray[n2] = n2++;
        }
        long l = 25214903917L;
        for (n = 255; n > 0; --n) {
            l = l * 6364136223846793005L + 1442695040888963407L;
            int n3 = (int)((l >>> 33) % (long)(n + 1));
            int n4 = nArray[n];
            nArray[n] = nArray[n3];
            nArray[n3] = n4;
        }
        for (n = 0; n < 512; ++n) {
            Noise.PERM[n] = nArray[n & 0xFF];
        }
    }
}
