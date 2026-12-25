package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Child8
extends Paint {
    private final Paint child;
    private final float k;
    private final float ik;
    private final float cx;
    private final float cy;
    private final float cz;

    Child8(Paint paint, float f, float f2, float f3, float f4) {
        this.child = paint;
        this.k = f;
        this.ik = 1.0f / f;
        this.cx = f2;
        this.cy = f3;
        this.cz = f4;
        if (!paint.M()) return;
        this.c((paint.minX - f2) * f + f2, (paint.minY - f3) * f + f3, (paint.minZ - f4) * f + f4, (paint.maxX - f2) * f + f2, (paint.maxY - f3) * f + f3, (paint.maxZ - f4) * f + f4);
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = (f - this.cx) * this.ik + this.cx;
        float f8 = (f4 - this.cx) * this.ik + this.cx;
        float f9 = (f2 - this.cy) * this.ik + this.cy;
        float f10 = (f5 - this.cy) * this.ik + this.cy;
        float f11 = (f3 - this.cz) * this.ik + this.cz;
        float f12 = (f6 - this.cz) * this.ik + this.cz;
        Paint paint = this.child.N(Math.min(f7, f8), Math.min(f9, f10), Math.min(f11, f12), Math.max(f7, f8), Math.max(f9, f10), Math.max(f11, f12));
        return paint == this.child ? this : new Child8(paint, this.k, this.cx, this.cy, this.cz);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint paint = this.child.h(unaryOperator);
        return (Paint)unaryOperator.apply(paint == this.child ? this : new Child8(paint, this.k, this.cx, this.cy, this.cz).t(this));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return this.child.Q((f - this.cx) * this.ik + this.cx, (f2 - this.cy) * this.ik + this.cy, (f3 - this.cz) * this.ik + this.cz) * this.k;
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        return this.child.I((f - this.cx) * this.ik + this.cx, (f2 - this.cy) * this.ik + this.cy, (f3 - this.cz) * this.ik + this.cz, occlusionWeight) * this.k;
    }
}
