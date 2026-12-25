package krispy.modules.render.j;

import krispy.modules.render.j.DecalSizeMust;
import krispy.modules.render.j.Height2;
import krispy.modules.render.j.Mika;
import krispy.modules.render.j.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class CurvePath {
    private final float[] xs;
    private final float[] ys;
    private final float[] zs;
    private final float[] len;
    private final int n;

    CurvePath(float[] fArray) {
        int n = fArray.length / 4 - 2;
        int n2 = 12;
        this.n = n * n2 + 1;
        this.xs = new float[this.n];
        this.ys = new float[this.n];
        this.zs = new float[this.n];
        this.len = new float[this.n];
        int n3 = 0;
        for (int i = 1; i <= n; ++i) {
            int n4 = (i - 1) * 4;
            int n5 = i * 4;
            int n6 = (i + 1) * 4;
            float f = i == 1 ? fArray[0] : (fArray[n4] + fArray[n5]) * 0.5f;
            float f2 = i == 1 ? fArray[1] : (fArray[n4 + 1] + fArray[n5 + 1]) * 0.5f;
            float f3 = i == 1 ? fArray[2] : (fArray[n4 + 2] + fArray[n5 + 2]) * 0.5f;
            float f4 = i == n ? fArray[n6] : (fArray[n5] + fArray[n6]) * 0.5f;
            float f5 = i == n ? fArray[n6 + 1] : (fArray[n5 + 1] + fArray[n6 + 1]) * 0.5f;
            float f6 = i == n ? fArray[n6 + 2] : (fArray[n5 + 2] + fArray[n6 + 2]) * 0.5f;
            for (int j = 0; j < n2 || i == n && j == n2; ++j) {
                float f7 = (float)j / (float)n2;
                float f8 = 1.0f - f7;
                this.xs[n3] = f8 * f8 * f + 2.0f * f8 * f7 * fArray[n5] + f7 * f7 * f4;
                this.ys[n3] = f8 * f8 * f2 + 2.0f * f8 * f7 * fArray[n5 + 1] + f7 * f7 * f5;
                this.zs[n3] = f8 * f8 * f3 + 2.0f * f8 * f7 * fArray[n5 + 2] + f7 * f7 * f6;
                if (n3 > 0) {
                    float f9 = this.xs[n3] - this.xs[n3 - 1];
                    float f10 = this.ys[n3] - this.ys[n3 - 1];
                    float f11 = this.zs[n3] - this.zs[n3 - 1];
                    this.len[n3] = this.len[n3 - 1] + (float)Math.sqrt(f9 * f9 + f10 * f10 + f11 * f11);
                }
                ++n3;
            }
        }
    }

    float J(float f, float f2, float f3) {
        int n = 0;
        float f4 = Float.MAX_VALUE;
        for (int i = 0; i < this.n; ++i) {
            float f5 = f - this.xs[i];
            float f6 = f2 - this.ys[i];
            float f7 = f3 - this.zs[i];
            float f8 = f5 * f5 + f6 * f6 + f7 * f7;
            if (!(f8 < f4)) continue;
            f4 = f8;
            n = i;
        }
        return this.len[n] / this.len[this.n - 1];
    }

    int A(float f, float f2, float f3) {
        float f4 = this.J(f, f2, f3);
        return Colors.S(Colors.S(-3647457, -681403, Mika.k(0.04f, 0.22f, f4)), -3618, Mika.k(0.72f, 0.8f, f4));
    }

    DecalSizeMust W(Height2 height2, float f) {
        int n;
        float f2 = f * this.len[this.n - 1];
        for (n = 1; n < this.n - 2 && this.len[n] < f2; ++n) {
        }
        float f3 = this.xs[n + 1] - this.xs[n - 1];
        float f4 = this.ys[n + 1] - this.ys[n - 1];
        float f5 = this.zs[n + 1] - this.zs[n - 1];
        return DecalSizeMust.f(height2, this.xs[n], this.ys[n], this.zs[n], f3, f4, f5, this.xs[n] - 1.8f, this.ys[n] - 17.6f, this.zs[n] + 3.3f, 140.0f, 0.9f).H(0.3f, 1.6f);
    }
}
