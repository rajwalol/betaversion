package krispy.mixin;

import krispy.module.MacroEventBus;
import krispy.module.Phase;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
public abstract class EXTTickSTARTMixin {
    @Inject(method={"method_1574"}, at={@At(value="HEAD")})
    private void krispy$extTickStart(CallbackInfo callbackInfo) {
        MacroEventBus.tick(Phase.PRE);
    }

    @Inject(method={"method_1574"}, at={@At(value="RETURN")})
    private void krispy$extTickEnd(CallbackInfo callbackInfo) {
        MacroEventBus.tick(Phase.POST);
    }
}
