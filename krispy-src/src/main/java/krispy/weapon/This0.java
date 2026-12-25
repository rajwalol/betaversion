package krispy.weapon;

import com.mojang.blaze3d.textures.GpuTextureView;
import krispy.weapon.Counter;
import krispy.weapon.KnifeManager;
import krispy.weapon.KnifeRenderer;
import krispy.weapon.KrispyCase;
import krispy.weapon.CsgoCanvas;
import krispy.weapon.StopAll;
import krispy.weapon.KnifeHost;
import net.minecraft.class_2960;

class This0
implements KnifeHost {
    final KrispyCase this$0;

    This0(KrispyCase krispyCase) {
        this.this$0 = krispyCase;
    }

    @Override
    public void unlockSound() {
        StopAll.play("case_open.ogg", KnifeManager.volume());
    }

    @Override
    public void equip() {
        this.this$0.equipped = true;
        KnifeManager.equip();
    }

    @Override
    public void close() {
        this.this$0.method_25419();
    }

    @Override
    public Counter knife(int n, int n2, float f, float f2, float f3, float f4) {
        GpuTextureView gpuTextureView = KnifeRenderer.renderKnife(n, n2, f, f2, 1.0f, f3, f4);
        if (gpuTextureView == null) {
            return null;
        }
        class_2960 class_29602 = CsgoCanvas.live(KnifeRenderer.revealTexture(), gpuTextureView);
        this.this$0.knifeTex.live = class_29602;
        return this.this$0.knifeTex;
    }
}
