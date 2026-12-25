package krispy.util;

public final class Direction {
    private Direction() {
    }

    public static float[] direction(float f, float f2, double d, float f3, float f4, float f5, float f6) {
        double d2;
        double d3;
        if (d <= 0.0 || d > 0.25 || Math.abs(f) > 120.0f || Math.abs(f2) > 80.0f) {
            return new float[]{0.0f, 0.0f};
        }
        float f7 = (float)Math.tan(Math.toRadians(Math.max(30.0f, Math.min(150.0f, f4))) * 0.5);
        double d4 = Math.toRadians(f) / d * (double)f3 / (double)(2.0f * f7 * Math.max(0.1f, f5));
        double d5 = Math.hypot(d4, d3 = -Math.toRadians(f2) / d * (double)f3 / (double)(2.0f * f7));
        if (!(d5 > (d2 = (double)Math.max(0.001f, f6)))) return new float[]{(float)d4, (float)d3};
        d4 *= d2 / d5;
        d3 *= d2 / d5;
        return new float[]{(float)d4, (float)d3};
    }
}
