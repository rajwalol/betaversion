package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class FlatMode
extends Paint {
    private static final int STRIDE = 20;
    private final int count;
    private final float[] seg;
    private float ratio = 1.0f;
    private int flatMode;
    private float fx;
    private float fy;
    private float fz;
    private float minHalf;
    private static final String[] a = new String[0];

    private FlatMode(float[] fArray, int n) {
        this.seg = fArray;
        this.count = n;
        float f = 100000.0f;
        float f2 = 100000.0f;
        float f3 = 100000.0f;
        float f4 = -100000.0f;
        float f5 = -100000.0f;
        float f6 = -100000.0f;
        for (int i = 0; i < n; ++i) {
            int n2 = i * 20;
            f = Math.min(f, fArray[n2 + 14]);
            f2 = Math.min(f2, fArray[n2 + 15]);
            f3 = Math.min(f3, fArray[n2 + 16]);
            f4 = Math.max(f4, fArray[n2 + 17]);
            f5 = Math.max(f5, fArray[n2 + 18]);
            f6 = Math.max(f6, fArray[n2 + 19]);
        }
        this.c(f, f2, f3, f4, f5, f6);
    }

    static FlatMode e(float f, float f2, float[] fArray) {
        if (fArray.length < 6 || fArray.length % 3 != 0) throw new IllegalArgumentException(a[1]);
        int n = fArray.length / 3;
        float[] fArray2 = new float[n];
        for (int i = 1; i < n; ++i) {
            float f3 = fArray[i * 3] - fArray[i * 3 - 3];
            float f4 = fArray[i * 3 + 1] - fArray[i * 3 - 2];
            float f5 = fArray[i * 3 + 2] - fArray[i * 3 - 1];
            fArray2[i] = fArray2[i - 1] + (float)Math.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
        }
        float f6 = Math.max(1.0E-6f, fArray2[n - 1]);
        float[] fArray3 = new float[n * 4];
        for (int i = 0; i < n; ++i) {
            fArray3[i * 4] = fArray[i * 3];
            fArray3[i * 4 + 1] = fArray[i * 3 + 1];
            fArray3[i * 4 + 2] = fArray[i * 3 + 2];
            fArray3[i * 4 + 3] = f + (f2 - f) * fArray2[i] / f6;
        }
        return FlatMode.H(fArray3, false);
    }

    static FlatMode H(float[] fArray, boolean bl) {
        if (fArray.length < 8 || fArray.length % 4 != 0) throw new IllegalArgumentException(a[0]);
        int n = fArray.length / 4;
        if (bl) {
            float[] fArray2 = new float[20];
            FlatMode.m(fArray2, 0, fArray[0], fArray[1], fArray[2], fArray[3], fArray[4], fArray[5], fArray[6], fArray[7], fArray[8], fArray[9], fArray[10], fArray[11]);
            return new FlatMode(fArray2, 1);
        }
        if (n == 2) {
            float[] fArray3 = new float[20];
            FlatMode.m(fArray3, 0, fArray[0], fArray[1], fArray[2], fArray[3], (fArray[0] + fArray[4]) * 0.5f, (fArray[1] + fArray[5]) * 0.5f, (fArray[2] + fArray[6]) * 0.5f, (fArray[3] + fArray[7]) * 0.5f, fArray[4], fArray[5], fArray[6], fArray[7]);
            return new FlatMode(fArray3, 1);
        }
        int n2 = n - 2;
        float[] fArray4 = new float[n2 * 20];
        for (int i = 1; i <= n2; ++i) {
            float f;
            float f2;
            float f3;
            float f4;
            float f5;
            float f6;
            float f7;
            float f8;
            int n3 = (i - 1) * 4;
            int n4 = i * 4;
            int n5 = (i + 1) * 4;
            if (i == 1) {
                f8 = fArray[0];
                f7 = fArray[1];
                f6 = fArray[2];
                f5 = fArray[3];
            } else {
                f8 = (fArray[n3] + fArray[n4]) * 0.5f;
                f7 = (fArray[n3 + 1] + fArray[n4 + 1]) * 0.5f;
                f6 = (fArray[n3 + 2] + fArray[n4 + 2]) * 0.5f;
                f5 = (fArray[n3 + 3] + fArray[n4 + 3]) * 0.5f;
            }
            if (i == n2) {
                f4 = fArray[n5];
                f3 = fArray[n5 + 1];
                f2 = fArray[n5 + 2];
                f = fArray[n5 + 3];
            } else {
                f4 = (fArray[n4] + fArray[n5]) * 0.5f;
                f3 = (fArray[n4 + 1] + fArray[n5 + 1]) * 0.5f;
                f2 = (fArray[n4 + 2] + fArray[n5 + 2]) * 0.5f;
                f = (fArray[n4 + 3] + fArray[n5 + 3]) * 0.5f;
            }
            FlatMode.m(fArray4, (i - 1) * 20, f8, f7, f6, f5, fArray[n4], fArray[n4 + 1], fArray[n4 + 2], fArray[n4 + 3], f4, f3, f2, f);
        }
        return new FlatMode(fArray4, n2);
    }

    private static void m(float[] fArray, int n, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12) {
        fArray[n] = f;
        fArray[n + 1] = f2;
        fArray[n + 2] = f3;
        fArray[n + 3] = f5 - f;
        fArray[n + 4] = f6 - f2;
        fArray[n + 5] = f7 - f3;
        fArray[n + 6] = f - 2.0f * f5 + f9;
        fArray[n + 7] = f2 - 2.0f * f6 + f10;
        fArray[n + 8] = f3 - 2.0f * f7 + f11;
        fArray[n + 9] = f4;
        fArray[n + 10] = f8;
        fArray[n + 11] = f12;
        float f13 = fArray[n + 6] * fArray[n + 6] + fArray[n + 7] * fArray[n + 7] + fArray[n + 8] * fArray[n + 8];
        float f14 = f9 - f;
        float f15 = f10 - f2;
        float f16 = f11 - f3;
        float f17 = f14 * f14 + f15 * f15 + f16 * f16;
        boolean bl = f13 < 1.0E-5f * Math.max(f17, 1.0E-6f);
        float f18 = fArray[n + 12] = bl ? -1.0f : 1.0f / f13;
        fArray[n + 13] = bl ? (f17 > 1.0E-12f ? 1.0f / f17 : 0.0f) : 0.0f;
        float f19 = Math.max(f4, Math.max(f8, f12));
        fArray[n + 14] = Math.min(f, Math.min(f5, f9)) - f19;
        fArray[n + 15] = Math.min(f2, Math.min(f6, f10)) - f19;
        fArray[n + 16] = Math.min(f3, Math.min(f7, f11)) - f19;
        fArray[n + 17] = Math.max(f, Math.max(f5, f9)) + f19;
        fArray[n + 18] = Math.max(f2, Math.max(f6, f10)) + f19;
        fArray[n + 19] = Math.max(f3, Math.max(f7, f11)) + f19;
    }

    FlatMode v(float f) {
        if (f <= this.minHalf) {
            return this;
        }
        FlatMode flatMode = new FlatMode(this.seg, this.count);
        flatMode.ratio = this.ratio;
        flatMode.flatMode = this.flatMode;
        flatMode.fx = this.fx;
        flatMode.fy = this.fy;
        flatMode.fz = this.fz;
        flatMode.minHalf = f;
        flatMode.paint = this.paint;
        return flatMode;
    }

    public FlatMode F(float f, float f2, float f3, float f4) {
        float f5 = (float)Math.sqrt(f2 * f2 + f3 * f3 + f4 * f4);
        if (!(f5 < 1.0E-6f) && !(f <= 1.0f)) {
            this.ratio = f;
            this.flatMode = 1;
            this.fx = f2 / f5;
            this.fy = f3 / f5;
            this.fz = f4 / f5;
            return this;
        }
        this.flatMode = 0;
        return this;
    }

    public FlatMode d(float f, float f2, float f3, float f4) {
        if (f <= 1.0f) {
            this.flatMode = 0;
            return this;
        }
        this.ratio = f;
        this.flatMode = 2;
        this.fx = f2;
        this.fy = f3;
        this.fz = f4;
        return this;
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return this.G(f, f2, f3, Float.MAX_VALUE);
    }

    @Override
    float G(float f, float f2, float f3, float f4) {
        float[] fArray = this.seg;
        int n = 0;
        float f5 = Float.MAX_VALUE;
        for (int i = 0; i < this.count; ++i) {
            float f6 = FlatMode.O(fArray, i * 20, f, f2, f3);
            if (!(f6 < f5)) continue;
            f5 = f6;
            n = i;
        }
        if (f5 >= f4) {
            return f5;
        }
        float f7 = this.q(fArray, n * 20, f, f2, f3);
        for (int i = 0; i < this.count; ++i) {
            float f8;
            if (i == n || FlatMode.O(fArray, i * 20, f, f2, f3) >= Math.min(f7, f4) || !((f8 = this.q(fArray, i * 20, f, f2, f3)) < f7)) continue;
            f7 = f8;
        }
        return f7;
    }

    private static float O(float[] fArray, int n, float f, float f2, float f3) {
        float f5 = f > fArray[n + 17] ? f - fArray[n + 17] : 0.0f;
        float f4 = f2 > fArray[n + 18] ? f2 - fArray[n + 18] : 0.0f;
        float f6 = f < fArray[n + 14] ? fArray[n + 14] - f : f5;
        float f7 = f2 < fArray[n + 15] ? fArray[n + 15] - f2 : f4;
        float f8 = f3 < fArray[n + 16] ? fArray[n + 16] - f3 : (f3 > fArray[n + 19] ? f3 - fArray[n + 19] : 0.0f);
        return (float)Math.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
    }

    private float q(float[] fArray, int n, float f, float f2, float f3) {
        float f4;
        float f5;
        float f6;
        float f7;
        float f8;
        float f9;
        float f10;
        float f11;
        float f12;
        float f13;
        float f14;
        float f15;
        float f16;
        float f17;
        float f18;
        float f19;
        float f20;
        float f21;
        float f22;
        float f23;
        float f24;
        float f25 = fArray[n];
        float f26 = fArray[n + 1];
        float f27 = fArray[n + 2];
        float f28 = fArray[n + 3];
        float f29 = fArray[n + 4];
        float f30 = fArray[n + 5];
        float f31 = fArray[n + 6];
        float f32 = fArray[n + 7];
        float f33 = fArray[n + 8];
        float f34 = fArray[n + 12];
        if (f34 < 0.0f) {
            f24 = 2.0f * f28 + f31;
            f23 = 2.0f * f29 + f32;
            f22 = 2.0f * f30 + f33;
            f21 = Paints.q(((f - f25) * f24 + (f2 - f26) * f23 + (f3 - f27) * f22) * fArray[n + 13]);
        } else {
            f20 = f34 * (f28 * f31 + f29 * f32 + f30 * f33);
            f24 = f25 - f;
            f23 = f26 - f2;
            f22 = f27 - f3;
            f19 = f34 * (2.0f * (f28 * f28 + f29 * f29 + f30 * f30) + f24 * f31 + f23 * f32 + f22 * f33) / 3.0f;
            f18 = f34 * (f24 * f28 + f23 * f29 + f22 * f30);
            f17 = f20 * (2.0f * f20 * f20 - 3.0f * f19) + f18;
            f16 = f19 - f20 * f20;
            f15 = f16 * f16 * f16;
            f14 = f17 * f17 + 4.0f * f15;
            if (f14 >= 0.0f) {
                f14 = (float)Math.sqrt(f14);
                f21 = Paints.q((float)(Math.cbrt((f14 - f17) * 0.5f) + Math.cbrt((-f14 - f17) * 0.5f)) - f20);
            } else {
                f13 = (float)Math.sqrt(-f16);
                f12 = f17 / (f16 * f13 * 2.0f);
                f12 = f12 < -1.0f ? -1.0f : Math.min(f12, 1.0f);
                f11 = (float)Math.acos(f12) / 3.0f;
                f10 = (float)Math.cos(f11);
                f9 = (float)Math.sin(f11) * 1.7320508f;
                f8 = Paints.q((f10 + f10) * f13 - f20);
                f7 = Paints.q((-f9 - f10) * f13 - f20);
                f6 = f24 + (2.0f * f28 + f31 * f8) * f8;
                f5 = f23 + (2.0f * f29 + f32 * f8) * f8;
                f4 = f22 + (2.0f * f30 + f33 * f8) * f8;
                float f35 = f24 + (2.0f * f28 + f31 * f7) * f7;
                float f36 = f23 + (2.0f * f29 + f32 * f7) * f7;
                float f37 = f22 + (2.0f * f30 + f33 * f7) * f7;
                f21 = f6 * f6 + f5 * f5 + f4 * f4 <= f35 * f35 + f36 * f36 + f37 * f37 ? f8 : f7;
            }
        }
        f24 = f25 + (2.0f * f28 + f31 * f21) * f21;
        f23 = f26 + (2.0f * f29 + f32 * f21) * f21;
        f22 = f27 + (2.0f * f30 + f33 * f21) * f21;
        f20 = f - f24;
        f19 = f2 - f23;
        f18 = f3 - f22;
        f16 = 1.0f - f21;
        f15 = f16 * f16 * fArray[n + 9] + 2.0f * f16 * f21 * fArray[n + 10] + f21 * f21 * fArray[n + 11];
        f17 = f20 * f20 + f19 * f19 + f18 * f18;
        if (this.flatMode == 0) {
            return (float)Math.sqrt(f17) - Math.max(f15, this.minHalf);
        }
        f15 = Math.max(f15, this.minHalf * this.ratio);
        f14 = 2.0f * (f28 + f31 * f21);
        f13 = 2.0f * (f29 + f32 * f21);
        f12 = 2.0f * (f30 + f33 * f21);
        f11 = (float)Math.sqrt(f14 * f14 + f13 * f13 + f12 * f12);
        if (f11 > 1.0E-6f) {
            f14 /= f11;
            f13 /= f11;
            f12 /= f11;
        }
        if (this.flatMode == 1) {
            f10 = this.fx;
            f9 = this.fy;
            f8 = this.fz;
        } else {
            f10 = f24 - this.fx;
            f9 = f23 - this.fy;
            f8 = f22 - this.fz;
        }
        f7 = f10 * f14 + f9 * f13 + f8 * f12;
        f6 = (float)Math.sqrt((f10 -= f7 * f14) * f10 + (f9 -= f7 * f13) * f9 + (f8 -= f7 * f12) * f8);
        if (f6 < 1.0E-6f) {
            return (float)Math.sqrt(f17) - f15;
        }
        f5 = (f20 * f10 + f19 * f9 + f18 * f8) / f6;
        f4 = Math.max(0.0f, f17 - f5 * f5);
        return ((float)Math.sqrt(f4 + this.ratio * this.ratio * f5 * f5) - f15) / this.ratio;
    }
}
