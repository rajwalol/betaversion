package krispy.util;

import java.awt.Color;
import krispy.util.MathUtil;

public final class ColorUtil {
    public static Color a(int n, int n2) {
        Color color = Color.getHSBColor((float)((System.currentTimeMillis() * 3L + (long)(n * 175)) % 7200L) / 7200.0f, 0.6f, 1.0f);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), n2);
    }

    public static Color rainbow(double d, int n, int n2) {
        double d2 = (double)System.currentTimeMillis() * Math.max(0.1, d) * 1.5;
        float f = (float)((d2 + (double)n * 175.0) % 7200.0) / 7200.0f;
        Color color = Color.getHSBColor(f, 0.6f, 1.0f);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), n2);
    }

    public static Color alphaStep_Krispyded_From_Prestige_Client_NumberOne(Color color, int n, int n2) {
        float[] fArray = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), fArray);
        fArray[2] = 0.25f + 0.75f * Math.abs(((float)(System.currentTimeMillis() % 2000L) / 1000.0f + (float)n / (float)n2 * 2.0f) % 2.0f - 1.0f) % 2.0f;
        int n3 = Color.HSBtoRGB(fArray[0], fArray[1], fArray[2]);
        return new Color(n3 >> 16 & 0xFF, n3 >> 8 & 0xFF, n3 & 0xFF, color.getAlpha());
    }

    public static Color a(float f, Color color, Color color2) {
        return new Color((int)MathUtil.approachValue(f, color2.getRed(), color.getRed()), (int)MathUtil.approachValue(f, color2.getGreen(), color.getGreen()), (int)MathUtil.approachValue(f, color2.getBlue(), color.getBlue()));
    }

    public static Color a(float f, int n, Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)MathUtil.approachValue(f, color.getAlpha(), n));
    }

    public static Color a(Color color, Color color2, float f) {
        return new Color(ColorUtil.a(Math.round((float)color.getRed() + f * (float)(color2.getRed() - color.getRed())), 0, 255), ColorUtil.a(Math.round((float)color.getGreen() + f * (float)(color2.getGreen() - color.getGreen())), 0, 255), ColorUtil.a(Math.round((float)color.getBlue() + f * (float)(color2.getBlue() - color.getBlue())), 0, 255), ColorUtil.a(Math.round((float)color.getAlpha() + f * (float)(color2.getAlpha() - color.getAlpha())), 0, 255));
    }

    private static int a(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }
}
