package krispy.util;

import krispy.util.Unknown2;

public final class PressedState {
    private PressedState() {
    }

    public static boolean isPressed(int n) {
        if (n == -1) return false;
        if (!Unknown2.isKeyPressed(n)) return false;
        return true;
    }
}
