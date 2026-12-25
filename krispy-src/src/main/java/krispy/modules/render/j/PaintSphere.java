package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class PaintSphere
extends Paint {
    private final float px;
    private final float py;
    private final float pz;
    private final float nx;
    private final float ny;
    private final float nz;

    PaintSphere(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = Paints.f(f4, f5, f6);
        this.px = f;
        this.py = f2;
        this.pz = f3;
        this.nx = f7 < 1.0E-8f ? 0.0f : f4 / f7;
        this.ny = f7 < 1.0E-8f ? 1.0f : f5 / f7;
        this.nz = f7 < 1.0E-8f ? 0.0f : f6 / f7;
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return (f - this.px) * this.nx + (f2 - this.py) * this.ny + (f3 - this.pz) * this.nz;
    }
}
