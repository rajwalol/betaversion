package krispy.modules.render.j;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import krispy.modules.render.j.BendWeights;
import krispy.modules.render.j.BoneNamed;
import krispy.modules.render.j.HasTriangles;
import krispy.modules.render.j.HeadMaterials;
import krispy.modules.render.j.Intervals;
import krispy.modules.render.j.Limbs;
import krispy.modules.render.j.Nodes;
import krispy.modules.render.j.Regions;
import krispy.modules.render.j.Rotation;
import krispy.modules.render.j.Source;
import krispy.modules.render.j.Version;
import krispy.modules.render.j.ModelDecoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Legs {
    static final int HEAD = 0;
    static final int BODY = 1;
    static final int RIGHT_ARM = 2;
    static final int LEFT_ARM = 3;
    static final int RIGHT_LEG = 4;
    static final int LEFT_LEG = 5;
    private static int[] BUDGETS;
    private static final int DENSE = 150000;
    private static float[] STICK;
    private static String[] a;

    private Legs() {
    }

    public static Limbs d(byte[] byArray, HeadMaterials headMaterials, ModelDecoder cl2) throws IOException {
        BendWeights bendWeights;
        Nodes nodes = Nodes.Q(byArray);
        HasTriangles hasTriangles = HasTriangles.n(nodes, Map.of());
        BoneNamed boneNamed = BoneNamed.i(hasTriangles, headMaterials.bones);
        Map<Integer, Float> map = boneNamed.t();
        if (!map.isEmpty()) {
            hasTriangles = HasTriangles.n(nodes, map);
            boneNamed = BoneNamed.i(hasTriangles, headMaterials.bones);
        }
        hasTriangles.V(headMaterials.height, boneNamed.facesBack);
        hasTriangles.E(150000);
        BendWeights bendWeights2 = bendWeights = boneNamed.q() ? Legs.Z(hasTriangles, boneNamed, headMaterials) : Intervals.M(hasTriangles);
        if (bendWeights == null) {
            bendWeights = Legs.X(hasTriangles);
        }
        List<Source> list = Legs.n(hasTriangles, bendWeights.part());
        Legs.N(hasTriangles, list);
        Regions regions = Regions.a(nodes, Legs.t(hasTriangles, list), cl2);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Legs.G(new DataOutputStream(byteArrayOutputStream), hasTriangles, bendWeights, list, regions, headMaterials);
        ArrayList<String> arrayList = new ArrayList<String>();
        if (Legs.a(list, 0)) {
            String[] stringArray = a;
            arrayList.add("head");
        }
        if (Legs.a(list, 2) || Legs.a(list, 3)) {
            arrayList.add("arms");
        }
        if (!Legs.a(list, 4) && !Legs.a(list, 5)) return new Limbs(byteArrayOutputStream.toByteArray(), arrayList);
        arrayList.add("legs");
        return new Limbs(byteArrayOutputStream.toByteArray(), arrayList);
    }

    public static String o(byte[] byArray, HeadMaterials headMaterials) throws IOException {
        Nodes nodes = Nodes.Q(byArray);
        HasTriangles hasTriangles = HasTriangles.n(nodes, Map.of());
        BoneNamed boneNamed = BoneNamed.i(hasTriangles, headMaterials.bones);
        String[] stringArray = a;
        StringBuilder stringBuilder = new StringBuilder(String.format(Locale.ROOT, "%d vertices, %d triangles, %d bones%n", hasTriangles.vertices, hasTriangles.triangles, hasTriangles.joints.size()));
        stringBuilder.append(boneNamed.q() ? boneNamed.I() : "no usable skeleton, limbs are cut by shape\n");
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (int i = 0; i < hasTriangles.vertices; ++i) {
            hashSet.add(hasTriangles.material[i]);
        }
        Iterator iterator = hashSet.iterator();
        while (iterator.hasNext()) {
            int n = (Integer)iterator.next();
            stringBuilder.append("material ").append(nodes.X(n)).append('\n');
        }
        return stringBuilder.toString();
    }

    private static BendWeights X(HasTriangles hasTriangles) {
        float[][] fArrayArray = new float[6][];
        fArrayArray[1] = new float[]{0.0f, 24.0f, 0.0f};
        return new BendWeights(new int[hasTriangles.vertices], fArrayArray, new float[6][], new float[6][], new float[6][]);
    }

    private static BendWeights Z(HasTriangles hasTriangles, BoneNamed boneNamed, HeadMaterials headMaterials) {
        int n;
        int[] nArray = boneNamed.S();
        boolean bl = boneNamed.thigh[0] >= 0 && boneNamed.thigh[1] >= 0;
        float f = headMaterials.floor;
        if (f < 0.0f && boneNamed.shin[0] >= 0 && boneNamed.shin[1] >= 0) {
            f = Math.min(hasTriangles.e(boneNamed.shin[0])[1], hasTriangles.e(boneNamed.shin[1])[1]);
        }
        boolean bl2 = !headMaterials.headMaterials.isEmpty() && boneNamed.head >= 0;
        int[] nArray2 = new int[hasTriangles.vertices];
        float[] fArray = new float[6];
        for (int i = 0; i < hasTriangles.vertices; ++i) {
            int n2;
            float f2 = hasTriangles.pos[i * 3];
            float f3 = hasTriangles.pos[i * 3 + 1];
            if (bl2 && headMaterials.headMaterials.contains(hasTriangles.file.X(hasTriangles.material[i]))) {
                nArray2[i] = f3 < headMaterials.neck ? 1 : 0;
                continue;
            }
            Arrays.fill(fArray, 0.0f);
            for (n2 = 0; n2 < 4; ++n2) {
                n = hasTriangles.influence[i * 4 + n2];
                if (n < 0) continue;
                fArray[nArray[n]] = fArray[nArray[n]] + hasTriangles.weight[i * 4 + n2];
            }
            n2 = 1;
            for (n = 0; n < 6; ++n) {
                if (n == 1 || !(fArray[n] >= STICK[n]) || !(fArray[n] > fArray[n2]) || n == 0 && bl2) continue;
                n2 = n;
            }
            int n3 = n = n2 == 1 || n2 == 4 || n2 == 5 ? 1 : 0;
            if (bl && n != 0 && headMaterials.hip > 0.0f) {
                n2 = f3 >= headMaterials.hip ? 1 : (f2 < 0.0f ? 4 : 5);
            } else if (bl && n2 == 1 && f3 < f) {
                n2 = f2 < 0.0f ? 4 : 5;
            }
            nArray2[i] = n2;
        }
        float[][] fArrayArray = new float[6][];
        float[][] fArrayArray2 = new float[6][];
        float[][] fArrayArray3 = new float[6][];
        float[][] fArrayArray4 = new float[6][];
        fArrayArray[1] = new float[]{0.0f, 24.0f, 0.0f};
        if (boneNamed.head >= 0) {
            fArrayArray[0] = hasTriangles.e(boneNamed.head);
        }
        for (n = 0; n < 2; ++n) {
            int n4;
            int n5 = n == 0 ? 2 : 3;
            int n6 = n4 = n == 0 ? 4 : 5;
            if (boneNamed.upperArm[n] >= 0) {
                fArrayArray[n5] = hasTriangles.e(boneNamed.upperArm[n]);
                int n7 = boneNamed.hand[n] >= 0 ? boneNamed.hand[n] : boneNamed.forearm[n];
                float[] fArray2 = fArrayArray2[n5] = n7 >= 0 ? hasTriangles.e(n7) : fArrayArray[n5];
                if (boneNamed.forearm[n] >= 0) {
                    fArrayArray3[n5] = hasTriangles.e(boneNamed.forearm[n]);
                    fArrayArray4[n5] = Legs.R(hasTriangles, boneNamed.forearm[n], boneNamed.upperArm[n]);
                }
            }
            if (boneNamed.thigh[n] < 0) continue;
            fArrayArray[n4] = hasTriangles.e(boneNamed.thigh[n]);
            if (boneNamed.shin[n] < 0) continue;
            fArrayArray3[n4] = hasTriangles.e(boneNamed.shin[n]);
            fArrayArray4[n4] = Legs.R(hasTriangles, boneNamed.shin[n], boneNamed.thigh[n]);
        }
        return new BendWeights(nArray2, fArrayArray, fArrayArray2, fArrayArray3, fArrayArray4);
    }

    static int C(int[] nArray, int n, int n2, int n3) {
        return nArray[n2] == nArray[n3] ? nArray[n2] : nArray[n];
    }

    private static List<Source> n(HasTriangles hasTriangles, int[] nArray) {
        int n;
        int n2;
        Source[][] sourceArray = new Source[6][2];
        for (int i = 0; i < hasTriangles.triangles; ++i) {
            int n3;
            int n4 = hasTriangles.tris[i * 3];
            n2 = hasTriangles.tris[i * 3 + 1];
            n = hasTriangles.tris[i * 3 + 2];
            if (Rotation.a(hasTriangles.pos, n4, n2, n) < 1.0E-9f) continue;
            int n5 = Legs.C(nArray, n4, n2, n);
            Source source = sourceArray[n5][n3 = hasTriangles.file.E(hasTriangles.material[n4]) ? 1 : 0];
            if (source == null) {
                Source source2 = new Source(n5, n3);
                sourceArray[n5][n3] = source2;
                source = source2;
            }
            source.source.add(i);
            if (n3 != 1 || !hasTriangles.file.h(hasTriangles.material[n4])) continue;
            source.source.add(~i);
        }
        ArrayList<Source> arrayList = new ArrayList<Source>();
        Source[][] sourceArray2 = sourceArray;
        n2 = sourceArray2.length;
        for (n = 0; n < n2; ++n) {
            Source[] sourceArray3;
            for (Source source : sourceArray3 = sourceArray2[n]) {
                if (source == null) continue;
                arrayList.add(source);
            }
        }
        return arrayList;
    }

    private static void N(HasTriangles hasTriangles, List<Source> list) {
        double d = 0.0;
        for (Source source : list) {
            d += (double)source.source.size() * (source.bone == 0 ? 2.0 : 1.0);
        }
        for (Source source : list) {
            int n;
            int[] nArray = new int[BUDGETS.length];
            for (n = 0; n < BUDGETS.length; ++n) {
                double d2 = (double)source.source.size() * (source.bone == 0 ? 2.0 : 1.0) / d;
                nArray[n] = (int)Math.min((long)source.source.size(), Math.max(16L, Math.round((double)BUDGETS[n] * d2)));
            }
            n = nArray[BUDGETS.length - 1] < source.source.size() ? 1 : 0;
            source.levels = new Version(hasTriangles, source.source, n != 0).j(nArray);
        }
    }

    private static Map<Integer, float[]> t(HasTriangles hasTriangles, List<Source> list) {
        LinkedHashMap<Integer, float[]> linkedHashMap = new LinkedHashMap<Integer, float[]>();
        for (Source source : list) {
            for (int n : source.source) {
                int n2 = n < 0 ? ~n : n;
                for (int i = 0; i < 3; ++i) {
                    int n3 = hasTriangles.tris[n2 * 3 + i];
                    float[] fArray = linkedHashMap.computeIfAbsent(hasTriangles.material[n3], Legs::lmbd$uvBounds$0);
                    fArray[0] = Math.min(fArray[0], hasTriangles.uv[n3 * 2]);
                    fArray[1] = Math.min(fArray[1], hasTriangles.uv[n3 * 2 + 1]);
                    fArray[2] = Math.max(fArray[2], hasTriangles.uv[n3 * 2]);
                    fArray[3] = Math.max(fArray[3], hasTriangles.uv[n3 * 2 + 1]);
                }
            }
        }
        return linkedHashMap;
    }

    private static boolean a(List<Source> list, int n) {
        for (Source source : list) {
            if (source.bone != n) continue;
            return true;
        }
        return false;
    }

    private static Source Y(List<Source> list, int n, int n2) {
        for (Source source : list) {
            if (source.bone != n || source.layer != n2) continue;
            return source;
        }
        return null;
    }

    private static void G(DataOutputStream dataOutputStream, HasTriangles hasTriangles, BendWeights bendWeights, List<Source> list, Regions regions, HeadMaterials headMaterials) throws IOException {
        int n;
        float[][] fArray = bendWeights.pivot();
        float[][] fArray2 = bendWeights.grip();
        float[][] fArray3 = bendWeights.bendAt();
        float[][] fArray4 = bendWeights.bendWeights();
        float[] fArray5 = hasTriangles.A();
        float f = fArray[4] != null && fArray[5] != null ? (fArray[4][1] + fArray[5][1]) * 0.5f : 12.0f;
        dataOutputStream.writeInt(1095648072);
        dataOutputStream.writeInt(3);
        dataOutputStream.writeFloat(fArray5[1]);
        dataOutputStream.writeFloat(fArray5[4]);
        dataOutputStream.writeFloat(f);
        dataOutputStream.writeFloat(headMaterials.flat);
        dataOutputStream.writeBoolean(true);
        dataOutputStream.writeBoolean(hasTriangles.colored);
        dataOutputStream.writeInt(BUDGETS.length);
        int n2 = 0;
        for (n = 0; n < 6; ++n) {
            if (!Legs.a(list, n)) continue;
            ++n2;
        }
        dataOutputStream.writeInt(n2);
        for (n = 0; n < 6; ++n) {
            int n3;
            if (!Legs.a(list, n)) continue;
            dataOutputStream.writeByte(n);
            for (float f2 : fArray[n]) {
                dataOutputStream.writeFloat(f2);
            }
            float[] fArray6 = fArray2[n] != null ? fArray2[n] : fArray[n];
            int n4 = fArray6.length;
            for (n3 = 0; n3 < n4; ++n3) {
                float f2;
                f2 = fArray6[n3];
                dataOutputStream.writeFloat(f2);
            }
            float[] fArray7 = fArray6 = Legs.S(hasTriangles, list, n);
            n3 = fArray7.length;
            for (int i = 0; i < n3; ++i) {
                float f3 = fArray7[i];
                dataOutputStream.writeFloat(f3);
            }
            n4 = n == 2 || n == 3 ? 1 : 0;
            int n5 = n3 = n == 4 || n == 5 ? 1 : 0;
            dataOutputStream.writeFloat(n4 != 0 ? 0.6f : (n3 != 0 ? 0.55f : 1.0f));
            dataOutputStream.writeFloat(n4 != 0 ? 40.0f : (n3 != 0 ? 30.0f : 0.0f));
            dataOutputStream.writeBoolean(fArray3[n] != null);
            if (fArray3[n] != null) {
                for (float f4 : fArray3[n]) {
                    dataOutputStream.writeFloat(f4);
                }
            }
            for (int i = 0; i < BUDGETS.length; ++i) {
                for (int j = 0; j < 2; ++j) {
                    Legs.m(dataOutputStream, hasTriangles, regions, Legs.Y(list, n, j), i, fArray6, fArray4[n], fArray3[n] != null);
                }
            }
        }
        byte[] byArray = regions.Z();
        dataOutputStream.writeInt(regions.width);
        dataOutputStream.writeInt(regions.height);
        dataOutputStream.writeInt(byArray.length);
        dataOutputStream.write(byArray);
        dataOutputStream.flush();
    }

    private static float[] R(HasTriangles hasTriangles, int n, int n2) {
        float[] fArray = hasTriangles.e(n);
        float[] fArray2 = hasTriangles.N(n);
        float[] fArray3 = hasTriangles.N(n2);
        for (int i = 0; i < hasTriangles.vertices; ++i) {
            if (fArray3[i] >= 0.5f) continue;
            float f = Math.max(0.0f, Math.min(1.0f, fArray[1] - hasTriangles.pos[i * 3 + 1] + 0.5f));
            fArray2[i] = f * f * (3.0f - 2.0f * f);
        }
        return fArray2;
    }

    private static float[] S(HasTriangles hasTriangles, List<Source> list, int n) {
        float[] fArray = new float[]{1.0E9f, 1.0E9f, 1.0E9f, -1.0E9f, -1.0E9f, -1.0E9f};
        for (Source source : list) {
            if (source.bone != n) continue;
            for (int n2 : source.source) {
                int n3 = n2 < 0 ? ~n2 : n2;
                for (int i = 0; i < 3; ++i) {
                    int n4 = hasTriangles.tris[n3 * 3 + i];
                    for (int j = 0; j < 3; ++j) {
                        fArray[j] = Math.min(fArray[j], hasTriangles.pos[n4 * 3 + j]);
                        fArray[j + 3] = Math.max(fArray[j + 3], hasTriangles.pos[n4 * 3 + j]);
                    }
                }
            }
        }
        for (int i = 0; i < 3; ++i) {
            if (!(fArray[i + 3] - fArray[i] < 0.001f)) continue;
            fArray[i + 3] = fArray[i] + 0.001f;
        }
        return fArray;
    }

    private static void m(DataOutputStream dataOutputStream, HasTriangles hasTriangles, Regions regions, Source source, int n, float[] fArray, float[] fArray2, boolean bl) throws IOException {
        if (source == null) {
            dataOutputStream.writeInt(0);
            dataOutputStream.writeInt(0);
            return;
        } else {
            int n2;
            int[] nArray = source.levels[n];
            HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            int[] nArray2 = new int[nArray.length];
            for (int i = 0; i < nArray.length; ++i) {
                Integer n3 = (Integer)hashMap.get(nArray[i]);
                if (n3 == null) {
                    n3 = arrayList.size();
                    hashMap.put(nArray[i], n3);
                    arrayList.add(nArray[i]);
                }
                nArray2[i] = n3;
            }
            dataOutputStream.writeInt(arrayList.size());
            Iterator iterator = arrayList.iterator();
            while (iterator.hasNext()) {
                int n4 = (Integer)iterator.next();
                n2 = n4 < 0 ? ~n4 : n4;
                for (int i = 0; i < 3; ++i) {
                    float f = (hasTriangles.pos[n2 * 3 + i] - fArray[i]) / (fArray[i + 3] - fArray[i]);
                    dataOutputStream.writeChar(Math.round(Math.max(0.0f, Math.min(1.0f, f)) * 65535.0f));
                }
            }
            iterator = arrayList.iterator();
            while (iterator.hasNext()) {
                int n5 = (Integer)iterator.next();
                n2 = n5 < 0 ? ~n5 : n5;
                float f = n5 < 0 ? -1.0f : 1.0f;
                for (int i = 0; i < 3; ++i) {
                    dataOutputStream.writeByte(Math.round(hasTriangles.nrm[n2 * 3 + i] * f * 127.0f));
                }
            }
            iterator = arrayList.iterator();
            while (iterator.hasNext()) {
                int n6 = (Integer)iterator.next();
                n2 = n6 < 0 ? ~n6 : n6;
                float[] fArray3 = regions.X(hasTriangles.material[n2], hasTriangles.uv[n2 * 2], hasTriangles.uv[n2 * 2 + 1]);
                dataOutputStream.writeChar(Math.round(Math.max(0.0f, Math.min(1.0f, fArray3[0])) * 65535.0f));
                dataOutputStream.writeChar(Math.round(Math.max(0.0f, Math.min(1.0f, fArray3[1])) * 65535.0f));
            }
            if (hasTriangles.colored) {
                iterator = arrayList.iterator();
                while (iterator.hasNext()) {
                    int n7 = (Integer)iterator.next();
                    n2 = hasTriangles.color[n7 < 0 ? ~n7 : n7];
                    dataOutputStream.writeByte(n2 >> 16);
                    dataOutputStream.writeByte(n2 >> 8);
                    dataOutputStream.writeByte(n2);
                }
            }
            if (bl) {
                iterator = arrayList.iterator();
                while (iterator.hasNext()) {
                    int n8 = (Integer)iterator.next();
                    dataOutputStream.writeByte(Math.round(Math.max(0.0f, Math.min(1.0f, fArray2[n8 < 0 ? ~n8 : n8])) * 255.0f));
                }
            }
            dataOutputStream.writeInt(nArray2.length / 3);
            boolean bl2 = arrayList.size() > 65535;
            for (int n9 : nArray2) {
                if (bl2) {
                    dataOutputStream.writeInt(n9);
                    continue;
                }
                dataOutputStream.writeChar(n9);
            }
        }
    }

    private static float[] lmbd$uvBounds$0(Integer n) {
        return new float[]{1.0E9f, 1.0E9f, -1.0E9f, -1.0E9f};
    }

    static {
        a = new String[]{"no usable skeleton, limbs are cut by shape\n", "legs", "arms", "head", "%d vertices, %d triangles, %d bones%n", "material "};
        BUDGETS = new int[]{7500, 15000, 30000};
        STICK = new float[]{0.7f, 0.0f, 0.6f, 0.6f, 0.3f, 0.3f};
    }
}
