package krispy.util;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import krispy.mixin.GetRenderSetUPMixin;
import krispy.mixin.GetTRANSFORMSSNIPPETMixin;
import net.minecraft.class_10789;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_290;
import net.minecraft.class_2960;

final class EspRenderLayers {
    public static final class_1921 FILLED = EspRenderLayers.createFilled();
    public static final class_1921 LINES = EspRenderLayers.createLines();

    private EspRenderLayers() {
    }

    private static class_1921 createFilled() {
        RenderPipeline renderPipeline = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"r87f4560b4c09f4", (String)"pipeline/esp_filled")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withVertexShader("core/position_color").withFragmentShader("core/position_color").withBlend(BlendFunction.TRANSLUCENT).withCull(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withVertexFormat(class_290.field_1576, VertexFormat.class_5596.field_27382).build();
        renderPipeline = GetTRANSFORMSSNIPPETMixin.krispy$register(renderPipeline);
        return GetRenderSetUPMixin.krispy$create("krispy_esp_filled", class_12247.method_75927((RenderPipeline)renderPipeline).method_75937().method_75929(1536).method_75938());
    }

    private static class_1921 createLines() {
        RenderPipeline renderPipeline = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"r87f4560b4c09f4", (String)"pipeline/esp_lines")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withUniform("Globals", class_10789.field_60031).withVertexShader("core/rendertype_lines").withFragmentShader("core/rendertype_lines").withBlend(BlendFunction.TRANSLUCENT).withCull(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withVertexFormat(class_290.field_63455, VertexFormat.class_5596.field_27377).build();
        renderPipeline = GetTRANSFORMSSNIPPETMixin.krispy$register(renderPipeline);
        return GetRenderSetUPMixin.krispy$create("krispy_esp_lines", class_12247.method_75927((RenderPipeline)renderPipeline).method_75937().method_75929(256).method_75938());
    }
}
