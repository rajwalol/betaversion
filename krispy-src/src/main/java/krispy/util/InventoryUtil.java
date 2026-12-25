package krispy.util;

import java.util.function.Predicate;
import krispy.client.KrispyClient;
import krispy.mixin.SYNCSLOTMixin;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1707;
import net.minecraft.class_1792;
import net.minecraft.class_1799;

public final class InventoryUtil {
    public static void swap(int n) {
        if (n < 0 || n > 8) return;
        KrispyClient.mc.field_1724.method_31548().method_61496(n);
        ((SYNCSLOTMixin)KrispyClient.mc.field_1761).syncSlot();
    }

    public static boolean swapStack(Predicate<class_1799> predicate) {
        class_1661 class_16612 = KrispyClient.mc.field_1724.method_31548();
        for (int i = 0; i < 9; ++i) {
            if (!predicate.test(class_16612.method_5438(i))) continue;
            class_16612.method_61496(i);
            return true;
        }
        return false;
    }

    public static boolean swapItem(Predicate<class_1792> predicate) {
        class_1661 class_16612 = KrispyClient.mc.field_1724.method_31548();
        for (int i = 0; i < 9; ++i) {
            if (!predicate.test(class_16612.method_5438(i).method_7909())) continue;
            class_16612.method_61496(i);
            return true;
        }
        return false;
    }

    public static boolean swap(class_1792 class_17922) {
        return InventoryUtil.swapItem(arg_0 -> InventoryUtil.lmbd$swap$0(class_17922, arg_0));
    }

    public static int getSlot(class_1792 class_17922) {
        class_1703 class_17032 = KrispyClient.mc.field_1724.field_7512;
        if (!(KrispyClient.mc.field_1724.field_7512 instanceof class_1707)) return 0;
        int n = 0;
        for (int i = 0; i < ((class_1707)KrispyClient.mc.field_1724.field_7512).method_17388() * 9; ++i) {
            if (!class_17032.method_7611(i).method_7677().method_7909().equals(class_17922)) continue;
            ++n;
        }
        return n;
    }

    private static boolean lmbd$swap$0(class_1792 class_17922, class_1792 class_17923) {
        if (class_17923 != class_17922) return false;
        return true;
    }
}
