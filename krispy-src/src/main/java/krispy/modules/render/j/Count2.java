package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Count2 {
    final int count;
    final float[] pos;
    final float[] nrm;
    final int[] color;
    final byte[] glow;
    final float[] ao;
    final float[] flat;
    float[] cover;

    Count2(int n) {
        this.count = n;
        this.pos = new float[n * 3];
        this.nrm = new float[n * 3];
        this.color = new int[n];
        this.glow = new byte[n];
        this.ao = new float[n];
        this.flat = new float[n];
    }
}
