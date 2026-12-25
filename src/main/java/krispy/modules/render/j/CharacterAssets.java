package krispy.modules.render.j;

import java.util.Locale;
import krispy.modules.render.j.FirstPersonArms;
import krispy.modules.render.j.Medium;
import krispy.modules.render.j.Model;
import krispy.modules.render.j.Name;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;

@Environment(value=EnvType.CLIENT)
final class CharacterAssets {
    private static String[] a;
    final Name design;
    final Medium detail;
    final class_2960 texture;
    volatile FirstPersonArms model;
    volatile boolean failed;
    Model worn;

    CharacterAssets(Name name, Medium medium) {
        this.design = name;
        this.detail = medium;
        this.texture = class_2960.method_60655((String)"r87f4560b4c09f4", (String)("character/" + name.C() + "_" + medium.name().toLowerCase(Locale.ROOT)));
    }

    static {
        a = new String[]{"r87f4560b4c09f4", "character/"};
    }
}
