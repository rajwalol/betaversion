package krispy.modules.render.j;

import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Major
extends Paint {
    private final float cx;
    private final float cy;
    private final float cz;
    private final float major;
    private final float minor;

    Major(float f, float f2, float f3, float f4, float f5) {
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        this.major = f4;
        this.minor = f5;
        float f6 = f4 + f5;
        this.c(f - f6, f2 - f5, f3 - f6, f + f6, f2 + f5, f3 + f6);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = f - this.cx;
        float f5 = f3 - this.cz;
        float f6 = (float)Math.sqrt(f4 * f4 + f5 * f5) - this.major;
        float f7 = f2 - this.cy;
        return (float)Math.sqrt(f6 * f6 + f7 * f7) - this.minor;
    }
}
