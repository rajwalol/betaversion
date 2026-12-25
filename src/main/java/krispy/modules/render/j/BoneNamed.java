package krispy.modules.render.j;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;
import krispy.modules.render.j.HasTriangles;
import krispy.modules.render.j.Nodes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class BoneNamed {
    static final int RIGHT = 0;
    static final int LEFT = 1;
    private static Set<String> NOISE;
    private static Set<String> LEFT_WORDS;
    private static Set<String> RIGHT_WORDS;
    private static List<String> UPPER_ARM;
    private static List<String> FOREARM;
    private static List<String> HAND;
    private static List<String> THIGH;
    private static List<String> SHIN;
    int head = -1;
    final int[] upperArm = new int[]{-1, -1};
    final int[] forearm = new int[]{-1, -1};
    final int[] hand = new int[]{-1, -1};
    final int[] thigh = new int[]{-1, -1};
    final int[] shin = new int[]{-1, -1};
    boolean facesBack;
    private final HasTriangles mesh;
    private final String[] core;
    private final int[] named;
    private static String[] a;

    private BoneNamed(HasTriangles hasTriangles) {
        this.mesh = hasTriangles;
        int n = hasTriangles.file.k();
        this.core = new String[n];
        this.named = new int[n];
        for (int i = 0; i < n; ++i) {
            List<String> list = BoneNamed.e(hasTriangles.file.t(i));
            this.named[i] = -1;
            StringBuilder stringBuilder = new StringBuilder();
            for (String string : list) {
                if (LEFT_WORDS.contains(string)) {
                    this.named[i] = 1;
                    continue;
                }
                if (RIGHT_WORDS.contains(string)) {
                    this.named[i] = 0;
                    continue;
                }
                if (NOISE.contains(string)) continue;
                stringBuilder.append(string);
            }
            this.core[i] = stringBuilder.toString().replaceAll("\\d+$", "");
        }
    }

    static BoneNamed i(HasTriangles hasTriangles, Map<String, String> map) throws IOException {
        BoneNamed boneNamed = new BoneNamed(hasTriangles);
        if (map.isEmpty()) {
            boneNamed.facesBack = boneNamed.E();
            boneNamed.head = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$0(boneNamed, arg_0));
            for (int i = 0; i < 2; ++i) {
                int n2;
                int n5 = i;
                int n6 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$1(boneNamed, n5, arg_0));
                final int n4 = n6;
                int n7 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$2(boneNamed, n5, n4, hasTriangles, arg_0));
                if (n7 < 0 && n6 >= 0) {
                    n7 = hasTriangles.parent[n6];
                }
                if (n6 < 0 && n7 >= 0) {
                    n6 = boneNamed.n(n7);
                }
                boneNamed.upperArm[n5] = n7;
                boneNamed.forearm[n5] = n6;
                if (n6 >= 0) {
                    final int n3i = n6;
                    n2 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$3(n3i, hasTriangles, boneNamed, arg_0));
                    boneNamed.hand[n5] = n2 >= 0 ? n2 : boneNamed.n(n3i);
                }
                final int n3 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$4(boneNamed, n5, arg_0));
                n2 = n3;
                int n8 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$5(boneNamed, n5, n3, hasTriangles, arg_0));
                if (n2 < 0 && n8 >= 0) {
                    final int n8f = n8;
                    n2 = boneNamed.A(arg_0 -> BoneNamed.lmbd$find$6(n8f, hasTriangles, boneNamed, arg_0));
                    if (n2 < 0) {
                        n2 = boneNamed.n(n8f);
                    }
                }
                if (n8 < 0 && n2 >= 0) {
                    n8 = hasTriangles.parent[n2];
                }
                boneNamed.thigh[n5] = n8;
                boneNamed.shin[n5] = n2;
            }
            return boneNamed;
        }
        String[] stringArray = a;
        boneNamed.head = boneNamed.c(map, "head");
        for (int i = 0; i < 2; ++i) {
            String string;
            if (i == 0) {
                stringArray = a;
                string = "right ";
            } else {
                stringArray = a;
                string = "left ";
            }
            String string2 = string;
            boneNamed.upperArm[i] = boneNamed.c(map, string2 + "arm");
            boneNamed.forearm[i] = boneNamed.c(map, string2 + "elbow");
            boneNamed.hand[i] = boneNamed.c(map, string2 + "hand");
            boneNamed.thigh[i] = boneNamed.c(map, string2 + "leg");
            boneNamed.shin[i] = boneNamed.c(map, string2 + "knee");
        }
        boneNamed.facesBack = boneNamed.upperArm[1] >= 0 && boneNamed.upperArm[0] >= 0 && hasTriangles.m(boneNamed.upperArm[1])[0] < hasTriangles.m(boneNamed.upperArm[0])[0];
        return boneNamed;
    }

    private boolean l(int n, List<String> list) {
        for (String string : list) {
            if (!this.core[n].contains(string)) continue;
            return true;
        }
        return false;
    }

    private int c(Map<String, String> map, String string) throws IOException {
        String string2 = map.get(string);
        if (string2 == null) {
            return -1;
        }
        for (int i = 0; i < this.core.length; ++i) {
            if (!this.mesh.file.t(i).equalsIgnoreCase(string2)) continue;
            return i;
        }
        String string3 = string2.toLowerCase(Locale.ROOT);
        for (int i = 0; i < this.core.length; ++i) {
            if (!this.mesh.file.t(i).toLowerCase(Locale.ROOT).startsWith(string3)) continue;
            return i;
        }
        throw new IOException("no bone named " + string2);
    }

    private static List<String> e(String string) {
        String string2 = string.replaceAll("_\\d+$", "").replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT).replace("\u624b\u9996", " wrist ").replace("\u8db3\u9996", " ankle ").replace("\u5de6", " left ").replace("\u53f3", " right ").replace("\u3072\u3058", " elbow ").replace("\u3072\u3056", " knee ").replace("\u8155", " arm ").replace("\u8db3", " leg ").replace("\u982d", " head ").replace("\u9996", " neck ");
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : string2.split("[^a-z0-9]+")) {
            if (string3.isEmpty()) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private boolean E() {
        int n = this.A(this::lmbd$facingBack$0);
        int n2 = this.A(this::lmbd$facingBack$1);
        if (n < 0 || n2 < 0) {
            n = this.A(this::lmbd$facingBack$2);
            n2 = this.A(this::lmbd$facingBack$3);
        }
        if (n >= 0 && n2 >= 0) {
            if (!(this.mesh.m(n)[0] < this.mesh.m(n2)[0])) return false;
            return true;
        }
        float[] fArray = this.mesh.A();
        float f = fArray[4] - fArray[1];
        float f2 = 0.0f;
        float f3 = 0.0f;
        int n3 = 0;
        int n4 = 0;
        for (int i = 0; i < this.mesh.vertices; ++i) {
            float f4 = this.mesh.pos[i * 3 + 1] - fArray[1];
            float f5 = this.mesh.pos[i * 3 + 2];
            if (f4 < f * 0.04f) {
                f2 += f5;
                ++n3;
                continue;
            }
            if (!(f4 > f * 0.1f) || !(f4 < f * 0.2f)) continue;
            f3 += f5;
            ++n4;
        }
        if (n3 <= 0) return false;
        if (n4 <= 0) return false;
        if (!(f2 / (float)n3 < f3 / (float)n4 - f * 0.01f)) return false;
        return true;
    }

    private int d(int n) {
        if (this.named[n] >= 0) {
            return this.named[n];
        }
        if (this.mesh.m(n)[0] < 0.0f == this.facesBack) return 1;
        return 0;
    }

    private int A(IntPredicate intPredicate) {
        int n = -1;
        int n2 = Integer.MAX_VALUE;
        for (int n3 : this.mesh.joints) {
            int n4;
            if (!intPredicate.test(n3)) continue;
            int n5 = this.mesh.parent[n3];
            for (n4 = 0; n5 >= 0 && n4 <= this.core.length; ++n4) {
                n5 = this.mesh.parent[n5];
            }
            if (n4 >= n2 && (n4 != n2 || n3 >= n)) continue;
            n = n3;
            n2 = n4;
        }
        return n;
    }

    private int n(int n) {
        int n2 = -1;
        int n3 = -1;
        for (JsonElement jsonElement : Nodes.A(this.mesh.file.O(n), "children")) {
            int n4 = jsonElement.getAsInt();
            int n5 = 0;
            for (int i = 0; i < this.core.length; ++i) {
                if (!this.mesh.p(i, n4)) continue;
                ++n5;
            }
            if (n5 <= n3) continue;
            n2 = n4;
            n3 = n5;
        }
        return n2;
    }

    Map<Integer, Float> t() {
        HashMap<Integer, Float> hashMap = new HashMap<Integer, Float>();
        for (int i = 0; i < 2; ++i) {
            if (this.upperArm[i] < 0 || this.forearm[i] < 0) continue;
            float[] fArray = this.mesh.m(this.upperArm[i]);
            float[] fArray2 = this.mesh.m(this.forearm[i]);
            float f = fArray2[0] - fArray[0];
            float f2 = fArray2[1] - fArray[1];
            float f3 = (float)Math.toDegrees(Math.atan2(Math.abs(f), -f2));
            if (!(f3 > 40.0f)) continue;
            hashMap.put(this.upperArm[i], Float.valueOf((f < 0.0f ? 1.0f : -1.0f) * (f3 - 10.0f)));
        }
        return hashMap;
    }

    int[] S() {
        int[] nArray = new int[this.core.length];
        for (int i = 0; i < nArray.length; ++i) {
            nArray[i] = 1;
            if (this.head >= 0 && this.mesh.p(i, this.head)) {
                nArray[i] = 0;
                continue;
            }
            if (this.upperArm[0] >= 0 && this.mesh.p(i, this.upperArm[0])) {
                nArray[i] = 2;
                continue;
            }
            if (this.upperArm[1] >= 0 && this.mesh.p(i, this.upperArm[1])) {
                nArray[i] = 3;
                continue;
            }
            if (this.thigh[0] >= 0 && this.mesh.p(i, this.thigh[0])) {
                nArray[i] = 4;
                continue;
            }
            if (this.thigh[1] < 0 || !this.mesh.p(i, this.thigh[1])) continue;
            nArray[i] = 5;
        }
        return nArray;
    }

    boolean q() {
        if (this.head >= 0) return true;
        if (this.upperArm[0] >= 0) return true;
        if (this.upperArm[1] >= 0) return true;
        if (this.thigh[0] >= 0) return true;
        if (this.thigh[1] < 0) return false;
        return true;
    }

    String I() {
        String string;
        StringBuilder stringBuilder = new StringBuilder();
        String[] stringArray = a;
        StringBuilder stringBuilder2 = stringBuilder.append("facing ");
        if (this.facesBack) {
            string = "-z (turned around)";
        } else {
            stringArray = a;
            string = "+z";
        }
        stringBuilder2.append(string).append('\n');
        stringArray = a;
        this.p(stringBuilder, "head", this.head);
        for (int i = 0; i < 2; ++i) {
            String string2;
            if (i == 0) {
                stringArray = a;
                string2 = "right ";
            } else {
                stringArray = a;
                string2 = "left ";
            }
            String string3 = string2;
            this.p(stringBuilder, string3 + "arm", this.upperArm[i]);
            this.p(stringBuilder, string3 + "elbow", this.forearm[i]);
            this.p(stringBuilder, string3 + "hand", this.hand[i]);
            this.p(stringBuilder, string3 + "leg", this.thigh[i]);
            this.p(stringBuilder, string3 + "knee", this.shin[i]);
        }
        return stringBuilder.toString();
    }

    private void p(StringBuilder stringBuilder, String string, int n) {
        stringBuilder.append(String.format(Locale.ROOT, "%-11s %s%n", string, n < 0 ? "-" : this.mesh.file.t(n)));
    }

    private boolean lmbd$facingBack$3(int n) {
        if (this.named[n] != 0) return false;
        if (!this.l(n, SHIN)) return false;
        return true;
    }

    private boolean lmbd$facingBack$2(int n) {
        if (this.named[n] != 1) return false;
        if (!this.l(n, SHIN)) return false;
        return true;
    }

    private boolean lmbd$facingBack$1(int n) {
        if (this.named[n] != 0) return false;
        if (!this.l(n, HAND)) return false;
        return true;
    }

    private boolean lmbd$facingBack$0(int n) {
        if (this.named[n] != 1) return false;
        if (!this.l(n, HAND)) return false;
        return true;
    }

    private static boolean lmbd$find$6(int n, HasTriangles hasTriangles, BoneNamed boneNamed, int n2) {
        if (n2 == n) return false;
        if (!hasTriangles.p(n2, n)) return false;
        if (!boneNamed.core[n2].equals("leg")) return false;
        return true;
    }

    private static boolean lmbd$find$5(BoneNamed boneNamed, int n, int n2, HasTriangles hasTriangles, int n3) {
        if (boneNamed.d(n3) != n) return false;
        if (!boneNamed.l(n3, THIGH)) {
            if (!boneNamed.core[n3].equals("leg")) return false;
        }
        if (n2 < 0) return true;
        if (!hasTriangles.p(n2, n3)) return false;
        if (n3 == n2) return false;
        return true;
    }

    private static boolean lmbd$find$4(BoneNamed boneNamed, int n, int n2) {
        if (boneNamed.d(n2) != n) return false;
        if (!boneNamed.l(n2, SHIN)) return false;
        return true;
    }

    private static boolean lmbd$find$3(int n, HasTriangles hasTriangles, BoneNamed boneNamed, int n2) {
        if (n2 == n) return false;
        if (!hasTriangles.p(n2, n)) return false;
        if (!boneNamed.l(n2, HAND)) return false;
        return true;
    }

    private static boolean lmbd$find$2(BoneNamed boneNamed, int n, int n2, HasTriangles hasTriangles, int n3) {
        if (boneNamed.d(n3) != n) return false;
        if (!boneNamed.l(n3, UPPER_ARM)) {
            if (!boneNamed.core[n3].equals("arm")) return false;
        }
        if (n2 < 0) return true;
        if (!hasTriangles.p(n2, n3)) return false;
        if (n3 == n2) return false;
        return true;
    }

    private static boolean lmbd$find$1(BoneNamed boneNamed, int n, int n2) {
        if (boneNamed.d(n2) != n) return false;
        if (!boneNamed.l(n2, FOREARM)) return false;
        return true;
    }

    private static boolean lmbd$find$0(BoneNamed boneNamed, int n) {
        return boneNamed.core[n].startsWith("head");
    }

    static {
        a = new String[]{"loleg", "+z", "head", " knee ", "loarm", " leg ", "mch", "knee", "\u8db3\u9996", "\\d+$", "rgt", "\u624b\u9996", "right ", "org", "calf", " ankle ", "bip01", "children", "valve", "elbow", "lowerleg", "mixamorig", "thigh", "upleg", "[^a-z0-9]+", "right ", " wrist ", "def", "facing ", "jt", "lft", "upperarm", "bone", "stretch", " left ", "left", "right", "shin", "$1 $2", "armupper", "wrist", "_\\d+$", "legupper", " right ", "jnt", "hand", "knee", "head", "bn", "arm", "no bone named ", "\u3072\u3056", "arm", "leg", "left ", "deform", "hand", "biped", "armlower", " neck ", "-z (turned around)", "upperleg", "\u3072\u3058", " head ", "rt", "uparm", "leglower", "left ", " arm ", "lowerarm", "lf", "leg", "elbow", "forearm", "([a-z])([A-Z])", "%-11s %s%n", " elbow ", "bip"};
        String[] stringArray = new String[18];
        stringArray[0] = "j";
        String[] stringArray2 = a;
        stringArray[1] = stringArray2[77];
        stringArray[2] = stringArray2[16];
        stringArray[3] = stringArray2[27];
        stringArray[4] = stringArray2[55];
        stringArray[5] = stringArray2[6];
        stringArray[6] = stringArray2[13];
        stringArray[7] = stringArray2[44];
        stringArray[8] = stringArray2[29];
        stringArray[9] = stringArray2[32];
        stringArray[10] = stringArray2[48];
        stringArray[11] = "b";
        stringArray[12] = "c";
        stringArray[13] = "x";
        stringArray[14] = stringArray2[33];
        stringArray[15] = stringArray2[18];
        stringArray[16] = stringArray2[57];
        stringArray[17] = stringArray2[21];
        NOISE = Set.of(stringArray);
        LEFT_WORDS = Set.of(stringArray2[35], "l", stringArray2[70], stringArray2[30]);
        RIGHT_WORDS = Set.of(stringArray2[36], "r", stringArray2[64], stringArray2[10]);
        UPPER_ARM = List.of(stringArray2[31], stringArray2[65], stringArray2[39]);
        FOREARM = List.of(stringArray2[73], stringArray2[69], stringArray2[19], stringArray2[58], stringArray2[4]);
        HAND = List.of(stringArray2[45], stringArray2[40]);
        THIGH = List.of(stringArray2[22], stringArray2[23], stringArray2[61], stringArray2[42]);
        SHIN = List.of(stringArray2[14], stringArray2[37], stringArray2[46], stringArray2[20], stringArray2[66], stringArray2[0]);
    }
}
