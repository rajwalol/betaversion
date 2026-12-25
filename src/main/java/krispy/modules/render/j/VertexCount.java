package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class VertexCount {
    final float[] pos;
    final int vertexCount;
    final int[] tris;
    final int triCount;

    VertexCount(float[] fArray, int n, int[] nArray, int n2) {
        this.pos = fArray;
        this.vertexCount = n;
        this.tris = nArray;
        this.triCount = n2;
    }
}
