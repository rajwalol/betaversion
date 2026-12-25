package krispy.modules.render;

import krispy.gui.Theme;

final class AccentColor {
    private AccentColor() {
    }

    static int N() {
        return Theme.accent(1.0f) | 0xFF000000;
    }
}
