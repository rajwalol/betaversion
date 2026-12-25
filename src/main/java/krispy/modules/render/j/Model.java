package krispy.modules.render.j;

import krispy.modules.render.j.FirstPersonArms;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

@Environment(value=EnvType.CLIENT)
public final class Model {
    final FirstPersonArms model;
    final class_1921 solid;
    final class_1921 decal;
    final class_1921 ghost;

    Model(FirstPersonArms firstPersonArms, class_2960 class_29602) {
        this.model = firstPersonArms;
        this.solid = class_12249.method_75982((class_2960)class_29602);
        this.decal = class_12249.method_76000((class_2960)class_29602);
        this.ghost = class_12249.method_75998((class_2960)class_29602);
    }
}
