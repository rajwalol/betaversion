package krispy.util;

public final class MathUtil {
    public static double roundToNearest(double d, double d2) {
        return d2 * (double)Math.round(d / d2);
    }

    public static double smoothStep(double d, double d2, double d3) {
        double d4 = Math.max(0.0, Math.min(1.0, d));
        return d2 + (d3 - d2) * (d4 * d4 * (3.0 - 2.0 * d4));
    }

    public static double approachValue(float f, double d, double d2) {
        double d3 = Math.ceil(Math.abs(d2 - d) * (double)f);
        return d < d2 ? Math.min(d + (double)((int)d3), d2) : Math.max(d - (double)((int)d3), d2);
    }

    public static double linearInterpolate(double d, double d2, double d3) {
        return d2 + (d3 - d2) * d;
    }

    public static double exponentialInterpolate(double d, double d2, double d3, double d4) {
        return MathUtil.linearInterpolate(1.0f - (float)Math.pow(d3, d4), d, d2);
    }

    public static double clampValue(double d, double d2, double d3) {
        return Math.max(d2, Math.min(d, d3));
    }

    public static int clampInt(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n, n3));
    }
}
