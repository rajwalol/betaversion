package krispy.modules.render.j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import krispy.modules.render.j.Height2;
import krispy.modules.render.j.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Height3 {
    static final int WHITE = 16;
    private static final int PAD = 3;
    private static final int MAX = 2048;
    private static final int LEVELS = 5;
    final int width;
    final int height;
    final int[][] mips;
    private final Map<Height2, int[]> rects;
    private static final String a = Height3.a(19, Height3.a("';\u0019+\u001d\u001bW'1Z$\u001e\u001cW%7\u000ej\u0018\u0006\u0003,~\u001bjCXC{&HzEPW\"*\u0016+\u0002"));

    private Height3(int n, int n2, int[][] nArray, Map<Height2, int[]> map) {
        this.width = n;
        this.height = n2;
        this.mips = nArray;
        this.rects = map;
    }

    float w() {
        return 8.0f / (float)this.width;
    }

    float v() {
        return 8.0f / (float)this.height;
    }

    float j(Height2 height2, float f) {
        int[] nArray = this.rects.get(height2);
        return ((float)nArray[0] + f * (float)nArray[2]) / (float)this.width;
    }

    float B(Height2 height2, float f) {
        int[] nArray = this.rects.get(height2);
        return ((float)nArray[1] + f * (float)nArray[3]) / (float)this.height;
    }

    static Height3 L(List<Height2> list) {
        ArrayList<Height2> arrayList = new ArrayList<Height2>();
        for (Height2 height2 : list) {
            if (arrayList.contains(height2)) continue;
            arrayList.add(height2);
        }
        arrayList.sort(Height3::lmbd$pack$0);
        long l = 484L;
        int n = 22;
        for (Height2 object : arrayList) {
            l += (long)(object.T() + 6) * (long)(object.k() + 6);
            n = Math.max(n, object.T() + 6);
        }
        int n2 = Height3.m(Math.max(n, (int)Math.ceil(Math.sqrt(l))));
        while (true) {
            IdentityHashMap<Height2, int[]> identityHashMap = new IdentityHashMap<Height2, int[]>();
            int n3 = 22;
            int n4 = 0;
            int n5 = 22;
            for (Height2 height2 : arrayList) {
                int n6 = height2.T() + 6;
                int n7 = height2.k() + 6;
                if (n3 + n6 > n2) {
                    n3 = 0;
                    n4 += n5;
                    n5 = 0;
                }
                identityHashMap.put(height2, new int[]{n3 + 3, n4 + 3, height2.T(), height2.k()});
                n3 += n6;
                n5 = Math.max(n5, n7);
            }
            int n8 = Height3.m(Math.max(22, n4 + n5));
            if (n8 <= 2048 || n2 >= 2048) {
                if (n8 <= 2048) return Height3.S(n2, n8, arrayList, identityHashMap);
                throw new IllegalStateException(a);
            }
            n2 *= 2;
        }
    }

    private static Height3 S(int n, int n2, List<Height2> list, Map<Height2, int[]> map) {
        int[] nArray = new int[n * n2];
        for (int i = 0; i < 19; ++i) {
            for (int j = 0; j < 19; ++j) {
                nArray[i * n + j] = -1;
            }
        }
        for (Height2 height2 : list) {
            int[] nArray2 = map.get(height2);
            int[] nArray3 = Height3.Q(height2);
            for (int i = -3; i < height2.k() + 3; ++i) {
                int n3 = Math.max(0, Math.min(height2.k() - 1, i));
                for (int j = -3; j < height2.T() + 3; ++j) {
                    int n4 = Math.max(0, Math.min(height2.T() - 1, j));
                    nArray[(nArray2[1] + i) * n + nArray2[0] + j] = nArray3[n3 * height2.T() + n4];
                }
            }
        }
        return new Height3(n, n2, Height3.d(nArray, n, n2), map);
    }

    static int[][] d(int[] nArray, int n, int n2) {
        int n3 = Math.min(5, 1 + (31 - Integer.numberOfLeadingZeros(Math.min(n, n2))));
        int[][] nArrayArray = new int[n3][];
        nArrayArray[0] = nArray;
        int n4 = n;
        int n5 = n2;
        for (int i = 1; i < n3; ++i) {
            nArrayArray[i] = Height3.r(nArrayArray[i - 1], n4, n5);
            n4 = Math.max(1, n4 / 2);
            n5 = Math.max(1, n5 / 2);
        }
        return nArrayArray;
    }

    private static int[] Q(Height2 height2) {
        int n;
        int n2 = height2.T();
        int n3 = height2.k();
        int[] nArray = Arrays.copyOf(height2.pixels, height2.pixels.length);
        boolean[] blArray = new boolean[nArray.length];
        for (n = 0; n < nArray.length; ++n) {
            blArray[n] = nArray[n] >>> 24 != 0;
        }
        for (n = 0; n < 4; ++n) {
            boolean[] blArray2 = (boolean[])blArray.clone();
            for (int i = 0; i < n3; ++i) {
                for (int j = 0; j < n2; ++j) {
                    int n4 = i * n2 + j;
                    if (blArray[n4]) continue;
                    int n5 = 0;
                    int n6 = 0;
                    int n7 = 0;
                    int n8 = 0;
                    for (int k = -1; k <= 1; ++k) {
                        for (int i2 = -1; i2 <= 1; ++i2) {
                            int n9;
                            int n10 = j + i2;
                            int n11 = i + k;
                            if (n10 < 0 || n11 < 0 || n10 >= n2 || n11 >= n3 || !blArray[n9 = n11 * n2 + n10]) continue;
                            n5 += nArray[n9] >> 16 & 0xFF;
                            n6 += nArray[n9] >> 8 & 0xFF;
                            n7 += nArray[n9] & 0xFF;
                            ++n8;
                        }
                    }
                    if (n8 == 0) continue;
                    nArray[n4] = n5 / n8 << 16 | n6 / n8 << 8 | n7 / n8;
                    blArray2[n4] = true;
                }
            }
            blArray = blArray2;
        }
        return nArray;
    }

    private static int[] r(int[] nArray, int n, int n2) {
        int n3 = Math.max(1, n / 2);
        int n4 = Math.max(1, n2 / 2);
        int[] nArray2 = new int[n3 * n4];
        for (int i = 0; i < n4; ++i) {
            for (int j = 0; j < n3; ++j) {
                int n5;
                int n6;
                int n7;
                int n8;
                float f = 0.0f;
                float f2 = 0.0f;
                float f3 = 0.0f;
                float f4 = 0.0f;
                float f5 = 0.0f;
                float f6 = 0.0f;
                float f7 = 0.0f;
                for (n8 = 0; n8 < 4; ++n8) {
                    n7 = Math.min(n - 1, j * 2 + (n8 & 1));
                    n6 = Math.min(n2 - 1, i * 2 + (n8 >> 1));
                    n5 = nArray[n6 * n + n7];
                    float f8 = (float)(n5 >>> 24) / 255.0f;
                    f += f8;
                    f2 += (float)(n5 >> 16 & 0xFF) * f8;
                    f3 += (float)(n5 >> 8 & 0xFF) * f8;
                    f4 += (float)(n5 & 0xFF) * f8;
                    f5 += (float)(n5 >> 16 & 0xFF);
                    f6 += (float)(n5 >> 8 & 0xFF);
                    f7 += (float)(n5 & 0xFF);
                }
                n8 = Math.round(f / 4.0f * 255.0f);
                if (f > 1.0E-4f) {
                    n7 = Math.round(f2 / f);
                    n6 = Math.round(f3 / f);
                    n5 = Math.round(f4 / f);
                } else {
                    n7 = Math.round(f5 / 4.0f);
                    n6 = Math.round(f6 / 4.0f);
                    n5 = Math.round(f7 / 4.0f);
                }
                nArray2[i * n3 + j] = Colors.c(n8) << 24 | Colors.c(n7) << 16 | Colors.c(n6) << 8 | Colors.c(n5);
            }
        }
        return nArray2;
    }

    private static int m(int n) {
        int n2;
        for (n2 = 16; n2 < n; n2 <<= 1) {
        }
        return n2;
    }

    private static int lmbd$pack$0(Height2 height2, Height2 height22) {
        return Integer.compare(height22.k(), height2.k());
    }

    private static char[] a(String string) {
        char[] cArray = string.toCharArray();
        if (cArray.length >= 2) return cArray;
        cArray = cArray;
        cArray[0] = (char)(cArray[0] ^ 0x64);
        return cArray;
    }

    private static String a(int n, char[] cArray) {
        char[] cArray2;
        block11: {
            int n2;
            int n3;
            int n4;
            block10: {
                n4 = n;
                cArray2 = cArray;
                n3 = cArray.length;
                n2 = 0;
                if (!true) break block10;
                n3 = n3;
                if (n3 <= n2) break block11;
            }
            do {
                n4 = n4;
                cArray2 = cArray2;
                int n5 = n2;
                cArray2[n5] = (char)(cArray2[n5] ^ (n4 ^ (switch (n2 % 7) {
                    case 0 -> 80;
                    case 1 -> 77;
                    case 2 -> 105;
                    case 3 -> 89;
                    case 4 -> 98;
                    case 5 -> 123;
                    default -> 100;
                })));
                ++n2;
                n3 = n3;
            } while (n3 > n2);
        }
        return new String(cArray2).intern();
    }
}
