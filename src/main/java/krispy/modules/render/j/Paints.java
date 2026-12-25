package krispy.modules.render.j;

import krispy.modules.render.j.Cutter;
import krispy.modules.render.j.Depth;
import krispy.modules.render.j.Field2;
import krispy.modules.render.j.FlatMode;
import krispy.modules.render.j.Kids2;
import krispy.modules.render.j.DistanceProvider;
import krispy.modules.render.j.Major;
import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Paint;
import krispy.modules.render.j.Profile;
import krispy.modules.render.j.Profile2;
import krispy.modules.render.j.Rmin2;
import krispy.modules.render.j.Round;
import krispy.modules.render.j.Sphere;
import krispy.modules.render.j.PaintBox;
import krispy.modules.render.j.PaintSphere;
import krispy.modules.render.j.PaintCylinder;
import krispy.modules.render.j.PaintRound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Paints {
    public static final ThreadLocal<Depth> SCRATCH = ThreadLocal.withInitial(() -> new Depth());

    private Paints() {
    }

    public static Paint e(float f, float f2, float f3, float f4) {
        return new PaintBox(f, f2, f3, f4);
    }

    public static Paint P(float f, float f2, float f3, float f4, float f5, float f6) {
        return new Rmin2(f, f2, f3, f4, f5, f6);
    }

    public static Paint h(float f, float f2, float f3, float f4, float f5, float f6) {
        return new PaintRound(f, f2, f3, f4, f5, f6, 0.0f);
    }

    public static Paint k(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return new PaintRound(f, f2, f3, f4, f5, f6, f7);
    }

    public static Paint b(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return new Sphere(f, f2, f3, f7, f4, f5, f6, f7);
    }

    public static Paint Q(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new Sphere(f, f2, f3, f4, f5, f6, f7, f8);
    }

    public static Paint Z(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new Round(f, f2, f3, f4, f5, f6, f7, f8);
    }

    public static Paint p(float f, float f2, float f3, float f4, float f5) {
        return new Major(f, f2, f3, f4, f5);
    }

    public static Paint E(float f, float f2, float f3, float f4, float f5, float f6) {
        return new PaintSphere(f, f2, f3, f4, f5, f6);
    }

    public static Paint d(float f) {
        return new PaintSphere(0.0f, f, 0.0f, 0.0f, 1.0f, 0.0f);
    }

    public static Paint I(float f) {
        return new PaintSphere(0.0f, f, 0.0f, 0.0f, -1.0f, 0.0f);
    }

    public static FlatMode n(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
        return FlatMode.H(new float[]{f, f2, f3, f10, f4, f5, f6, (f10 + f11) * 0.5f, f7, f8, f9, f11}, true);
    }

    public static FlatMode X(float f, float f2, float ... fArray) {
        return FlatMode.e(f, f2, fArray);
    }

    public static FlatMode u(float ... fArray) {
        return FlatMode.H(fArray, false);
    }

    public static Paint D(MinX minX, float f, float f2) {
        return new Profile2(minX, f, f2);
    }

    public static Paint m(MinX minX) {
        return new Profile(minX);
    }

    public static Paint A(DistanceProvider m0, float f, float f2, float f3, float f4, float f5, float f6) {
        return new Field2(m0, f, f2, f3, f4, f5, f6);
    }

    public static Paint j(Paint ... paintArray) {
        return paintArray.length == 1 ? paintArray[0] : new Kids2(0.0f, paintArray);
    }

    public static Paint O(float f, Paint ... paintArray) {
        return paintArray.length == 1 ? paintArray[0] : new Kids2(f, paintArray);
    }

    public static Paint V(Paint paint, Paint paint2) {
        return new Cutter(0.0f, paint, paint2);
    }

    public static Paint N(float f, Paint paint, Paint paint2) {
        return new Cutter(f, paint, paint2);
    }

    public static Paint T(Paint paint, Paint paint2) {
        return new PaintCylinder(0.0f, paint, paint2);
    }

    public static Paint R(float f, Paint paint, Paint paint2) {
        return new PaintCylinder(f, paint, paint2);
    }

    static float q(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        float f2 = Math.min(f, 1.0f);
        return f2;
    }

    static float f(float f, float f2, float f3) {
        return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
    }

    static float l(Paint paint, float f, float f2, float f3) {
        float f4 = (paint.minX + paint.maxX) * 0.5f;
        float f5 = (paint.minY + paint.maxY) * 0.5f;
        float f6 = (paint.minZ + paint.maxZ) * 0.5f;
        float f7 = Math.abs(f - f4) - (paint.maxX - paint.minX) * 0.5f;
        float f8 = Math.abs(f2 - f5) - (paint.maxY - paint.minY) * 0.5f;
        float f9 = Math.abs(f3 - f6) - (paint.maxZ - paint.minZ) * 0.5f;
        float f10 = Math.max(f7, 0.0f);
        float f11 = Math.max(f8, 0.0f);
        float f12 = Math.max(f9, 0.0f);
        return (float)Math.sqrt(f10 * f10 + f11 * f11 + f12 * f12) + Math.min(Math.max(f7, Math.max(f8, f9)), 0.0f);
    }
}
