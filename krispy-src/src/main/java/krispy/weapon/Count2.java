package krispy.weapon;

public final class Count2 {
    public final int count;
    public final float[] pos;
    public final float[] nrm;
    public final float[] uv;
    public final byte[] joint;
    public final float[] triA;
    public final float[] triB;
    private int n;

    private Count2(int n) {
        this.pos = new float[n * 3];
        this.nrm = new float[n * 3];
        this.uv = new float[n * 2];
        this.joint = new byte[n];
        this.triA = new float[n * 4];
        this.triB = new float[n * 4];
        this.count = n;
    }

    public static Count2 build(boolean bl) {
        float f = bl ? 3.0f : 4.0f;
        int n = 2 * (int)(f * 4.0f + f * 12.0f + 48.0f);
        Count2 count2 = new Count2(n * 4 * 6);
        count2.box(0, 32, 48, -1.0f, -2.0f, -2.0f, f, 12.0f, 4.0f, 0.0f, 11);
        count2.box(0, 48, 48, -1.0f, -2.0f, -2.0f, f, 12.0f, 4.0f, 0.25f, 23);
        float f2 = bl ? -2.0f : -3.0f;
        count2.box(1, 40, 16, f2, -2.0f, -2.0f, f, 12.0f, 4.0f, 0.0f, 37);
        count2.box(1, 40, 32, f2, -2.0f, -2.0f, f, 12.0f, 4.0f, 0.25f, 53);
        return count2;
    }

    private void box(int n, int n2, int n3, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n4) {
        float f8 = f + f4 + f7;
        float f9 = f2 + f5 + f7;
        float f10 = f3 + f6 + f7;
        float[] fArray = new float[]{f -= f7, f2 -= f7, f3 -= f7};
        float[] fArray2 = new float[]{f8, f2, f3};
        float[] fArray3 = new float[]{f8, f9, f3};
        float[] fArray4 = new float[]{f, f9, f3};
        float[] fArray5 = new float[]{f, f2, f10};
        float[] fArray6 = new float[]{f8, f2, f10};
        float[] fArray7 = new float[]{f8, f9, f10};
        float[] fArray8 = new float[]{f, f9, f10};
        float f11 = n2;
        float f12 = (float)n2 + f6;
        float f13 = (float)n2 + f6 + f4;
        float f14 = (float)n2 + f6 + f4 + f4;
        float f15 = (float)n2 + f6 + f4 + f6;
        float f16 = (float)n2 + f6 + f4 + f6 + f4;
        float f17 = n3;
        float f18 = (float)n3 + f6;
        float f19 = (float)n3 + f6 + f5;
        this.face(n, new float[][]{fArray6, fArray5, fArray, fArray2}, f12, f17, f13, f18, 0.0f, -1.0f, 0.0f, n4);
        this.face(n, new float[][]{fArray3, fArray4, fArray8, fArray7}, f13, f18, f14, f17, 0.0f, 1.0f, 0.0f, n4 + 1);
        this.face(n, new float[][]{fArray, fArray5, fArray8, fArray4}, f11, f18, f12, f19, -1.0f, 0.0f, 0.0f, n4 + 2);
        this.face(n, new float[][]{fArray2, fArray, fArray4, fArray3}, f12, f18, f13, f19, 0.0f, 0.0f, -1.0f, n4 + 3);
        this.face(n, new float[][]{fArray6, fArray2, fArray3, fArray7}, f13, f18, f15, f19, 1.0f, 0.0f, 0.0f, n4 + 4);
        this.face(n, new float[][]{fArray5, fArray6, fArray7, fArray8}, f15, f18, f16, f19, 0.0f, 0.0f, 1.0f, n4 + 5);
    }

    private void face(int n, float[][] fArray, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n2) {
        int n3 = Math.round(Math.abs(f3 - f));
        int n4 = Math.round(Math.abs(f4 - f2));
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n4; ++j) {
                float f8 = (float)i / (float)n3;
                float f9 = (float)(i + 1) / (float)n3;
                float f10 = (float)j / (float)n4;
                float f11 = (float)(j + 1) / (float)n4;
                float[] fArray2 = Count2.lerp(fArray, f8, f10);
                float[] fArray3 = Count2.lerp(fArray, f9, f10);
                float[] fArray4 = Count2.lerp(fArray, f9, f11);
                float[] fArray5 = Count2.lerp(fArray, f8, f11);
                float[] fArray6 = Count2.lerp(fArray, (f8 + f9) * 0.5f, (f10 + f11) * 0.5f);
                float f12 = Count2.hash(i * 131 + j * 977 + n2 * 7919 + n * 104729);
                float f13 = Math.max(0.0f, Math.min(1.0f, (10.0f - fArray6[1]) / 12.0f));
                float f14 = f + (f3 - f) * f8;
                float f15 = f + (f3 - f) * f9;
                float f16 = f2 + (f4 - f2) * f10;
                float f17 = f2 + (f4 - f2) * f11;
                this.vert(n, fArray2, f14, f16, f5, f6, f7, fArray6, f12, f13);
                this.vert(n, fArray3, f15, f16, f5, f6, f7, fArray6, f12, f13);
                this.vert(n, fArray4, f15, f17, f5, f6, f7, fArray6, f12, f13);
                this.vert(n, fArray2, f14, f16, f5, f6, f7, fArray6, f12, f13);
                this.vert(n, fArray4, f15, f17, f5, f6, f7, fArray6, f12, f13);
                this.vert(n, fArray5, f14, f17, f5, f6, f7, fArray6, f12, f13);
            }
        }
    }

    private static float[] lerp(float[][] fArray, float f, float f2) {
        float[] fArray2 = new float[3];
        for (int i = 0; i < 3; ++i) {
            fArray2[i] = (1.0f - f) * (1.0f - f2) * fArray[1][i] + f * (1.0f - f2) * fArray[0][i] + (1.0f - f) * f2 * fArray[2][i] + f * f2 * fArray[3][i];
        }
        return fArray2;
    }

    private void vert(int n, float[] fArray, float f, float f2, float f3, float f4, float f5, float[] fArray2, float f6, float f7) {
        int n2 = this.n++;
        System.arraycopy(fArray, 0, this.pos, n2 * 3, 3);
        this.nrm[n2 * 3] = f3;
        this.nrm[n2 * 3 + 1] = f4;
        this.nrm[n2 * 3 + 2] = f5;
        this.uv[n2 * 2] = f / 64.0f;
        this.uv[n2 * 2 + 1] = f2 / 64.0f;
        this.joint[n2] = (byte)n;
        this.triA[n2 * 4] = fArray2[0];
        this.triA[n2 * 4 + 1] = fArray2[1];
        this.triA[n2 * 4 + 2] = fArray2[2];
        this.triA[n2 * 4 + 3] = f6;
        this.triB[n2 * 4] = f3;
        this.triB[n2 * 4 + 1] = f4;
        this.triB[n2 * 4 + 2] = f5;
        this.triB[n2 * 4 + 3] = f7;
    }

    public int vertices() {
        return this.n;
    }

    static float hash(int n) {
        n = n ^ 0x3D ^ n >>> 16;
        n *= 9;
        n ^= n >>> 4;
        n *= 668265261;
        n ^= n >>> 15;
        return (float)(n & 0xFFFFFF) / 1.6777216E7f;
    }
}
