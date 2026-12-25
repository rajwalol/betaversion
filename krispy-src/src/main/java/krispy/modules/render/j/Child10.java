package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Child10
extends Paint {
    private final Paint child;
    private final float half;

    Child10(Paint paint, float f) {
        this.child = paint;
        this.half = Math.abs(f) * 0.5f;
        this.i(paint, this.half);
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        Paint paint = this.child.N(f, f2, f3, f4, f5, f6);
        return paint == this.child ? this : new Child10(paint, this.half * 2.0f);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint paint = this.child.h(unaryOperator);
        return (Paint)unaryOperator.apply(paint == this.child ? this : new Child10(paint, this.half * 2.0f).t(this));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return Math.abs(this.child.Q(f, f2, f3)) - this.half;
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        return Math.abs(this.child.I(f, f2, f3, occlusionWeight)) - this.half;
    }
}
