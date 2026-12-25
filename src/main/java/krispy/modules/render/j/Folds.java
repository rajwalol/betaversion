package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import krispy.modules.render.j.Luna;
import krispy.modules.render.j.Colors;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Folds {
    private static final int STEPS = 48;
    private final float yTop;
    private final float yBot;
    private final float rTop;
    private final float rBot;
    private final float folds;
    private final float amp;
    private final float half;
    private final float a0Top;
    private final float a0Bot;
    private final float a1Top;
    private final float a1Bot;
    private final float[] shape = new float[98];

    Folds(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12) {
        this.yTop = f;
        this.yBot = f2;
        this.rTop = f3;
        this.rBot = f4;
        this.folds = f6;
        this.amp = f7;
        this.half = f8 * 0.5f;
        this.a0Top = f9;
        this.a0Bot = f10;
        this.a1Top = f11;
        this.a1Bot = f12;
        for (int i = 0; i <= 48; ++i) {
            float f13 = Math.min((float)i / 48.0f, 0.999f);
            this.shape[i * 2] = 1.0f - (float)Math.pow(1.0f - f13, f5);
            this.shape[i * 2 + 1] = f5 * (float)Math.pow(1.0f - f13, f5 - 1.0f);
        }
    }

    private float r(float f) {
        return Luna.M((this.yTop - f) / (this.yTop - this.yBot));
    }

    private float D(int n, float f) {
        float f2 = f * 48.0f;
        int n2 = Math.min((int)f2, 47);
        float f3 = this.shape[n2 * 2 + n];
        return f3 + (this.shape[n2 * 2 + 2 + n] - f3) * (f2 - (float)n2);
    }

    float C(float f, float f2, float f3) {
        float f4 = this.r(f2);
        return this.rTop + (this.rBot - this.rTop) * this.D(0, f4) + this.amp * f4 * (float)Math.cos((double)this.folds * Math.atan2(f, f3));
    }

    float X(float f, float f2, float f3) {
        double d;
        float f4;
        float f5 = this.r(f2);
        float f6 = this.yTop - this.yBot;
        float f7 = (float)Math.sqrt(f * f + f3 * f3);
        float f8 = Math.abs(f7 - (f4 = this.rTop + (this.rBot - this.rTop) * this.D(0, f5))) - this.half - this.amp;
        if (f8 > 0.6f) {
            return Math.max(f8 * 0.7f, Math.max(f2 - this.yTop, this.yBot - f2));
        }
        double d2 = Math.atan2(f, f3);
        float f9 = (float)Math.cos((double)this.folds * d2);
        float f10 = (float)Math.sin((double)this.folds * d2);
        float f11 = f4 + this.amp * f5 * f9;
        float f12 = ((this.rBot - this.rTop) * this.D(1, f5) + this.amp * f9) / f6;
        float f13 = this.amp * f5 * this.folds * f10 / Math.max(f7, 0.5f);
        float f14 = (Math.abs(f7 - f11) - this.half) / (float)Math.sqrt(1.0f + f12 * f12 + f13 * f13);
        f14 = Math.max(f14, Math.max(f2 - this.yTop, this.yBot - f2));
        double d3 = Math.toRadians(this.a0Top + (this.a0Bot - this.a0Top) * f5);
        double d4 = Math.toRadians(this.a1Top + (this.a1Bot - this.a1Top) * f5);
        for (d = d2 - (d3 + d4) * 0.5; d > Math.PI; d -= Math.PI * 2) {
        }
        while (d < -Math.PI) {
            d += Math.PI * 2;
        }
        return Math.max(f14, (float)(Math.abs(d) - (d4 - d3) * 0.5) * f7);
    }

    Paint b(int n, int n2) {
        float f = Math.max(this.rTop, this.rBot) + this.amp + this.half + 0.2f;
        float f2 = Math.min(this.a0Top, this.a0Bot);
        float f3 = Math.max(this.a1Top, this.a1Bot);
        float f4 = 0.0f;
        float f5 = 0.0f;
        float f6 = 0.0f;
        float f7 = 0.0f;
        for (int i = 0; i <= 64; ++i) {
            double d = Math.toRadians(f2 + (f3 - f2) * (float)i / 64.0f);
            f4 = Math.min(f4, (float)Math.sin(d) * f);
            f5 = Math.max(f5, (float)Math.sin(d) * f);
            f6 = Math.min(f6, (float)Math.cos(d) * f);
            f7 = Math.max(f7, (float)Math.cos(d) * f);
        }
        Paint paint = Paints.A(this::X, f4 - 0.3f, this.yBot - 0.2f, f6 - 0.3f, f5 + 0.3f, this.yTop + 0.2f, f7 + 0.3f);
        return paint.l(Fill.s((arg_0, arg_1, arg_2) -> this.lmbd$shape$0(n2, n, arg_0, arg_1, arg_2)));
    }

    private int lmbd$shape$0(int n, int n2, float f, float f2, float f3) {
        float f4 = (float)Math.sqrt(f * f + f3 * f3);
        return f4 < this.C(f, f2, f3) ? n : Colors.S(Colors.p(n2, 0.8f), n2, Luna.M((f2 - this.yBot) / (this.yTop - this.yBot) * 1.6f));
    }
}
