package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Rmin2
extends Paint {
    private final float cx;
    private final float cy;
    private final float cz;
    private final float ix;
    private final float iy;
    private final float iz;
    private final float iix;
    private final float iiy;
    private final float iiz;
    private final float rmin;

    Rmin2(float f, float f2, float f3, float f4, float f5, float f6) {
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        this.ix = 1.0f / f4;
        this.iy = 1.0f / f5;
        this.iz = 1.0f / f6;
        this.iix = this.ix * this.ix;
        this.iiy = this.iy * this.iy;
        this.iiz = this.iz * this.iz;
        this.rmin = Math.min(f4, Math.min(f5, f6));
        this.c(f - f4, f2 - f5, f3 - f6, f + f4, f2 + f5, f3 + f6);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = f - this.cx;
        float f5 = f2 - this.cy;
        float f6 = f3 - this.cz;
        float f7 = Paints.f(f4 * this.ix, f5 * this.iy, f6 * this.iz);
        float f8 = Paints.f(f4 * this.iix, f5 * this.iiy, f6 * this.iiz);
        return f8 < 1.0E-9f ? -this.rmin : f7 * (f7 - 1.0f) / f8;
    }
}
