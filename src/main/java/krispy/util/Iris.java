package krispy.util;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10366;
import net.minecraft.class_11286;
import net.minecraft.class_12075;
import net.minecraft.class_12160;
import net.minecraft.class_12176;
import net.minecraft.class_12177;
import net.minecraft.class_12180;
import net.minecraft.class_12185;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@Environment(value=EnvType.CLIENT)
public final class Iris {
    private static final MethodHandle SHADER_PACK_IN_USE = Iris.irisProbe();
    private static final class_12185 COLLECTOR = new class_12185();
    private static class_11286 projectionBuffer;

    private Iris() {
    }

    private static MethodHandle irisProbe() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            return MethodHandles.publicLookup().findVirtual(clazz, "isShaderPackInUse", MethodType.methodType(Boolean.TYPE)).bindTo(object);
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException throwable) {
            return null;
        }
    }

    public static boolean shaderPackInUse() {
        if (SHADER_PACK_IN_USE == null) {
            return false;
        }
        try {
            return (boolean)SHADER_PACK_IN_USE.invokeExact();
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static class_12180.class_12181 capture() {
        if (!Iris.shaderPackInUse()) {
            return null;
        }
        if (!Iris.pending()) return class_12180.method_75554((class_12176)COLLECTOR);
        COLLECTOR.method_75558();
        return class_12180.method_75554((class_12176)COLLECTOR);
    }

    public static boolean pending() {
        if (COLLECTOR.method_75560().isEmpty()) return false;
        return true;
    }

    public static void render(class_4184 class_41842, Matrix4f matrix4f, Matrix4f matrix4f2, GpuBufferSlice gpuBufferSlice, GpuBufferSlice gpuBufferSlice2) {
        if (!Iris.pending()) return;
        class_12160 class_121602 = new class_12160();
        class_12160 class_121603 = new class_12160();
        long l = class_156.method_658();
        for (class_12185.class_12186 class_1218633 : COLLECTOR.method_75558()) {
            class_1218633.method_75563().method_75531((class_12177)(class_1218633.method_75562() ? class_121603 : class_121602), class_1218633.method_75857(l));
        }
        if (class_121602.method_76659() && class_121603.method_76659()) return;
        class_12075 class_120752 = new class_12075();
        class_120752.field_63079 = class_41842.method_19332();
        class_120752.field_63078 = class_41842.method_71156();
        class_120752.field_63077 = class_41842.method_19328();
        class_120752.field_63081 = new Quaternionf((Quaternionfc)class_41842.method_23767());
        class_310 class_3102 = class_310.method_1551();
        if (projectionBuffer == null) {
            projectionBuffer = new class_11286("krispy overlay");
        }
        class_4597.class_4598 class_45982 = class_3102.method_22940().method_23000();
        class_4587 class_45872 = new class_4587();
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        GpuBufferSlice gpuBufferSlice3 = RenderSystem.getShaderFog();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix((GpuBufferSlice)projectionBuffer.method_71123(matrix4f2), (class_10366)class_10366.field_54953);
        matrix4fStack.pushMatrix();
        matrix4fStack.mul((Matrix4fc)matrix4f);
        try {
            if (!class_121602.method_76659()) {
                RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
                class_121602.method_75477(class_45872, (class_4597)class_45982, class_120752, matrix4f);
                class_45982.method_22993();
            }
            if (class_121603.method_76659()) return;
            RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(class_3102.method_1522().method_30278(), 1.0);
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice2);
            class_121603.method_75477(class_45872, (class_4597)class_45982, class_120752, matrix4f);
            class_45982.method_22993();
            return;
        }
        finally {
            matrix4fStack.popMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice3);
        }
    }
}
