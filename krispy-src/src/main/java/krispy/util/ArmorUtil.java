package krispy.util;

import krispy.util.EnchantmentUtil;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_5321;
import net.minecraft.class_9334;

public final class ArmorUtil {
    private ArmorUtil() {
    }

    public static boolean isChestArmor(class_1792 class_17922) {
        class_10192 class_101922 = (class_10192)class_17922.method_57347().method_58694(class_9334.field_54196);
        if (class_17922 == class_1802.field_8833) return false;
        if (class_101922 == null) return false;
        if (class_101922.comp_3174() != class_1304.field_6174) return false;
        return true;
    }

    public static boolean hasEnchantment(class_1799 class_17992, class_5321<class_1887> class_53212) {
        return EnchantmentUtil.hasEnchantment(class_17992, class_53212);
    }
}
