package krispy.modules.render.j;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import krispy.modules.render.j.Legs;
import krispy.modules.render.j.Nodes;
import krispy.modules.render.j.Rotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class HasTriangles {
    private static final int MAX_TRIANGLES = 4000000;
    final Nodes file;
    final float[][] globals;
    final int[] parent;
    final Set<Integer> joints = new HashSet<Integer>();
    float[] pos = new float[0];
    float[] nrm = new float[0];
    float[] uv = new float[0];
    int[] material = new int[0];
    int[] color = new int[0];
    boolean colored;
    int[] influence = new int[0];
    float[] weight = new float[0];
    int[] tris = new int[0];
    int vertices;
    int triangles;
    private float scale = 1.0f;
    private float shiftX;
    private float shiftY;
    private float shiftZ;
    private boolean flipped;
    private static final String[] a = new String[]{"mode", "meshes", "WEIGHTS_0", "primitives", "children", "scene", "attributes", "nodes", "NORMAL", "children", "a mesh has broken indices", "inverseBindMatrices", "WEIGHTS_0", "JOINTS_0", "joints", "skins", "material", "JOINTS_0", "COLOR_0", "COLOR_0", "mesh", "mesh", "skin", "TEXCOORD_", "scenes", "joints", "POSITION", "skins", "inverseBindMatrices", "indices", "it has more than four million triangles", "indices", "it has no triangles", "NORMAL"};

    private HasTriangles(Nodes nodes) {
        this.file = nodes;
        this.globals = new float[nodes.k()][];
        this.parent = new int[nodes.k()];
        Arrays.fill(this.parent, -1);
    }

    static HasTriangles n(Nodes nodes, Map<Integer, Float> map) throws IOException {
        JsonElement jsonElement3;
        String[] stringArray;
        HasTriangles hasTriangles = new HasTriangles(nodes);
        for (int i = 0; i < nodes.k(); ++i) {
            stringArray = a;
            for (JsonElement jsonElement2 : Nodes.A(nodes.O(i), "children")) {
                hasTriangles.parent[jsonElement2.getAsInt()] = i;
            }
        }
        stringArray = a;
        JsonArray jsonArray = Nodes.A(nodes.json, "scenes");
        Object object = new JsonArray();
        if (jsonArray.isEmpty()) {
            for (int i = 0; i < nodes.k(); ++i) {
                if (hasTriangles.parent[i] >= 0) continue;
                ((JsonArray)object).add(i);
            }
        } else {
            stringArray = a;
            object = Nodes.A(jsonArray.get(Nodes.L(nodes.json, "scene", 0)).getAsJsonObject(), "nodes");
        }
        Iterator<JsonElement> iterator = ((JsonArray)object).iterator();
        while (iterator.hasNext()) {
            jsonElement3 = iterator.next();
            hasTriangles.s(jsonElement3.getAsInt(), Rotation.K(), map);
        }
        stringArray = a;
        for (JsonElement jsonElement5 : Nodes.A(nodes.json, "skins")) {
            for (JsonElement jsonElement4 : Nodes.A(jsonElement5.getAsJsonObject(), "joints")) {
                hasTriangles.joints.add(jsonElement4.getAsInt());
            }
        }
        iterator = ((JsonArray)object).iterator();
        while (iterator.hasNext()) {
            jsonElement3 = iterator.next();
            hasTriangles.Z(jsonElement3.getAsInt());
        }
        if (hasTriangles.triangles != 0) return hasTriangles;
        throw new IOException("it has no triangles");
    }

    private void s(int n, float[] fArray, Map<Integer, Float> map) {
        float[] fArray2 = Rotation.b(fArray, Rotation.M(this.file.O(n)));
        Float f = map.get(n);
        if (f != null) {
            fArray2 = Rotation.b(Rotation.s(f.floatValue(), Rotation.r(fArray2, 0.0f, 0.0f, 0.0f)), fArray2);
        }
        this.globals[n] = fArray2;
        for (JsonElement jsonElement : Nodes.A(this.file.O(n), "children")) {
            this.s(jsonElement.getAsInt(), fArray2, map);
        }
    }

    private void Z(int n) throws IOException {
        JsonObject jsonObject = this.file.O(n);
        if (jsonObject.has("mesh")) {
            JsonObject jsonObject2 = Nodes.A(this.file.json, "meshes").get(jsonObject.get("mesh").getAsInt()).getAsJsonObject();
            int n2 = Nodes.L(jsonObject, "skin", -1);
            for (JsonElement jsonElement : Nodes.A(jsonObject2, "primitives")) {
                this.w(jsonElement.getAsJsonObject(), n, n2);
            }
        }
        for (JsonElement jsonElement : Nodes.A(jsonObject, "children")) {
            this.Z(jsonElement.getAsInt());
        }
    }

    private void w(JsonObject jsonObject, int n, int n2) throws IOException {
        int n3;
        int n4;
        Object object;
        int[] nArray;
        String[] stringArray = a;
        if (Nodes.L(jsonObject, "mode", 4) != 4) return;
        JsonObject jsonObject2 = Nodes.j(jsonObject, "attributes");
        int n5 = Nodes.L(jsonObject, "material", -1);
        float[] fArray = this.file.I(jsonObject2.get("POSITION").getAsInt());
        int n6 = fArray.length / 3;
        float[] fArray2 = jsonObject2.has("NORMAL") ? this.file.I(jsonObject2.get("NORMAL").getAsInt()) : null;
        stringArray = a;
        String string = "TEXCOORD_" + this.file.g(n5);
        float[] fArray3 = jsonObject2.has(string) ? this.file.I(jsonObject2.get(string).getAsInt()) : new float[n6 * 2];
        stringArray = a;
        float[] fArray4 = jsonObject2.has("COLOR_0") ? this.file.I(jsonObject2.get("COLOR_0").getAsInt()) : null;
        int n7 = fArray4 == null ? 0 : fArray4.length / n6;
        this.colored |= fArray4 != null;
        stringArray = a;
        int[] nArray2 = nArray = jsonObject.has("indices") ? this.file.c(jsonObject.get("indices").getAsInt()) : null;
        if (nArray == null) {
            nArray = new int[n6];
            for (int object2 = 0; object2 < n6; ++object2) {
                nArray[object2] = object2;
            }
        }
        for (int n8 : nArray) {
            if (n8 >= 0 && n8 < n6) continue;
            stringArray = a;
            throw new IOException("a mesh has broken indices");
        }
        if (this.triangles + nArray.length / 3 > 4000000) {
            stringArray = a;
            throw new IOException("it has more than four million triangles");
        }
        float[][] var14_20 = null;
        int[] nArray3 = null;
        int[] nArray4 = null;
        float[] fArray5 = null;
        if (n2 >= 0) {
            stringArray = a;
            if (jsonObject2.has("JOINTS_0") && jsonObject2.has("WEIGHTS_0")) {
                object = Nodes.A(this.file.json, "skins").get(n2).getAsJsonObject();
                JsonArray jsonArray = Nodes.A((JsonObject)object, "joints");
                nArray4 = new int[jsonArray.size()];
                float[] fArray6 = ((JsonObject)object).has("inverseBindMatrices") ? this.file.I(((JsonObject)object).get("inverseBindMatrices").getAsInt()) : null;
                float[][] fArrayArray = new float[jsonArray.size()][];
                for (n4 = 0; n4 < jsonArray.size(); ++n4) {
                    nArray4[n4] = jsonArray.get(n4).getAsInt();
                    float[] fArray7 = fArray6 == null ? Rotation.K() : Arrays.copyOfRange(fArray6, n4 * 16, n4 * 16 + 16);
                    float[] fArray8 = this.globals[nArray4[n4]];
                    fArrayArray[n4] = Rotation.b(fArray8 == null ? Rotation.K() : fArray8, fArray7);
                }
                nArray3 = this.file.c(jsonObject2.get("JOINTS_0").getAsInt());
                fArray5 = this.file.I(jsonObject2.get("WEIGHTS_0").getAsInt());
                var14_20 = fArrayArray;
            }
        }
        object = this.globals[n];
        int n9 = this.vertices;
        this.B(n6, nArray.length / 3);
        for (n3 = 0; n3 < n6; ++n3) {
            float[] fArray9;
            float[] fArray10;
            float f = fArray[n3 * 3];
            float f2 = fArray[n3 * 3 + 1];
            float f3 = fArray[n3 * 3 + 2];
            float f4 = fArray2 == null ? 0.0f : fArray2[n3 * 3];
            float f5 = fArray2 == null ? 1.0f : fArray2[n3 * 3 + 1];
            float f6 = fArray2 == null ? 0.0f : fArray2[n3 * 3 + 2];
            int n10 = n9 + n3;
            Arrays.fill(this.influence, n10 * 4, n10 * 4 + 4, -1);
            if (var14_20 != null) {
                fArray10 = new float[3];
                fArray9 = new float[3];
                for (int i = 0; i < 4; ++i) {
                    float f7 = fArray5[n3 * 4 + i];
                    int n11 = nArray3[n3 * 4 + i];
                    if (f7 <= 0.0f || n11 < 0 || n11 >= var14_20.length) continue;
                    float[] fArray11 = Rotation.r(var14_20[n11], f, f2, f3);
                    float[] fArray12 = Rotation.S(var14_20[n11], f4, f5, f6);
                    for (int j = 0; j < 3; ++j) {
                        int n12 = j;
                        fArray10[n12] = fArray10[n12] + fArray11[j] * f7;
                        int n13 = j;
                        fArray9[n13] = fArray9[n13] + fArray12[j] * f7;
                    }
                    this.influence[n10 * 4 + i] = nArray4[n11];
                    this.weight[n10 * 4 + i] = f7;
                }
            } else {
                fArray10 = Rotation.r((float[])object, f, f2, f3);
                fArray9 = Rotation.S((float[])object, f4, f5, f6);
                this.influence[n10 * 4] = n;
                this.weight[n10 * 4] = 1.0f;
            }
            System.arraycopy(fArray10, 0, this.pos, n10 * 3, 3);
            Rotation.B(fArray9);
            System.arraycopy(fArray9, 0, this.nrm, n10 * 3, 3);
            this.uv[n10 * 2] = fArray3[n3 * 2];
            this.uv[n10 * 2 + 1] = fArray3[n3 * 2 + 1];
            this.material[n10] = n5;
            this.color[n10] = fArray4 == null ? -1 : 0xFF000000 | HasTriangles.X(fArray4[n3 * n7]) << 16 | HasTriangles.X(fArray4[n3 * n7 + 1]) << 8 | HasTriangles.X(fArray4[n3 * n7 + 2]);
        }
        for (n3 = 0; n3 < nArray.length / 3; ++n3) {
            for (n4 = 0; n4 < 3; ++n4) {
                this.tris[(this.triangles + n3) * 3 + n4] = n9 + nArray[n3 * 3 + n4];
            }
        }
        n3 = this.triangles;
        this.vertices += n6;
        this.triangles += nArray.length / 3;
        if (fArray2 != null) return;
        this.J(n9, n6, n3);
    }

    private void J(int n, int n2, int n3) {
        float[] fArray;
        int n4;
        Arrays.fill(this.nrm, n * 3, (n + n2) * 3, 0.0f);
        for (n4 = n3; n4 < this.triangles; ++n4) {
            fArray = Rotation.k(this.pos, this.tris[n4 * 3], this.tris[n4 * 3 + 1], this.tris[n4 * 3 + 2]);
            for (int i = 0; i < 3; ++i) {
                int n5 = this.tris[n4 * 3 + i];
                for (int j = 0; j < 3; ++j) {
                    this.nrm[n5 * 3 + j] = this.nrm[n5 * 3 + j] + fArray[j];
                }
            }
        }
        for (n4 = n; n4 < n + n2; ++n4) {
            fArray = new float[]{this.nrm[n4 * 3], this.nrm[n4 * 3 + 1], this.nrm[n4 * 3 + 2]};
            Rotation.B(fArray);
            System.arraycopy(fArray, 0, this.nrm, n4 * 3, 3);
        }
    }

    private void B(int n, int n2) {
        int n3 = this.vertices + n;
        int n4 = this.triangles + n2;
        this.pos = Arrays.copyOf(this.pos, n3 * 3);
        this.nrm = Arrays.copyOf(this.nrm, n3 * 3);
        this.uv = Arrays.copyOf(this.uv, n3 * 2);
        this.influence = Arrays.copyOf(this.influence, n3 * 4);
        this.weight = Arrays.copyOf(this.weight, n3 * 4);
        this.material = Arrays.copyOf(this.material, n3);
        this.color = Arrays.copyOf(this.color, n3);
        this.tris = Arrays.copyOf(this.tris, n4 * 3);
    }

    private static int X(float f) {
        return Math.round((float)Math.pow(Math.max(0.0f, Math.min(1.0f, f)), 0.45454545454545453) * 255.0f);
    }

    void E(int n) {
        int hashSet;
        if (this.triangles <= n) return;
        float[] fArray = this.A();
        float f = Math.max(fArray[3] - fArray[0], Math.max(fArray[4] - fArray[1], fArray[5] - fArray[2])) / 600.0f;
        int[] nArray = new int[this.vertices];
        while (this.U(f, nArray) > n) {
            f *= 1.25f;
        }
        int n3 = 0;
        for (int nArray2 : nArray) {
            n3 = Math.max(n3, nArray2 + 1);
        }
        float[] fArray2 = new float[n3 * 3];
        float[] fArray3 = new float[n3 * 3];
        float[] fArray4 = new float[n3 * 2];
        int[] nArray2 = new int[n3];
        int[] nArray3 = new int[n3];
        int[] nArray4 = new int[n3 * 4];
        float[] fArray5 = new float[n3 * 4];
        long[] lArray = new long[n3 * 3];
        for (int nArray5 = 0; nArray5 < this.vertices; ++nArray5) {
            int n2 = hashSet = nArray[nArray5];
            int n4 = nArray2[n2];
            nArray2[n2] = n4 + 1;
            if (n4 == 0) {
                nArray3[hashSet] = this.material[nArray5];
                System.arraycopy(this.influence, nArray5 * 4, nArray4, hashSet * 4, 4);
                System.arraycopy(this.weight, nArray5 * 4, fArray5, hashSet * 4, 4);
            }
            for (int i = 0; i < 3; ++i) {
                fArray2[hashSet * 3 + i] = fArray2[hashSet * 3 + i] + this.pos[nArray5 * 3 + i];
                fArray3[hashSet * 3 + i] = fArray3[hashSet * 3 + i] + this.nrm[nArray5 * 3 + i];
                lArray[hashSet * 3 + i] = lArray[hashSet * 3 + i] + (long)(this.color[nArray5] >> 16 - i * 8 & 0xFF);
            }
            fArray4[hashSet * 2] = fArray4[hashSet * 2] + this.uv[nArray5 * 2];
            fArray4[hashSet * 2 + 1] = fArray4[hashSet * 2 + 1] + this.uv[nArray5 * 2 + 1];
        }
        int[] nArray5 = new int[n3];
        for (hashSet = 0; hashSet < n3; ++hashSet) {
            for (int fArray52 = 0; fArray52 < 3; ++fArray52) {
                fArray2[hashSet * 3 + fArray52] = fArray2[hashSet * 3 + fArray52] / (float)nArray2[hashSet];
            }
            fArray4[hashSet * 2] = fArray4[hashSet * 2] / (float)nArray2[hashSet];
            fArray4[hashSet * 2 + 1] = fArray4[hashSet * 2 + 1] / (float)nArray2[hashSet];
            float[] nArray6 = new float[]{fArray3[hashSet * 3], fArray3[hashSet * 3 + 1], fArray3[hashSet * 3 + 2]};
            Rotation.B(nArray6);
            System.arraycopy(nArray6, 0, fArray3, hashSet * 3, 3);
            nArray5[hashSet] = 0xFF000000 | (int)(lArray[hashSet * 3] / (long)nArray2[hashSet]) << 16 | (int)(lArray[hashSet * 3 + 1] / (long)nArray2[hashSet]) << 8 | (int)(lArray[hashSet * 3 + 2] / (long)nArray2[hashSet]);
        }
        HashSet<Long> hashSet2 = new HashSet<Long>();
        int[] nArray6 = new int[this.triangles * 3];
        int n5 = 0;
        for (int i = 0; i < this.triangles; ++i) {
            int n6 = nArray[this.tris[i * 3]];
            int n7 = nArray[this.tris[i * 3 + 1]];
            int n8 = nArray[this.tris[i * 3 + 2]];
            if (n6 == n7 || n7 == n8 || n6 == n8 || !hashSet2.add(HasTriangles.c(n6, n7, n8))) continue;
            nArray6[n5++] = n6;
            nArray6[n5++] = n7;
            nArray6[n5++] = n8;
        }
        this.pos = fArray2;
        this.nrm = fArray3;
        this.uv = fArray4;
        this.material = nArray3;
        this.influence = nArray4;
        this.weight = fArray5;
        this.color = nArray5;
        this.tris = Arrays.copyOf(nArray6, n5);
        this.vertices = n3;
        this.triangles = n5 / 3;
    }

    private int U(float f, int[] nArray) {
        HashMap<CallSite, Integer> hashMap = new HashMap<CallSite, Integer>();
        for (int i = 0; i < this.vertices; ++i) {
            String string = (int)Math.floor(this.pos[i * 3] / f) + "," + (int)Math.floor(this.pos[i * 3 + 1] / f) + "," + (int)Math.floor(this.pos[i * 3 + 2] / f) + "," + this.material[i] + "," + Math.round(this.uv[i * 2] * 64.0f) + "," + Math.round(this.uv[i * 2 + 1] * 64.0f);
            Integer n = hashMap.putIfAbsent((CallSite)((Object)string), hashMap.size());
            nArray[i] = n == null ? hashMap.size() - 1 : n;
        }
        HashSet<Long> hashSet = new HashSet<Long>();
        for (int i = 0; i < this.triangles; ++i) {
            int n = nArray[this.tris[i * 3]];
            int n2 = nArray[this.tris[i * 3 + 1]];
            int n3 = nArray[this.tris[i * 3 + 2]];
            if (n == n2 || n2 == n3 || n == n3) continue;
            hashSet.add(HasTriangles.c(n, n2, n3));
        }
        return hashSet.size();
    }

    private static long c(int n, int n2, int n3) {
        int n4 = Math.min(n, Math.min(n2, n3));
        int n5 = Math.max(n, Math.max(n2, n3));
        int n6 = n + n2 + n3 - n4 - n5;
        return ((long)n4 * 2654435761L + (long)n6) * 2246822519L + (long)n5;
    }

    int[] O(int[] nArray) {
        int n;
        int n2;
        int n3;
        HashMap<Long, Integer> hashMap = new HashMap<Long, Integer>();
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (n3 = 0; n3 < this.triangles; ++n3) {
            int n4 = Legs.C(nArray, this.tris[n3 * 3], this.tris[n3 * 3 + 1], this.tris[n3 * 3 + 2]);
            for (n2 = 0; n2 < 3; ++n2) {
                n = this.tris[n3 * 3 + n2];
                if (nArray[n] == n4) continue;
                Integer n5 = (Integer)hashMap.get((long)n * 8L + (long)n4);
                if (n5 == null) {
                    n5 = this.vertices + arrayList.size();
                    hashMap.put((long)n * 8L + (long)n4, n5);
                    arrayList.add(n);
                    arrayList2.add(n4);
                }
                this.tris[n3 * 3 + n2] = n5;
            }
        }
        n3 = this.vertices;
        this.B(arrayList.size(), 0);
        int[] nArray2 = Arrays.copyOf(nArray, n3 + arrayList.size());
        for (n2 = 0; n2 < arrayList.size(); ++n2) {
            n = (Integer)arrayList.get(n2);
            int n6 = n3 + n2;
            System.arraycopy(this.pos, n * 3, this.pos, n6 * 3, 3);
            System.arraycopy(this.nrm, n * 3, this.nrm, n6 * 3, 3);
            System.arraycopy(this.uv, n * 2, this.uv, n6 * 2, 2);
            System.arraycopy(this.influence, n * 4, this.influence, n6 * 4, 4);
            System.arraycopy(this.weight, n * 4, this.weight, n6 * 4, 4);
            this.material[n6] = this.material[n];
            this.color[n6] = this.color[n];
            nArray2[n6] = (Integer)arrayList2.get(n2);
        }
        this.vertices += arrayList.size();
        return nArray2;
    }

    void V(float f, boolean bl) {
        this.flipped = bl;
        if (bl) {
            for (int i = 0; i < this.vertices; ++i) {
                this.pos[i * 3] = -this.pos[i * 3];
                this.pos[i * 3 + 2] = -this.pos[i * 3 + 2];
                this.nrm[i * 3] = -this.nrm[i * 3];
                this.nrm[i * 3 + 2] = -this.nrm[i * 3 + 2];
            }
        }
        float[] fArray = this.A();
        this.scale = f / Math.max(1.0E-6f, fArray[4] - fArray[1]);
        this.shiftX = -(fArray[0] + fArray[3]) * 0.5f;
        this.shiftY = -fArray[1];
        this.shiftZ = -(fArray[2] + fArray[5]) * 0.5f;
        for (int i = 0; i < this.vertices; ++i) {
            this.pos[i * 3] = (this.pos[i * 3] + this.shiftX) * this.scale;
            this.pos[i * 3 + 1] = (this.pos[i * 3 + 1] + this.shiftY) * this.scale;
            this.pos[i * 3 + 2] = (this.pos[i * 3 + 2] + this.shiftZ) * this.scale;
        }
    }

    float[] A() {
        float[] fArray = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
        for (int i = 0; i < this.vertices; ++i) {
            for (int j = 0; j < 3; ++j) {
                fArray[j] = Math.min(fArray[j], this.pos[i * 3 + j]);
                fArray[j + 3] = Math.max(fArray[j + 3], this.pos[i * 3 + j]);
            }
        }
        return fArray;
    }

    float[] m(int n) {
        float[] fArray = this.globals[n];
        return fArray == null ? new float[3] : Rotation.r(fArray, 0.0f, 0.0f, 0.0f);
    }

    float[] e(int n) {
        float[] fArray = this.m(n);
        float f = this.flipped ? -fArray[0] : fArray[0];
        float f2 = this.flipped ? -fArray[2] : fArray[2];
        return new float[]{(f + this.shiftX) * this.scale, (fArray[1] + this.shiftY) * this.scale, (f2 + this.shiftZ) * this.scale};
    }

    boolean p(int n, int n2) {
        int n3 = n;
        for (int i = 0; n3 >= 0 && i <= this.parent.length; ++i) {
            if (n3 == n2) {
                return true;
            }
            n3 = this.parent[n3];
        }
        return false;
    }

    float[] N(int n) {
        float[] fArray = new float[this.vertices];
        for (int i = 0; i < this.vertices; ++i) {
            for (int j = 0; j < 4; ++j) {
                int n2 = this.influence[i * 4 + j];
                if (n2 < 0 || !this.p(n2, n)) continue;
                int n3 = i;
                fArray[n3] = fArray[n3] + this.weight[i * 4 + j];
            }
        }
        return fArray;
    }
}
