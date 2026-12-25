package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Mat3;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Child5
extends Paint {
    private final Paint child;
    private final Mat3 inv;
    private final float cx;
    private final float cy;
    private final float cz;

    Child5(Paint paint, Mat3 p, float f, float f2, float f3) {
        this.child = paint;
        this.inv = p.j();
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        if (!paint.M()) return;
        float f4 = 100000.0f;
        float f5 = 100000.0f;
        float f6 = 100000.0f;
        float f7 = -100000.0f;
        float f8 = -100000.0f;
        float f9 = -100000.0f;
        for (int i = 0; i < 8; ++i) {
            float f10 = ((i & 1) == 0 ? paint.minX : paint.maxX) - f;
            float f11 = ((i & 2) == 0 ? paint.minY : paint.maxY) - f2;
            float f12 = ((i & 4) == 0 ? paint.minZ : paint.maxZ) - f3;
            float f13 = p.I(f10, f11, f12) + f;
            float f14 = p.p(f10, f11, f12) + f2;
            float f15 = p.o(f10, f11, f12) + f3;
            f4 = Math.min(f4, f13);
            f5 = Math.min(f5, f14);
            f6 = Math.min(f6, f15);
            f7 = Math.max(f7, f13);
            f8 = Math.max(f8, f14);
            f9 = Math.max(f9, f15);
        }
        this.c(f4, f5, f6, f7, f8, f9);
    }

    @Override
    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = 100000.0f;
        float f8 = 100000.0f;
        float f9 = 100000.0f;
        float f10 = -100000.0f;
        float f11 = -100000.0f;
        float f12 = -100000.0f;
        for (int i = 0; i < 8; ++i) {
            float f13 = ((i & 1) == 0 ? f : f4) - this.cx;
            float f14 = ((i & 2) == 0 ? f2 : f5) - this.cy;
            float f15 = ((i & 4) == 0 ? f3 : f6) - this.cz;
            float f16 = this.inv.I(f13, f14, f15) + this.cx;
            float f17 = this.inv.p(f13, f14, f15) + this.cy;
            float f18 = this.inv.o(f13, f14, f15) + this.cz;
            f7 = Math.min(f7, f16);
            f8 = Math.min(f8, f17);
            f9 = Math.min(f9, f18);
            f10 = Math.max(f10, f16);
            f11 = Math.max(f11, f17);
            f12 = Math.max(f12, f18);
        }
        Paint paint = this.child.N(f7, f8, f9, f10, f11, f12);
        return paint == this.child ? this : new Child5(paint, this.inv.j(), this.cx, this.cy, this.cz);
    }

    @Override
    Paint h(UnaryOperator<Paint> unaryOperator) {
        Paint paint = this.child.h(unaryOperator);
        return (Paint)unaryOperator.apply(paint == this.child ? this : new Child5(paint, this.inv.j(), this.cx, this.cy, this.cz).t(this));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = f - this.cx;
        float f5 = f2 - this.cy;
        float f6 = f3 - this.cz;
        return this.child.Q(this.inv.I(f4, f5, f6) + this.cx, this.inv.p(f4, f5, f6) + this.cy, this.inv.o(f4, f5, f6) + this.cz);
    }

    @Override
    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = f - this.cx;
        float f5 = f2 - this.cy;
        float f6 = f3 - this.cz;
        return this.child.I(this.inv.I(f4, f5, f6) + this.cx, this.inv.p(f4, f5, f6) + this.cy, this.inv.o(f4, f5, f6) + this.cz, occlusionWeight);
    }
}
