package krispy.util;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import krispy.module.settings.ListSetting;
import krispy.module.settings.ToggleEntry;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2248;
import net.minecraft.class_7923;

public final class BlockListSetting {
    private BlockListSetting() {
    }

    public static ListSetting create(String string) {
        ListSetting listSetting = new ListSetting(string).pickerOnly();
        for (class_2248 class_22482 : class_7923.field_41175) {
            if (class_22482.method_8389() == class_1802.field_8162) continue;
            listSetting.add(class_7923.field_41175.method_10221((class_2248)class_22482).toString(), class_22482.method_9518().getString(), class_22482.method_8389(), false, Color.WHITE);
        }
        return listSetting;
    }

    public static Set<class_2248> getBlocks(ListSetting listSetting) {
        HashSet<class_2248> hashSet = new HashSet<class_2248>();
        for (ToggleEntry toggleEntry : listSetting.entries()) {
            class_1792 class_17922;
            if (!toggleEntry.enabled() || !((class_17922 = toggleEntry.item()) instanceof class_1747)) continue;
            class_1747 class_17472 = (class_1747)class_17922;
            hashSet.add(class_17472.method_7711());
        }
        return hashSet;
    }
}
