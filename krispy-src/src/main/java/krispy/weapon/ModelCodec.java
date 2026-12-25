package krispy.weapon;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import krispy.weapon.Material;

public final class ModelCodec {
    private static final int MAGIC = 1262701873;
    public String[] boneNames = new String[0];
    public int[] parent = new int[0];
    public float[][] rest = new float[0][];
    public float[][] idle = new float[0][];
    public float[] camera = ModelCodec.identity();
    public Material[] meshes = new Material[0];

    public int bone(String string) {
        for (int i = 0; i < this.boneNames.length; ++i) {
            if (!this.boneNames[i].equals(string)) continue;
            return i;
        }
        return -1;
    }

    public Material mesh(String string) {
        for (Material material : this.meshes) {
            if (!material.material.equals(string)) continue;
            return material;
        }
        return null;
    }

    public static float[] identity() {
        return new float[]{1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
    }

    public static ModelCodec read(InputStream inputStream) throws IOException {
        try (DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(new GZIPInputStream(inputStream, 65536), 65536));){
            int n;
            if (dataInputStream.readInt() != 1262701873) {
                throw new IOException("not a Krispy CS model");
            }
            ModelCodec modelCodec = new ModelCodec();
            int n2 = dataInputStream.readInt();
            modelCodec.boneNames = new String[n2];
            modelCodec.parent = new int[n2];
            modelCodec.rest = new float[n2][];
            modelCodec.idle = new float[n2][];
            for (n = 0; n < n2; ++n) {
                modelCodec.boneNames[n] = dataInputStream.readUTF();
                modelCodec.parent[n] = dataInputStream.readInt();
                modelCodec.rest[n] = ModelCodec.floats(dataInputStream, 16);
                modelCodec.idle[n] = ModelCodec.floats(dataInputStream, 16);
            }
            modelCodec.camera = ModelCodec.floats(dataInputStream, 16);
            n = dataInputStream.readInt();
            modelCodec.meshes = new Material[n];
            for (int i = 0; i < n; ++i) {
                Material material = new Material();
                material.material = dataInputStream.readUTF();
                int n3 = material.vcount = dataInputStream.readInt();
                material.pos = ModelCodec.floats(dataInputStream, n3 * 3);
                material.nrm = ModelCodec.floats(dataInputStream, n3 * 3);
                material.tan = ModelCodec.floats(dataInputStream, n3 * 4);
                material.uv = ModelCodec.floats(dataInputStream, n3 * 2);
                material.joints = new byte[n3 * 4];
                dataInputStream.readFully(material.joints);
                material.weights = ModelCodec.floats(dataInputStream, n3 * 4);
                int n4 = dataInputStream.readInt();
                material.idx = new int[n4];
                for (int j = 0; j < n4; ++j) {
                    material.idx[j] = dataInputStream.readInt();
                }
                modelCodec.meshes[i] = material;
            }
            ModelCodec modelCodec2 = modelCodec;
            return modelCodec2;
        }
    }

    public void write(OutputStream outputStream) throws IOException {
        try (DataOutputStream dataOutputStream = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(outputStream, 65536), 65536));){
            dataOutputStream.writeInt(1262701873);
            dataOutputStream.writeInt(this.boneNames.length);
            for (int i = 0; i < this.boneNames.length; ++i) {
                dataOutputStream.writeUTF(this.boneNames[i]);
                dataOutputStream.writeInt(this.parent[i]);
                ModelCodec.write(dataOutputStream, this.rest[i]);
                ModelCodec.write(dataOutputStream, this.idle[i]);
            }
            ModelCodec.write(dataOutputStream, this.camera);
            dataOutputStream.writeInt(this.meshes.length);
            for (Material material : this.meshes) {
                dataOutputStream.writeUTF(material.material);
                dataOutputStream.writeInt(material.vcount);
                ModelCodec.write(dataOutputStream, material.pos);
                ModelCodec.write(dataOutputStream, material.nrm);
                ModelCodec.write(dataOutputStream, material.tan);
                ModelCodec.write(dataOutputStream, material.uv);
                dataOutputStream.write(material.joints);
                ModelCodec.write(dataOutputStream, material.weights);
                dataOutputStream.writeInt(material.idx.length);
                for (int n : material.idx) {
                    dataOutputStream.writeInt(n);
                }
            }
            return;
        }
    }

    private static float[] floats(DataInputStream dataInputStream, int n) throws IOException {
        float[] fArray = new float[n];
        for (int i = 0; i < n; ++i) {
            fArray[i] = dataInputStream.readFloat();
        }
        return fArray;
    }

    private static void write(DataOutputStream dataOutputStream, float[] fArray) throws IOException {
        for (float f : fArray) {
            dataOutputStream.writeFloat(f);
        }
    }
}
