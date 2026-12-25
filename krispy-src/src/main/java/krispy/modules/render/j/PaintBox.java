package krispy.modules.render.j;

import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class PaintBox
extends Paint {
    private final float cx;
    private final float cy;
    private final float cz;
    private final float r;

    PaintBox(float f, float f2, float f3, float f4) {
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        this.r = f4;
        this.c(f - f4, f2 - f4, f3 - f4, f + f4, f2 + f4, f3 + f4);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return Paints.f(f - this.cx, f2 - this.cy, f3 - this.cz) - this.r;
    }
}
