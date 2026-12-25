package krispy.weapon;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import krispy.weapon.ButterflyKcm;
import krispy.weapon.Count;
import krispy.weapon.Count2;
import krispy.weapon.Extra;
import krispy.weapon.Levels;
import krispy.weapon.Material;
import krispy.weapon.NormalStrength;
import krispy.weapon.CsgoShader;
import krispy.weapon.View;
import net.minecraft.class_1011;
import net.minecraft.class_10789;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.BufferUtils;

public final class KnifeRenderer {
    static final int MAX_JOINTS = 64;
    static final int HEADER = 272;
    static final int UBO_SIZE = 4368;
    static final int POOL = 8;
    static final float REVEAL_DIST = 6.6f;
    private static VertexFormat format;
    private static RenderPipeline solid;
    private static boolean failed;
    private static Count knife;
    private static Count arm;
    private static View knifeA;
    private static View knifeO;
    private static View flat;
    private static View black;
    private static GpuBuffer[] ubos;
    private static ByteBuffer scratch;
    private static int uboNext;
    private static GpuTexture revealColor;
    private static GpuTexture revealDepth;
    private static GpuTextureView revealColorView;
    private static GpuTextureView revealDepthView;
    private static int revealW;
    private static int revealH;
    private static float START;
    static final int ARM_COLOR = -15198180;
    private static NormalStrength look;
    private static Matrix4f view;
    private static Matrix4f[] one;
    private static Matrix4f[] parts;

    private KnifeRenderer() {
    }

    private static VertexFormat format() {
        if (format != null) return format;
        VertexFormatElement vertexFormatElement = KnifeRenderer.register(3);
        VertexFormatElement vertexFormatElement2 = KnifeRenderer.register(4);
        VertexFormatElement vertexFormatElement3 = KnifeRenderer.register(5);
        format = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("Color", VertexFormatElement.COLOR).add("UV0", VertexFormatElement.UV0).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).add("Normal", VertexFormatElement.NORMAL).padding(1).add("Tangent", vertexFormatElement).add("TriA", vertexFormatElement2).add("TriB", vertexFormatElement3).build();
        return format;
    }

    private static VertexFormatElement register(int n) {
        for (int i = 31; i >= 7; --i) {
            if (VertexFormatElement.byId((int)i) != null) continue;
            return VertexFormatElement.register((int)i, (int)n, (VertexFormatElement.Type)VertexFormatElement.Type.FLOAT, (VertexFormatElement.Usage)VertexFormatElement.Usage.UV, 4);
        }
        throw new IllegalStateException("no free vertex element ids");
    }

    private static RenderPipeline.Builder base(String string) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"r87f4560b4c09f4", (String)("pipeline/" + string))).withVertexShader(CsgoShader.VIEWMODEL).withFragmentShader(CsgoShader.VIEWMODEL).withUniform("CsData", class_10789.field_60031).withSampler("Sampler0").withSampler("Sampler1").withSampler("Sampler2").withSampler("Sampler3").withCull(false).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withVertexFormat(KnifeRenderer.format(), VertexFormat.class_5596.field_27379);
    }

    public static boolean failed() {
        return failed;
    }

    public static boolean ensure() {
        if (failed) {
            return false;
        }
        if (knife != null) {
            return true;
        }
        ButterflyKcm butterflyKcm = ButterflyKcm.now();
        if (butterflyKcm == null) {
            if (!ButterflyKcm.failed()) return false;
            failed = true;
            System.err.println("Krispy: CS:GO assets failed to load");
            return false;
        }
        try {
            if (solid == null) {
                solid = KnifeRenderer.base("cs_viewmodel").withDepthWrite(true).build();
            }
            if (!CsgoShader.ready(solid)) {
                failed = true;
                return false;
            }
            GpuDevice gpuDevice = RenderSystem.getDevice();
            knife = KnifeRenderer.mesh(gpuDevice, "butterfly knife", butterflyKcm.knife.meshes[0]);
            arm = KnifeRenderer.mesh(gpuDevice, "black arm", KnifeRenderer.armCuboid());
            knifeA = KnifeRenderer.tex(gpuDevice, butterflyKcm.knifeAlbedo);
            knifeO = KnifeRenderer.tex(gpuDevice, butterflyKcm.knifeOrm);
            flat = KnifeRenderer.tex(gpuDevice, new Levels("flat", 1, 1, new int[][]{{-8355585}}));
            black = KnifeRenderer.tex(gpuDevice, new Levels("black", 1, 1, new int[][]{{-15198180}}));
            for (int i = 0; i < 8; ++i) {
                KnifeRenderer.ubos[i] = gpuDevice.createBuffer(KnifeRenderer::lmbd$ensure$0, 136, 4368L);
            }
            scratch = BufferUtils.createByteBuffer(4368);
            return true;
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: CS:GO viewmodel upload failed: " + String.valueOf(throwable));
            throwable.printStackTrace();
            failed = true;
            KnifeRenderer.release();
            return false;
        }
    }

    private static Count mesh(GpuDevice gpuDevice, String string, Material material) {
        VertexFormat vertexFormat = KnifeRenderer.format();
        int n = vertexFormat.getVertexSize();
        int n2 = material.idx.length / 3;
        int n3 = n2 * 3;
        ByteBuffer byteBuffer = BufferUtils.createByteBuffer((int)(n * n3)).order(ByteOrder.nativeOrder());
        for (int i = 0; i < n2; ++i) {
            int n4 = material.idx[i * 3];
            int n5 = material.idx[i * 3 + 1];
            int n6 = material.idx[i * 3 + 2];
            float f = (material.pos[n4 * 3] + material.pos[n5 * 3] + material.pos[n6 * 3]) / 3.0f;
            float f2 = (material.pos[n4 * 3 + 1] + material.pos[n5 * 3 + 1] + material.pos[n6 * 3 + 1]) / 3.0f;
            float f3 = (material.pos[n4 * 3 + 2] + material.pos[n5 * 3 + 2] + material.pos[n6 * 3 + 2]) / 3.0f;
            Vector3f vector3f = new Vector3f(material.pos[n5 * 3] - material.pos[n4 * 3], material.pos[n5 * 3 + 1] - material.pos[n4 * 3 + 1], material.pos[n5 * 3 + 2] - material.pos[n4 * 3 + 2]);
            Vector3f vector3f2 = new Vector3f(material.pos[n6 * 3] - material.pos[n4 * 3], material.pos[n6 * 3 + 1] - material.pos[n4 * 3 + 1], material.pos[n6 * 3 + 2] - material.pos[n4 * 3 + 2]);
            Vector3f vector3f3 = vector3f.cross((Vector3fc)vector3f2);
            if (vector3f3.lengthSquared() < 1.0E-20f) {
                vector3f3.set(0.0f, 1.0f, 0.0f);
            }
            vector3f3.normalize();
            float f4 = Count2.hash(i * 7 + 3);
            for (int j = 0; j < 3; ++j) {
                int n7 = material.idx[i * 3 + j];
                int n8 = (i * 3 + j) * n;
                byteBuffer.putFloat(n8, material.pos[n7 * 3]);
                byteBuffer.putFloat(n8 + 4, material.pos[n7 * 3 + 1]);
                byteBuffer.putFloat(n8 + 8, material.pos[n7 * 3 + 2]);
                for (int k = 0; k < 4; ++k) {
                    byteBuffer.put(n8 + 12 + k, material.joints[n7 * 4 + k]);
                }
                byteBuffer.putFloat(n8 + 16, material.uv[n7 * 2]);
                byteBuffer.putFloat(n8 + 20, material.uv[n7 * 2 + 1]);
                byteBuffer.putShort(n8 + 24, (short)Math.round(material.weights[n7 * 4] * 32767.0f));
                byteBuffer.putShort(n8 + 26, (short)Math.round(material.weights[n7 * 4 + 1] * 32767.0f));
                byteBuffer.putShort(n8 + 28, (short)Math.round(material.weights[n7 * 4 + 2] * 32767.0f));
                byteBuffer.putShort(n8 + 30, (short)Math.round(material.weights[n7 * 4 + 3] * 32767.0f));
                byteBuffer.put(n8 + 32, KnifeRenderer.nb(material.nrm[n7 * 3]));
                byteBuffer.put(n8 + 33, KnifeRenderer.nb(material.nrm[n7 * 3 + 1]));
                byteBuffer.put(n8 + 34, KnifeRenderer.nb(material.nrm[n7 * 3 + 2]));
                byteBuffer.putFloat(n8 + 36, material.tan[n7 * 4]);
                byteBuffer.putFloat(n8 + 40, material.tan[n7 * 4 + 1]);
                byteBuffer.putFloat(n8 + 44, material.tan[n7 * 4 + 2]);
                byteBuffer.putFloat(n8 + 48, material.tan[n7 * 4 + 3]);
                byteBuffer.putFloat(n8 + 52, f);
                byteBuffer.putFloat(n8 + 56, f2);
                byteBuffer.putFloat(n8 + 60, f3);
                byteBuffer.putFloat(n8 + 64, f4);
                byteBuffer.putFloat(n8 + 68, vector3f3.x);
                byteBuffer.putFloat(n8 + 72, vector3f3.y);
                byteBuffer.putFloat(n8 + 76, vector3f3.z);
                byteBuffer.putFloat(n8 + 80, 0.0f);
            }
        }
        return KnifeRenderer.upload(gpuDevice, string, byteBuffer, n, n3);
    }

    private static Material armCuboid() {
        float[][] fArrayArray = new float[][]{{1.0f, 0.0f, 0.0f},new float[]{-1.0f, 0.0f, 0.0f},new float[]{0.0f, 1.0f, 0.0f},new float[]{0.0f, -1.0f, 0.0f},new float[]{0.0f, 0.0f, 1.0f},new float[]{0.0f, 0.0f, -1.0f}};
        float[] fArray = new float[]{-3.0f, -2.0f, -2.0f};
        float[] fArray2 = new float[]{1.0f, 10.0f, 2.0f};
        Material material = new Material();
        material.vcount = 24;
        material.pos = new float[72];
        material.nrm = new float[72];
        material.tan = new float[96];
        material.uv = new float[48];
        material.joints = new byte[96];
        material.weights = new float[96];
        material.idx = new int[36];
        int n = 0;
        int n2 = 0;
        for (float[] fArray3 : fArrayArray) {
            int n3;
            int n4 = fArray3[0] != 0.0f ? 0 : (fArray3[1] != 0.0f ? 1 : 2);
            int n5 = (n4 + 1) % 3;
            int n6 = (n4 + 2) % 3;
            float f = fArray3[n4] > 0.0f ? fArray2[n4] : fArray[n4];
            float[][] fArrayArray2 = new float[][]{{fArray[n5], fArray[n6]}, {fArray2[n5], fArray[n6]}, {fArray2[n5], fArray2[n6]}, {fArray[n5], fArray2[n6]}};
            int n7 = n;
            int n8 = fArrayArray2.length;
            for (n3 = 0; n3 < n8; ++n3) {
                float[] fArray4 = fArrayArray2[n3];
                float[] fArray5 = new float[3];
                fArray5[n4] = f;
                fArray5[n5] = fArray4[0];
                fArray5[n6] = fArray4[1];
                System.arraycopy(fArray5, 0, material.pos, n * 3, 3);
                System.arraycopy(fArray3, 0, material.nrm, n * 3, 3);
                material.tan[n * 4 + n5] = 1.0f;
                material.tan[n * 4 + 3] = 1.0f;
                material.uv[n * 2] = 0.5f;
                material.uv[n * 2 + 1] = 0.5f;
                material.weights[n * 4] = 1.0f;
                ++n;
            }
            int[] nArray = new int[]{0, 1, 2, 0, 2, 3};
            n3 = nArray.length;
            for (int i = 0; i < n3; ++i) {
                material.idx[n2++] = n7 + nArray[i];
            }
        }
        return material;
    }

    private static byte nb(float f) {
        return (byte)Math.max(-127, Math.min(127, Math.round(f * 127.0f)));
    }

    private static Count upload(GpuDevice gpuDevice, String string, ByteBuffer byteBuffer, int n, int n2) {
        byteBuffer.position(0);
        byteBuffer.limit(n * n2);
        Count count = new Count();
        count.vbo = gpuDevice.createBuffer(() -> KnifeRenderer.lmbd$upload$0(string), 32, byteBuffer);
        ByteBuffer byteBuffer2 = BufferUtils.createByteBuffer((int)(n2 * 4)).order(ByteOrder.nativeOrder());
        for (int i = 0; i < n2; ++i) {
            byteBuffer2.putInt(i);
        }
        byteBuffer2.flip();
        count.ibo = gpuDevice.createBuffer(() -> KnifeRenderer.lmbd$upload$1(string), 64, byteBuffer2);
        count.count = n2;
        return count;
    }

    private static View tex(GpuDevice gpuDevice, Levels levels) {
        View view = new View();
        int n = levels.levels.length;
        view.tex = gpuDevice.createTexture(() -> KnifeRenderer.lmbd$tex$0(levels), 5, TextureFormat.RGBA8, levels.w, levels.h, 1, n);
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        int n2 = levels.w;
        int n3 = levels.h;
        for (int i = 0; i < n; ++i) {
            int[] nArray = levels.levels[i];
            try (class_1011 class_10112 = new class_1011(n2, n3, false);){
                for (int j = 0; j < n3; ++j) {
                    for (int k = 0; k < n2; ++k) {
                        class_10112.method_61941(k, j, nArray[j * n2 + k]);
                    }
                }
                commandEncoder.writeToTexture(view.tex, class_10112, i, 0, 0, 0, n2, n3, 0, 0);
            }
            n2 = Math.max(1, n2 / 2);
            n3 = Math.max(1, n3 / 2);
        }
        view.view = gpuDevice.createTextureView(view.tex);
        return view;
    }

    public static void drawHold(Extra extra, Matrix4f matrix4f, Matrix4f[] matrix4fArray) {
        int n;
        GpuTextureView gpuTextureView;
        if (!KnifeRenderer.ensure()) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        class_276 class_2762 = class_3102.method_1522();
        GpuTextureView gpuTextureView2 = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : class_2762.method_71639();
        GpuTextureView gpuTextureView3 = gpuTextureView = RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : class_2762.method_71640();
        if (gpuTextureView2 == null || gpuTextureView == null) {
            return;
        }
        GpuTextureView gpuTextureView4 = class_3102.field_1773.method_22974().method_71650();
        float f = ((float)System.nanoTime() - START) / 1.0E9f;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        uboNext = 0;
        view.set((Matrix4fc)extra.extra);
        KnifeRenderer.reset(extra);
        KnifeRenderer.look.rough = 0.9f;
        KnifeRenderer.look.normalStrength = 0.0f;
        KnifeRenderer.look.ambient = 0.55f;
        one[0].set((Matrix4fc)matrix4f);
        int n2 = KnifeRenderer.write(commandEncoder, extra.proj, view, look, f, one, 1);
        KnifeRenderer.reset(extra);
        KnifeRenderer.knifeLook();
        for (n = 0; n < 4; ++n) {
            parts[n].set((Matrix4fc)matrix4fArray[n]);
        }
        n = KnifeRenderer.write(commandEncoder, extra.proj, view, look, f, parts, 4);
        try (RenderPass renderPass = commandEncoder.createRenderPass(KnifeRenderer::lmbd$drawHold$0, gpuTextureView2, OptionalInt.empty(), gpuTextureView, OptionalDouble.empty());){
            renderPass.setPipeline(solid);
            KnifeRenderer.bind(renderPass, gpuTextureView4, KnifeRenderer.black.view, KnifeRenderer.flat.view, KnifeRenderer.flat.view, ubos[n2], true);
            KnifeRenderer.draw(renderPass, arm);
            KnifeRenderer.bind(renderPass, gpuTextureView4, KnifeRenderer.knifeA.view, KnifeRenderer.flat.view, KnifeRenderer.knifeO.view, ubos[n], false);
            KnifeRenderer.draw(renderPass, knife);
            return;
        }
    }

    private static void knifeLook() {
        KnifeRenderer.look.orm = true;
        KnifeRenderer.look.normalStrength = 0.0f;
        KnifeRenderer.look.ambient = 0.32f;
        KnifeRenderer.look.steel = 2.0f;
        KnifeRenderer.look.env = 1.2f;
        KnifeRenderer.look.galaxy = 1.0f;
    }

    private static void knifeBuild(float f) {
        KnifeRenderer.look.mode = f < 1.0f ? 1 : 0;
        KnifeRenderer.look.progress = f * 1.25f;
        KnifeRenderer.look.width = 0.2f;
        KnifeRenderer.look.flyDistance = 0.008f;
        KnifeRenderer.look.seed[0] = 0.0f;
        KnifeRenderer.look.seed[1] = -0.29f;
        KnifeRenderer.look.seed[2] = 0.0f;
        KnifeRenderer.look.seed[3] = 0.952381f;
        KnifeRenderer.look.mirror = false;
        KnifeRenderer.look.noise = 6.0f;
    }

    private static void reset(Extra extra) {
        KnifeRenderer.look.mode = 0;
        KnifeRenderer.look.galaxy = 0.0f;
        KnifeRenderer.look.progress = 1.0f;
        KnifeRenderer.look.width = 0.22f;
        KnifeRenderer.look.flyDistance = 0.35f;
        KnifeRenderer.look.rise = 0.0f;
        KnifeRenderer.look.rough = 0.8f;
        KnifeRenderer.look.metal = 0.0f;
        KnifeRenderer.look.orm = false;
        KnifeRenderer.look.normalStrength = 1.0f;
        KnifeRenderer.look.block = extra == null ? 15 : extra.block;
        KnifeRenderer.look.sky = extra == null ? 15 : extra.sky;
        KnifeRenderer.look.worldLight = extra == null ? 0.0f : 0.85f;
        KnifeRenderer.look.ambient = 0.34f;
        KnifeRenderer.look.steel = 1.0f;
        KnifeRenderer.look.env = 1.0f;
        KnifeRenderer.look.glow[0] = 0.75f;
        KnifeRenderer.look.glow[1] = 0.88f;
        KnifeRenderer.look.glow[2] = 1.0f;
        KnifeRenderer.look.glow[3] = 0.95f;
        KnifeRenderer.look.mirror = false;
        KnifeRenderer.look.noise = 9.0f;
    }

    private static void bind(RenderPass renderPass, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, GpuTextureView gpuTextureView4, GpuBuffer gpuBuffer, boolean bl) {
        renderPass.setUniform("CsData", gpuBuffer);
        renderPass.bindTexture("Sampler0", gpuTextureView2, bl ? RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST) : RenderSystem.getSamplerCache().method_75293(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, true));
        renderPass.bindTexture("Sampler1", gpuTextureView3, RenderSystem.getSamplerCache().method_75293(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, true));
        renderPass.bindTexture("Sampler2", gpuTextureView, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
        renderPass.bindTexture("Sampler3", gpuTextureView4, RenderSystem.getSamplerCache().method_75293(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, true));
    }

    private static void draw(RenderPass renderPass, Count count) {
        renderPass.setVertexBuffer(0, count.vbo);
        renderPass.setIndexBuffer(count.ibo, VertexFormat.class_5595.field_27373);
        renderPass.drawIndexed(0, 0, count.count, 1);
    }

    private static int write(CommandEncoder commandEncoder, Matrix4f matrix4f, Matrix4f matrix4f2, NormalStrength normalStrength, float f, Matrix4f[] matrix4fArray, int n) {
        int n2 = uboNext++ % 8;
        ByteBuffer byteBuffer = scratch;
        byteBuffer.clear();
        matrix4f.get(0, byteBuffer);
        matrix4f2.get(64, byteBuffer);
        KnifeRenderer.put4(byteBuffer, 128, normalStrength.mode, normalStrength.progress, normalStrength.width, f);
        KnifeRenderer.put4(byteBuffer, 144, normalStrength.glow[0], normalStrength.glow[1], normalStrength.glow[2], normalStrength.glow[3]);
        KnifeRenderer.put4(byteBuffer, 160, normalStrength.rough, normalStrength.metal, normalStrength.orm ? 1.0f : 0.0f, normalStrength.normalStrength);
        KnifeRenderer.put4(byteBuffer, 176, normalStrength.block, normalStrength.sky, normalStrength.worldLight, normalStrength.galaxy);
        KnifeRenderer.put4(byteBuffer, 192, 0.0f, normalStrength.flyDistance, normalStrength.rise, normalStrength.ambient);
        KnifeRenderer.put4(byteBuffer, 208, normalStrength.key[0], normalStrength.key[1], normalStrength.key[2], normalStrength.key[3]);
        KnifeRenderer.put4(byteBuffer, 224, normalStrength.fill[0], normalStrength.fill[1], normalStrength.fill[2], normalStrength.fill[3]);
        KnifeRenderer.put4(byteBuffer, 240, normalStrength.steel, normalStrength.env, normalStrength.mirror ? 1.0f : 0.0f, normalStrength.noise);
        KnifeRenderer.put4(byteBuffer, 256, normalStrength.seed[0], normalStrength.seed[1], normalStrength.seed[2], normalStrength.seed[3]);
        for (int i = 0; i < 64; ++i) {
            Matrix4f matrix4f3 = i < n ? matrix4fArray[i] : matrix4fArray[0];
            matrix4f3.get(272 + i * 64, byteBuffer);
        }
        byteBuffer.position(0);
        byteBuffer.limit(4368);
        commandEncoder.writeToBuffer(ubos[n2].slice(), byteBuffer);
        return n2;
    }

    private static void put4(ByteBuffer byteBuffer, int n, float f, float f2, float f3, float f4) {
        byteBuffer.putFloat(n, f);
        byteBuffer.putFloat(n + 4, f2);
        byteBuffer.putFloat(n + 8, f3);
        byteBuffer.putFloat(n + 12, f4);
    }

    public static GpuTextureView renderKnife(int n, int n2, float f, float f2, float f3, float f4, float f5) {
        int n3;
        if (!KnifeRenderer.ensure() || n <= 0 || n2 <= 0) {
            return null;
        }
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (revealColor == null || revealW != n || revealH != n2) {
            KnifeRenderer.closeReveal();
            revealColor = gpuDevice.createTexture(KnifeRenderer::lmbd$renderKnife$0, 13, TextureFormat.RGBA8, n, n2, 1, 1);
            revealDepth = gpuDevice.createTexture(KnifeRenderer::lmbd$renderKnife$1, 8, TextureFormat.DEPTH32, n, n2, 1, 1);
            revealColorView = gpuDevice.createTextureView(revealColor);
            revealDepthView = gpuDevice.createTextureView(revealDepth);
            revealW = n;
            revealH = n2;
        }
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        commandEncoder.clearColorAndDepthTextures(revealColor, 0, revealDepth, 1.0);
        float f6 = (float)n / (float)n2;
        Matrix4f matrix4f = new Matrix4f().perspective((float)Math.toRadians(22.0), f6, 0.1f, 100.0f);
        float f7 = 6.6f / f3 / Math.min(1.0f, f6 / 1.6f);
        Matrix4f matrix4f2 = new Matrix4f().lookAt(0.0f, 0.0f, f7, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        Matrix4f matrix4f3 = new Matrix4f().rotateX(f2).rotateY(f).rotateZ((float)Math.toRadians(-84.0)).scale(3.7f).translate(0.0f, -0.212f, 0.0f);
        for (n3 = 0; n3 < 4; ++n3) {
            parts[n3].set((Matrix4fc)matrix4f3);
        }
        uboNext = 0;
        KnifeRenderer.reset(null);
        KnifeRenderer.knifeLook();
        KnifeRenderer.knifeBuild(f4);
        KnifeRenderer.look.key[0] = -0.5f;
        KnifeRenderer.look.key[1] = 0.6f;
        KnifeRenderer.look.key[2] = 0.8f;
        KnifeRenderer.look.key[3] = 1.05f;
        n3 = KnifeRenderer.write(commandEncoder, matrix4f, matrix4f2, look, f5, parts, 4);
        KnifeRenderer.look.key[0] = -0.45f;
        KnifeRenderer.look.key[1] = 0.75f;
        KnifeRenderer.look.key[2] = 0.55f;
        KnifeRenderer.look.key[3] = 0.95f;
        GpuTextureView gpuTextureView = class_310.method_1551().field_1773.method_22974().method_71650();
        try (RenderPass renderPass = commandEncoder.createRenderPass(KnifeRenderer::lmbd$renderKnife$2, revealColorView, OptionalInt.empty(), revealDepthView, OptionalDouble.empty());){
            renderPass.setPipeline(solid);
            KnifeRenderer.bind(renderPass, gpuTextureView, KnifeRenderer.knifeA.view, KnifeRenderer.flat.view, KnifeRenderer.knifeO.view, ubos[n3], false);
            KnifeRenderer.draw(renderPass, knife);
            return revealColorView;
        }
    }

    public static GpuTexture revealTexture() {
        return revealColor;
    }

    private static void closeReveal() {
        for (AutoCloseable autoCloseable : new AutoCloseable[]{revealColorView, revealDepthView, revealColor, revealDepth}) {
            if (autoCloseable == null) continue;
            try {
                autoCloseable.close();
            }
            catch (Throwable throwable) {

            }
        }
        revealDepthView = null;
        revealColorView = null;
        revealDepth = null;
        revealColor = null;
    }

    public static void release() {
        for (Count object : new Count[]{knife, arm}) {
            if (object == null) continue;
            object.close();
        }
        for (View view : new View[]{knifeA, knifeO, flat, black}) {
            if (view == null) continue;
            view.close();
        }
        for (int i = 0; i < 8; ++i) {
            if (ubos[i] == null) continue;
            ubos[i].close();
            KnifeRenderer.ubos[i] = null;
        }
        KnifeRenderer.closeReveal();
        arm = null;
        knife = null;
        black = null;
        flat = null;
        knifeO = null;
        knifeA = null;
        scratch = null;
    }

    private static String lmbd$renderKnife$2() {
        return "Krispy knife reveal";
    }

    private static String lmbd$renderKnife$1() {
        return "Krispy CS:GO reveal depth";
    }

    private static String lmbd$renderKnife$0() {
        return "Krispy CS:GO reveal";
    }

    private static String lmbd$drawHold$0() {
        return "Krispy knife viewmodel";
    }

    private static String lmbd$tex$0(Levels levels) {
        return "Krispy CS:GO " + levels.name;
    }

    private static String lmbd$upload$1(String string) {
        return "Krispy CS:GO " + string + " indices";
    }

    private static String lmbd$upload$0(String string) {
        return "Krispy CS:GO " + string;
    }

    private static String lmbd$ensure$0() {
        return "Krispy CS:GO data";
    }

    static {
        ubos = new GpuBuffer[8];
        START = System.nanoTime();
        look = new NormalStrength();
        view = new Matrix4f();
        one = new Matrix4f[]{new Matrix4f()};
        parts = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
    }
}
