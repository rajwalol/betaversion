package krispy.util;

import java.util.function.Predicate;
import krispy.util.InventoryUtil;
import net.minecraft.class_1792;

public final class HotbarUtil {
    private HotbarUtil() {
    }

    public static boolean selectHotbarItem(class_1792 class_17922) {
        return InventoryUtil.swap(class_17922);
    }

    public static void selectHotbarSlot(int n) {
        if (n < 0 || n >= 9) return;
        InventoryUtil.swap(n);
    }

    public static boolean selectMatchingItem(Object[] objectArray) {
        return InventoryUtil.swapItem((Predicate)objectArray[0]);
    }

    public static boolean selectMatchingStack(Object[] objectArray) {
        return InventoryUtil.swapStack((Predicate)objectArray[0]);
    }
}
