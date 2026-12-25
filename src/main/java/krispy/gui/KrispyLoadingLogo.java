package krispy.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.class_1011;
import net.minecraft.class_1043;

final class KrispyLoadingLogo
extends class_1043 {
    KrispyLoadingLogo(class_1011 class_10112) {
        super(KrispyLoadingLogo::lmbd$new$0, class_10112);
        this.field_63613 = RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
    }

    private static String lmbd$new$0() {
        return "Krispy loading logo";
    }
}
