package krispy.util;

import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class OriginX {
    private static final FrustumIntersection FRUSTUM = new FrustumIntersection();
    private static final Matrix4f CLIP = new Matrix4f();
    private static double originX;
    private static double originY;
    private static double originZ;
    private static boolean ready;

    private OriginX() {
    }

    public static void begin(Matrix4f matrix4f, Matrix4f matrix4f2, double d, double d2, double d3) {
        OriginX.set((Matrix4fc)matrix4f, (Matrix4fc)matrix4f2, d, d2, d3);
    }

    public static void beginWorldFrame(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
        class_4184 class_41842 = class_310.method_1551().field_1773.method_19418();
        if (class_41842 == null || !class_41842.method_19332()) {
            OriginX.disable();
            return;
        }
        class_243 class_2432 = class_41842.method_71156();
        OriginX.set(matrix4fc2, matrix4fc, class_2432.field_1352, class_2432.field_1351, class_2432.field_1350);
    }

    private static void set(Matrix4fc matrix4fc, Matrix4fc matrix4fc2, double d, double d2, double d3) {
        CLIP.set(matrix4fc).mul(matrix4fc2);
        boolean bl = ready = CLIP.isFinite() && Double.isFinite(d) && Double.isFinite(d2) && Double.isFinite(d3);
        if (!ready) return;
        FRUSTUM.set((Matrix4fc)CLIP);
        originX = d;
        originY = d2;
        originZ = d3;
    }

    public static void disable() {
        ready = false;
    }

    public static boolean box(double d, double d2, double d3, double d4, double d5, double d6) {
        if (ready) return FRUSTUM.testAab((float)(Math.min(d, d4) - originX - 0.5), (float)(Math.min(d2, d5) - originY - 0.5), (float)(Math.min(d3, d6) - originZ - 0.5), (float)(Math.max(d, d4) - originX + 0.5), (float)(Math.max(d2, d5) - originY + 0.5), (float)(Math.max(d3, d6) - originZ + 0.5));
        return true;
    }
}
