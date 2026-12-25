package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Round
extends Paint {
    private final float ax;
    private final float ay;
    private final float az;
    private final float bax;
    private final float bay;
    private final float baz;
    private final float baba;
    private final float r;
    private final float round;

    Round(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        float f9 = f4 - f;
        float f10 = f5 - f2;
        float f11 = f6 - f3;
        float f12 = Paints.f(f9, f10, f11);
        float f13 = Math.max(0.0f, Math.min(f8, Math.min(f7, f12 * 0.5f)));
        float f14 = f12 > 1.0E-6f ? f9 / f12 : 0.0f;
        float f15 = f12 > 1.0E-6f ? f10 / f12 : 1.0f;
        float f16 = f12 > 1.0E-6f ? f11 / f12 : 0.0f;
        this.ax = f + f14 * f13;
        this.ay = f2 + f15 * f13;
        this.az = f3 + f16 * f13;
        this.bax = f4 - f14 * f13 - this.ax;
        this.bay = f5 - f15 * f13 - this.ay;
        this.baz = f6 - f16 * f13 - this.az;
        this.baba = Math.max(1.0E-8f, this.bax * this.bax + this.bay * this.bay + this.baz * this.baz);
        this.r = f7 - f13;
        this.round = f13;
        float f17 = f7 * (float)Math.sqrt(Math.max(0.0f, 1.0f - f14 * f14));
        float f18 = f7 * (float)Math.sqrt(Math.max(0.0f, 1.0f - f15 * f15));
        float f19 = f7 * (float)Math.sqrt(Math.max(0.0f, 1.0f - f16 * f16));
        this.c(Math.min(f, f4) - f17, Math.min(f2, f5) - f18, Math.min(f3, f6) - f19, Math.max(f, f4) + f17, Math.max(f2, f5) + f18, Math.max(f3, f6) + f19);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = f - this.ax;
        float f5 = f2 - this.ay;
        float f6 = f3 - this.az;
        float f7 = f4 * this.bax + f5 * this.bay + f6 * this.baz;
        float f8 = Paints.f(f4 * this.baba - this.bax * f7, f5 * this.baba - this.bay * f7, f6 * this.baba - this.baz * f7) - this.r * this.baba;
        float f9 = Math.abs(f7 - this.baba * 0.5f) - this.baba * 0.5f;
        float f10 = f8 * f8;
        float f11 = f9 * f9 * this.baba;
        float f12 = Math.max(f8, f9) < 0.0f ? -Math.min(f10, f11) : (f8 > 0.0f ? f10 : 0.0f) + (f9 > 0.0f ? f11 : 0.0f);
        return Math.signum(f12) * (float)Math.sqrt(Math.abs(f12)) / this.baba - this.round;
    }
}
