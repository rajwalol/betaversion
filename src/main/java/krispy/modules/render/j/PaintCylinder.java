package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class PaintCylinder
extends Paint {
    private final Paint a;
    private final Paint b;
    private final float k;

    PaintCylinder(float f, Paint paint, Paint paint2) {
        this.k = Math.max(0.0f, f);
        this.a = paint;
        this.b = paint2;
        if (paint.M() && paint2.M()) {
            this.c(Math.max(paint.minX, paint2.minX), Math.max(paint.minY, paint2.minY), Math.max(paint.minZ, paint2.minZ), Math.min(paint.maxX, paint2.maxX), Math.min(paint.maxY, paint2.maxY), Math.min(paint.maxZ, paint2.maxZ));
            return;
        } else if (paint.M()) {
            this.i(paint, 0.0f);
            return;
        } else {
            if (!paint2.M()) return;
            this.i(paint2, 0.0f);
        }
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        Paint paint = this.a.N(f, f2, f3, f4, f5, f6);
        Paint paint2 = this.b.N(f, f2, f3, f4, f5, f6);
        return paint == this.a && paint2 == this.b ? this : new PaintCylinder(this.k, paint, paint2);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint paint = this.a.h(unaryOperator);
        Paint paint2 = this.b.h(unaryOperator);
        return (Paint)unaryOperator.apply(paint == this.a && paint2 == this.b ? this : new PaintCylinder(this.k, paint, paint2).t(this));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = this.a.Q(f, f2, f3);
        float f5 = this.b.Q(f, f2, f3);
        if (this.k <= 0.0f) {
            return Math.max(f4, f5);
        }
        float f6 = Paints.q(0.5f - 0.5f * (f5 - f4) / this.k);
        return f5 + (f4 - f5) * f6 + this.k * f6 * (1.0f - f6);
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = this.a.I(f, f2, f3, occlusionWeight);
        if (this.b.paint == null) {
            float f5 = this.b.Q(f, f2, f3);
            if (this.k <= 0.0f) {
                return Math.max(f4, f5);
            }
            float f6 = Paints.q(0.5f - 0.5f * (f5 - f4) / this.k);
            return f5 + (f4 - f5) * f6 + this.k * f6 * (1.0f - f6);
        }
        OcclusionWeight occlusionWeight2 = new OcclusionWeight();
        float f7 = this.b.I(f, f2, f3, occlusionWeight2);
        if (this.k <= 0.0f) {
            if (!(f7 > f4)) return f4;
            occlusionWeight.W(occlusionWeight2);
            return f7;
        }
        float f8 = Paints.q(0.5f - 0.5f * (f7 - f4) / this.k);
        occlusionWeight.l(occlusionWeight2, 1.0f - f8);
        return f7 + (f4 - f7) * f8 + this.k * f8 * (1.0f - f8);
    }
}
