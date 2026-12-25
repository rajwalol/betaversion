package krispy.modules.render.j;

import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.ArgbFn;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Field3
extends Fill {
    private final ArgbFn field;

    Field3(ArgbFn df2) {
        this.field = df2;
    }

    @Override
    public void B(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        occlusionWeight.i(this.field.argb(f, f2, f3));
    }
}
