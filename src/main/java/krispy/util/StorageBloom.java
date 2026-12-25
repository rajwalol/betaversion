package krispy.util;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.List;
import krispy.util.InverseProjectionScratch;
import krispy.util.EffectPipelines;
import krispy.util.Start;
import krispy.util.GaussianKernel;
import net.minecraft.class_10789;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_6367;
import org.lwjgl.BufferUtils;

public final class StorageBloom {
    private static final RenderPipeline BLUR = StorageBloom.pipeline("storage_bloom_blur").withUniform("BlurData", class_10789.field_60031).withoutBlend().build();
    private static final RenderPipeline COMPOSITE = StorageBloom.pipeline("storage_bloom_composite").withUniform("BloomData", class_10789.field_60031).withBlend(new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE)).build();
    private static class_6367 mask;
    private static class_6367 horizontal;
    private static class_6367 vertical;
    private static GpuBuffer horizontalData;
    private static GpuBuffer verticalData;
    private static GpuBuffer compositeData;
    private static ByteBuffer values;
    private static ByteBuffer blurValues;
    private static int previousSpread;
    private static boolean ready;
    private static boolean failed;

    private StorageBloom() {
    }

    private static RenderPipeline.Builder pipeline(String string) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"r87f4560b4c09f4", (String)("pipeline/" + string))).withVertexShader(class_2960.method_60655((String)"r87f4560b4c09f4", (String)"core/fx_fullscreen")).withFragmentShader(class_2960.method_60655((String)"r87f4560b4c09f4", (String)("core/" + string))).withSampler("InSampler").withCull(false).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379);
    }

    public static void release() {
        if (mask != null) {
            mask.method_1238();
        }
        if (horizontal != null) {
            horizontal.method_1238();
        }
        if (vertical != null) {
            vertical.method_1238();
        }
        if (horizontalData != null) {
            horizontalData.close();
        }
        if (verticalData != null) {
            verticalData.close();
        }
        if (compositeData != null) {
            compositeData.close();
        }
        vertical = null;
        horizontal = null;
        mask = null;
        compositeData = null;
        verticalData = null;
        horizontalData = null;
        values = null;
        blurValues = null;
        previousSpread = -1;
        ready = false;
        failed = false;
    }

    private static void prepare(int n, int n2) {
        if (!ready) {
            if (!EffectPipelines.compiled(BLUR) || !EffectPipelines.compiled(COMPOSITE)) {
                throw new IllegalStateException("Storage bloom shader compilation failed");
            }
            ready = true;
        }
        if (mask == null) {
            mask = new class_6367("Krispy storage mask", n, n2, true);
            horizontal = new class_6367("Krispy storage bloom horizontal", n, n2, false);
            vertical = new class_6367("Krispy storage bloom vertical", n, n2, false);
            int n3 = 136;
            horizontalData = RenderSystem.getDevice().createBuffer(StorageBloom::lmbd$prepare$0, n3, 144L);
            verticalData = RenderSystem.getDevice().createBuffer(StorageBloom::lmbd$prepare$1, n3, 144L);
            compositeData = RenderSystem.getDevice().createBuffer(StorageBloom::lmbd$prepare$2, n3, 16L);
            values = BufferUtils.createByteBuffer(16);
            blurValues = BufferUtils.createByteBuffer(144);
            return;
        } else {
            if (StorageBloom.mask.field_1482 == n && StorageBloom.mask.field_1481 == n2) return;
            mask.method_1234(n, n2);
            horizontal.method_1234(n, n2);
            vertical.method_1234(n, n2);
        }
    }

    public static void render(class_4587 class_45872, List<Start> list, int n, int n2) {
        if (failed || n <= 0 || list.isEmpty()) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        class_276 class_2762 = class_3102.method_1522();
        if (class_2762 == null || class_2762.field_1482 < 2 || class_2762.field_1481 < 2) {
            return;
        }
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
        GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
        try {
            int n3 = Math.max(1, (class_2762.field_1482 + 1) / 2);
            int n4 = Math.max(1, (class_2762.field_1481 + 1) / 2);
            StorageBloom.prepare(n3, n4);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(mask.method_30277(), 0);
            try {
                RenderSystem.outputColorTextureOverride = mask.method_71639();
                RenderSystem.outputDepthTextureOverride = mask.method_71640();
                InverseProjectionScratch.renderLines(class_45872, list);
            }
            finally {
                RenderSystem.outputColorTextureOverride = gpuTextureView;
                RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            }
            if (previousSpread != n2) {
                GaussianKernel.write(blurValues, n2);
                previousSpread = n2;
            }
            blurValues.putFloat(0, 1.0f / (float)n3);
            blurValues.putFloat(4, 0.0f);
            commandEncoder.writeToBuffer(horizontalData.slice(), blurValues);
            blurValues.putFloat(0, 0.0f);
            blurValues.putFloat(4, 1.0f / (float)n4);
            commandEncoder.writeToBuffer(verticalData.slice(), blurValues);
            values.putFloat(0, (float)Math.min(100, n) / 100.0f);
            values.putFloat(4, 0.0f);
            values.putFloat(8, 0.0f);
            values.putFloat(12, 0.0f);
            commandEncoder.writeToBuffer(compositeData.slice(), values);
            EffectPipelines.draw(commandEncoder, BLUR, horizontal.method_71639(), mask.method_71639(), "BlurData", horizontalData.slice());
            EffectPipelines.draw(commandEncoder, BLUR, vertical.method_71639(), horizontal.method_71639(), "BlurData", verticalData.slice());
            GpuTextureView gpuTextureView3 = gpuTextureView != null ? gpuTextureView : class_2762.method_71639();
            EffectPipelines.draw(commandEncoder, COMPOSITE, gpuTextureView3, vertical.method_71639(), "BloomData", compositeData.slice());
            return;
        }
        catch (RuntimeException runtimeException) {
            StorageBloom.release();
            failed = true;
            if (class_3102.field_1724 != null) {
                class_3102.field_1724.method_7353((class_2561)class_2561.method_43470((String)"Krispy: Storage ESP bloom could not initialize on this renderer."), false);
            }
            System.err.println("Krispy storage bloom: " + runtimeException.getClass().getSimpleName() + ": " + runtimeException.getMessage());
            return;
        }
        finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
        }
    }

    private static String lmbd$prepare$2() {
        return "Storage bloom strength";
    }

    private static String lmbd$prepare$1() {
        return "Storage vertical blur settings";
    }

    private static String lmbd$prepare$0() {
        return "Storage horizontal blur settings";
    }

    static {
        previousSpread = -1;
    }
}
