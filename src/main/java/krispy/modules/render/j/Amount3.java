package krispy.modules.render.j;

import krispy.modules.render.j.Noise;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Amount3
extends Fill {
    private final Fill base;
    private final float freq;
    private final float amount;

    Amount3(Fill sx2, float f, float f2) {
        this.base = sx2;
        this.freq = 1.0f / Math.max(0.01f, f);
        this.amount = f2;
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        this.base.B(f, f2, f3, occlusionWeight);
        float f4 = 1.0f + Noise.C(f * this.freq, f2 * this.freq, f3 * this.freq, 2) * 2.0f * this.amount;
        occlusionWeight.r *= f4;
        occlusionWeight.g *= f4;
        occlusionWeight.b *= f4;
    }
}
