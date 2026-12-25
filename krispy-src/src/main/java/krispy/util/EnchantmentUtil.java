package krispy.util;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9304;
import net.minecraft.class_9334;

public class EnchantmentUtil {
    public static boolean hasEnchantment(class_1799 class_17992, class_5321<?> class_53212) {
        if (class_17992.method_7960()) {
            return false;
        }
        Object2IntArrayMap object2IntArrayMap = new Object2IntArrayMap();
        EnchantmentUtil.populateEnchantmentMap(class_17992, (Object2IntMap)object2IntArrayMap);
        return EnchantmentUtil.containsEnchantment(object2IntArrayMap, class_53212);
    }

    private static boolean containsEnchantment(Object2IntMap<?> object2IntMap, class_5321<?> class_53212) {
        for (Object object : object2IntMap.keySet()) {
            if (!((class_6880)object).method_40225(class_53212)) continue;
            return true;
        }
        return false;
    }

    public static void populateEnchantmentMap(class_1799 class_17992, Object2IntMap object2IntMap) {
        Object object;
        object2IntMap.clear();
        if (class_17992.method_7960()) return;
        Set set = class_17992.method_58657().method_57539();
        for (Object e : set) {
            object2IntMap.put(((Object2IntMap.Entry)e).getKey(), ((Object2IntMap.Entry)e).getIntValue());
        }
    }
}
