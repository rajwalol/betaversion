package krispy.modules.render.j;

import java.util.Arrays;
import krispy.modules.render.j.GradientNeedsLeast;
import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Height2 {
    private final int width;
    private final int height;
    final int[] pixels;
    private static final String a = Height2.a(37, Height2.a("ry?^guAbq+M&k\u0014blqJc&\u0003tl&MchA 80Fb&S!,i\bvo\u0019tt\""));

    public Height2(int n, int n2) {
        if (n < 1 || n2 < 1 || n > 2048 || n2 > 2048) {
            throw new IllegalArgumentException(a);
        }
        this.width = n;
        this.height = n2;
        this.pixels = new int[n * n2];
    }

    public int T() {
        return this.width;
    }

    public int k() {
        return this.height;
    }

    public int L(int n, int n2) {
        if (n < 0) return 0;
        if (n2 < 0) return 0;
        if (n >= this.width) return 0;
        if (n2 >= this.height) return 0;
        int n3 = this.pixels[n2 * this.width + n];
        return n3;
    }

    public int[] B() {
        return (int[])this.pixels.clone();
    }

    public Height2 O(int n) {
        Arrays.fill(this.pixels, n);
        return this;
    }

    public Height2 H(MinX minX, int n) {
        return this.Q(minX, GradientNeedsLeast.solid(n), 0.0f);
    }

    public Height2 a(MinX minX, int n, float f) {
        return this.Q(minX, GradientNeedsLeast.solid(n), f);
    }

    public Height2 h(MinX minX, GradientNeedsLeast gradientNeedsLeast) {
        return this.Q(minX, gradientNeedsLeast, 0.0f);
    }

    public Height2 Q(MinX minX, GradientNeedsLeast gradientNeedsLeast, float f) {
        float f2 = Math.max(1.0f, f);
        int n = Math.max(0, (int)Math.floor(minX.minX - f2 - 1.0f));
        int n2 = Math.max(0, (int)Math.floor(minX.minY - f2 - 1.0f));
        int n3 = Math.min(this.width - 1, (int)Math.ceil(minX.maxX + f2 + 1.0f));
        int n4 = Math.min(this.height - 1, (int)Math.ceil(minX.maxY + f2 + 1.0f));
        for (int i = n2; i <= n4; ++i) {
            float f3 = (float)i + 0.5f;
            for (int j = n; j <= n3; ++j) {
                float f4 = (float)j + 0.5f;
                float f5 = 0.5f - minX.d(f4, f3) / f2;
                if (f5 <= 0.0f) continue;
                if (f5 > 1.0f) {
                    f5 = 1.0f;
                }
                this.l(i * this.width + j, gradientNeedsLeast.argb(f4, f3), f5);
            }
        }
        return this;
    }

    public Height2 V(GradientNeedsLeast gradientNeedsLeast) {
        for (int i = 0; i < this.height; ++i) {
            for (int j = 0; j < this.width; ++j) {
                this.l(i * this.width + j, gradientNeedsLeast.argb((float)j + 0.5f, (float)i + 0.5f), 1.0f);
            }
        }
        return this;
    }

    public Height2 U(MinX minX) {
        return this.G(minX, 0.0f);
    }

    public Height2 G(MinX minX, float f) {
        float f2 = Math.max(1.0f, f);
        int n = Math.max(0, (int)Math.floor(minX.minX - f2 - 1.0f));
        int n2 = Math.max(0, (int)Math.floor(minX.minY - f2 - 1.0f));
        int n3 = Math.min(this.width - 1, (int)Math.ceil(minX.maxX + f2 + 1.0f));
        int n4 = Math.min(this.height - 1, (int)Math.ceil(minX.maxY + f2 + 1.0f));
        for (int i = n2; i <= n4; ++i) {
            for (int j = n; j <= n3; ++j) {
                float f3 = 0.5f - minX.d((float)j + 0.5f, (float)i + 0.5f) / f2;
                if (f3 <= 0.0f) continue;
                int n5 = i * this.width + j;
                int n6 = Math.round((float)(this.pixels[n5] >>> 24) * (1.0f - Math.min(1.0f, f3)));
                this.pixels[n5] = n6 << 24 | this.pixels[n5] & 0xFFFFFF;
            }
        }
        return this;
    }

    public Height2 J(Height2 height2, int n, int n2) {
        for (int i = 0; i < height2.height; ++i) {
            int n3 = i + n2;
            if (n3 < 0 || n3 >= this.height) continue;
            for (int j = 0; j < height2.width; ++j) {
                int n4 = j + n;
                if (n4 < 0 || n4 >= this.width) continue;
                this.l(n3 * this.width + n4, height2.pixels[i * height2.width + j], 1.0f);
            }
        }
        return this;
    }

    public Height2 b() {
        Height2 height2 = new Height2(this.width, this.height);
        for (int i = 0; i < this.height; ++i) {
            for (int j = 0; j < this.width; ++j) {
                height2.pixels[i * this.width + j] = this.pixels[i * this.width + this.width - 1 - j];
            }
        }
        return height2;
    }

    public Height2 I() {
        Height2 height2 = new Height2(this.width, this.height);
        System.arraycopy(this.pixels, 0, height2.pixels, 0, this.pixels.length);
        return height2;
    }

    private void l(int n, int n2, float f) {
        float f2 = (float)(n2 >>> 24) / 255.0f * f;
        if (f2 <= 0.0f) return;
        int n3 = this.pixels[n];
        float f3 = (float)(n3 >>> 24) / 255.0f;
        float f4 = f2 + f3 * (1.0f - f2);
        if (f4 <= 0.0f) {
            this.pixels[n] = 0;
            return;
        } else {
            float f5 = f3 * (1.0f - f2) / f4;
            float f6 = f2 / f4;
            int n4 = Math.round((float)(n2 >> 16 & 0xFF) * f6 + (float)(n3 >> 16 & 0xFF) * f5);
            int n5 = Math.round((float)(n2 >> 8 & 0xFF) * f6 + (float)(n3 >> 8 & 0xFF) * f5);
            int n6 = Math.round((float)(n2 & 0xFF) * f6 + (float)(n3 & 0xFF) * f5);
            int n7 = Math.round(f4 * 255.0f);
            this.pixels[n] = Colors.c(n7) << 24 | Colors.c(n4) << 16 | Colors.c(n5) << 8 | Colors.c(n6);
        }
    }

    private static char[] a(String string) {
        char[] cArray = string.toCharArray();
        if (cArray.length >= 2) return cArray;
        cArray = cArray;
        cArray[0] = (char)(cArray[0] ^ 0x44);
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
                    case 0 -> 52;
                    case 1 -> 61;
                    case 2 -> 116;
                    case 3 -> 13;
                    case 4 -> 35;
                    case 5 -> 35;
                    default -> 68;
                })));
                ++n2;
                n3 = n3;
            } while (n3 > n2);
        }
        return new String(cArray2).intern();
    }
}
