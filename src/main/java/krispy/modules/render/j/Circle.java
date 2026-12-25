package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Circle
extends MinX {
    private final float ax;
    private final float ay;
    private final float bax;
    private final float bay;
    private final float ra;
    private final float rb;
    private final float l2;
    private final float rr;
    private final float a2;
    private final float il2;
    private final boolean circle;
    private final float sx;
    private final float sy;
    private final float sr;

    Circle(float f, float f2, float f3, float f4, float f5, float f6) {
        this.ax = f;
        this.ay = f2;
        this.ra = f3;
        this.rb = f6;
        this.bax = f4 - f;
        this.bay = f5 - f2;
        this.l2 = this.bax * this.bax + this.bay * this.bay;
        this.rr = f3 - f6;
        this.a2 = this.l2 - this.rr * this.rr;
        this.il2 = this.l2 > 1.0E-12f ? 1.0f / this.l2 : 0.0f;
        this.circle = this.a2 <= 1.0E-6f;
        boolean bl = f3 >= f6;
        this.sx = bl ? f : f4;
        this.sy = bl ? f2 : f5;
        this.sr = Math.max(f3, f6);
        this.L(Math.min(f - f3, f4 - f6), Math.min(f2 - f3, f5 - f6), Math.max(f + f3, f4 + f6), Math.max(f2 + f3, f5 + f6));
    }

    @Override
    public float d(float f, float f2) {
        if (this.circle) {
            float f3 = f - this.sx;
            float f4 = f2 - this.sy;
            return (float)Math.sqrt(f3 * f3 + f4 * f4) - this.sr;
        }
        float f5 = f - this.ax;
        float f6 = f2 - this.ay;
        float f7 = f5 * this.bax + f6 * this.bay;
        float f8 = f7 - this.l2;
        float f9 = f5 * this.l2 - this.bax * f7;
        float f10 = f6 * this.l2 - this.bay * f7;
        float f11 = f9 * f9 + f10 * f10;
        float f12 = f7 * f7 * this.l2;
        float f13 = f8 * f8 * this.l2;
        float f14 = Math.signum(this.rr) * this.rr * this.rr * f11;
        if (!(Math.signum(f8) * this.a2 * f13 > f14)) return Math.signum(f7) * this.a2 * f12 < f14 ? (float)Math.sqrt(f11 + f12) * this.il2 - this.ra : ((float)Math.sqrt(f11 * this.a2 * this.il2) + f7 * this.rr) * this.il2 - this.ra;
        return (float)Math.sqrt(f11 + f13) * this.il2 - this.rb;
    }
}
