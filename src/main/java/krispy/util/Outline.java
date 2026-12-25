package krispy.util;

import krispy.util.PendingSince;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12175;
import net.minecraft.class_12177;
import net.minecraft.class_243;

@Environment(value=EnvType.CLIENT)
record Outline(class_243[] outline, int color) implements class_12175
{
    public void method_75531(class_12177 class_121772, float f) {
        class_121772.method_75478(this.outline, PendingSince.fade(this.color, f));
    }
}
