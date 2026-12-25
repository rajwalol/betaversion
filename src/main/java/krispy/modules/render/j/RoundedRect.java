package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class RoundedRect
extends MinX {
    private final float cx;
    private final float cy;
    private final float hx;
    private final float hy;
    private final float r;
    private static int g2Cy5o4Ib9QbYtOhjDzd8y;

    RoundedRect(float f, float f2, float f3, float f4, float f5) {
        this.cx = f;
        this.cy = f2;
        this.r = Math.max(0.0f, Math.min(f5, Math.min(f3, f4)));
        this.hx = f3 - this.r;
        this.hy = f4 - this.r;
        this.L(f - f3, f2 - f4, f + f3, f2 + f4);
    }

    @Override
    public float d(float f, float f2) {
        float f3 = Math.abs(f - this.cx) - this.hx;
        float f4 = Math.abs(f2 - this.cy) - this.hy;
        float f5 = Math.max(f3, 0.0f);
        float f6 = Math.max(f4, 0.0f);
        return (float)Math.sqrt(f5 * f5 + f6 * f6) + Math.min(Math.max(f3, f4), 0.0f) - this.r;
    }
}
