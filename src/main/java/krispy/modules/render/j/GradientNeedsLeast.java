package krispy.modules.render.j;

import krispy.modules.render.j.Noise;
import krispy.modules.render.j.Colors;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@FunctionalInterface
@Environment(value=EnvType.CLIENT)
public interface GradientNeedsLeast {
    public int argb(float var1, float var2);

    public static GradientNeedsLeast solid(int n) {
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$solid$0(n, arg_0, arg_1);
    }

    public static GradientNeedsLeast linear(float f, float f2, float f3, float f4, int ... nArray) {
        if (nArray.length == 0) {
            throw new IllegalArgumentException("gradient needs at least one colour");
        }
        float f5 = f3 - f;
        float f6 = f4 - f2;
        float f7 = f5 * f5 + f6 * f6;
        float f8 = f7 < 1.0E-8f ? 0.0f : 1.0f / f7;
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$linear$0(nArray, f, f5, f2, f6, f8, arg_0, arg_1);
    }

    public static GradientNeedsLeast radial(float f, float f2, float f3, int ... nArray) {
        if (nArray.length == 0) {
            throw new IllegalArgumentException("gradient needs at least one colour");
        }
        float f4 = 1.0f / Math.max(1.0E-4f, f3);
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$radial$0(f, f2, nArray, f4, arg_0, arg_1);
    }

    public static GradientNeedsLeast elliptic(float f, float f2, float f3, float f4, int ... nArray) {
        if (nArray.length == 0) {
            throw new IllegalArgumentException("gradient needs at least one colour");
        }
        float f5 = 1.0f / Math.max(1.0E-4f, f3);
        float f6 = 1.0f / Math.max(1.0E-4f, f4);
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$elliptic$0(f, f5, f2, f6, nArray, arg_0, arg_1);
    }

    public static GradientNeedsLeast noise(int n, int n2, float f, float f2) {
        float f3 = 1.0f / Math.max(0.001f, f);
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$noise$0(f3, f2, n, n2, arg_0, arg_1);
    }

    public static GradientNeedsLeast grain(int n, int n2, float f, float f2, float f3) {
        double d = Math.toRadians(f);
        float f4 = (float)Math.cos(d);
        float f5 = (float)Math.sin(d);
        float f6 = 1.0f / Math.max(0.1f, f2);
        return (arg_0, arg_1) -> GradientNeedsLeast.lmbd$grain$0(f4, f5, f3, f6, n, n2, arg_0, arg_1);
    }

    private static int stop(int[] nArray, float f) {
        if (nArray.length == 1) {
            return nArray[0];
        }
        f = f < 0.0f ? 0.0f : Math.min(f, 1.0f);
        float f2 = f * (float)(nArray.length - 1);
        int n = Math.min((int)f2, nArray.length - 2);
        return Colors.S(nArray[n], nArray[n + 1], f2 - (float)n);
    }

    private static int lmbd$grain$0(float f, float f2, float f3, float f4, int n, int n2, float f5, float f6) {
        float f7;
        float f8 = -f5 * f2 + f6 * f;
        float f9 = f5 * f + f6 * f2;
        float f10 = Noise.R(f9 * 0.02f, f8 * 0.05f, 3) * f3;
        float f11 = (f8 + f10) * f4;
        float f12 = f11 - (float)Math.floor(f11);
        float f13 = Fill.d(0.6f, 0.8f, f12) * (1.0f - Fill.d(0.85f, 1.0f, f12));
        float f14 = f13 * 0.8f + (f7 = Noise.q(f9 * 0.015f, f8 * f4 * 1.7f) * 0.5f + 0.5f) * 0.3f;
        return Colors.S(n, n2, f14 < 0.0f ? 0.0f : Math.min(f14, 1.0f));
    }

    private static int lmbd$noise$0(float f, float f2, int n, int n2, float f3, float f4) {
        float f5 = Noise.R(f3 * f, f4 * f, 4) * f2 + 0.5f;
        return Colors.S(n, n2, f5 < 0.0f ? 0.0f : Math.min(f5, 1.0f));
    }

    private static int lmbd$elliptic$0(float f, float f2, float f3, float f4, int[] nArray, float f5, float f6) {
        float f7 = (f5 - f) * f2;
        float f8 = (f6 - f3) * f4;
        return GradientNeedsLeast.stop(nArray, (float)Math.sqrt(f7 * f7 + f8 * f8));
    }

    private static int lmbd$radial$0(float f, float f2, int[] nArray, float f3, float f4, float f5) {
        float f6 = f4 - f;
        float f7 = f5 - f2;
        return GradientNeedsLeast.stop(nArray, (float)Math.sqrt(f6 * f6 + f7 * f7) * f3);
    }

    private static int lmbd$linear$0(int[] nArray, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return GradientNeedsLeast.stop(nArray, ((f6 - f) * f2 + (f7 - f3) * f4) * f5);
    }

    private static int lmbd$solid$0(int n, float f, float f2) {
        return n;
    }
}
