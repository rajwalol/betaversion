package krispy.modules.render.j;

import krispy.modules.render.j.Noise;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Amount2
extends Fill {
    private final Fill base;
    private final int other;
    private final float freq;
    private final float amount;

    Amount2(Fill sx2, int n, float f, float f2) {
        this.base = sx2;
        this.other = n;
        this.freq = 1.0f / Math.max(0.01f, f);
        this.amount = f2;
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        this.base.B(f, f2, f3, occlusionWeight);
        float f4 = Noise.C(f * this.freq, f2 * this.freq, f3 * this.freq, 3) * 1.6f + 0.5f;
        float f5 = (f4 < 0.0f ? 0.0f : Math.min(f4, 1.0f)) * this.amount;
        float f6 = occlusionWeight.glow;
        occlusionWeight.j(this.other, f5);
        occlusionWeight.glow = f6;
    }
}
