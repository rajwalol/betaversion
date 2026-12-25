package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Profile2
extends Paint {
    private final MinX profile;
    private final float h;
    private final float r;

    Profile2(MinX minX, float f, float f2) {
        this.profile = minX;
        this.r = Math.max(0.0f, Math.min(f2, f));
        this.h = f;
        this.c(minX.minX, minX.minY, -f, minX.maxX, minX.maxY, f);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        float f4 = this.profile.d(f, f2) + this.r;
        float f5 = Math.abs(f3) - this.h + this.r;
        float f6 = Math.max(f4, 0.0f);
        float f7 = Math.max(f5, 0.0f);
        return Math.min(Math.max(f4, f5), 0.0f) + (float)Math.sqrt(f6 * f6 + f7 * f7) - this.r;
    }
}
