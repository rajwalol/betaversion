package krispy.modules.render.j;

import krispy.modules.render.j.GradientNeedsLeast;
import krispy.modules.render.j.Height2;
import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Canvas {
    private final Height2 canvas;
    private final float k;
    private final float ox;
    private final float oy;

    Canvas(Height2 height2, float f, float f2, float f3) {
        this.canvas = height2;
        this.k = f;
        this.ox = f2;
        this.oy = f3;
    }

    private MinX f(MinX minX) {
        float f = this.k / (this.k - 1.0f);
        return minX.U(this.k, this.ox * f, this.oy * f);
    }

    void k(MinX minX, int n) {
        this.canvas.H(this.f(minX), n);
    }

    void P(MinX minX, int n, float f) {
        this.canvas.a(this.f(minX), n, f * this.k);
    }

    void Q(MinX minX, GradientNeedsLeast gradientNeedsLeast) {
        this.canvas.h(this.f(minX), (arg_0, arg_1) -> this.lmbd$fill$0(gradientNeedsLeast, arg_0, arg_1));
    }

    private int lmbd$fill$0(GradientNeedsLeast gradientNeedsLeast, float f, float f2) {
        return gradientNeedsLeast.argb(f / this.k + this.ox, f2 / this.k + this.oy);
    }
}
