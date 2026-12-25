package krispy.mixin;

import krispy.client.KrispyClient;
import krispy.modules.misc.Freecam;
import net.minecraft.class_743;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_743.class}, remap=false)
public abstract class ContinueBODYINPUTMixin {
    @Inject(method={"method_3129"}, at={@At(value="TAIL")}, remap=false)
    private void krispy$continueBodyInput(CallbackInfo callbackInfo) {
        if (KrispyClient.INSTANCE == null || KrispyClient.INSTANCE.getModuleManager() == null) {
            return;
        }
        Freecam freecam = (Freecam)KrispyClient.INSTANCE.getModuleManager().getModuleByClass(Freecam.class);
        if (freecam == null || !freecam.isEnabled()) return;
        freecam.d((class_744)(Object)this);
    }
}
