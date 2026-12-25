package krispy.util;

import krispy.client.KrispyClient;
import krispy.module.ModuleManager;
import krispy.modules.client.KrispyPlus;
import krispy.modules.misc.Freecam;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class Freelook {
    private static ModuleManager manager;
    private static Freecam freecam;
    private static krispy.modules.misc.Freelook freelook;

    private Freelook() {
    }

    public static class_243 origin(class_4184 class_41842) {
        ModuleManager moduleManager;
        class_310 class_3102 = class_310.method_1551();
        boolean bl = false;
        if (KrispyClient.INSTANCE != null) {
            moduleManager = KrispyClient.INSTANCE.getModuleManager();
            if (moduleManager != manager) {
                manager = moduleManager;
                freecam = moduleManager == null ? null : (Freecam)moduleManager.getModuleByClass(Freecam.class);
                freelook = moduleManager == null ? null : (krispy.modules.misc.Freelook)moduleManager.getModuleByClass(krispy.modules.misc.Freelook.class);
            }
            boolean bl2 = bl = freecam != null && freecam.isEnabled() || freelook != null && freelook.isEnabled();
        }
        if (!KrispyPlus.bodyTracers.getValue() || class_3102.field_1690.method_31044().method_31034() && !bl) {
            Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)class_41842.method_23767());
            return class_41842.method_71156().method_1031((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
        }
        if (class_3102.field_1724 == null) {
            return class_41842.method_71156();
        }
        float f = class_3102.method_61966().method_60637(false);
        return class_3102.field_1724.method_30950(f).method_1031(0.0, (double)class_3102.field_1724.method_17682() * 0.55, 0.0);
    }
}
