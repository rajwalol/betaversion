package krispy.modules.render.j;

import krispy.modules.render.j.Character3D;
import krispy.modules.render.j.Scratch;
import krispy.modules.render.j.Model;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_630;

@Environment(value=EnvType.CLIENT)
public final class CharacterRenderer
extends class_3887<class_10055, class_591> {
    public CharacterRenderer(class_3883<class_10055, class_591> class_38832) {
        super(class_38832);
    }

    public void method_4199(class_4587 class_45872, class_11659 class_116592, int n, class_10055 class_100552, float f, float f2) {
        Model sz2 = Character3D.q((class_10017)class_100552);
        if (sz2 == null || class_100552.field_53333 && class_100552.field_53461) return;
        Scratch.K((Model)sz2, (class_591)((class_591)this.method_17165()), (class_4587)class_45872, (class_11659)class_116592, (int)n, (class_10055)class_100552);
    }

    public static boolean L(class_591 class_5912, class_4587 class_45872, class_11659 class_116592, int n, class_630 class_6302) {
        return Scratch.G((class_591)class_5912, (class_4587)class_45872, (class_11659)class_116592, (int)n, (class_630)class_6302);
    }

    public static boolean F(class_591 class_5912, class_10055 class_100552, class_1306 class_13062, class_4587 class_45872) {
        return Scratch.D((class_591)class_5912, (class_10055)class_100552, (class_1306)class_13062, (class_4587)class_45872);
    }
}
