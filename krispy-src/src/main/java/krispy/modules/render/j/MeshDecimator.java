package krispy.modules.render.j;

import java.util.Arrays;
import krispy.modules.render.j.VertexCount;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class MeshDecimator {
    private static final double FLIP_LIMIT = 0.25;
    private static final int DEBRIS = 10;
    private final int nv;
    private final double[] pos;
    private final int[] tri;
    private final boolean[] triDead;
    private final int[][] around;
    private final int[] aroundCount;
    private final double[] quad;
    private final int[] version;
    private final boolean[] vertDead;
    private final int[] mark;
    private final int[] mark2;
    private int stamp;
    private int live;
    private boolean relaxed;
    private final double lengthWeight;
    private float[] heapCost = new float[1024];
    private int[] heapA = new int[1024];
    private int[] heapB = new int[1024];
    private int[] heapVa = new int[1024];
    private int[] heapVb = new int[1024];
    private int heapSize;
    private final double[] best = new double[3];
    private static final String rpTWtydngo9fnatLV = "7870883619669034244";

    MeshDecimator(VertexCount vertexCount) {
        int n;
        int n2;
        this.nv = vertexCount.vertexCount;
        int n3 = vertexCount.triCount;
        this.pos = new double[this.nv * 3];
        for (n2 = 0; n2 < this.nv * 3; ++n2) {
            this.pos[n2] = vertexCount.pos[n2];
        }
        this.tri = Arrays.copyOf(vertexCount.tris, n3 * 3);
        this.triDead = new boolean[n3];
        this.aroundCount = new int[this.nv];
        for (n2 = 0; n2 < n3 * 3; ++n2) {
            int n4 = this.tri[n2];
            this.aroundCount[n4] = this.aroundCount[n4] + 1;
        }
        this.around = new int[this.nv][];
        for (n2 = 0; n2 < this.nv; ++n2) {
            this.around[n2] = new int[Math.max(4, this.aroundCount[n2] + 2)];
        }
        Arrays.fill(this.aroundCount, (byte)0);
        for (n2 = 0; n2 < n3; ++n2) {
            for (int i = 0; i < 3; ++i) {
                int n5 = n = this.tri[n2 * 3 + i];
                int n6 = this.aroundCount[n5];
                this.aroundCount[n5] = n6 + 1;
                this.around[n][n6] = n2;
            }
        }
        this.quad = new double[this.nv * 10];
        this.version = new int[this.nv];
        this.vertDead = new boolean[this.nv];
        this.mark = new int[this.nv];
        this.mark2 = new int[this.nv];
        this.live = n3;
        double d = 0.0;
        for (n = 0; n < n3; ++n) {
            int n7 = this.tri[n * 3 + 1];
            int n8 = this.tri[n * 3];
            double d2 = this.pos[n7 * 3 + 1] - this.pos[n8 * 3 + 1];
            int n9 = this.tri[n * 3 + 2];
            double d3 = this.pos[n9 * 3 + 2] - this.pos[n8 * 3 + 2];
            double d4 = this.pos[n7 * 3 + 2] - this.pos[n8 * 3 + 2];
            double d5 = this.pos[n9 * 3 + 1] - this.pos[n8 * 3 + 1];
            double d6 = d2 * d3 - d4 * d5;
            double d7 = this.pos[n9 * 3] - this.pos[n8 * 3];
            double d8 = this.pos[n7 * 3] - this.pos[n8 * 3];
            double d9 = d4 * d7 - d8 * d3;
            double d10 = d8 * d5 - d2 * d7;
            double d11 = Math.sqrt(d6 * d6 + d9 * d9 + d10 * d10);
            if (d11 < 1.0E-12) continue;
            double d12 = d11 * 0.5;
            d += d12;
            double d13 = -((d6 /= d11) * this.pos[n8 * 3] + (d9 /= d11) * this.pos[n8 * 3 + 1] + (d10 /= d11) * this.pos[n8 * 3 + 2]);
            this.D(n8, d6, d9, d10, d13, d12);
            this.D(n7, d6, d9, d10, d13, d12);
            this.D(n9, d6, d9, d10, d13, d12);
        }
        this.lengthWeight = n3 > 0 ? 0.04 * d / (double)n3 : 0.0;
        this.B();
        this.X();
    }

    private void X() {
        this.heapSize = 0;
        for (int i = 0; i < this.triDead.length; ++i) {
            if (this.triDead[i]) continue;
            for (int j = 0; j < 3; ++j) {
                int n = this.tri[i * 3 + j];
                int n2 = this.tri[i * 3 + (j + 1) % 3];
                if (n >= n2 && this.d(i, n, n2)) continue;
                this.s(n, n2);
            }
        }
    }

    private void B() {
        int n;
        int n2 = this.triDead.length;
        int[] nArray = new int[this.nv];
        int n3 = 0;
        while (n3 < this.nv) {
            nArray[n3] = n3++;
        }
        for (int i = 0; i < n2; ++i) {
            n = MeshDecimator.f(nArray, this.tri[i * 3]);
            for (int j = 1; j < 3; ++j) {
                int n4 = MeshDecimator.f(nArray, this.tri[i * 3 + j]);
                if (n == n4) continue;
                nArray[n4] = n;
            }
        }
        int[] nArray2 = new int[this.nv];
        for (n = 0; n < n2; ++n) {
            int n5 = MeshDecimator.f(nArray, this.tri[n * 3]);
            nArray2[n5] = nArray2[n5] + 1;
        }
        for (n = 0; n < n2; ++n) {
            if (nArray2[MeshDecimator.f(nArray, this.tri[n * 3])] >= 10) continue;
            this.triDead[n] = true;
            --this.live;
        }
    }

    private static int f(int[] nArray, int n) {
        while (nArray[n] != n) {
            nArray[n] = nArray[nArray[n]];
            n = nArray[n];
        }
        return n;
    }

    private boolean d(int n, int n2, int n3) {
        int[] nArray = this.around[n2];
        for (int i = 0; i < this.aroundCount[n2]; ++i) {
            int n4 = nArray[i];
            if (n4 == n) continue;
            for (int j = 0; j < 3; ++j) {
                if (this.tri[n4 * 3 + j] != n3 || this.tri[n4 * 3 + (j + 1) % 3] != n2) continue;
                return true;
            }
        }
        return false;
    }

    private void D(int n, double d, double d2, double d3, double d4, double d5) {
        int n2 = n * 10;
        this.quad[n2] = this.quad[n2] + d5 * d * d;
        this.quad[n2 + 1] = this.quad[n2 + 1] + d5 * d * d2;
        this.quad[n2 + 2] = this.quad[n2 + 2] + d5 * d * d3;
        this.quad[n2 + 3] = this.quad[n2 + 3] + d5 * d * d4;
        this.quad[n2 + 4] = this.quad[n2 + 4] + d5 * d2 * d2;
        this.quad[n2 + 5] = this.quad[n2 + 5] + d5 * d2 * d3;
        this.quad[n2 + 6] = this.quad[n2 + 6] + d5 * d2 * d4;
        this.quad[n2 + 7] = this.quad[n2 + 7] + d5 * d3 * d3;
        this.quad[n2 + 8] = this.quad[n2 + 8] + d5 * d3 * d4;
        this.quad[n2 + 9] = this.quad[n2 + 9] + d5 * d4 * d4;
    }

    int u() {
        return this.live;
    }

    void t(int n) {
        this.N(n);
        if (this.live <= n || this.relaxed) return;
        this.relaxed = true;
        this.X();
        this.N(n);
    }

    private void N(int n) {
        while (this.live > n && this.heapSize > 0) {
            int n2 = this.heapA[0];
            int n3 = this.heapB[0];
            int n4 = this.heapVa[0];
            int n5 = this.heapVb[0];
            this.r();
            if (this.vertDead[n2] || this.vertDead[n3] || this.version[n2] != n4 || this.version[n3] != n5) continue;
            this.T(n2, n3);
            double d = this.best[0];
            double d2 = this.best[1];
            double d3 = this.best[2];
            if (!this.Q(n2, n3, d, d2, d3)) continue;
            this.W(n2, n3, d, d2, d3);
        }
    }

    VertexCount J() {
        int n;
        int n2;
        int[] nArray = new int[this.nv];
        Arrays.fill(nArray, -1);
        int n3 = 0;
        int[] nArray2 = new int[this.live * 3];
        int n4 = 0;
        for (int i = 0; i < this.triDead.length; ++i) {
            if (this.triDead[i]) continue;
            for (n2 = 0; n2 < 3; ++n2) {
                n = this.tri[i * 3 + n2];
                if (nArray[n] < 0) {
                    nArray[n] = n3++;
                }
                nArray2[n4 * 3 + n2] = nArray[n];
            }
            ++n4;
        }
        float[] fArray = new float[n3 * 3];
        for (n2 = 0; n2 < this.nv; ++n2) {
            n = nArray[n2];
            if (n < 0) continue;
            fArray[n * 3] = (float)this.pos[n2 * 3];
            fArray[n * 3 + 1] = (float)this.pos[n2 * 3 + 1];
            fArray[n * 3 + 2] = (float)this.pos[n2 * 3 + 2];
        }
        return new VertexCount(fArray, n3, nArray2, n4);
    }

    private float T(int n, int n2) {
        double d;
        double d2;
        double d3;
        double d4;
        double d5;
        double d6;
        double d7;
        double[] dArray = this.quad;
        int n3 = n * 10;
        int n4 = n2 * 10;
        double d8 = dArray[n3] + dArray[n4];
        double d9 = dArray[n3 + 1] + dArray[n4 + 1];
        double d10 = dArray[n3 + 2] + dArray[n4 + 2];
        double d11 = dArray[n3 + 3] + dArray[n4 + 3];
        double d12 = dArray[n3 + 4] + dArray[n4 + 4];
        double d13 = dArray[n3 + 5] + dArray[n4 + 5];
        double d14 = dArray[n3 + 6] + dArray[n4 + 6];
        double d15 = dArray[n3 + 7] + dArray[n4 + 7];
        double d16 = dArray[n3 + 8] + dArray[n4 + 8];
        double d17 = dArray[n3 + 9] + dArray[n4 + 9];
        double d18 = this.pos[n * 3];
        double d19 = this.pos[n * 3 + 1];
        double d20 = this.pos[n * 3 + 2];
        double d21 = this.pos[n2 * 3];
        double d22 = this.pos[n2 * 3 + 1];
        double d23 = this.pos[n2 * 3 + 2];
        double d24 = d21 - d18;
        double d25 = d22 - d19;
        double d26 = d23 - d20;
        double d27 = d24 * d24 + d25 * d25 + d26 * d26;
        double d28 = d8 * (d12 * d15 - d13 * d13) - d9 * (d9 * d15 - d13 * d10) + d10 * (d9 * d13 - d12 * d10);
        double d29 = Math.abs(d8 * d12 * d15) + 1.0E-30;
        double d30 = Double.MAX_VALUE;
        if (Math.abs(d28) > 1.0E-9 * d29 && (d7 = (d18 + d21) * 0.5 - (d6 = -(d5 = 1.0 / d28) * (d11 * (d12 * d15 - d13 * d13) - d9 * (d14 * d15 - d13 * d16) + d10 * (d14 * d13 - d12 * d16)))) * d7 + (d4 = (d19 + d22) * 0.5 - (d3 = -d5 * (d8 * (d14 * d15 - d16 * d13) - d11 * (d9 * d15 - d13 * d10) + d10 * (d9 * d16 - d14 * d10)))) * d4 + (d2 = (d20 + d23) * 0.5 - (d = -d5 * (d8 * (d12 * d16 - d13 * d14) - d9 * (d9 * d16 - d14 * d10) + d11 * (d9 * d13 - d12 * d10)))) * d2 <= d27) {
            d30 = MeshDecimator.q(d8, d9, d10, d11, d12, d13, d14, d15, d16, d17, d6, d3, d);
            this.best[0] = d6;
            this.best[1] = d3;
            this.best[2] = d;
        }
        if (d30 != Double.MAX_VALUE) return (float)(Math.max(0.0, d30) + this.lengthWeight * d27);
        for (int i = 0; i < 3; ++i) {
            double d31 = (double)i * 0.5;
            double d32 = d18 + d24 * d31;
            double d33 = d19 + d25 * d31;
            double d34 = d20 + d26 * d31;
            double d35 = MeshDecimator.q(d8, d9, d10, d11, d12, d13, d14, d15, d16, d17, d32, d33, d34);
            if (!(d35 < d30)) continue;
            d30 = d35;
            this.best[0] = d32;
            this.best[1] = d33;
            this.best[2] = d34;
        }
        return (float)(Math.max(0.0, d30) + this.lengthWeight * d27);
    }

    private static double q(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12, double d13) {
        return d * d11 * d11 + 2.0 * d2 * d11 * d12 + 2.0 * d3 * d11 * d13 + 2.0 * d4 * d11 + d5 * d12 * d12 + 2.0 * d6 * d12 * d13 + 2.0 * d7 * d12 + d8 * d13 * d13 + 2.0 * d9 * d13 + d10;
    }

    private boolean Q(int n, int n2, double d, double d2, double d3) {
        int n3;
        int n4;
        int n5;
        int n6;
        int n7 = ++this.stamp;
        int n8 = 0;
        int[] nArray = this.around[n];
        for (n6 = 0; n6 < this.aroundCount[n]; ++n6) {
            int n9 = nArray[n6];
            if (this.triDead[n9]) continue;
            n5 = 0;
            for (n4 = 0; n4 < 3; ++n4) {
                n3 = this.tri[n9 * 3 + n4];
                if (n3 == n2) {
                    n5 = 1;
                }
                if (n3 == n) continue;
                this.mark[n3] = n7;
            }
            if (n5 == 0) continue;
            ++n8;
        }
        if (n8 == 0) return false;
        if (n8 > 2) return false;
        n6 = 0;
        int[] nArray2 = this.around[n2];
        for (n5 = 0; n5 < this.aroundCount[n2]; ++n5) {
            n4 = nArray2[n5];
            if (this.triDead[n4]) continue;
            for (n3 = 0; n3 < 3; ++n3) {
                int n10 = this.tri[n4 * 3 + n3];
                if (n10 == n2 || n10 == n || this.mark[n10] != n7 || this.mark2[n10] == n7) continue;
                this.mark2[n10] = n7;
                ++n6;
            }
        }
        if (n6 != n8) {
            return false;
        }
        if (!this.E(n, n2, d, d2, d3)) return false;
        if (!this.E(n2, n, d, d2, d3)) return false;
        return true;
    }

    private boolean E(int n, int n2, double d, double d2, double d3) {
        int[] nArray = this.around[n];
        for (int i = 0; i < this.aroundCount[n]; ++i) {
            double d4;
            double d5;
            double d6;
            double d7;
            double d8;
            int n3 = nArray[i];
            if (this.triDead[n3]) continue;
            int n4 = this.tri[n3 * 3];
            int n5 = this.tri[n3 * 3 + 1];
            int n6 = this.tri[n3 * 3 + 2];
            if (n4 == n2 || n5 == n2 || n6 == n2) continue;
            double d9 = this.pos[n4 * 3];
            double d10 = this.pos[n4 * 3 + 1];
            double d11 = this.pos[n4 * 3 + 2];
            double d12 = this.pos[n5 * 3];
            double d13 = this.pos[n5 * 3 + 1];
            double d14 = this.pos[n5 * 3 + 2];
            double d15 = this.pos[n6 * 3];
            double d16 = this.pos[n6 * 3 + 1];
            double d17 = this.pos[n6 * 3 + 2];
            double d18 = (d13 - d10) * (d17 - d11) - (d14 - d11) * (d16 - d10);
            double d19 = (d14 - d11) * (d15 - d9) - (d12 - d9) * (d17 - d11);
            double d20 = (d12 - d9) * (d16 - d10) - (d13 - d10) * (d15 - d9);
            if (n4 == n) {
                d9 = d;
                d10 = d2;
                d11 = d3;
            } else if (n5 == n) {
                d12 = d;
                d13 = d2;
                d14 = d3;
            } else {
                d15 = d;
                d16 = d2;
                d17 = d3;
            }
            double d21 = d12 - d9;
            double d22 = d13 - d10;
            double d23 = d14 - d11;
            double d24 = d15 - d9;
            double d25 = d16 - d10;
            double d26 = d17 - d11;
            double d27 = d22 * d26 - d23 * d25;
            double d28 = d23 * d24 - d21 * d26;
            double d29 = d21 * d25 - d22 * d24;
            double d30 = Math.sqrt(d18 * d18 + d19 * d19 + d20 * d20);
            double d31 = Math.sqrt(d27 * d27 + d28 * d28 + d29 * d29);
            if (d31 < 1.0E-14) {
                return false;
            }
            double d32 = d8 = this.relaxed ? 0.0 : 0.25;
            if (d30 > 1.0E-14 && d18 * d27 + d19 * d28 + d20 * d29 < d8 * d30 * d31) {
                return false;
            }
            if (this.relaxed || !(d31 * 3.4641016 < 0.06 * (d7 = d21 * d21 + d22 * d22 + d23 * d23 + d24 * d24 + d25 * d25 + d26 * d26 + (d6 = d15 - d12) * d6 + (d5 = d16 - d13) * d5 + (d4 = d17 - d14) * d4))) continue;
            return false;
        }
        return true;
    }

    private void W(int n, int n2, double d, double d2, double d3) {
        int n3;
        int n4;
        int n5;
        this.pos[n2 * 3] = d;
        this.pos[n2 * 3 + 1] = d2;
        this.pos[n2 * 3 + 2] = d3;
        for (int i = 0; i < 10; ++i) {
            this.quad[n2 * 10 + i] = this.quad[n2 * 10 + i] + this.quad[n * 10 + i];
        }
        int[] nArray = this.around[n];
        for (n5 = 0; n5 < this.aroundCount[n]; ++n5) {
            int n6 = nArray[n5];
            if (this.triDead[n6]) continue;
            n4 = n6 * 3;
            if (this.tri[n4] != n2 && this.tri[n4 + 1] != n2 && this.tri[n4 + 2] != n2) {
                for (n3 = 0; n3 < 3; ++n3) {
                    if (this.tri[n4 + n3] != n) continue;
                    this.tri[n4 + n3] = n2;
                }
                this.Y(n2, n6);
                continue;
            }
            this.triDead[n6] = true;
            --this.live;
        }
        this.vertDead[n] = true;
        this.aroundCount[n] = 0;
        int n7 = n;
        this.version[n7] = this.version[n7] + 1;
        int n8 = n2;
        this.version[n8] = this.version[n8] + 1;
        this.R(n2);
        n5 = ++this.stamp;
        int[] nArray2 = this.around[n2];
        for (n4 = 0; n4 < this.aroundCount[n2]; ++n4) {
            n3 = nArray2[n4];
            for (int i = 0; i < 3; ++i) {
                int n9 = this.tri[n3 * 3 + i];
                if (n9 == n2 || this.mark[n9] == n5) continue;
                this.mark[n9] = n5;
                this.s(n2, n9);
            }
        }
    }

    private void Y(int n, int n2) {
        int[] nArray = this.around[n];
        if (this.aroundCount[n] == nArray.length) {
            nArray = Arrays.copyOf(nArray, nArray.length * 2);
            this.around[n] = nArray;
        }
        int n3 = n;
        int n4 = this.aroundCount[n3];
        this.aroundCount[n3] = n4 + 1;
        nArray[n4] = n2;
    }

    private void R(int n) {
        int[] nArray = this.around[n];
        int n2 = 0;
        for (int i = 0; i < this.aroundCount[n]; ++i) {
            if (this.triDead[nArray[i]]) continue;
            nArray[n2++] = nArray[i];
        }
        this.aroundCount[n] = n2;
    }

    private void s(int n, int n2) {
        int n3;
        int n4;
        float f = this.T(n, n2);
        if (this.heapSize == this.heapCost.length) {
            n4 = this.heapSize * 2;
            this.heapCost = Arrays.copyOf(this.heapCost, n4);
            this.heapA = Arrays.copyOf(this.heapA, n4);
            this.heapB = Arrays.copyOf(this.heapB, n4);
            this.heapVa = Arrays.copyOf(this.heapVa, n4);
            this.heapVb = Arrays.copyOf(this.heapVb, n4);
        }
        n4 = this.heapSize++;
        while (n4 > 0 && !(this.heapCost[n3 = n4 - 1 >> 1] <= f)) {
            this.V(n3, n4);
            n4 = n3;
        }
        this.heapCost[n4] = f;
        this.heapA[n4] = n;
        this.heapB[n4] = n2;
        this.heapVa[n4] = this.version[n];
        this.heapVb[n4] = this.version[n2];
    }

    private void r() {
        int n;
        int n2;
        if ((n2 = --this.heapSize) == 0) return;
        float f = this.heapCost[n2];
        int n3 = this.heapA[n2];
        int n4 = this.heapB[n2];
        int n5 = this.heapVa[n2];
        int n6 = this.heapVb[n2];
        int n7 = 0;
        while ((n = n7 * 2 + 1) < n2) {
            int n8;
            int n9 = n + 1;
            int n10 = n8 = n9 < n2 && this.heapCost[n9] < this.heapCost[n] ? n9 : n;
            if (this.heapCost[n8] >= f) break;
            this.V(n8, n7);
            n7 = n8;
        }
        this.heapCost[n7] = f;
        this.heapA[n7] = n3;
        this.heapB[n7] = n4;
        this.heapVa[n7] = n5;
        this.heapVb[n7] = n6;
    }

    private void V(int n, int n2) {
        this.heapCost[n2] = this.heapCost[n];
        this.heapA[n2] = this.heapA[n];
        this.heapB[n2] = this.heapB[n];
        this.heapVa[n2] = this.heapVa[n];
        this.heapVb[n2] = this.heapVb[n];
    }
}
