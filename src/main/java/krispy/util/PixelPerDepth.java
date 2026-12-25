package krispy.util;

import krispy.mixin.SHOULDRenderBlockOUTLINEMixin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12179;
import net.minecraft.class_12180;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.joml.Vector3fc;

@Environment(value=EnvType.CLIENT)
public final class PixelPerDepth {
    private static final double NEAR = 0.05;
    private final class_243 eye;
    private final Vector3fc forward;
    private final double pixelPerDepth;

    private PixelPerDepth(class_243 class_2432, Vector3fc vector3fc, double d) {
        this.eye = class_2432;
        this.forward = vector3fc;
        this.pixelPerDepth = d;
    }

    public static PixelPerDepth forFrame(float f) {
        class_4184 class_41842 = class_310.method_1551().field_1773.method_19418();
        return new PixelPerDepth(class_41842.method_71156(), class_41842.method_19335(), PixelPerDepth.pixelScale(f));
    }

    public static double pixelScale(float f) {
        class_310 class_3102 = class_310.method_1551();
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        float f2 = ((SHOULDRenderBlockOUTLINEMixin)class_3102.field_1773).krispy$getFov(class_41842, f, true);
        return 2.0 * Math.tan(Math.toRadians(f2) * 0.5) / (double)Math.max(1, class_3102.method_22683().method_4506());
    }

    public static PixelPerDepth forView(class_243 class_2432, Vector3fc vector3fc, double d) {
        return new PixelPerDepth(class_2432, vector3fc, d);
    }

    public void line(class_243 class_2432, class_243 class_2433, int n, float f) {
        double d = this.depth(class_2432);
        double d2 = this.depth(class_2433);
        if (d < 0.05 && d2 < 0.05) return;
        if (d < 0.05) {
            class_2432 = class_2432.method_35590(class_2433, (0.05 - d) / (d2 - d));
            d = 0.05;
        } else if (d2 < 0.05) {
            class_2433 = class_2433.method_35590(class_2432, (0.05 - d2) / (d - d2));
            d2 = 0.05;
        }
        class_243 class_2434 = class_2432.method_1020(this.eye).method_1036(class_2433.method_1020(class_2432));
        double d3 = class_2434.method_1033();
        if (d3 < 1.0E-9) return;
        double d4 = (double)f * 0.5 * this.pixelPerDepth / d3;
        class_243 class_2435 = class_2434.method_1021(d4 * d);
        class_243 class_2436 = class_2434.method_1021(d4 * d2);
        class_12180.method_75547((class_243)class_2432.method_1019(class_2435), (class_243)class_2433.method_1019(class_2436), (class_243)class_2433.method_1020(class_2436), (class_243)class_2432.method_1020(class_2435), (class_12179)class_12179.method_75539((int)n)).method_75533();
    }

    public void box(class_238 class_2382, int n, float f) {
        double d = class_2382.field_1323;
        double d2 = class_2382.field_1322;
        double d3 = class_2382.field_1321;
        double d4 = class_2382.field_1320;
        double d5 = class_2382.field_1325;
        double d6 = class_2382.field_1324;
        for (double d7 : new double[]{d2, d5}) {
            this.line(new class_243(d, d7, d3), new class_243(d4, d7, d3), n, f);
            this.line(new class_243(d4, d7, d3), new class_243(d4, d7, d6), n, f);
            this.line(new class_243(d4, d7, d6), new class_243(d, d7, d6), n, f);
            this.line(new class_243(d, d7, d6), new class_243(d, d7, d3), n, f);
        }
        this.line(new class_243(d, d2, d3), new class_243(d, d5, d3), n, f);
        this.line(new class_243(d4, d2, d3), new class_243(d4, d5, d3), n, f);
        this.line(new class_243(d4, d2, d6), new class_243(d4, d5, d6), n, f);
        this.line(new class_243(d, d2, d6), new class_243(d, d5, d6), n, f);
    }

    private double depth(class_243 class_2432) {
        return (class_2432.field_1352 - this.eye.field_1352) * (double)this.forward.x() + (class_2432.field_1351 - this.eye.field_1351) * (double)this.forward.y() + (class_2432.field_1350 - this.eye.field_1350) * (double)this.forward.z();
    }
}
