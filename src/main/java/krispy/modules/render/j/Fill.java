package krispy.modules.render.j;

import krispy.modules.render.j.ARGB;
import krispy.modules.render.j.Amount;
import krispy.modules.render.j.Amount2;
import krispy.modules.render.j.Amount3;
import krispy.modules.render.j.Base;
import krispy.modules.render.j.Field3;
import krispy.modules.render.j.From2;
import krispy.modules.render.j.Occlusion;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Radius;
import krispy.modules.render.j.Spacing;
import krispy.modules.render.j.ArgbFn;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public abstract class Fill {
    static final Fill DEFAULT = Fill.Z(-4934476);

    public abstract void B(float var1, float var2, float var3, OcclusionWeight var4);

    public static Fill Z(int n) {
        return new ARGB(n);
    }

    public static Fill S(int n, float f, float f2, float f3, int n2, float f4, float f5, float f6) {
        return new From2(n, f, f2, f3, n2, f4, f5, f6);
    }

    public static Fill V(int n, float f, int n2, float f2) {
        return new From2(n, 0.0f, f, 0.0f, n2, 0.0f, f2, 0.0f);
    }

    public static Fill X(int n, float f, float f2, float f3, float f4, int n2) {
        return new Radius(n, f, f2, f3, f4, n2);
    }

    public static Fill W(int n, int n2, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return new Spacing(n, n2, f, f2, f3, f4, f5, f6, f7);
    }

    public static Fill s(ArgbFn df2) {
        return new Field3(df2);
    }

    public Fill k(int n, float f, float f2) {
        return new Amount2(this, n, f, f2);
    }

    public Fill h(float f, float f2) {
        return new Amount3(this, f, f2);
    }

    public Fill n(int n, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new Base(this, n, f, f2, f3, f4, f5, f6, f7, f8);
    }

    public Fill l() {
        return this.j(1.0f);
    }

    public Fill j(float f) {
        return new Amount(this, f);
    }

    public Fill K(float f) {
        return new Occlusion(this, Math.max(0.0f, Math.min(1.0f, f)), Float.NaN);
    }

    public Fill T(float f) {
        return new Occlusion(this, Float.NaN, Math.max(0.0f, Math.min(1.0f, f)));
    }

    static float d(float f, float f2, float f3) {
        float f4 = (f3 - f) / (f2 - f);
        if (f4 < 0.0f) {
            return 0.0f;
        }
        float f5 = Math.min(f4, 1.0f);
        f4 = f5;
        return f4 * f4 * (3.0f - 2.0f * f4);
    }
}
