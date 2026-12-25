package krispy.modules.render.j;

import krispy.modules.render.j.MinX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Child3
extends MinX {
    private final MinX child;
    private final float axis;

    Child3(MinX minX, float f) {
        this.child = minX;
        this.axis = f;
        this.L(2.0f * f - minX.maxX, minX.minY, 2.0f * f - minX.minX, minX.maxY);
    }

    @Override
    public float d(float f, float f2) {
        return this.child.d(2.0f * this.axis - f, f2);
    }
}
