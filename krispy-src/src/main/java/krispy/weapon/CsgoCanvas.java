package krispy.weapon;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import krispy.weapon.Counter;
import krispy.weapon.Owned;
import krispy.weapon.Canvas;
import net.minecraft.class_1011;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public final class CsgoCanvas
implements Canvas {
    private static final int UV = 65536;
    private final class_332 ctx;
    private final Matrix3x2fStack m;
    private static class_2960 liveId;
    private static Owned liveTex;

    public CsgoCanvas(class_332 class_3322) {
        this.ctx = class_3322;
        this.m = class_3322.method_51448();
    }

    static class_2960 upload(Counter counter) {
        Object object = counter.handle;
        if (object instanceof class_2960) {
            return (class_2960)object;
        }
        GpuDevice gpuDevice = RenderSystem.getDevice();
        object = gpuDevice.createTexture(() -> CsgoCanvas.lmbd$upload$0(counter), 5, TextureFormat.RGBA8, counter.w, counter.h, 1, 1);
        try (class_1011 class_10114 = new class_1011(counter.w, counter.h, false);){
            for (int i = 0; i < counter.h; ++i) {
                for (int j = 0; j < counter.w; ++j) {
                    class_10114.method_61941(j, i, counter.argb[i * counter.w + j]);
                }
            }
            gpuDevice.createCommandEncoder().writeToTexture((GpuTexture)object, class_10114);
        }
        class_2960 class_10113 = class_2960.method_60655((String)"r87f4560b4c09f4", (String)("csgo_ui/" + counter.key));
        class_310.method_1551().method_1531().method_4616((class_2960)class_10113, (class_1044)new Owned((GpuTexture)object, gpuDevice.createTextureView((GpuTexture)object), counter.linear, true));
        counter.handle = class_10113;
        return class_10113;
    }

    public static class_2960 live(GpuTexture gpuTexture, GpuTextureView gpuTextureView) {
        if (liveTex == null) {
            liveTex = new Owned(gpuTexture, gpuTextureView, true, false);
            liveId = class_2960.method_60655((String)"r87f4560b4c09f4", (String)"csgo_ui/live_reveal");
            class_310.method_1551().method_1531().method_4616(liveId, (class_1044)liveTex);
            return liveId;
        } else {
            liveTex.wrap(gpuTexture, gpuTextureView);
        }
        return liveId;
    }

    public static void free(Counter ... counterArray) {
        for (Counter counter : counterArray) {
            Object object;
            if (counter == null || !((object = counter.handle) instanceof class_2960)) continue;
            class_2960 class_29602 = (class_2960)object;
            class_310.method_1551().method_1531().method_4615(class_29602);
            counter.handle = null;
        }
    }

    @Override
    public void fill(float f, float f2, float f3, float f4, int n) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        this.m.pushMatrix();
        this.m.translate(f, f2);
        this.m.scale(f3, f4);
        this.ctx.method_25294(0, 0, 1, 1, n);
        this.m.popMatrix();
    }

    @Override
    public void gradientV(float f, float f2, float f3, float f4, int n, int n2) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        this.m.pushMatrix();
        this.m.translate(f, f2);
        this.m.scale(f3, f4);
        this.ctx.method_25296(0, 0, 1, 1, n, n2);
        this.m.popMatrix();
    }

    @Override
    public void image(Counter counter, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n) {
        class_2960 class_29602;
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        Object object = counter.live;
        class_2960 class_29603 = object instanceof class_2960 ? (class_29602 = (class_2960)object) : CsgoCanvas.upload(counter);
        this.m.pushMatrix();
        this.m.translate(f, f2);
        this.m.scale(f3, f4);
        float f9 = counter.flipV ? (1.0f - f6) * 65536.0f : f6 * 65536.0f;
        int n2 = Math.max(1, Math.round((f8 - f6) * 65536.0f)) * (counter.flipV ? -1 : 1);
        this.ctx.method_25293(class_10799.field_56883, class_29603, 0, 0, f5 * 65536.0f, f9, 1, 1, Math.max(1, Math.round((f7 - f5) * 65536.0f)), n2, 65536, 65536, n);
        this.m.popMatrix();
    }

    @Override
    public void push() {
        this.m.pushMatrix();
    }

    @Override
    public void pop() {
        this.m.popMatrix();
    }

    @Override
    public void translate(float f, float f2) {
        this.m.translate(f, f2);
    }

    @Override
    public void rotate(float f) {
        this.m.rotate(f);
    }

    @Override
    public void scale(float f, float f2) {
        this.m.scale(f, f2);
    }

    @Override
    public void clip(float f, float f2, float f3, float f4) {
        this.ctx.method_44379((int)Math.floor(f), (int)Math.floor(f2), (int)Math.ceil(f + f3), (int)Math.ceil(f2 + f4));
    }

    @Override
    public void unclip() {
        this.ctx.method_44380();
    }

    private static String lmbd$upload$0(Counter counter) {
        return "Krispy CS:GO ui " + counter.key;
    }
}
