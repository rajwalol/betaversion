package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Triangles {
    public final float[] pos;
    public final float[] nrm;
    public final float[] uv;
    public final int[] color;
    public final byte[] glow;
    public final float[] flat;
    public final int[] quads;
    public final int triangles;
    public float[] weight;
    public float[] joint;

    Triangles(float[] fArray, float[] fArray2, float[] fArray3, int[] nArray, byte[] byArray, float[] fArray4, int[] nArray2, int n) {
        this.pos = fArray;
        this.nrm = fArray2;
        this.uv = fArray3;
        this.color = nArray;
        this.glow = byArray;
        this.flat = fArray4;
        this.quads = nArray2;
        this.triangles = n;
    }

    public int M() {
        return this.pos.length / 3;
    }

    public int u() {
        return this.quads.length / 4;
    }

    public boolean S() {
        if (this.glow == null) return false;
        return true;
    }

    public boolean L() {
        if (this.flat == null) return false;
        return true;
    }
}
