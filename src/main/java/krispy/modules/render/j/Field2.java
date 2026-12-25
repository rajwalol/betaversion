package krispy.modules.render.j;

import krispy.modules.render.j.DistanceProvider;
import krispy.modules.render.j.Paint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Field2
extends Paint {
    private final DistanceProvider field;

    Field2(DistanceProvider m0, float f, float f2, float f3, float f4, float f5, float f6) {
        this.field = m0;
        this.c(f, f2, f3, f4, f5, f6);
    }

    @Override
    public float Q(float f, float f2, float f3) {
        return this.field.distance(f, f2, f3);
    }
}
