package krispy.util;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10789;
import net.minecraft.class_290;
import net.minecraft.class_2960;

public final class EffectPipelines {
    public static final RenderPipeline COPY = EffectPipelines.builder("copy").withSampler("InSampler").build();
    public static final RenderPipeline MOTION = EffectPipelines.builder("motion_blur").withSampler("InSampler").withUniform("MotionData", class_10789.field_60031).build();
    public static final RenderPipeline SKY = EffectPipelines.builder("procedural_sky").withUniform("SkyData", class_10789.field_60031).build();
    private static final Map<String, Optional<String>> SOURCES = new ConcurrentHashMap<String, Optional<String>>();

    private EffectPipelines() {
    }

    private static RenderPipeline.Builder builder(String string) {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"r87f4560b4c09f4", (String)("pipeline/" + string))).withVertexShader(class_2960.method_60655((String)"r87f4560b4c09f4", (String)"core/fx_fullscreen")).withFragmentShader(class_2960.method_60655((String)"r87f4560b4c09f4", (String)("core/" + string))).withoutBlend().withCull(false).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379);
    }

    public static boolean compiled(RenderPipeline renderPipeline) {
        return RenderSystem.getDevice().precompilePipeline(renderPipeline, EffectPipelines::lmbd$compiled$0).isValid();
    }

    public static void draw(CommandEncoder commandEncoder, RenderPipeline renderPipeline, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, String string, GpuBufferSlice gpuBufferSlice) {
        try (RenderPass renderPass = commandEncoder.createRenderPass(EffectPipelines::lmbd$draw$0, gpuTextureView, OptionalInt.empty());){
            renderPass.setPipeline(renderPipeline);
            if (gpuTextureView2 != null) {
                renderPass.bindTexture("InSampler", gpuTextureView2, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
            }
            if (string != null) {
                renderPass.setUniform(string, gpuBufferSlice);
            }
            renderPass.draw(0, 3);
            return;
        }
    }

    private static String lmbd$draw$0() {
        return "Krispy visual effect";
    }

    private static String lmbd$compiled$0(class_2960 class_29602, ShaderType shaderType) {
        String string = "assets/" + class_29602.method_12836() + "/shaders/" + class_29602.method_12832() + (shaderType == ShaderType.VERTEX ? ".vsh" : ".fsh");
        return SOURCES.computeIfAbsent(string, EffectPipelines::lmbd$compiled$1).orElse(null);
    }

    private static Optional<String> lmbd$compiled$1(String string) {
        Optional<String> optional;
        InputStream inputStream = EffectPipelines.class.getClassLoader().getResourceAsStream(string);
        try {
            Optional<String> optional2 = optional = inputStream == null ? Optional.empty() : Optional.of(new String(inputStream.readNBytes(65536), StandardCharsets.UTF_8));
            if (inputStream == null) return optional;
        }
        catch (Throwable throwable) {
            try {
                if (inputStream == null) throw throwable;
                try {
                    inputStream.close();
                    throw throwable;
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IOException iOException) {
                return Optional.empty();
            }
        }
        try {
            inputStream.close();
        }
        catch (IOException iOException) {

        }
        return optional;
    }
}
