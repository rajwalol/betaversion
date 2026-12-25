package krispy.util;

import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

public final class RemainingBeats {
    private static int remainingBeats;
    private static int ticksUntilNext;

    private RemainingBeats() {
    }

    public static void trigger(class_310 class_3102) {
        RemainingBeats.play(class_3102, 0);
        remainingBeats = 5;
        ticksUntilNext = 7;
    }

    public static void tick(class_310 class_3102) {
        if (remainingBeats <= 0) {
            return;
        }
        if (--ticksUntilNext > 0) {
            return;
        }
        int n = 5 - remainingBeats + 1;
        RemainingBeats.play(class_3102, n);
        --remainingBeats;
        ticksUntilNext = 7;
    }

    private static void play(class_310 class_3102, int n) {
        float f = n % 2 == 0 ? 0.72f : 0.92f;
        class_3102.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)((class_3414)class_3417.field_14793.comp_349()), (float)f, 1.0f));
    }
}
