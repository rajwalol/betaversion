package krispy.util;

import java.nio.ByteBuffer;

public final class GaussianKernel {
    public static final int UNIFORM_BYTES = 144;

    private GaussianKernel() {
    }

    public static void write(ByteBuffer byteBuffer, int n) {
        int n2;
        double d = (double)Math.max(6, Math.min(28, n)) / 6.0;
        int n3 = Math.min(14, (int)Math.ceil(d * 3.0));
        double[] dArray = new double[15];
        double d2 = 0.0;
        for (n2 = 0; n2 <= n3; ++n2) {
            dArray[n2] = Math.exp(-0.5 * (double)n2 * (double)n2 / (d * d));
            d2 += dArray[n2] * (double)(n2 == 0 ? 1 : 2);
        }
        for (n2 = 0; n2 < 144; n2 += 4) {
            byteBuffer.putFloat(n2, 0.0f);
        }
        byteBuffer.putFloat(16, (float)(dArray[0] / d2));
        for (n2 = 1; n2 <= 7; ++n2) {
            int n4 = n2 * 2 - 1;
            double d3 = dArray[n4] + dArray[n4 + 1];
            int n5 = 16 + n2 * 16;
            byteBuffer.putFloat(n5, (float)(d3 / d2));
            byteBuffer.putFloat(n5 + 4, d3 == 0.0 ? (float)n4 : (float)((double)n4 + dArray[n4 + 1] / d3));
        }
    }
}
