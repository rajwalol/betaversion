package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Mode
extends MinX {
    private final MinX a;
    private final MinX b;
    private final int mode;
    private final float k;

    Mode(MinX minX, MinX minX2, int n, float f) {
        this.a = minX;
        this.b = minX2;
        this.mode = n;
        this.k = Math.max(0.0f, f);
        if (n == 2) {
            this.L(Math.max(minX.minX, minX2.minX), Math.max(minX.minY, minX2.minY), Math.min(minX.maxX, minX2.maxX), Math.min(minX.maxY, minX2.maxY));
            return;
        } else {
            this.L(minX.minX, minX.minY, minX.maxX, minX.maxY);
        }
    }

    @Override
    public float d(float f, float f2) {
        float f3 = this.a.d(f, f2);
        float f4 = this.b.d(f, f2);
        if (this.mode == 1) {
            if (this.k <= 0.0f) {
                return Math.max(f3, -f4);
            }
            float f5 = Mode.N(0.5f - 0.5f * (f3 + f4) / this.k);
            return f3 + (-f4 - f3) * f5 + this.k * f5 * (1.0f - f5);
        }
        if (this.k <= 0.0f) {
            return Math.max(f3, f4);
        }
        float f6 = Mode.N(0.5f - 0.5f * (f4 - f3) / this.k);
        return f4 + (f3 - f4) * f6 + this.k * f6 * (1.0f - f6);
    }
}
