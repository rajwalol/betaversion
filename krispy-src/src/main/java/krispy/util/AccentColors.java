package krispy.util;

import krispy.gui.Theme;
import krispy.util.FileUtil;

public final class AccentColors {
    private AccentColors() {
    }

    public static int getAccentRgb() {
        return FileUtil.getMainColor(255, 0).getRGB() & 0xFFFFFF;
    }

    public static int getAccent2Rgb() {
        return Theme.logoBottom(1.0f) & 0xFFFFFF;
    }

    public static int resolveRgb(Object object, int n, boolean bl) {
        int n2;
        if (object instanceof Number) {
            Number number = (Number)object;
            n2 = number.intValue() & 0xFFFFFF;
            return n2;
        } else {
            n2 = n;
        }
        return n2;
    }
}
