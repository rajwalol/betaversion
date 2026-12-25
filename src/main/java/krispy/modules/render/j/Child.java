package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Child
extends MinX {
    private final MinX child;
    private final float c;
    private final float s;
    private final float dx;
    private final float dy;
    private final float cx;
    private final float cy;
    private final float k;

    Child(MinX minX, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        this.child = minX;
        this.c = f;
        this.s = f2;
        this.dx = f3;
        this.dy = f4;
        this.cx = f5;
        this.cy = f6;
        this.k = f7;
        float f8 = 100000.0f;
        float f9 = 100000.0f;
        float f10 = -100000.0f;
        float f11 = -100000.0f;
        for (int i = 0; i < 4; ++i) {
            float f12 = ((i & 1) == 0 ? minX.minX : minX.maxX) - f5;
            float f13 = ((i & 2) == 0 ? minX.minY : minX.maxY) - f6;
            float f14 = (f * f12 - f2 * f13) * f7 + f5 + f3;
            float f15 = (f2 * f12 + f * f13) * f7 + f6 + f4;
            f8 = Math.min(f8, f14);
            f9 = Math.min(f9, f15);
            f10 = Math.max(f10, f14);
            f11 = Math.max(f11, f15);
        }
        this.L(f8, f9, f10, f11);
    }

    @Override
    public float d(float f, float f2) {
        float f3 = (f - this.dx - this.cx) / this.k;
        float f4 = (f2 - this.dy - this.cy) / this.k;
        return this.child.d(this.c * f3 + this.s * f4 + this.cx, -this.s * f3 + this.c * f4 + this.cy) * this.k;
    }
}
