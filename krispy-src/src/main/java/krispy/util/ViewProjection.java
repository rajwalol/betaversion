package krispy.util;

import krispy.util.Freelook;
import krispy.util.OriginX;
import krispy.util.PixelPerDepth;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_4184;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class ViewProjection {
    private static final float WIDTH = 1.0f;
    private static boolean active;
    private static class_243 cameraPos;
    private static class_243 origin;
    private static PixelPerDepth lines;
    private static Matrix4f viewProjection;

    private ViewProjection() {
    }

    public static void beginFrame(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
        class_4184 class_41842;
        OriginX.beginWorldFrame(matrix4fc, matrix4fc2);
        active = false;
        lines = null;
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1724 == null || class_3102.field_1687 == null || class_3102.field_1755 != null && !(class_3102.field_1755 instanceof class_408) || (class_41842 = class_3102.field_1773.method_19418()) == null || !class_41842.method_19332()) return;
        viewProjection.set(matrix4fc2).mul(matrix4fc);
        cameraPos = class_41842.method_71156();
        origin = Freelook.origin(class_41842);
        Vector3f vector3f = new Vector3f(class_41842.method_19335());
        double d = 2.0 / (double)(matrix4fc2.m11() * (float)Math.max(1, class_3102.method_22683().method_4506()));
        lines = PixelPerDepth.forView(cameraPos, (Vector3fc)vector3f, d);
        active = true;
    }

    public static void draw(class_243 class_2432, int n) {
        if (!active) return;
        lines.line(origin, class_2432, n, 1.0f);
    }

    public static void stem(class_243 class_2432, double d, int n) {
        if (!active) return;
        lines.line(class_2432, class_2432.method_1031(0.0, d, 0.0), n, 1.0f);
    }

    public static Vector4f clip(class_243 class_2432) {
        if (!active) {
            return null;
        }
        Vector4f vector4f = viewProjection.transform(new Vector4f((float)(class_2432.field_1352 - ViewProjection.cameraPos.field_1352), (float)(class_2432.field_1351 - ViewProjection.cameraPos.field_1351), (float)(class_2432.field_1350 - ViewProjection.cameraPos.field_1350), 1.0f));
        return vector4f;
    }

    public static boolean isInFront(class_4184 class_41842, class_243 class_2432) {
        class_243 class_2433 = class_2432.method_1020(class_41842.method_71156());
        Vector3fc vector3fc = class_41842.method_19335();
        if (!(class_2433.field_1352 * (double)vector3fc.x() + class_2433.field_1351 * (double)vector3fc.y() + class_2433.field_1350 * (double)vector3fc.z() > 0.05)) return false;
        return true;
    }

    static {
        cameraPos = class_243.field_1353;
        origin = class_243.field_1353;
        viewProjection = new Matrix4f();
    }
}
