package krispy.mixin;

import krispy.gui.GuiAudio;
import krispy.gui.GuiSoundType;
import krispy.gui.KrispyClient;
import net.minecraft.class_1144;
import net.minecraft.class_339;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_339.class})
public abstract class SoundMixin {
    @Inject(method={"method_25354"}, at={@At(value="HEAD")}, cancellable=true)
    private void krispy$sound(class_1144 class_11442, CallbackInfo callbackInfo) {
        if (!KrispyClient.active()) return;
        GuiAudio.play(GuiSoundType.CONFIRM);
        callbackInfo.cancel();
    }
}
