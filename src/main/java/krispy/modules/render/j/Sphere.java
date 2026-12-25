package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Sphere
extends Paint {
    private final float ax;
    private final float ay;
    private final float az;
    private final float bax;
    private final float bay;
    private final float baz;
    private final float ra;
    private final float rb;
    private final float l2;
    private final float rr;
    private final float a2;
    private final float il2;
    private final boolean sphere;
    private final float sx;
    private final float sy;
    private final float sz;
    private final float sr;

    Sphere(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        this.ax = f;
        this.ay = f2;
        this.az = f3;
        this.ra = f4;
        this.rb = f8;
        this.bax = f5 - f;
        this.bay = f6 - f2;
        this.baz = f7 - f3;
        this.l2 = this.bax * this.bax + this.bay * this.bay + this.baz * this.baz;
        this.rr = f4 - f8;
        this.a2 = this.l2 - this.rr * this.rr;
        this.il2 = this.l2 > 1.0E-12f ? 1.0f / this.l2 : 0.0f;
        this.sphere = this.a2 <= 1.0E-6f;
        boolean bl = f4 >= f8;
        this.sx = bl ? f : f5;
        this.sy = bl ? f2 : f6;
        this.sz = bl ? f3 : f7;
        this.sr = Math.max(f4, f8);
        this.c(Math.min(f - f4, f5 - f8), Math.min(f2 - f4, f6 - f8), Math.min(f3 - f4, f7 - f8), Math.max(f + f4, f5 + f8), Math.max(f2 + f4, f6 + f8), Math.max(f3 + f4, f7 + f8));
    }

    @Override
    public float Q(float f, float f2, float f3) {
        if (this.sphere) {
            return Paints.f(f - this.sx, f2 - this.sy, f3 - this.sz) - this.sr;
        }
        float f4 = f - this.ax;
        float f5 = f2 - this.ay;
        float f6 = f3 - this.az;
        float f7 = f4 * this.bax + f5 * this.bay + f6 * this.baz;
        float f8 = f7 - this.l2;
        float f9 = f4 * this.l2 - this.bax * f7;
        float f10 = f5 * this.l2 - this.bay * f7;
        float f11 = f6 * this.l2 - this.baz * f7;
        float f12 = f9 * f9 + f10 * f10 + f11 * f11;
        float f13 = f7 * f7 * this.l2;
        float f14 = f8 * f8 * this.l2;
        float f15 = Math.signum(this.rr) * this.rr * this.rr * f12;
        if (!(Math.signum(f8) * this.a2 * f14 > f15)) return Math.signum(f7) * this.a2 * f13 < f15 ? (float)Math.sqrt(f12 + f13) * this.il2 - this.ra : ((float)Math.sqrt(f12 * this.a2 * this.il2) + f7 * this.rr) * this.il2 - this.ra;
        return (float)Math.sqrt(f12 + f14) * this.il2 - this.rb;
    }
}
