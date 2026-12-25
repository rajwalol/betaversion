package krispy.modules.render.j;

import krispy.modules.render.j.Noise;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Spacing
extends Fill {
    private final int light;
    private final int dark;
    private final float ax;
    private final float ay;
    private final float az;
    private final float dx;
    private final float dy;
    private final float dz;
    private final float spacing;

    Spacing(int n, int n2, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        this.light = n;
        this.dark = n2;
        this.ax = f;
        this.ay = f2;
        this.az = f3;
        float f8 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        this.dx = f8 < 1.0E-6f ? 0.0f : f4 / f8;
        this.dy = f8 < 1.0E-6f ? 1.0f : f5 / f8;
        this.dz = f8 < 1.0E-6f ? 0.0f : f6 / f8;
        this.spacing = Math.max(0.05f, f7);
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = f - this.ax;
        float f5 = f2 - this.ay;
        float f6 = f3 - this.az;
        float f7 = f4 * this.dx + f5 * this.dy + f6 * this.dz;
        float f8 = f4 - this.dx * f7;
        float f9 = f5 - this.dy * f7;
        float f10 = f6 - this.dz * f7;
        float f11 = (float)Math.sqrt(f8 * f8 + f9 * f9 + f10 * f10);
        float f12 = 1.0f / this.spacing;
        float f13 = Noise.C(f8 * 0.3f + f7 * 0.021f, f9 * 0.3f + f7 * 0.017f, f10 * 0.3f + f7 * 0.013f, 2);
        float f14 = Noise.C(f8 * f12 * 1.6f + f13, f9 * f12 * 1.6f + f7 * 0.045f, f10 * f12 * 1.6f - f13, 3);
        float f15 = f11 * f12 + f13 * 2.2f;
        float f16 = f15 - (float)Math.floor(f15);
        float f17 = Spacing.d(0.7f, 0.85f, f16) * (1.0f - Spacing.d(0.88f, 1.0f, f16));
        float f18 = 0.18f + f14 * 0.9f + f17 * 0.22f;
        occlusionWeight.i(this.light);
        occlusionWeight.j(this.dark, f18 < 0.0f ? 0.0f : Math.min(f18, 1.0f));
    }
}
