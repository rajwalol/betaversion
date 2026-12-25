package krispy.modules.render.j;

import java.util.Arrays;
import krispy.modules.render.j.Active;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class TriCount {
    private final int[] cells;
    private final float[] corner;
    public float[] pos;
    public int verts;
    public int[] tris;
    public int triCount;
    final Active this$0;

    TriCount(Active active) {
        this.this$0 = active;
        this.corner = new float[8];
        this.pos = new float[12288];
        this.tris = new int[24576];
        this.cells = new int[active.nx() * active.ny() * active.nz()];
        Arrays.fill(this.cells, -1);
    }

    void b(int n, int n2, int n3) {
        int n4 = Math.min(n + 4, this.this$0.nx());
        int n5 = Math.min(n2 + 4, this.this$0.ny());
        int n6 = Math.min(n3 + 4, this.this$0.nz());
        for (int i = n3; i < n6; ++i) {
            for (int j = n2; j < n5; ++j) {
                for (int k = n; k < n4; ++k) {
                    boolean bl;
                    boolean bl2 = bl = this.this$0.v(k, j, i) < 0.0f;
                    if (k + 1 < this.this$0.nx() && j >= 1 && i >= 1 && j < this.this$0.ny() - 1 && i < this.this$0.nz() - 1 && this.this$0.v(k + 1, j, i) < 0.0f != bl) {
                        this.P(this.S(k, j - 1, i - 1), this.S(k, j, i - 1), this.S(k, j, i), this.S(k, j - 1, i), bl);
                    }
                    if (j + 1 < this.this$0.ny() && k >= 1 && i >= 1 && k < this.this$0.nx() - 1 && i < this.this$0.nz() - 1 && this.this$0.v(k, j + 1, i) < 0.0f != bl) {
                        this.P(this.S(k - 1, j, i - 1), this.S(k - 1, j, i), this.S(k, j, i), this.S(k, j, i - 1), bl);
                    }
                    if (i + 1 >= this.this$0.nz() || k < 1 || j < 1 || k >= this.this$0.nx() - 1 || j >= this.this$0.ny() - 1 || this.this$0.v(k, j, i + 1) < 0.0f == bl) continue;
                    this.P(this.S(k - 1, j - 1, i), this.S(k, j - 1, i), this.S(k, j, i), this.S(k - 1, j, i), bl);
                }
            }
        }
    }

    private int S(int n, int n2, int n3) {
        float f;
        int n4 = (n3 * this.this$0.ny() + n2) * this.this$0.nx() + n;
        int n5 = this.cells[n4];
        if (n5 >= 0) {
            return n5;
        }
        float[] fArray = this.corner;
        for (int i = 0; i < 8; ++i) {
            fArray[i] = this.this$0.v(n + (i & 1), n2 + (i >> 1 & 1), n3 + (i >> 2 & 1));
        }
        float f2 = 0.0f;
        float f3 = 0.0f;
        float f4 = 0.0f;
        int n6 = 0;
        for (int i = 0; i < 12; ++i) {
            int n7;
            float f5;
            int n8 = Active.EDGE_A()[i];
            float f6 = fArray[n8];
            if (f6 < 0.0f == (f5 = fArray[n7 = Active.EDGE_B()[i]]) < 0.0f) continue;
            float f7 = f6 / (f6 - f5);
            float f8 = n8 & 1;
            float f9 = n8 >> 1 & 1;
            float f10 = n8 >> 2 & 1;
            float f11 = n7 & 1;
            float f12 = n7 >> 1 & 1;
            float f13 = n7 >> 2 & 1;
            f2 += f8 + (f11 - f8) * f7;
            f3 += f9 + (f12 - f9) * f7;
            f4 += f10 + (f13 - f10) * f7;
            ++n6;
        }
        float f14 = n6 > 0 ? f2 / (float)n6 : 0.5f;
        float f15 = n6 > 0 ? f3 / (float)n6 : 0.5f;
        float f16 = f = n6 > 0 ? f4 / (float)n6 : 0.5f;
        if (this.verts * 3 + 3 > this.pos.length) {
            this.pos = Arrays.copyOf(this.pos, this.pos.length * 2);
        }
        this.pos[this.verts * 3] = this.this$0.ox() + ((float)n + f14) * this.this$0.h();
        this.pos[this.verts * 3 + 1] = this.this$0.oy() + ((float)n2 + f15) * this.this$0.h();
        this.pos[this.verts * 3 + 2] = this.this$0.oz() + ((float)n3 + f) * this.this$0.h();
        this.cells[n4] = this.verts;
        return this.verts++;
    }

    private void P(int n, int n2, int n3, int n4, boolean bl) {
        float f;
        float f2;
        if (!bl) {
            int n5 = n2;
            n2 = n4;
            n4 = n5;
        }
        if ((f2 = this.E(n, n3)) <= (f = this.E(n2, n4))) {
            this.D(n, n2, n3);
            this.D(n, n3, n4);
            return;
        } else {
            this.D(n, n2, n4);
            this.D(n2, n3, n4);
        }
    }

    private float E(int n, int n2) {
        float f = this.pos[n * 3] - this.pos[n2 * 3];
        float f2 = this.pos[n * 3 + 1] - this.pos[n2 * 3 + 1];
        float f3 = this.pos[n * 3 + 2] - this.pos[n2 * 3 + 2];
        return f * f + f2 * f2 + f3 * f3;
    }

    private void D(int n, int n2, int n3) {
        if (n == n2 || n2 == n3 || n == n3) return;
        if (this.triCount * 3 + 3 > this.tris.length) {
            this.tris = Arrays.copyOf(this.tris, this.tris.length * 2);
        }
        this.tris[this.triCount * 3] = n;
        this.tris[this.triCount * 3 + 1] = n2;
        this.tris[this.triCount * 3 + 2] = n3;
        ++this.triCount;
    }
}
