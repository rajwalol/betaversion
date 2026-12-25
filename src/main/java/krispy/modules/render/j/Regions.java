package krispy.modules.render.j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import krispy.modules.render.j.Height;
import krispy.modules.render.j.Nodes;
import krispy.modules.render.j.ModelDecoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Regions {
    private static final int SIZE = 2048;
    private static final int PAD = 4;
    private static final int MAX_SIDE = 8192;
    final int width;
    final int height;
    private final int[] pixels;
    private final Map<Integer, float[]> regions = new HashMap<Integer, float[]>();
    private final Map<Integer, int[]> tiles = new HashMap<Integer, int[]>();

    private Regions(int n, int n2) {
        this.width = n;
        this.height = n2;
        this.pixels = new int[n * n2];
    }

    static Regions a(Nodes nodes, Map<Integer, float[]> map, ModelDecoder cl2) throws IOException {
        LinkedHashMap<Integer, Height> linkedHashMap = new LinkedHashMap<Integer, Height>();
        HashMap<Integer, float[]> hashMap = new HashMap<Integer, float[]>();
        HashMap<Integer, int[]> hashMap2 = new HashMap<Integer, int[]>();
        for (Map.Entry<Integer, float[]> entry : map.entrySet()) {
            float[] object = entry.getValue();
            int n = (int)Math.floor((double)(object[0] + 0.001f));
            int n2 = (int)Math.floor((double)(object[1] + 0.001f));
            int n3 = Math.min(8, Math.max(1, (int)Math.ceil((double)(object[2] - 0.001f)) - n));
            int n4 = Math.min(8, Math.max(1, (int)Math.ceil((double)(object[3] - 0.001f)) - n2));
            Height height = Regions.e(Regions.p(nodes, entry.getKey(), cl2), n3, n4);
            hashMap2.put(entry.getKey(), new int[]{n, n2, n3, n4});
            double var14_18 = (object[0] - (float)n) / (float)n3;
            double var15_19 = (object[1] - (float)n2) / (float)n4;
            double var16_20 = (object[2] - (float)n) / (float)n3;
            double var17_21 = (object[3] - (float)n2) / (float)n4;
            int n5 = Regions.M((int)Math.floor((double)(var14_18 * (float)height.width())) - 2, 0, height.width() - 1);
            int n6 = Regions.M((int)Math.floor((double)(var15_19 * (float)height.height())) - 2, 0, height.height() - 1);
            int n7 = Regions.M((int)Math.ceil((double)(var16_20 * (float)height.width())) + 2, n5 + 1, height.width());
            int n8 = Regions.M((int)Math.ceil((double)(var17_21 * (float)height.height())) + 2, n6 + 1, height.height());
            linkedHashMap.put(entry.getKey(), Regions.J(height, n5, n6, n7, n8));
            hashMap.put(entry.getKey(), new float[]{(float)n5 / (float)height.width(), (float)n6 / (float)height.height(), (float)n7 / (float)height.width(), (float)n8 / (float)height.height()});
        }
        double d = 0.0;
        for (Height height : linkedHashMap.values()) {
            d += (double)(height.width() + 8) * (double)(height.height() + 8);
        }
        double d2 = Math.min(1.0, Math.sqrt(3858759.68 / Math.max(1.0, d)));
        while (true) {
            Regions regions;
            if ((regions = Regions.U(linkedHashMap, hashMap, d2)) != null) {
                regions.tiles.putAll(hashMap2);
                return regions;
            }
            d2 *= 0.93;
        }
    }

    private static Height p(Nodes nodes, int n, ModelDecoder cl2) throws IOException {
        byte[] byArray = nodes.d(n);
        Height height = byArray == null ? new Height(4, 4, Regions.H(16, -1)) : cl2.decode(byArray);
        float[] fArray = nodes.U(n);
        if (fArray[0] == 1.0f && fArray[1] == 1.0f && fArray[2] == 1.0f && fArray[3] == 1.0f) {
            return height;
        }
        for (int i = 0; i < 3; ++i) {
            fArray[i] = (float)Math.pow(fArray[i], 0.45454545454545453);
        }
        int[] nArray = new int[height.argb().length];
        for (int i = 0; i < nArray.length; ++i) {
            int n2 = height.argb()[i];
            int n3 = Math.round((float)(n2 >>> 24) * fArray[3]);
            int n4 = Math.round((float)(n2 >> 16 & 0xFF) * fArray[0]);
            int n5 = Math.round((float)(n2 >> 8 & 0xFF) * fArray[1]);
            int n6 = Math.round((float)(n2 & 0xFF) * fArray[2]);
            nArray[i] = n3 << 24 | n4 << 16 | n5 << 8 | n6;
        }
        return new Height(height.width(), height.height(), nArray);
    }

    private static int[] H(int n, int n2) {
        int[] nArray = new int[n];
        Arrays.fill(nArray, n2);
        return nArray;
    }

    private static Height e(Height height, int n, int n2) {
        if (n == 1 && n2 == 1) {
            return height;
        }
        if (height.width() * n > 8192 || height.height() * n2 > 8192) {
            height = Regions.N(height, Math.max(1, Math.min(height.width(), 8192 / n)), Math.max(1, Math.min(height.height(), 8192 / n2)));
        }
        int n3 = height.width() * n;
        int n4 = height.height() * n2;
        int[] nArray = new int[n3 * n4];
        for (int i = 0; i < n4; ++i) {
            for (int j = 0; j < n3; ++j) {
                nArray[i * n3 + j] = height.argb()[i % height.height() * height.width() + j % height.width()];
            }
        }
        return new Height(n3, n4, nArray);
    }

    private static Height J(Height height, int n, int n2, int n3, int n4) {
        int n5 = n3 - n;
        int n6 = n4 - n2;
        int[] nArray = new int[n5 * n6];
        for (int i = 0; i < n6; ++i) {
            System.arraycopy(height.argb(), (n2 + i) * height.width() + n, nArray, i * n5, n5);
        }
        return new Height(n5, n6, nArray);
    }

    private static Regions U(Map<Integer, Height> map, Map<Integer, float[]> map2, double d) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(map.keySet());
        arrayList.sort((arg_0, arg_1) -> Regions.lmbd$tryPack$0(map, arg_0, arg_1));
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        int n4 = 0;
        HashMap<Integer, int[]> hashMap = new HashMap<Integer, int[]>();
        java.util.Iterator<Integer> object = arrayList.iterator();
        while (object.hasNext()) {
            int n5 = object.next();
            Height height = map.get(n5);
            int n6 = Math.max(1, (int)Math.round((double)height.width() * d));
            int n7 = Math.max(1, (int)Math.round((double)height.height() * d));
            if (n + n6 + 8 > 2048) {
                n = 0;
                n2 += n3;
                n3 = 0;
            }
            if (n6 + 8 > 2048 || n2 + n7 + 8 > 2048) {
                return null;
            }
            hashMap.put(n5, new int[]{n + 4, n2 + 4, n6, n7});
            n3 = Math.max(n3, n7 + 8);
            n4 = Math.max(n4, n += n6 + 8);
        }
        Regions regions = new Regions(Regions.T(n4), Regions.T(n2 + n3));
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            int n8 = (Integer)iterator.next();
            int[] nArray = (int[])hashMap.get(n8);
            Height height = Regions.N(map.get(n8), nArray[2], nArray[3]);
            for (int i = -4; i < nArray[3] + 4; ++i) {
                for (int j = -4; j < nArray[2] + 4; ++j) {
                    int n9 = Regions.M(j, 0, nArray[2] - 1);
                    int n10 = Regions.M(i, 0, nArray[3] - 1);
                    regions.pixels[(nArray[1] + i) * regions.width + nArray[0] + j] = height.argb()[n10 * nArray[2] + n9];
                }
            }
            float[] fArray = map2.get(n8);
            regions.regions.put(n8, new float[]{fArray[0], fArray[1], fArray[2], fArray[3], nArray[0], nArray[1], nArray[2], nArray[3]});
        }
        return regions;
    }

    float[] X(int n, float f, float f2) {
        float[] fArray = this.regions.get(n);
        int[] nArray = this.tiles.get(n);
        float f3 = (f - (float)nArray[0]) / (float)nArray[2];
        float f4 = (f2 - (float)nArray[1]) / (float)nArray[3];
        float f5 = (f3 - fArray[0]) / (fArray[2] - fArray[0]);
        float f6 = (f4 - fArray[1]) / (fArray[3] - fArray[1]);
        return new float[]{(fArray[4] + f5 * fArray[6]) / (float)this.width, (fArray[5] + f6 * fArray[7]) / (float)this.height};
    }

    byte[] Z() throws IOException {
        byte[] byArray = new byte[this.pixels.length * 4];
        for (int i = 0; i < this.pixels.length; ++i) {
            int n = i % this.width == 0 ? 0 : this.pixels[i - 1];
            for (int j = 0; j < 4; ++j) {
                byArray[i * 4 + j] = (byte)((this.pixels[i] >>> 24 - j * 8) - (n >>> 24 - j * 8));
            }
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (DeflaterOutputStream deflaterOutputStream = new DeflaterOutputStream((OutputStream)byteArrayOutputStream, new Deflater(9));){
            deflaterOutputStream.write(byArray);
            return byteArrayOutputStream.toByteArray();
        }
    }

    private static Height N(Height height, int n, int n2) {
        Height height2 = height;
        while (height2.width() / 2 >= n && height2.height() / 2 >= n2) {
            height2 = Regions.L(height2);
        }
        return height2.width() == n && height2.height() == n2 ? height2 : Regions.O(height2, n, n2);
    }

    private static Height L(Height height) {
        int n = height.width() / 2;
        int n2 = height.height() / 2;
        int[] nArray = new int[n * n2];
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n; ++j) {
                int[] nArray2 = height.argb();
                int n3 = i * 2 * height.width() + j * 2;
                nArray[i * n + j] = Regions.j(nArray2[n3], nArray2[n3 + 1], nArray2[n3 + height.width()], nArray2[n3 + height.width() + 1]);
            }
        }
        return new Height(n, n2, nArray);
    }

    private static int j(int n, int n2, int n3, int n4) {
        int n5 = 0;
        for (int i = 0; i < 32; i += 8) {
            int n6 = (n >>> i & 0xFF) + (n2 >>> i & 0xFF) + (n3 >>> i & 0xFF) + (n4 >>> i & 0xFF);
            n5 |= (n6 + 2) / 4 << i;
        }
        return n5;
    }

    private static Height O(Height height, int n, int n2) {
        int[] nArray = new int[n * n2];
        int n3 = height.width();
        int n4 = height.height();
        for (int i = 0; i < n2; ++i) {
            float f = Math.max(0.0f, ((float)i + 0.5f) * (float)n4 / (float)n2 - 0.5f);
            int n5 = Math.min(n4 - 1, (int)f);
            int n6 = Math.min(n4 - 1, n5 + 1);
            float f2 = f - (float)n5;
            for (int j = 0; j < n; ++j) {
                float f3 = Math.max(0.0f, ((float)j + 0.5f) * (float)n3 / (float)n - 0.5f);
                int n7 = Math.min(n3 - 1, (int)f3);
                int n8 = Math.min(n3 - 1, n7 + 1);
                float f4 = f3 - (float)n7;
                int[] nArray2 = height.argb();
                int n9 = 0;
                for (int k = 0; k < 32; k += 8) {
                    float f5 = (float)(nArray2[n5 * n3 + n7] >>> k & 0xFF) * (1.0f - f4) + (float)(nArray2[n5 * n3 + n8] >>> k & 0xFF) * f4;
                    float f6 = (float)(nArray2[n6 * n3 + n7] >>> k & 0xFF) * (1.0f - f4) + (float)(nArray2[n6 * n3 + n8] >>> k & 0xFF) * f4;
                    n9 |= Math.round(f5 * (1.0f - f2) + f6 * f2) << k;
                }
                nArray[i * n + j] = n9;
            }
        }
        return new Height(n, n2, nArray);
    }

    private static int M(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static int T(int n) {
        int n2;
        for (n2 = 16; n2 < n; n2 <<= 1) {
        }
        return n2;
    }

    private static int lmbd$tryPack$0(Map map, Integer n, Integer n2) {
        return Integer.compare(((Height)map.get(n2)).height(), ((Height)map.get(n)).height());
    }
}
