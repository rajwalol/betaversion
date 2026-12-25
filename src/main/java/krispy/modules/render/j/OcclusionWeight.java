package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class OcclusionWeight {
    public float r;
    public float g;
    public float b;
    public float glow;
    public float flat;
    public float flatWeight;
    public float occlusion;
    public float occlusionWeight;

    public void i(int n) {
        this.r = (float)(n >> 16 & 0xFF) / 255.0f;
        this.g = (float)(n >> 8 & 0xFF) / 255.0f;
        this.b = (float)(n & 0xFF) / 255.0f;
        this.glow = 0.0f;
        this.flat = 0.0f;
        this.flatWeight = 0.0f;
        this.occlusion = 0.0f;
        this.occlusionWeight = 0.0f;
    }

    public void W(OcclusionWeight occlusionWeight) {
        this.r = occlusionWeight.r;
        this.g = occlusionWeight.g;
        this.b = occlusionWeight.b;
        this.glow = occlusionWeight.glow;
        this.flat = occlusionWeight.flat;
        this.flatWeight = occlusionWeight.flatWeight;
        this.occlusion = occlusionWeight.occlusion;
        this.occlusionWeight = occlusionWeight.occlusionWeight;
    }

    public void l(OcclusionWeight occlusionWeight, float f) {
        float f2 = 1.0f - f;
        this.r = this.r * f2 + occlusionWeight.r * f;
        this.g = this.g * f2 + occlusionWeight.g * f;
        this.b = this.b * f2 + occlusionWeight.b * f;
        this.glow = this.glow * f2 + occlusionWeight.glow * f;
        this.flat = this.flat * f2 + occlusionWeight.flat * f;
        this.flatWeight = this.flatWeight * f2 + occlusionWeight.flatWeight * f;
        this.occlusion = this.occlusion * f2 + occlusionWeight.occlusion * f;
        this.occlusionWeight = this.occlusionWeight * f2 + occlusionWeight.occlusionWeight * f;
    }

    public void j(int n, float f) {
        float f2 = 1.0f - f;
        this.r = this.r * f2 + (float)(n >> 16 & 0xFF) / 255.0f * f;
        this.g = this.g * f2 + (float)(n >> 8 & 0xFF) / 255.0f * f;
        this.b = this.b * f2 + (float)(n & 0xFF) / 255.0f * f;
    }

    public int o() {
        return 0xFF000000 | OcclusionWeight.G(this.r) << 16 | OcclusionWeight.G(this.g) << 8 | OcclusionWeight.G(this.b);
    }

    float X(float f) {
        return OcclusionWeight.n(f, this.flat, this.flatWeight);
    }

    float p(float f) {
        return OcclusionWeight.n(f, this.occlusion, this.occlusionWeight);
    }

    private static float n(float f, float f2, float f3) {
        if (f3 <= 1.0E-4f) {
            return f;
        }
        float f4 = Math.min(1.0f, f3);
        return Math.max(0.0f, Math.min(1.0f, f * (1.0f - f4) + f2 * (f4 / f3)));
    }

    static int G(float f) {
        int n = Math.round(f * 255.0f);
        if (n < 0) {
            return 0;
        }
        int n2 = Math.min(n, 255);
        return n2;
    }
}
