package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Profile
extends Paint {
    private final MinX profile;

    Profile(MinX minX) {
        this.profile = minX;
        float f = Math.max(Math.abs(minX.minX), Math.abs(minX.maxX));
        this.c(-f, minX.minY, -f, f, minX.maxY, f);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return this.profile.d((float)Math.sqrt(f * f + f3 * f3), f2);
    }
}
