package krispy.util;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.Arrays;
import krispy.client.KrispyClient;
import krispy.mixin.SHOULDRenderBlockOUTLINEMixin;
import krispy.module.Module;
import krispy.modules.render.SkyShaders;
import krispy.util.EffectPipelines;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_6367;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;

public final class ShaderCompileFailed {
    private static GpuBuffer uniform;
    private static ByteBuffer data;
    private static class_6367 lowResolution;
    private static boolean ready;
    private static float tickDelta;

    private ShaderCompileFailed() {
    }

    public static void capture(float f) {
        tickDelta = f;
    }

    public static boolean active() {
        class_310 class_3102 = class_310.method_1551();
        if (!SkyShaders.R()) return false;
        if (class_3102 == null) return false;
        if (class_3102.field_1687 == null) return false;
        if (class_3102.field_1687.method_27983().equals(class_1937.field_25180)) return false;
        if (!class_3102.field_1687.method_27983().equals(class_1937.field_25181)) return true;
        if (!SkyShaders.t()) return false;
        return true;
    }

    public static boolean render(boolean bl) {
        if (!ShaderCompileFailed.active() || bl && !SkyShaders.t()) {
            return false;
        }
        class_310 class_3102 = class_310.method_1551();
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        try {
            if (!ready) {
                if (!EffectPipelines.compiled(EffectPipelines.SKY) || !EffectPipelines.compiled(EffectPipelines.COPY)) {
                    throw new IllegalStateException("shader compile failed");
                }
                ready = true;
            }
            if (uniform == null) {
                uniform = RenderSystem.getDevice().createBuffer(ShaderCompileFailed::lmbd$render$0, 136, 128L);
                data = BufferUtils.createByteBuffer(128);
            }
            class_276 class_2762 = class_3102.method_1522();
            int n = class_2762.field_1482;
            int n2 = class_2762.field_1481;
            Vector3f vector3f = new Vector3f(class_41842.method_19335()).normalize();
            Vector3f vector3f2 = new Vector3f((Vector3fc)vector3f).cross(0.0f, 1.0f, 0.0f);
            if (vector3f2.lengthSquared() < 1.0E-4f) {
                vector3f2.set((Vector3fc)new Vector3f(1.0f, 0.0f, 0.0f).rotate((Quaternionfc)class_41842.method_23767()));
            } else {
                vector3f2.normalize();
            }
            Vector3f vector3f3 = new Vector3f((Vector3fc)vector3f2).cross((Vector3fc)vector3f).normalize();
            float f = ((SHOULDRenderBlockOUTLINEMixin)class_3102.field_1773).krispy$getFov(class_41842, tickDelta, true);
            float[][] fArray = SkyShaders.b();
            float[] fArray2 = SkyShaders.C(SkyShaders.s(), fArray[0], fArray[1]);
            ShaderCompileFailed.put(0, vector3f2.x, vector3f2.y, vector3f2.z, (float)Math.tan(Math.toRadians(class_3532.method_15363((float)f, 30.0f, 150.0f)) * 0.5));
            ShaderCompileFailed.put(16, vector3f3.x, vector3f3.y, vector3f3.z, (float)n / (float)Math.max(1, n2));
            ShaderCompileFailed.put(32, vector3f.x, vector3f.y, vector3f.z, SkyShaders.e() * SkyShaders.l());
            ShaderCompileFailed.put(48, fArray[0][0], fArray[0][1], fArray[0][2], SkyShaders.o());
            ShaderCompileFailed.put(64, fArray[1][0], fArray[1][1], fArray[1][2], SkyShaders.X());
            ShaderCompileFailed.put(80, fArray2[0], fArray2[1], fArray2[2], SkyShaders.D());
            int n3 = Arrays.asList(SkyShaders.stringArray).indexOf(SkyShaders.s());
            ShaderCompileFailed.put(96, n3, SkyShaders.q(), SkyShaders.k(), SkyShaders.r());
            ShaderCompileFailed.put(112, n, n2, bl ? 1.0f : 0.0f, SkyShaders.L() ? 1.0f : 0.0f);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.writeToBuffer(uniform.slice(), data);
            float f2 = SkyShaders.M();
            if (f2 < 0.99f) {
                int n4 = Math.max(1, Math.round((float)n * f2));
                int n5 = Math.max(1, Math.round((float)n2 * f2));
                if (lowResolution == null) {
                    lowResolution = new class_6367("Krispy sky resolution", n4, n5, false);
                } else if (ShaderCompileFailed.lowResolution.field_1482 != n4 || ShaderCompileFailed.lowResolution.field_1481 != n5) {
                    lowResolution.method_1234(n4, n5);
                }
                EffectPipelines.draw(commandEncoder, EffectPipelines.SKY, lowResolution.method_71639(), null, "SkyData", uniform.slice());
                EffectPipelines.draw(commandEncoder, EffectPipelines.COPY, class_2762.method_71639(), lowResolution.method_71639(), null, null);
                return true;
            } else {
                if (lowResolution != null) {
                    lowResolution.method_1238();
                    lowResolution = null;
                }
                EffectPipelines.draw(commandEncoder, EffectPipelines.SKY, class_2762.method_71639(), null, "SkyData", uniform.slice());
            }
            return true;
        }
        catch (RuntimeException runtimeException) {
            Module module = KrispyClient.INSTANCE.getModuleManager().getModuleByClass(SkyShaders.class);
            if (module != null) {
                module.toggle(false);
            }
            if (class_3102.field_1724 != null) {
                class_3102.field_1724.method_7353((class_2561)class_2561.method_43470((String)"Krispy: Sky Shaders could not initialize on this renderer."), false);
            }
            System.err.println("Krispy sky renderer: " + runtimeException.getClass().getSimpleName());
            return false;
        }
    }

    private static void put(int n, float f, float f2, float f3, float f4) {
        data.putFloat(n, f);
        data.putFloat(n + 4, f2);
        data.putFloat(n + 8, f3);
        data.putFloat(n + 12, f4);
    }

    public static Vector4f fog(Vector4f vector4f) {
        if (!ShaderCompileFailed.active() || !SkyShaders.A()) return vector4f;
        float[][] fArray = SkyShaders.b();
        float[] fArray2 = SkyShaders.C(SkyShaders.s(), fArray[0], fArray[1]);
        float f = SkyShaders.o();
        vector4f.set(class_3532.method_15363((float)(fArray2[0] * f), 0.0f, 1.0f), class_3532.method_15363((float)(fArray2[1] * f), 0.0f, 1.0f), class_3532.method_15363((float)(fArray2[2] * f), 0.0f, 1.0f), vector4f.w);
        return vector4f;
    }

    public static void release() {
        if (uniform != null) {
            uniform.close();
        }
        if (lowResolution != null) {
            lowResolution.method_1238();
        }
        uniform = null;
        lowResolution = null;
        data = null;
        ready = false;
    }

    private static String lmbd$render$0() {
        return "Krispy sky settings";
    }
}
