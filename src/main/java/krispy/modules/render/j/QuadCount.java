package krispy.modules.render.j;

import java.util.Arrays;
import krispy.modules.render.j.Triangles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class QuadCount {
    float[] pos = new float[768];
    float[] nrm = new float[768];
    float[] uv = new float[512];
    int[] color = new int[256];
    byte[] glow = new byte[256];
    float[] flat = new float[256];
    boolean anyGlow;
    boolean anyFlat;
    int verts;
    int[] quads = new int[1024];
    int quadCount;
    int triangles;

    QuadCount() {
    }

    int f(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n, boolean bl) {
        return this.G(f, f2, f3, f4, f5, f6, f7, f8, n, bl, 0.0f);
    }

    int G(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n, boolean bl, float f9) {
        int n2;
        if (this.verts == this.color.length) {
            n2 = this.verts * 2;
            this.pos = Arrays.copyOf(this.pos, n2 * 3);
            this.nrm = Arrays.copyOf(this.nrm, n2 * 3);
            this.uv = Arrays.copyOf(this.uv, n2 * 2);
            this.color = Arrays.copyOf(this.color, n2);
            this.glow = Arrays.copyOf(this.glow, n2);
            this.flat = Arrays.copyOf(this.flat, n2);
        }
        n2 = this.verts++;
        this.pos[n2 * 3] = f;
        this.pos[n2 * 3 + 1] = f2;
        this.pos[n2 * 3 + 2] = f3;
        this.nrm[n2 * 3] = f4;
        this.nrm[n2 * 3 + 1] = f5;
        this.nrm[n2 * 3 + 2] = f6;
        this.uv[n2 * 2] = f7;
        this.uv[n2 * 2 + 1] = f8;
        this.color[n2] = n;
        this.glow[n2] = (byte)(bl ? 1 : 0);
        this.flat[n2] = f9;
        this.anyGlow |= bl;
        this.anyFlat |= f9 > 0.0f;
        return n2;
    }

    void Y(int n, int n2, int n3, int n4, int n5) {
        if (this.quadCount * 4 + 4 > this.quads.length) {
            this.quads = Arrays.copyOf(this.quads, this.quads.length * 2);
        }
        this.quads[this.quadCount * 4] = n;
        this.quads[this.quadCount * 4 + 1] = n2;
        this.quads[this.quadCount * 4 + 2] = n3;
        this.quads[this.quadCount * 4 + 3] = n4;
        ++this.quadCount;
        this.triangles += n5;
    }

    Triangles i() {
        if (this.verts == 0) return null;
        if (this.quadCount == 0) return null;
        Triangles triangles = new Triangles(Arrays.copyOf(this.pos, this.verts * 3), Arrays.copyOf(this.nrm, this.verts * 3), Arrays.copyOf(this.uv, this.verts * 2), Arrays.copyOf(this.color, this.verts), this.anyGlow ? Arrays.copyOf(this.glow, this.verts) : null, this.anyFlat ? Arrays.copyOf(this.flat, this.verts) : null, Arrays.copyOf(this.quads, this.quadCount * 4), this.triangles);
        return triangles;
    }
}
