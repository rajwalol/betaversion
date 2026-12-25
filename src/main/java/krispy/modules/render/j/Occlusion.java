package krispy.modules.render.j;

import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Occlusion
extends Fill {
    private final Fill base;
    private final float flat;
    private final float occlusion;

    Occlusion(Fill sx2, float f, float f2) {
        this.base = sx2;
        this.flat = f;
        this.occlusion = f2;
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        this.base.B(f, f2, f3, occlusionWeight);
        if (this.flat == this.flat) {
            occlusionWeight.flat = this.flat;
            occlusionWeight.flatWeight = 1.0f;
        }
        if (this.occlusion != this.occlusion) return;
        occlusionWeight.occlusion = this.occlusion;
        occlusionWeight.occlusionWeight = 1.0f;
    }
}
