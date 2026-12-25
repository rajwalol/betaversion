package krispy.modules.render.j;

import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Base
extends Fill {
    private final Fill base;
    private final int argb;
    private final float px;
    private final float py;
    private final float pz;
    private final float nx;
    private final float ny;
    private final float nz;
    private final float half;
    private final float soft;

    Base(Fill sx2, int n, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        this.base = sx2;
        this.argb = n;
        this.px = f;
        this.py = f2;
        this.pz = f3;
        float f9 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        this.nx = f9 < 1.0E-6f ? 0.0f : f4 / f9;
        this.ny = f9 < 1.0E-6f ? 1.0f : f5 / f9;
        this.nz = f9 < 1.0E-6f ? 0.0f : f6 / f9;
        this.half = f7;
        this.soft = Math.max(0.001f, f8);
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        this.base.B(f, f2, f3, occlusionWeight);
        float f4 = Math.abs((f - this.px) * this.nx + (f2 - this.py) * this.ny + (f3 - this.pz) * this.nz);
        float f5 = 1.0f - Base.d(this.half, this.half + this.soft, f4);
        if (!(f5 > 0.0f)) return;
        float f6 = occlusionWeight.glow;
        occlusionWeight.j(this.argb, f5 * ((float)(this.argb >>> 24) / 255.0f));
        occlusionWeight.glow = f6;
    }
}
