package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
class BendWeights {
    public final int[] part;
    public final float[][] pivot;
    public final float[][] grip;
    public final float[][] bendAt;
    public final float[][] bendWeights;

    public BendWeights(int[] part, float[][] pivot, float[][] grip, float[][] bendAt, float[][] bendWeights) {
        this.part = part;
        this.pivot = pivot;
        this.grip = grip;
        this.bendAt = bendAt;
        this.bendWeights = bendWeights;
    }

    public int[] part() {
        return this.part;
    }

    public float[][] pivot() {
        return this.pivot;
    }

    public float[][] grip() {
        return this.grip;
    }

    public float[][] bendAt() {
        return this.bendAt;
    }

    public float[][] bendWeights() {
        return this.bendWeights;
    }
}
