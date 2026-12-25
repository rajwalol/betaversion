package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Cutter
extends Paint {
    private final Paint base;
    private final Paint cutter;
    private final float k;

    Cutter(float f, Paint paint, Paint paint2) {
        this.k = Math.max(0.0f, f);
        this.base = paint;
        this.cutter = paint2;
        this.i(paint, this.k * 0.3f);
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        Paint paint = this.base.N(f, f2, f3, f4, f5, f6);
        Paint paint2 = this.cutter.N(f, f2, f3, f4, f5, f6);
        return paint == this.base && paint2 == this.cutter ? this : new Cutter(this.k, paint, paint2);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint paint = this.base.h(unaryOperator);
        Paint paint2 = this.cutter.h(unaryOperator);
        return (Paint)unaryOperator.apply(paint == this.base && paint2 == this.cutter ? this : new Cutter(this.k, paint, paint2).t(this));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = this.base.Q(f, f2, f3);
        if (Paints.l(this.cutter, f, f2, f3) >= this.k - f4) {
            return f4;
        }
        float f5 = this.cutter.Q(f, f2, f3);
        if (this.k <= 0.0f) {
            return Math.max(f4, -f5);
        }
        float f6 = Paints.q(0.5f - 0.5f * (f4 + f5) / this.k);
        return f4 + (-f5 - f4) * f6 + this.k * f6 * (1.0f - f6);
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = this.base.I(f, f2, f3, occlusionWeight);
        if (Paints.l(this.cutter, f, f2, f3) >= this.k - f4) {
            return f4;
        }
        if (this.cutter.paint == null) {
            float f5 = this.cutter.Q(f, f2, f3);
            if (this.k <= 0.0f) {
                return Math.max(f4, -f5);
            }
            float f6 = Paints.q(0.5f - 0.5f * (f4 + f5) / this.k);
            return f4 + (-f5 - f4) * f6 + this.k * f6 * (1.0f - f6);
        }
        OcclusionWeight occlusionWeight2 = new OcclusionWeight();
        float f7 = this.cutter.I(f, f2, f3, occlusionWeight2);
        if (this.k <= 0.0f) {
            if (!(-f7 > f4)) return f4;
            occlusionWeight.W(occlusionWeight2);
            return -f7;
        }
        float f8 = Paints.q(0.5f - 0.5f * (f4 + f7) / this.k);
        occlusionWeight.l(occlusionWeight2, f8);
        return f4 + (-f7 - f4) * f8 + this.k * f8 * (1.0f - f8);
    }
}
