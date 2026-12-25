package krispy.util;

import java.util.List;
import krispy.util.Color;
import krispy.util.Freelook;
import krispy.util.OriginX;
import krispy.util.EspRenderLayers;
import krispy.util.Start;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_9801;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector4f;

public final class InverseProjectionScratch {
    private static class_332 activeContext;
    private static boolean usingUnscaledProjection;
    private static long lastGuiFrameNanos;
    private static class_243 screenCenter;
    private static class_243 worldRenderOrigin;
    private static Matrix4f inverseProjectionScratch;
    private static Matrix4f inverseViewScratch;
    private static Vector4f centerScratch;

    private InverseProjectionScratch() {
    }

    public static void setContext(class_332 class_3322) {
        activeContext = class_3322;
    }

    public static class_243 getCameraPos() {
        return InverseProjectionScratch.getCamera().method_71156();
    }

    public static class_4184 getCamera() {
        return class_310.method_1551().field_1773.method_19418();
    }

    public static void updateScreenCenter(Matrix4f matrix4f, Matrix4f matrix4f2) {
        try {
            Matrix4f matrix4f3 = inverseProjectionScratch.set((Matrix4fc)matrix4f).invert();
            Matrix4f matrix4f4 = inverseViewScratch.set((Matrix4fc)matrix4f2).invert();
            Vector4f vector4f = centerScratch.set(0.0f, 0.0f, 0.0f, 1.0f).mul((Matrix4fc)matrix4f3).mul((Matrix4fc)matrix4f4);
            vector4f.div(vector4f.w);
            class_243 class_2432 = InverseProjectionScratch.getCamera().method_71156();
            screenCenter = new class_243(class_2432.field_1352 + (double)vector4f.x, class_2432.field_1351 + (double)vector4f.y, class_2432.field_1350 + (double)vector4f.z);
            OriginX.begin(matrix4f, matrix4f2, class_2432.field_1352, class_2432.field_1351, class_2432.field_1350);
            return;
        }
        catch (RuntimeException runtimeException) {
            screenCenter = null;
            OriginX.disable();
        }
    }

    public static class_243 getTracerStart(class_4184 class_41842) {
        return Freelook.origin(class_41842);
    }

    public static double deltaTime() {
        int n = class_310.method_1551().method_47599();
        if (n <= 0) return 1.0;
        double d = 1.0 / (double)n;
        return d;
    }

    public static float beginGuiFrame() {
        long l = System.nanoTime();
        if (lastGuiFrameNanos == 0L) {
            lastGuiFrameNanos = l;
            return 1.0f;
        }
        float f = (float)(l - lastGuiFrameNanos) / 1.6666667E7f;
        lastGuiFrameNanos = l;
        return class_3532.method_15363((float)f, 0.1f, 3.0f);
    }

    public static float fast(float f, float f2, float f3) {
        float f4 = class_3532.method_15363((float)((float)(InverseProjectionScratch.deltaTime() * (double)f3)), 0.0f, 1.0f);
        return (1.0f - f4) * f + f4 * f2;
    }

    public static class_243 getPlayerLookVec(class_1657 class_16572) {
        float f = class_3532.method_15362((double)(class_16572.method_36454() * ((float)Math.PI / 180) - (float)Math.PI));
        float f2 = class_3532.method_15374((double)(class_16572.method_36454() * ((float)Math.PI / 180) - (float)Math.PI));
        float f3 = class_3532.method_15362((double)(class_16572.method_36455() * ((float)Math.PI / 180)));
        return new class_243((double)(f2 * f3), (double)class_3532.method_15374((double)(class_16572.method_36455() * ((float)Math.PI / 180))), (double)(f * f3)).method_1029();
    }

    public static void unscaledProjection() {
        if (activeContext == null || usingUnscaledProjection) return;
        float f = class_310.method_1551().method_22683().method_4495();
        if (f <= 0.0f) {
            f = 1.0f;
        }
        activeContext.method_51448().pushMatrix();
        activeContext.method_51448().scale(1.0f / f, 1.0f / f);
        usingUnscaledProjection = true;
    }

    public static void scaledProjection() {
        if (activeContext == null || !usingUnscaledProjection) return;
        activeContext.method_51448().popMatrix();
        usingUnscaledProjection = false;
    }

    public static void renderRoundedQuad(Matrix3x2fStack matrix3x2fStack, java.awt.Color color, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        if (activeContext == null) return;
        int n = (int)Math.floor(Math.min(d2, d4));
        int n2 = (int)Math.ceil(Math.max(d2, d4));
        double d10 = Math.min(d, d3);
        double d11 = Math.max(d, d3);
        double d12 = n2 - n;
        double d13 = Math.min((d11 - d10) / 2.0, d12 / 2.0);
        double d14 = Math.min(Math.max(0.0, d5), d13);
        double d15 = Math.min(Math.max(0.0, d6), d13);
        double d16 = Math.min(Math.max(0.0, d7), d13);
        double d17 = Math.min(Math.max(0.0, d8), d13);
        int n3 = n;
        int n4 = Integer.MIN_VALUE;
        int n5 = Integer.MIN_VALUE;
        for (int i = n; i < n2; ++i) {
            double d18 = (double)i + 0.5;
            double d19 = InverseProjectionScratch.cornerInset(d18 - (double)n, d12, d14, d17);
            double d20 = InverseProjectionScratch.cornerInset(d18 - (double)n, d12, d15, d16);
            int n6 = (int)Math.ceil(d10 + d19);
            int n7 = (int)Math.floor(d11 - d20);
            if (n7 <= n6) continue;
            if (n4 == Integer.MIN_VALUE) {
                n3 = i;
                n4 = n6;
                n5 = n7;
                continue;
            }
            if (n6 == n4 && n7 == n5) continue;
            activeContext.method_25294(n4, n3, n5, i, color.getRGB());
            n3 = i;
            n4 = n6;
            n5 = n7;
        }
        if (n4 == Integer.MIN_VALUE) return;
        activeContext.method_25294(n4, n3, n5, n2, color.getRGB());
    }

    public static void renderRoundedQuad(Matrix3x2fStack matrix3x2fStack, java.awt.Color color, double d, double d2, double d3, double d4, double d5, double d6) {
        InverseProjectionScratch.renderRoundedQuad(matrix3x2fStack, color, d, d2, d3, d4, d5, d5, d5, d5, d6);
    }

    public static void renderCircle(Matrix3x2fStack matrix3x2fStack, java.awt.Color color, double d, double d2, double d3, int n) {
        if (activeContext == null || d3 <= 0.0) return;
        int n2 = (int)Math.floor(d2 - d3);
        int n3 = (int)Math.ceil(d2 + d3);
        int n4 = n2;
        int n5 = Integer.MIN_VALUE;
        int n6 = Integer.MIN_VALUE;
        for (int i = n2; i < n3; ++i) {
            double d4 = (double)i + 0.5 - d2;
            double d5 = Math.sqrt(Math.max(0.0, d3 * d3 - d4 * d4));
            int n7 = (int)Math.ceil(d - d5);
            int n8 = (int)Math.floor(d + d5);
            if (n8 <= n7) continue;
            if (n5 == Integer.MIN_VALUE) {
                n4 = i;
                n5 = n7;
                n6 = n8;
                continue;
            }
            if (n7 == n5 && n8 == n6) continue;
            activeContext.method_25294(n5, n4, n6, i, color.getRGB());
            n4 = i;
            n5 = n7;
            n6 = n8;
        }
        if (n5 == Integer.MIN_VALUE) return;
        activeContext.method_25294(n5, n4, n6, n3, color.getRGB());
    }

    private static double cornerInset(double d, double d2, double d3, double d4) {
        if (d3 > 0.0 && d < d3) {
            double d5 = d3 - d;
            return d3 - Math.sqrt(Math.max(0.0, d3 * d3 - d5 * d5));
        }
        if (!(d4 > 0.0) || !(d > d2 - d4)) return 0.0;
        double d6 = d - (d2 - d4);
        return d4 - Math.sqrt(Math.max(0.0, d4 * d4 - d6 * d6));
    }

    public static void renderRoundedOutline(class_332 class_3322, java.awt.Color color, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10) {
        InverseProjectionScratch.setContext(class_3322);
        if (d9 <= 0.0 || d3 <= d || d4 <= d2) return;
        int n = (int)Math.floor(d2);
        int n2 = (int)Math.ceil(d4);
        double d11 = d4 - d2;
        double d12 = Math.min((d3 - d) / 2.0, d11 / 2.0);
        double d13 = Math.min(Math.max(0.0, d5), d12);
        double d14 = Math.min(Math.max(0.0, d6), d12);
        double d15 = Math.min(Math.max(0.0, d7), d12);
        double d16 = Math.min(Math.max(0.0, d8), d12);
        double d17 = d + d9;
        double d18 = d2 + d9;
        double d19 = d3 - d9;
        double d20 = d4 - d9;
        double d21 = Math.max(0.0, d20 - d18);
        for (int i = n; i < n2; ++i) {
            double d22 = (double)i + 0.5;
            int n3 = (int)Math.ceil(d + InverseProjectionScratch.cornerInset(d22 - d2, d11, d13, d16));
            int n4 = (int)Math.floor(d3 - InverseProjectionScratch.cornerInset(d22 - d2, d11, d14, d15));
            if (n4 <= n3) continue;
            if (!(d22 <= d18 || d22 >= d20 || d19 <= d17)) {
                int n5 = (int)Math.ceil(d17 + InverseProjectionScratch.cornerInset(d22 - d18, d21, Math.max(0.0, d13 - d9), Math.max(0.0, d16 - d9)));
                int n6 = (int)Math.floor(d19 - InverseProjectionScratch.cornerInset(d22 - d18, d21, Math.max(0.0, d14 - d9), Math.max(0.0, d15 - d9)));
                if (n5 > n3) {
                    class_3322.method_25294(n3, i, n5, i + 1, color.getRGB());
                }
                if (n4 <= n6) continue;
                class_3322.method_25294(n6, i, n4, i + 1, color.getRGB());
                continue;
            }
            class_3322.method_25294(n3, i, n4, i + 1, color.getRGB());
        }
    }

    public static void setScissorRegion(int n, int n2, int n3, int n4) {
    }

    public static class_4587 matrixFrom(double d, double d2, double d3) {
        class_4587 class_45872 = new class_4587();
        class_4184 class_41842 = InverseProjectionScratch.getCamera();
        class_45872.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(class_41842.method_19329()));
        class_45872.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(class_41842.method_19330() + 180.0f));
        class_243 class_2432 = class_41842.method_71156();
        class_45872.method_22904(d - class_2432.field_1352, d2 - class_2432.field_1351, d3 - class_2432.field_1350);
        return class_45872;
    }

    public static void renderQuad(class_4587 class_45872, float f, float f2, float f3, float f4, int n) {
    }

    public static void renderFilledBox(class_4587 class_45872, float f, float f2, float f3, float f4, float f5, float f6, java.awt.Color color) {
        InverseProjectionScratch.renderFilledBoxes(class_45872, List.of(new Color(f, f2, f3, f4, f5, f6, color)));
    }

    public static void renderFilledBoxes(class_4587 class_45872, Iterable<Color> iterable) {
        if (class_45872 == null) return;
        if (iterable == null) return;
        class_1921 class_19212 = EspRenderLayers.FILLED;
        class_287 class_2872 = null;
        Matrix4f matrix4f = class_45872.method_23760().method_23761();
        for (Color color : iterable) {
            if (color == null || color.color() == null || color.color().getAlpha() <= 0 || !OriginX.box(color.x1(), color.y1(), color.z1(), color.x2(), color.y2(), color.z2())) continue;
            if (class_2872 == null) {
                class_2872 = class_289.method_1348().method_60827(class_19212.method_23033(), class_19212.method_23031());
            }
            int n = color.color().getRGB();
            float f = (float)(color.x1() - InverseProjectionScratch.worldRenderOrigin.field_1352);
            float f2 = (float)(color.y1() - InverseProjectionScratch.worldRenderOrigin.field_1351);
            float f3 = (float)(color.z1() - InverseProjectionScratch.worldRenderOrigin.field_1350);
            float f4 = (float)(color.x2() - InverseProjectionScratch.worldRenderOrigin.field_1352);
            float f5 = (float)(color.y2() - InverseProjectionScratch.worldRenderOrigin.field_1351);
            float f6 = (float)(color.z2() - InverseProjectionScratch.worldRenderOrigin.field_1350);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f, f2, f3, f4, f2, f3, f4, f5, f3, f, f5, f3);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f, f2, f6, f, f5, f6, f4, f5, f6, f4, f2, f6);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f, f2, f3, f, f5, f3, f, f5, f6, f, f2, f6);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f4, f2, f3, f4, f2, f6, f4, f5, f6, f4, f5, f3);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f, f2, f3, f, f2, f6, f4, f2, f6, f4, f2, f3);
            InverseProjectionScratch.quad(class_2872, matrix4f, n, f, f5, f3, f4, f5, f3, f4, f5, f6, f, f5, f6);
        }
        if (class_2872 == null) {
            return;
        }
        class_9801 class_98012 = class_2872.method_60794();
        class_9801 class_98013 = class_98012;
        if (class_98013 == null) return;
        class_19212.method_60895(class_98013);
    }

    public static void renderLine(class_4587 class_45872, java.awt.Color color, class_243 class_2432, class_243 class_2433) {
        InverseProjectionScratch.renderLines(class_45872, List.of(new Start(class_2432, class_2433, color)));
    }

    public static void applyCameraTransform(class_4587 class_45872, class_4184 class_41842) {
        class_243 class_2432;
        worldRenderOrigin = class_2432 = class_41842.method_71156();
        class_45872.method_22907((Quaternionfc)new Quaternionf((Quaternionfc)class_41842.method_23767()).conjugate());
    }

    public static void addBoxOutline(List<Start> list, double d, double d2, double d3, double d4, double d5, double d6, java.awt.Color color, float f) {
        if (list == null || color == null || color.getAlpha() == 0 || !OriginX.box(d, d2, d3, d4, d5, d6)) {
            return;
        }
        class_243 class_2432 = new class_243(d, d2, d3);
        class_243 class_2433 = new class_243(d4, d2, d3);
        class_243 class_2434 = new class_243(d, d5, d3);
        class_243 class_2435 = new class_243(d4, d5, d3);
        class_243 class_2436 = new class_243(d, d2, d6);
        class_243 class_2437 = new class_243(d4, d2, d6);
        class_243 class_2438 = new class_243(d, d5, d6);
        class_243 class_2439 = new class_243(d4, d5, d6);
        list.add(new Start(class_2432, class_2433, color, f));
        list.add(new Start(class_2433, class_2437, color, f));
        list.add(new Start(class_2437, class_2436, color, f));
        list.add(new Start(class_2436, class_2432, color, f));
        list.add(new Start(class_2434, class_2435, color, f));
        list.add(new Start(class_2435, class_2439, color, f));
        list.add(new Start(class_2439, class_2438, color, f));
        list.add(new Start(class_2438, class_2434, color, f));
        list.add(new Start(class_2432, class_2434, color, f));
        list.add(new Start(class_2433, class_2435, color, f));
        list.add(new Start(class_2437, class_2439, color, f));
        list.add(new Start(class_2436, class_2438, color, f));
    }

    public static void renderLines(class_4587 class_45872, Iterable<Start> iterable) {
        if (class_45872 == null) return;
        if (iterable == null) return;
        class_1921 class_19212 = EspRenderLayers.LINES;
        class_287 class_2872 = null;
        class_4587.class_4665 class_46652 = class_45872.method_23760();
        for (Start start : iterable) {
            double d;
            double d2;
            float f;
            double d3;
            double d4;
            float f2;
            double d5;
            double d6;
            float f3;
            float f4;
            if (start == null || start.color() == null || start.color().getAlpha() <= 0 || start.start() == null || start.end() == null) continue;
            class_243 class_2432 = start.start();
            class_243 class_2433 = start.end();
            if (!OriginX.box(class_2432.field_1352, class_2432.field_1351, class_2432.field_1350, class_2433.field_1352, class_2433.field_1351, class_2433.field_1350) || (f4 = class_3532.method_15355((float)((f3 = (float)((d6 = class_2433.field_1352 - InverseProjectionScratch.worldRenderOrigin.field_1352) - (d5 = class_2432.field_1352 - InverseProjectionScratch.worldRenderOrigin.field_1352))) * f3 + (f2 = (float)((d4 = class_2433.field_1351 - InverseProjectionScratch.worldRenderOrigin.field_1351) - (d3 = class_2432.field_1351 - InverseProjectionScratch.worldRenderOrigin.field_1351))) * f2 + (f = (float)((d2 = class_2433.field_1350 - InverseProjectionScratch.worldRenderOrigin.field_1350) - (d = class_2432.field_1350 - InverseProjectionScratch.worldRenderOrigin.field_1350))) * f))) <= 1.0E-4f) continue;
            f3 /= f4;
            f2 /= f4;
            f /= f4;
            if (class_2872 == null) {
                class_2872 = class_289.method_1348().method_60827(class_19212.method_23033(), class_19212.method_23031());
            }
            int n = start.color().getRGB();
            float f5 = class_3532.method_15363((float)start.width(), 1.0f, 10.0f);
            class_2872.method_56824(class_46652, (float)d5, (float)d3, (float)d).method_39415(n).method_60831(class_46652, f3, f2, f).method_75298(f5);
            class_2872.method_56824(class_46652, (float)d6, (float)d4, (float)d2).method_39415(n).method_60831(class_46652, f3, f2, f).method_75298(f5);
        }
        if (class_2872 == null) {
            return;
        }
        class_9801 class_98012 = class_2872.method_60794();
        class_9801 class_98013 = class_98012;
        if (class_98013 == null) return;
        class_19212.method_60895(class_98013);
    }

    private static void quad(class_287 class_2872, Matrix4f matrix4f, int n, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12) {
        class_2872.method_22918((Matrix4fc)matrix4f, f, f2, f3).method_39415(n);
        class_2872.method_22918((Matrix4fc)matrix4f, f4, f5, f6).method_39415(n);
        class_2872.method_22918((Matrix4fc)matrix4f, f7, f8, f9).method_39415(n);
        class_2872.method_22918((Matrix4fc)matrix4f, f10, f11, f12).method_39415(n);
    }

    public static void drawItem(class_332 class_3322, class_1799 class_17992, int n, int n2, float f, int n3) {
        if (class_17992.method_7960()) return;
        InverseProjectionScratch.setContext(class_3322);
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.translate((float)n, (float)n2);
        float f2 = f / 16.0f;
        matrix3x2fStack.scale(f2, f2);
        class_3322.method_51427(class_17992, 0, 0);
        matrix3x2fStack.popMatrix();
    }

    static {
        worldRenderOrigin = class_243.field_1353;
        inverseProjectionScratch = new Matrix4f();
        inverseViewScratch = new Matrix4f();
        centerScratch = new Vector4f();
    }
}
