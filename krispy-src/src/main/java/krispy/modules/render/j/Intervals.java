package krispy.modules.render.j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import krispy.modules.render.j.BendWeights;
import krispy.modules.render.j.From;
import krispy.modules.render.j.HasTriangles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Intervals {
    private static final int BANDS = 160;
    private static final int BRIDGE = 5;
    private static final int NO_TRUNK = -2;
    private final HasTriangles mesh;
    private final float height;
    private final float step;
    private final float gap;
    private final List<float[]>[] spans;
    private final float[][][] intervals;
    private final int[][] labels;

    private Intervals(HasTriangles hasTriangles) {
        this.mesh = hasTriangles;
        this.height = hasTriangles.A()[4];
        this.step = this.height / 160.0f;
        this.gap = this.height * 0.004f;
        this.spans = new List[160];
        for (int i = 0; i < 160; ++i) {
            this.spans[i] = new ArrayList<float[]>();
        }
        this.intervals = new float[160][][];
        this.labels = new int[160][];
    }

    static BendWeights M(HasTriangles hasTriangles) {
        Intervals intervals = new Intervals(hasTriangles);
        if (!(intervals.height > 0.0f)) {
            return null;
        }
        intervals.s();
        return intervals.j();
    }

    private void s() {
        int n;
        float[] fArray = this.mesh.pos;
        for (n = 0; n < this.mesh.triangles; ++n) {
            int n2 = this.mesh.tris[n * 3];
            int n3 = this.mesh.tris[n * 3 + 1];
            int n4 = this.mesh.tris[n * 3 + 2];
            float f = fArray[n2 * 3 + 1];
            float f2 = fArray[n3 * 3 + 1];
            float f3 = fArray[n4 * 3 + 1];
            float f4 = Math.min(f, Math.min(f2, f3));
            float f5 = Math.max(f, Math.max(f2, f3));
            int n5 = Math.max(0, (int)Math.ceil(f4 / this.step - 0.5f));
            int n6 = Math.min(159, (int)Math.floor(f5 / this.step - 0.5f));
            for (int i = n5; i <= n6; ++i) {
                int[][] nArrayArray;
                float f6 = ((float)i + 0.5f) * this.step;
                float f7 = Float.MAX_VALUE;
                float f8 = -3.4028235E38f;
                for (int[] nArray : nArrayArray = new int[][]{{n2, n3}, {n3, n4}, {n4, n2}}) {
                    float f9 = fArray[nArray[0] * 3 + 1];
                    float f10 = fArray[nArray[1] * 3 + 1];
                    if (f9 == f10 || (f6 - f9) * (f6 - f10) > 0.0f) continue;
                    float f11 = fArray[nArray[0] * 3] + (fArray[nArray[1] * 3] - fArray[nArray[0] * 3]) * (f6 - f9) / (f10 - f9);
                    f7 = Math.min(f7, f11);
                    f8 = Math.max(f8, f11);
                }
                if (!(f7 <= f8)) continue;
                this.spans[i].add(new float[]{f7, f8});
            }
        }
        for (n = 0; n < 160; ++n) {
            List<float[]> list = this.spans[n];
            list.sort(Intervals::lmbd$slice$0);
            ArrayList<float[]> arrayList = new ArrayList<float[]>();
            for (float[] fArray2 : list) {
                float[] fArray3;
                float[] fArray4 = fArray3 = arrayList.isEmpty() ? null : (float[])arrayList.get(arrayList.size() - 1);
                if (fArray3 != null && fArray2[0] <= fArray3[1] + this.gap) {
                    fArray3[1] = Math.max(fArray3[1], fArray2[1]);
                    continue;
                }
                arrayList.add(new float[]{fArray2[0], fArray2[1]});
            }
            this.intervals[n] = arrayList.toArray(new float[0][]);
            this.labels[n] = new int[this.intervals[n].length];
            this.spans[n] = null;
        }
    }

    private BendWeights j() {
        int n;
        int n2;
        boolean bl;
        int n3 = this.F();
        int[] nArray = new int[320];
        float[] fArray = null;
        for (int i = 0; i < 160; ++i) {
            int[] nArray2 = this.u(i, i < n3);
            if (i >= n3 && nArray2[0] >= 0) {
                float[] fArray2 = this.intervals[i][nArray2[0]];
                bl = fArray2[0] <= 0.0f && fArray2[1] >= 0.0f;
                int n4 = n2 = fArray != null && fArray2[0] <= fArray[1] && fArray2[1] >= fArray[0] ? 1 : 0;
                if (!bl && n2 == 0) {
                    nArray2 = new int[]{-2, -2};
                } else {
                    fArray = fArray2;
                }
            }
            nArray[i * 2] = nArray2[0];
            nArray[i * 2 + 1] = nArray2[1];
        }
        From[] fromArray = new From[]{this.e(nArray, n3, 0), this.e(nArray, n3, 1)};
        int n5 = Math.max(fromArray[0] == null ? -1 : fromArray[0].to(), fromArray[1] == null ? -1 : fromArray[1].to());
        int n6 = this.V(nArray, n3, n5 < 0 ? 112 : n5);
        boolean bl2 = bl = n3 > 0;
        if (!bl && fromArray[0] == null && fromArray[1] == null && n6 < 0) {
            return null;
        }
        for (n2 = 0; n2 < 160; ++n2) {
            float[][] fArray3 = this.intervals[n2];
            for (int i = 0; i < fArray3.length; ++i) {
                int n7 = 1;
                if (n2 < n3 && bl) {
                    if (i == nArray[n2 * 2]) {
                        n7 = 4;
                    } else if (i == nArray[n2 * 2 + 1]) {
                        n7 = 5;
                    }
                }
                if (n6 >= 0 && n2 > n6 && n7 == 1) {
                    n7 = 0;
                }
                this.labels[n2][i] = n7;
            }
        }
        int[] nArray3 = new int[this.mesh.vertices];
        for (n = 0; n < this.mesh.vertices; ++n) {
            float f = this.mesh.pos[n * 3];
            float f2 = this.mesh.pos[n * 3 + 1];
            int n8 = Math.max(0, Math.min(159, (int)(f2 / this.step)));
            nArray3[n] = this.t(f, f2);
            for (int i = 0; i < 2; ++i) {
                From from = fromArray[i];
                if (from == null || n8 < from.from() || n8 > from.to() || !(i == 0 ? f < from.edge()[n8] : f > from.edge()[n8])) continue;
                nArray3[n] = i == 0 ? 2 : 3;
            }
        }
        if (this.f(nArray3, 2) + this.f(nArray3, 3) > 0.4f) {
            for (n = 0; n < nArray3.length; ++n) {
                if (nArray3[n] != 2 && nArray3[n] != 3) continue;
                nArray3[n] = 1;
            }
            fromArray = new From[2];
        }
        if (fromArray[0] != null || fromArray[1] != null) {
            nArray3 = this.mesh.O(nArray3);
        }
        float[][] fArrayArray = new float[6][];
        float[][] fArrayArray2 = new float[6][];
        float[][] fArrayArray3 = new float[6][];
        float[][] fArrayArray4 = new float[6][];
        fArrayArray[1] = new float[]{0.0f, 24.0f, 0.0f};
        float f = this.height * 0.02f;
        if (bl) {
            float f3 = (float)n3 * this.step;
            for (int object : new int[]{4, 5}) {
                fArrayArray[object] = this.X(nArray3, object, f3 - this.height * 0.06f, f3);
                fArrayArray[object][1] = f3;
                fArrayArray3[object] = this.X(nArray3, object, f3 * 0.45f, f3 * 0.55f);
                fArrayArray3[object][1] = f3 * 0.5f;
                fArrayArray4[object] = this.L(fArrayArray3[object][1], f);
            }
        }
        for (int i = 0; i < 2; ++i) {
            float[] fArray4;
            boolean bl3;
            From from = fromArray[i];
            if (from == null) continue;
            int n9 = i == 0 ? 2 : 3;
            float f4 = (float)(from.to() + 1) * this.step;
            float f5 = (float)from.from() * this.step;
            float[] fArray5 = this.X(nArray3, n9, f4 - this.height * 0.05f, f4);
            float[] fArray6 = this.X(nArray3, n9, f5, f5 + this.height * 0.05f);
            fArray5[1] = f4;
            fArray6[1] = f5 + this.height * 0.03f;
            boolean bl4 = bl3 = this.g(from, i, from.from(), -1) && !this.g(from, i, from.to(), 1);
            float[] v4;
            if (bl3) {
                float[] fArray7 = new float[3];
                fArray7[0] = fArray6[0];
                fArray7[1] = f5;
                v4 = fArray7;
                fArray7[2] = fArray6[2];
            } else {
                v4 = fArrayArray[n9] = fArray5;
            }
            if (bl3) {
                float[] fArray8 = new float[3];
                fArray8[0] = fArray5[0];
                fArray8[1] = f4 - this.height * 0.03f;
                fArray4 = fArray8;
                fArray8[2] = fArray5[2];
            } else {
                fArray4 = fArray6;
            }
            fArrayArray2[n9] = fArray4;
            this.A(nArray3, n9, fArrayArray[n9], fArrayArray2[n9]);
            float[] fArray9 = new float[3];
            fArrayArray3[n9] = new float[3];
            for (int j = 0; j < 3; ++j) {
                fArrayArray3[n9][j] = (fArrayArray[n9][j] + fArrayArray2[n9][j]) * 0.5f;
                fArray9[j] = fArrayArray2[n9][j] - fArrayArray[n9][j];
            }
            fArrayArray4[n9] = this.I(fArrayArray3[n9], fArray9, f);
        }
        if (n6 < 0) return new BendWeights(nArray3, fArrayArray, fArrayArray2, fArrayArray3, fArrayArray4);
        float f6 = (float)(n6 + 1) * this.step;
        fArrayArray[0] = this.X(nArray3, 0, f6, f6 + this.height * 0.04f);
        fArrayArray[0][1] = f6;
        return new BendWeights(nArray3, fArrayArray, fArrayArray2, fArrayArray3, fArrayArray4);
    }

    private int F() {
        int n;
        int n2 = -1;
        for (n = 0; n < 160 && this.intervals[n].length == 0; ++n) {
        }
        int n3 = n + 19;
        while (n < 160) {
            boolean bl = this.W(n);
            if (n2 < 0) {
                if (bl) {
                    n2 = n;
                } else if (n > n3) {
                    return 0;
                }
            } else if (!bl) {
                if (!((float)n * this.step >= this.height * 0.1f)) return 0;
                if (!((float)n * this.step <= this.height * 0.65f)) return 0;
                int n4 = n;
                return n4;
            }
            ++n;
        }
        return 0;
    }

    private boolean W(int n) {
        float[][] fArray = this.intervals[n];
        if (fArray.length < 2) {
            return false;
        }
        for (float[] fArray2 : fArray) {
            if (!(fArray2[0] <= 0.0f) || !(fArray2[1] >= 0.0f)) continue;
            return false;
        }
        if (!(fArray[0][1] < 0.0f)) return false;
        if (!(fArray[fArray.length - 1][0] > 0.0f)) return false;
        return true;
    }

    private int[] u(int n, boolean bl) {
        float[][] fArray = this.intervals[n];
        if (fArray.length == 0) {
            return new int[]{-1, -1};
        }
        if (bl) {
            int n2 = -1;
            int n3 = -1;
            for (int i = 0; i < fArray.length; ++i) {
                if (fArray[i][1] < 0.0f) {
                    n2 = i;
                    continue;
                }
                if (n3 >= 0) continue;
                n3 = i;
            }
            return new int[]{n2, n3};
        }
        int n4 = 0;
        float f = Float.MAX_VALUE;
        for (int i = 0; i < fArray.length; ++i) {
            float f2 = fArray[i][1] < 0.0f ? -fArray[i][1] : 0.0f;
            float f3 = fArray[i][0] > 0.0f ? fArray[i][0] : f2;
            if (!(f2 < f)) continue;
            f = f2;
            n4 = i;
        }
        return new int[]{n4, n4};
    }

    private From e(int[] nArray, int n, int n2) {
        int n3;
        int n4;
        int n5;
        int n6;
        float[] fArray = new float[160];
        Arrays.fill(fArray, Float.NaN);
        for (n6 = 0; n6 < 160; ++n6) {
            n5 = nArray[n6 * 2 + n2];
            float[][] fArray2 = this.intervals[n6];
            if (n5 == -2 && fArray2.length > 0 && (n2 == 0 ? fArray2[0][0] < 0.0f : fArray2[fArray2.length - 1][1] > 0.0f)) {
                fArray[n6] = 0.0f;
            }
            if (n5 < 0) continue;
            if (n2 == 0 && n5 > 0) {
                fArray[n6] = (fArray2[n5 - 1][1] + fArray2[n5][0]) * 0.5f;
            }
            if (n2 != 1 || n5 >= fArray2.length - 1) continue;
            fArray[n6] = (fArray2[n5][1] + fArray2[n5 + 1][0]) * 0.5f;
        }
        n6 = -1;
        n5 = -1;
        int n7 = -1;
        int n8 = -1;
        for (n4 = 0; n4 <= 160; ++n4) {
            int n9 = n3 = n4 < 160 && !Float.isNaN(fArray[n4]) ? 1 : 0;
            if (n3 == 0) continue;
            if (n7 >= 0 && n4 - n8 - 1 > 5) {
                if (n8 - n7 > n5 - n6) {
                    n6 = n7;
                    n5 = n8;
                }
                n7 = -1;
            }
            if (n7 < 0) {
                n7 = n4;
            }
            n8 = n4;
        }
        if (n7 >= 0 && n8 - n7 > n5 - n6) {
            n6 = n7;
            n5 = n8;
        }
        if (n6 < 0 || (float)(n5 - n6 + 1) < 12.799999f || n5 <= n) return null;
        for (n4 = n6 + 1; n4 < n5; ++n4) {
            if (!Float.isNaN(fArray[n4])) continue;
            n3 = n4 - 1;
            int n10 = n4 + 1;
            while (Float.isNaN(fArray[n10])) {
                ++n10;
            }
            fArray[n4] = n2 == 0 ? Math.min(fArray[n3], fArray[n10]) : Math.max(fArray[n3], fArray[n10]);
        }
        return new From(n6, n5, fArray);
    }

    private boolean g(From from, int n, int n2, int n3) {
        float f = from.edge()[n2];
        boolean bl = n == 0;
        for (int i = 1; i <= 2; ++i) {
            int n4 = n2 + n3 * i;
            if (n4 < 0 || n4 >= 160) {
                return false;
            }
            for (float[] fArray : this.intervals[n4]) {
                if (!(bl ? fArray[0] < f : fArray[1] > f)) continue;
                return true;
            }
        }
        return false;
    }

    private void A(int[] nArray, int n, float[] fArray, float[] fArray2) {
        float f;
        float f2 = fArray2[0] - fArray[0];
        float f3 = fArray2[1] - fArray[1];
        float f4 = fArray2[2] - fArray[2];
        float f5 = (float)Math.sqrt(f2 * f2 + f3 * f3 + f4 * f4);
        if (f5 < 1.0E-4f || (double)(f = (float)Math.acos(Math.max(-1.0f, Math.min(1.0f, -f3 / f5)))) < Math.toRadians(40.0)) return;
        float f6 = f4;
        float f7 = -f2;
        float f8 = (float)Math.sqrt(f6 * f6 + f7 * f7);
        if (f8 < 1.0E-5f) {
            f6 = 0.0f;
            f7 = 1.0f;
            f8 = 1.0f;
        }
        f6 /= f8;
        f7 /= f8;
        float f9 = f - (float)Math.toRadians(10.0);
        float f10 = (float)Math.cos(f9);
        float f11 = (float)Math.sin(f9);
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray[i] != n) continue;
            Intervals.T(this.mesh.pos, i * 3, fArray, f6, f7, f10, f11);
            Intervals.T(this.mesh.nrm, i * 3, null, f6, f7, f10, f11);
        }
        float[] fArray3 = (float[])fArray2.clone();
        Intervals.T(fArray3, 0, fArray, f6, f7, f10, f11);
        System.arraycopy(fArray3, 0, fArray2, 0, 3);
    }

    private static void T(float[] fArray, int n, float[] fArray2, float f, float f2, float f3, float f4) {
        float f5 = fArray[n] - (fArray2 == null ? 0.0f : fArray2[0]);
        float f6 = fArray[n + 1] - (fArray2 == null ? 0.0f : fArray2[1]);
        float f7 = fArray[n + 2] - (fArray2 == null ? 0.0f : fArray2[2]);
        float f8 = f * f5 + f2 * f7;
        float f9 = -f2 * f6;
        float f10 = f2 * f5 - f * f7;
        float f11 = f * f6;
        float f12 = f5 * f3 + f9 * f4 + f * f8 * (1.0f - f3);
        float f13 = f6 * f3 + f10 * f4;
        float f14 = f7 * f3 + f11 * f4 + f2 * f8 * (1.0f - f3);
        fArray[n] = f12 + (fArray2 == null ? 0.0f : fArray2[0]);
        fArray[n + 1] = f13 + (fArray2 == null ? 0.0f : fArray2[1]);
        fArray[n + 2] = f14 + (fArray2 == null ? 0.0f : fArray2[2]);
    }

    private int V(int[] nArray, int n, int n2) {
        float f;
        int n3 = 154;
        int n4 = Math.max(n2, n + 1);
        int n5 = -1;
        float f2 = Float.MAX_VALUE;
        for (int i = n4; i < n3; ++i) {
            f = this.h(nArray, i);
            if (!(f > 0.0f) || !(f < 0.0f)) continue;
            f2 = f;
            n5 = i;
        }
        if (n5 < 0) {
            return -1;
        }
        float f3 = 0.0f;
        f = this.h(nArray, n4);
        for (int i = n5 + 1; i < 160; ++i) {
            f3 = Math.max(f3, this.h(nArray, i));
        }
        float f4 = (float)(160 - n5) * this.step;
        if (!(0.0f < f3 * 0.75f)) return -1;
        if (!(0.0f < f * 0.8f)) return -1;
        boolean bl = true;
        boolean bl2 = bl;
        if (!bl2) return -1;
        if (!(f4 > this.height * 0.08f)) return -1;
        if (!(f4 < this.height * 0.45f)) return -1;
        int n6 = n5;
        return n6;
    }

    private float h(int[] nArray, int n) {
        int n2 = nArray[n * 2];
        if (n2 < 0) {
            return 0.0f;
        }
        float f = this.intervals[n][n2][1] - this.intervals[n][n2][0];
        return f;
    }

    private int t(float f, float f2) {
        int n = Math.max(0, Math.min(159, (int)(f2 / this.step)));
        for (int i = 0; i < 160; ++i) {
            for (int n2 : new int[]{n - i, n + i}) {
                if (n2 < 0 || n2 >= 160 || this.intervals[n2].length == 0) continue;
                float[][] fArray = this.intervals[n2];
                int n3 = 0;
                float f3 = Float.MAX_VALUE;
                for (int j = 0; j < fArray.length; ++j) {
                    float f4 = f < fArray[j][0] ? fArray[j][0] - f : (f > fArray[j][1] ? f - fArray[j][1] : 0.0f);
                    if (!(f4 < f3)) continue;
                    f3 = f4;
                    n3 = j;
                }
                return this.labels[n2][n3];
            }
        }
        return 1;
    }

    private float f(int[] nArray, int n) {
        int n2 = 0;
        for (int n3 : nArray) {
            if (n3 != n) continue;
            ++n2;
        }
        return (float)n2 / (float)Math.max(1, nArray.length);
    }

    private float[] X(int[] nArray, int n, float f, float f2) {
        float[] fArray;
        double d = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        int n2 = 0;
        for (int i = 0; i < 2 && n2 == 0; ++i) {
            for (int j = 0; j < nArray.length; ++j) {
                float f3 = this.mesh.pos[j * 3 + 1];
                if (nArray[j] != n || i == 0 && (f3 < f || f3 > f2)) continue;
                d += (double)this.mesh.pos[j * 3];
                d2 += (double)f3;
                d3 += (double)this.mesh.pos[j * 3 + 2];
                ++n2;
            }
        }
        if (n2 == 0) {
            fArray = new float[3];
            return fArray;
        } else {
            float[] fArray2 = new float[3];
            fArray2[0] = (float)(d / (double)n2);
            fArray2[1] = (float)(d2 / (double)n2);
            fArray = fArray2;
            fArray2[2] = (float)(d3 / (double)n2);
        }
        return fArray;
    }

    private float[] I(float[] fArray, float[] fArray2, float f) {
        float f2 = (float)Math.sqrt(fArray2[0] * fArray2[0] + fArray2[1] * fArray2[1] + fArray2[2] * fArray2[2]);
        float[] fArray3 = new float[this.mesh.vertices];
        if (f2 < 1.0E-5f) {
            return fArray3;
        }
        for (int i = 0; i < fArray3.length; ++i) {
            float f3 = ((this.mesh.pos[i * 3] - fArray[0]) * fArray2[0] + (this.mesh.pos[i * 3 + 1] - fArray[1]) * fArray2[1] + (this.mesh.pos[i * 3 + 2] - fArray[2]) * fArray2[2]) / f2;
            float f4 = Math.max(0.0f, Math.min(1.0f, (f3 + f) / (2.0f * f)));
            fArray3[i] = f4 * f4 * (3.0f - 2.0f * f4);
        }
        return fArray3;
    }

    private float[] L(float f, float f2) {
        float[] fArray = new float[this.mesh.vertices];
        for (int i = 0; i < fArray.length; ++i) {
            float f3 = Math.max(0.0f, Math.min(1.0f, (f + f2 - this.mesh.pos[i * 3 + 1]) / (2.0f * f2)));
            fArray[i] = f3 * f3 * (3.0f - 2.0f * f3);
        }
        return fArray;
    }

    private static int lmbd$slice$0(float[] fArray, float[] fArray2) {
        return Float.compare(fArray[0], fArray2[0]);
    }
}
