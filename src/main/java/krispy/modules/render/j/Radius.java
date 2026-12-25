package krispy.modules.render.j;

import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Radius
extends Fill {
    private final int inner;
    private final int outer;
    private final float cx;
    private final float cy;
    private final float cz;
    private final float radius;

    Radius(int n, float f, float f2, float f3, float f4, int n2) {
        this.inner = n;
        this.outer = n2;
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        this.radius = Math.max(1.0E-4f, f4);
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = f - this.cx;
        float f5 = f2 - this.cy;
        float f6 = f3 - this.cz;
        float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6) / this.radius;
        occlusionWeight.i(this.inner);
        occlusionWeight.j(this.outer, f7 < 0.0f ? 0.0f : Math.min(f7, 1.0f));
    }
}
