package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Colors {
    public static final int WHITE = -1;
    public static final int BLACK = -16777216;
    public static final int CLEAR = 0;

    private Colors() {
    }

    public static int N(int n, int n2, int n3) {
        return 0xFF000000 | Colors.c(n) << 16 | Colors.c(n2) << 8 | Colors.c(n3);
    }

    public static int X(int n, int n2, int n3, int n4) {
        return Colors.c(n) << 24 | Colors.c(n2) << 16 | Colors.c(n3) << 8 | Colors.c(n4);
    }

    public static int k(String string) {
        String string2 = string.startsWith("#") ? string.substring(1) : string;
        long l = Long.parseLong(string2, 16);
        return string2.length() <= 6 ? (int)(0xFF000000L | l) : (int)l;
    }

    public static int U(float f, float f2, float f3) {
        float f4;
        float f5;
        float f6;
        float f7 = (f % 360.0f + 360.0f) % 360.0f / 60.0f;
        float f8 = f3 * f2;
        float f9 = f8 * (1.0f - Math.abs(f7 % 2.0f - 1.0f));
        if (f7 < 1.0f) {
            f6 = f8;
            f5 = f9;
            f4 = 0.0f;
        } else if (f7 < 2.0f) {
            f6 = f9;
            f5 = f8;
            f4 = 0.0f;
        } else if (f7 < 3.0f) {
            f6 = 0.0f;
            f5 = f8;
            f4 = f9;
        } else if (f7 < 4.0f) {
            f6 = 0.0f;
            f5 = f9;
            f4 = f8;
        } else if (f7 < 5.0f) {
            f6 = f9;
            f5 = 0.0f;
            f4 = f8;
        } else {
            f6 = f8;
            f5 = 0.0f;
            f4 = f9;
        }
        float f10 = f3 - f8;
        return Colors.N(Math.round((f6 + f10) * 255.0f), Math.round((f5 + f10) * 255.0f), Math.round((f4 + f10) * 255.0f));
    }

    public static int S(int n, int n2, float f) {
        float f2 = 1.0f - f;
        return Colors.X(Math.round((float)Colors.i(n) * f2 + (float)Colors.i(n2) * f), Math.round((float)Colors.O(n) * f2 + (float)Colors.O(n2) * f), Math.round((float)Colors.I(n) * f2 + (float)Colors.I(n2) * f), Math.round((float)Colors.Z(n) * f2 + (float)Colors.Z(n2) * f));
    }

    public static int p(int n, float f) {
        if (f <= 1.0f) {
            return Colors.X(Colors.i(n), Math.round((float)Colors.O(n) * f), Math.round((float)Colors.I(n) * f), Math.round((float)Colors.Z(n) * f));
        }
        float f2 = Math.min(1.0f, f - 1.0f);
        return Colors.X(Colors.i(n), Math.round((float)Colors.O(n) + (float)(255 - Colors.O(n)) * f2), Math.round((float)Colors.I(n) + (float)(255 - Colors.I(n)) * f2), Math.round((float)Colors.Z(n) + (float)(255 - Colors.Z(n)) * f2));
    }

    public static int K(int n, float f) {
        return Colors.c(Math.round(f * 255.0f)) << 24 | n & 0xFFFFFF;
    }

    public static int i(int n) {
        return n >>> 24;
    }

    public static int O(int n) {
        return n >> 16 & 0xFF;
    }

    public static int I(int n) {
        return n >> 8 & 0xFF;
    }

    public static int Z(int n) {
        return n & 0xFF;
    }

    static int c(int n) {
        if (n < 0) {
            return 0;
        }
        int n2 = Math.min(n, 255);
        return n2;
    }
}
