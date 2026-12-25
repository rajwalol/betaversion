package krispy.modules.render.j;

import java.util.ArrayList;
import krispy.modules.render.j.DecalSizeMust;
import krispy.modules.render.j.FlatMode;
import krispy.modules.render.j.FollowAmount;
import krispy.modules.render.j.GradientNeedsLeast;
import krispy.modules.render.j.Height2;
import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.Name;
import krispy.modules.render.j.OutlineColorSet;
import krispy.modules.render.j.Paint;
import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.ScaleMustBetween;
import krispy.modules.render.j.Colors;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Sakura
extends Name {
    private static final int SKIN = -9016;
    private static final int SKIN_SHADE = -1331558;
    private static final int SKIN_LINE = -5740452;
    private static final int HAIR_ROOT = -2592100;
    private static final int HAIR = -677434;
    private static final int HAIR_TIP = -12321;
    private static final int HAIR_SHADE = -3908470;
    private static final int HAIR_LINE = -6864801;
    private static final int SHINE = -855643406;
    private static final int WHITE = -263689;
    private static final int WHITE_SHADE = -2305053;
    private static final int SLEEVE_IN = -2502430;
    private static final int CLOTH_LINE = -7568744;
    private static final int RED = -2674372;
    private static final int RED_DARK = -5955793;
    private static final int RED_IN = -10087904;
    private static final int RED_LINE = -8514270;
    private static final int CORD = -1816774;
    private static final int GOLD = -1459895;
    private static final int BEAD = -2608577;
    private static final int STRAW = -1320012;
    private static final int SOLE = -10600144;
    private static final int PETAL = -8984;
    private static final int PETAL_CORE = -2078596;
    private static final float HAKAMA_TOP = 20.0f;
    private static final float HAKAMA_HEM = 2.5f;
    private static final float HS = 1.12f;
    private static final float DROP = 0.4f;
    private static final float HX = 0.0f;
    private static final float HY = 28.9f;
    private static final float HZ = -0.3f;
    private static final float PPU = 56.88889f;
    private static final float FACE_TOP = 29.95f;
    private static final String[] b = new String[]{"head", "body", "legs", "arms", "fringe", "hair", "eyes", "face", "back", "chest", "shoulder"};
    private static float[] PLEATS;
    private static float[][] LOCKS;
    private static MinX SLEEVE_SIDE;
    public Sakura() {
        super("sakura", "Sakura");
    }

    @Override
    protected void D(ScaleMustBetween scaleMustBetween) {
        scaleMustBetween.v(1.0f).H(-11914176, 0.12f).A(0.3f).N(0.55f);
        float[][] fArray = Sakura.P();
        Fill sx2 = Sakura.v();
        Sakura.u(scaleMustBetween, fArray);
        Sakura.V(scaleMustBetween, sx2);
        Sakura.e(scaleMustBetween, fArray);
        Sakura.b(scaleMustBetween);
        Sakura.c(scaleMustBetween);
        Sakura.r(scaleMustBetween);
        Sakura.i(scaleMustBetween);
        Sakura.j(scaleMustBetween);
    }

    private static Paint o(Paint paint) {
        return paint.X(1.12f, 0.0f, 24.6f, -0.2f).B(0.0f, -0.4f, 0.0f);
    }

    private static float h(float f) {
        return f * 1.12f;
    }

    private static float U(float f) {
        return 24.6f + (f - 24.6f) * 1.12f - 0.4f;
    }

    private static float k(float f) {
        return -0.2f + (f + 0.2f) * 1.12f;
    }

    private static Paint A() {
        return Paints.O(0.85f, Paints.P(0.0f, 28.72f, -0.15f, 2.28f, 2.4f, 2.35f), Paints.P(0.0f, 27.75f, 0.55f, 2.05f, 1.3f, 1.75f), Paints.Q(0.0f, 27.3f, 0.62f, 1.35f, 0.0f, 26.05f, 1.2f, 0.3f));
    }

    private static void u(ScaleMustBetween scaleMustBetween, float[][] fArray) {
        Paint paint = Paints.b(0.0f, 23.3f, -0.45f, 0.0f, 25.9f, -0.3f, 0.6f);
        float f = Sakura.U(25.82f);
        float f2 = Sakura.k(1.2f);
        Fill sx2 = Fill.s((arg_0, arg_1, arg_2) -> Sakura.lmbd$head$0(f, f2, arg_0, arg_1, arg_2));
        Paint paint2 = Sakura.o(Sakura.A().T(Paints.d(30.2f)));
        scaleMustBetween.T(RightArm.HEAD).X(0.0f, 24.6f, -0.2f).v(Paints.O(0.45f, paint2, paint).l(sx2)).Z(2.0f).i(1.0f).G(0.22f).W(-5740452, 0.1f).D(Sakura.S(fArray));
    }

    private static float[][] P() {
        Paint paint = Sakura.A();
        float[][] fArrayArray = new float[LOCKS.length][];
        for (int i = 0; i < LOCKS.length; ++i) {
            float[] fArray = LOCKS[i];
            float[] fArray2 = Sakura.X(36.0f, fArray[2], -0.15f);
            float[] fArray3 = Sakura.X(58.0f, fArray[2], 0.05f);
            float f = fArray3[0] + (fArray[0] - fArray3[0]) * 0.75f;
            float f2 = fArray[1] + 0.68f;
            float f3 = fArray[0] - Math.signum(fArray[0]) * fArray[4];
            fArrayArray[i] = new float[]{fArray2[0], fArray2[1], fArray2[2], fArray3[0], fArray3[1], fArray3[2], f, 0.0f, Sakura.K(paint, f, 0.0f) + fArray[5], f3, fArray[1], Sakura.K(paint, f3, fArray[1]) + 0.22f, fArray[3]};
        }
        return fArrayArray;
    }

    private static float K(Paint paint, float f, float f2) {
        float f3;
        for (f3 = 3.5f; f3 > -1.0f && paint.Q(f, f2, f3) > 0.0f; f3 -= 0.02f) {
        }
        return f3;
    }

    private static void e(ScaleMustBetween scaleMustBetween, float[][] fArray) {
        float[] object;
        Paint[] paintArray = new Paint[fArray.length];
        Paint[] paintArray2 = new Paint[fArray.length];
        for (int i = 0; i < fArray.length; ++i) {
            object = fArray[i];
            float f = object[12];
            FlatMode flatMode = Paints.u(object[0], object[1], object[2], 0.9f * f, object[3], object[4], object[5], 1.15f * f, object[6], object[7], object[8], 0.95f * f, object[9], object[10], object[11], 0.12f).d(3.0f, 0.0f, 28.7f, -0.15f);
            paintArray2[i] = Paints.D(MinX.c(Sakura.f(object)), 5.0f, 0.0f);
            paintArray[i] = Paints.T(flatMode, paintArray2[i]);
        }
        Paint paint = Paints.T(Paints.O(0.15f, paintArray), Paints.j(paintArray2));
        Object object2 = Sakura.A();
        Fill sx2 = Fill.s((arg_0, arg_1, arg_2) -> Sakura.lmbd$fringe$0((Paint)object2, arg_0, arg_1, arg_2));
        scaleMustBetween.d("fringe", RightArm.HEAD).v(Sakura.o(paint.l(sx2))).E(0.45f).Z(1.05f).i(0.7f).G(0.1f).W(-6864801, 0.09f).D(Sakura.m());
    }

    private static float[] f(float[] fArray) {
        float f = fArray[12];
        boolean bl = fArray[9] < 0.0f;
        float f2 = fArray[3];
        float f3 = 31.6f;
        float f4 = fArray[6];
        float f5 = fArray[7];
        float f6 = fArray[9];
        float f7 = fArray[10];
        int n = 12;
        float[] fArray2 = new float[(2 * n + 1) * 2];
        for (int i = 0; i <= n; ++i) {
            float f8 = (float)i / (float)n;
            float f9 = 1.0f - f8;
            float f10 = f9 * f9 * f2 + 2.0f * f9 * f8 * f4 + f8 * f8 * f6;
            float f11 = f9 * f9 * f3 + 2.0f * f9 * f8 * f5 + f8 * f8 * f7;
            float f12 = f9 * (f4 - f2) + f8 * (f6 - f4);
            float f13 = f9 * (f5 - f3) + f8 * (f7 - f5);
            float f14 = (float)Math.sqrt(f12 * f12 + f13 * f13);
            float f15 = -f13 / f14;
            float f16 = f12 / f14;
            if (f15 > 0.0f != bl) {
                f15 = -f15;
                f16 = -f16;
            }
            float f17 = f * (1.0f - Sakura.g(0.6f, 1.0f, f8));
            float f18 = f * (1.0f - (float)Math.pow(Sakura.g(0.3f, 1.0f, f8), 0.75));
            fArray2[i * 2] = f10 + f15 * f17;
            fArray2[i * 2 + 1] = f11 + f16 * f17;
            if (i >= n) continue;
            fArray2[(2 * n - i) * 2] = f10 - f15 * f18;
            fArray2[(2 * n - i) * 2 + 1] = f11 - f16 * f18;
        }
        return fArray2;
    }

    private static DecalSizeMust m() {
        float[][] fArrayArray;
        Height2 height2 = new Height2(280, 22);
        for (float[] fArray : fArrayArray = new float[][]{{-68.0f, -54.0f},new float[]{-45.0f, -25.0f},new float[]{-13.0f, 9.0f},new float[]{20.0f, 38.0f},new float[]{48.0f, 64.0f}}) {
            float f = fArray[0];
            float f2 = fArray[1];
            float f3 = (f + f2) * 0.5f;
            float f4 = 6.5f - Math.abs(f3) * 0.025f;
            height2.H(MinX.h(140.0f + f * 2.0f, Sakura.Z(f), 140.0f + f + f3, Sakura.Z((f + f3) * 0.5f), 140.0f + f3 * 2.0f, Sakura.Z(f3), 1.0f, f4), -855643406);
            height2.H(MinX.h(140.0f + f3 * 2.0f, Sakura.Z(f3), 140.0f + f3 + f2, Sakura.Z((f3 + f2) * 0.5f), 140.0f + f2 * 2.0f, Sakura.Z(f2), f4, 1.0f), -855643406);
        }
        return DecalSizeMust.f(height2, 0.0f, Sakura.U(30.16f), Sakura.k(-0.3f), 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 140.0f, 0.6272f).H(1.2f, 3.8f).T(0.03f);
    }

    private static float Z(float f) {
        float f2 = 30.4f - 0.36f * (1.0f - (float)Math.cos(Math.toRadians(f)));
        return (30.44f - f2) * 40.0f;
    }

    private static void V(ScaleMustBetween scaleMustBetween, Fill sx2) {
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        arrayList.add(Paints.P(0.0f, 28.9f, -0.3f, 2.58f, 2.62f, 2.7f));
        for (float flatMode : new float[]{64.0f, 88.0f, 272.0f, 296.0f}) {
            arrayList.add(Sakura.I(flatMode, 5.0f, 98.0f, 0.8f, 0.62f));
        }
        Paint paint = Paints.k(0.0f, 26.3f, 2.3f, 2.95f, 3.3f, 2.8f, 0.9f);
        Paint paint2 = Paints.O(0.3f, Paints.X(0.62f, 0.44f, -2.3f, 29.6f, -0.05f, -2.48f, 28.1f, -0.12f, -2.45f, 26.5f, -0.22f).F(1.6f, 1.0f, 0.0f, 0.0f), Paints.X(0.68f, 0.44f, -2.25f, 29.5f, -0.95f, -2.46f, 27.9f, -1.05f, -2.45f, 26.3f, -1.12f).F(1.6f, 1.0f, 0.0f, 0.0f)).s();
        Paint paint3 = Paints.O(0.25f, Paints.V(Paints.O(0.3f, arrayList.toArray(new Paint[0])), paint).l(sx2), paint2.l(sx2.T(0.35f)));
        scaleMustBetween.d("hair", RightArm.HEAD).v(Sakura.o(paint3)).Z(1.1f).i(0.55f).G(0.22f).W(-6864801, 0.09f).D(Sakura.m());
        FlatMode flatMode = Paints.u(-1.95f, 30.4f, 0.92f, 0.55f, -2.3f, 29.3f, 1.12f, 0.6f, -2.42f, 27.8f, 1.0f, 0.55f, -2.41f, 25.9f, 0.72f, 0.3f, -2.3f, 25.1f, 0.74f, 0.36f, -2.12f, 24.7f, 0.78f, 0.32f).F(1.8f, 1.0f, 0.0f, 0.3f);
        FlatMode flatMode2 = Paints.u(-2.2f, 30.2f, 0.1f, 0.58f, -2.52f, 28.9f, 0.24f, 0.62f, -2.58f, 27.3f, 0.32f, 0.55f, -2.41f, 25.9f, 0.56f, 0.3f, -2.28f, 25.0f, 0.54f, 0.36f, -2.2f, 24.35f, 0.56f, 0.32f).F(1.8f, 1.0f, 0.0f, 0.15f);
        Paint paint4 = Paints.Z(-2.41f, 25.38f, 0.64f, -2.41f, 25.94f, 0.64f, 0.5f, 0.12f).n(-263689);
        Paint paint5 = Paints.j(Paints.O(0.25f, flatMode, flatMode2).l(sx2), paint4);
        FollowAmount followAmount = new FollowAmount().o(1.5f, 0.0f, 0.6f, 0.35f).F(3.0f, 0.0f, 1.0f, 2.0f).m(8.0f).V(0.6f).e(60.0f, 8.0f).N(1.4f);
        OutlineColorSet outlineColorSet = scaleMustBetween.d("sidelock_r", RightArm.HEAD).X(Sakura.h(-2.3f), Sakura.U(30.0f), Sakura.k(0.6f)).v(Sakura.o(paint5)).K(followAmount).E(0.7f).Z(0.6f).i(0.5f).G(0.35f).W(-6864801, 0.09f).D(Sakura.d());
        scaleMustBetween.d("sidelock_l", RightArm.HEAD).F(outlineColorSet);
        Sakura.Y(scaleMustBetween, sx2);
    }

    private static DecalSizeMust d() {
        Height2 height2 = new Height2(40, 20);
        height2.H(MinX.J(20.0f, 10.0f, 20.0f, 2.8f, 0.0f), -1816774);
        height2.H(MinX.f(20.0f, 10.0f, 4.0f, 5.0f), -1816774);
        return DecalSizeMust.f(height2, Sakura.h(-2.41f), Sakura.U(25.67f), Sakura.k(0.63f), 0.0f, 1.0f, 0.0f, -1.0f, 0.0f, 0.45f, 220.0f, 0.56f).H(0.2f, 0.9f);
    }

    private static void Y(ScaleMustBetween scaleMustBetween, Fill sx2) {
        float f;
        ArrayList<FlatMode> arrayList = new ArrayList<FlatMode>();
        ArrayList<FlatMode> arrayList2 = new ArrayList<FlatMode>();
        for (int i = 0; i < 7; ++i) {
            float f2 = ((float)i - 3.0f) / 3.0f;
            float f3 = 180.0f - f2 * 72.0f;
            f = i % 2 == 0 ? 0.1f : 0.0f;
            float[] a5 = Sakura.X(26.0f, f3, -0.02f);
            float[] a4 = Sakura.X(60.0f, f3, 0.22f + f);
            float[] a3 = Sakura.X(88.0f, f3, 0.34f + f);
            float[] a2 = Sakura.X(114.0f, f3, 0.2f + f);
            arrayList.add(Paints.X(0.78f, 0.72f, a5[0], a5[1], a5[2], a4[0], a4[1], a4[2], a3[0], a3[1], a3[2], a2[0], a2[1], a2[2]).d(2.4f, 0.0f, 28.9f, -0.3f));
            float[] a1 = Sakura.X(104.0f, f3, 0.32f);
            arrayList2.add(Paints.X(0.8f, 0.64f, a1[0], a1[1], a1[2], f2 * 2.85f, 25.0f, -2.52f - 0.3f * (1.0f - f2 * f2), f2 * 1.02f, 21.9f, -2.8f).F(2.0f, 0.0f, 0.0f, 1.0f));
        }
        ArrayList<FlatMode> arrayList3 = new ArrayList<FlatMode>();
        float[] fArray = new float[]{14.1f, 13.72f, 13.58f, 13.78f, 14.16f};
        for (int i = 0; i < 5; ++i) {
            f = ((float)i - 2.0f) / 2.0f;
            arrayList3.add(Paints.X(0.8f, 0.14f, f * 0.72f, 22.3f, -2.85f, f * 1.02f, 18.9f, -3.08f, f * 0.84f, 16.0f, -3.25f, f * 0.2f, fArray[i], -3.32f).F(1.6f, 0.0f, 0.0f, 1.0f));
        }
        Paint paint = Paints.j(Paints.O(0.1f, arrayList.toArray(new Paint[0])), Paints.O(0.2f, arrayList2.toArray(new Paint[0])), Paints.O(0.15f, arrayList3.toArray(new Paint[0]))).l(sx2);
        Paint paint2 = Paints.k(0.0f, 21.9f, -2.82f, 1.42f, 0.45f, 0.62f, 0.32f).n(-263689);
        Paint p5 = Paints.k(0.0f, 21.9f, -2.82f, 1.5f, 0.2f, 0.7f, 0.17f).n(-1816774);
        Paint p4 = Paints.P(-1.4f, 22.2f, -3.5f, 1.2f, 0.66f, 0.38f).l(Fill.X(-2305053, -0.3f, 22.0f, -3.6f, 1.6f, -263689)).L(0.0f, 0.0f, -16.0f, -1.4f, 22.2f, -3.5f);
        Paint p3 = Paints.P(0.0f, 22.0f, -3.58f, 0.48f, 0.52f, 0.36f).n(-1816774);
        Paint p2 = Paints.X(0.44f, 0.38f, -0.3f, 21.6f, -3.5f, -0.8f, 20.5f, -3.45f, -1.2f, 19.4f, -3.4f).F(2.2f, 0.0f, 0.0f, 1.0f).n(-263689);
        Paint p1 = Paints.j(new Paint[]{paint2, p5, p4, p4.A(), p3, p2, p2.A()});
        scaleMustBetween.d(b[10], RightArm.HEAD).X(0.0f, Sakura.U(29.0f), Sakura.k(-1.6f)).v(Sakura.o(Paints.j(new Paint[]{paint, p1}))).K(FollowAmount.O().V(0.0f).u(RightArm.BODY, 0.85f).m(12.0f)).Z(0.58f).i(0.5f).G(0.35f).W(-6864801, 0.09f).D(Sakura.s());
    }

    private static DecalSizeMust s() {
        Height2 height2 = new Height2(48, 108);
        float f = 12.0f;
        float f2 = 22.0f;
        int n = 1890076012;
        for (int i = 0; i < 4; ++i) {
            float f3 = ((float)i - 1.5f) / 2.0f;
            float f4 = f3 * 0.72f;
            float f5 = f3 * 1.02f;
            float f6 = f3 * 0.84f;
            float f7 = f3 * 0.2f;
            float f8 = (f5 + f6) * 0.5f;
            float f9 = 14.6f + Math.abs(f3) * 0.4f;
            height2.H(MinX.h(24.0f - f * f4, (f2 - 21.4f) * f, 24.0f - f * f5, (f2 - 18.9f) * f, 24.0f - f * f8, (f2 - 17.45f) * f, 0.4f, 1.5f), n);
            height2.H(MinX.h(24.0f - f * f8, (f2 - 17.45f) * f, 24.0f - f * f6, (f2 - 16.0f) * f, 24.0f - f * f7, (f2 - f9) * f, 1.5f, 0.3f), n);
        }
        return DecalSizeMust.J(height2, 0.0f, Sakura.U(f2 - 54.0f / f), Sakura.k(-3.4f), 4.48f, 10.08f).O(0.9f, 1.0f).u(70.0f);
    }

    private static void b(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.j(Sakura.H(1.6f).J(-22.0f, 42.0f, 0.0f).B(2.08f, 30.9f, 1.18f), Sakura.H(0.95f).J(-12.0f, 70.0f, 0.0f).B(2.66f, 30.02f, 0.12f));
        scaleMustBetween.d("kanzashi", RightArm.HEAD).v(Sakura.o(paint)).E(0.42f).Z(0.5f).i(0.4f).W(-6669732, 0.08f);
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        float[][] fArrayArray = new float[][]{{2.86f, 29.84f, 1.06f, 2.0f},new float[]{3.2f, 29.74f, 0.52f, 3.0f}};
        for (int i = 0; i < fArrayArray.length; ++i) {
            float f = fArrayArray[i][0];
            float f2 = fArrayArray[i][1];
            float f3 = fArrayArray[i][2];
            int n = (int)fArrayArray[i][3];
            float f4 = f2 - 0.55f * (float)n;
            arrayList.add(Paints.b(f, f2 + 0.05f, f3, f + 0.03f, f4, f3 + 0.02f, 0.07f).n(-1459895));
            for (int j = 0; j < n; ++j) {
                float f5 = j == n - 1 ? 0.23f : 0.17f;
                arrayList.add(Paints.e(f + 0.01f * (float)j, f2 - 0.55f * (float)(j + 1), f3, f5).n((j + i) % 2 == 0 ? -2608577 : -1459895));
            }
        }
        scaleMustBetween.d(b[4], RightArm.HEAD).X(Sakura.h(3.08f), Sakura.U(29.86f), Sakura.k(0.8f)).v(Sakura.o(Paints.j(arrayList.toArray(new Paint[0])))).K(FollowAmount.O().V(1.0f).e(60.0f, 6.0f)).E(0.4f).Z(1.5f).i(0.5f).W(-8767416, 0.05f);
    }

    private static Paint H(float f) {
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        for (int i = 0; i < 5; ++i) {
            float f2 = 90.0f + 72.0f * (float)i;
            double d = Math.toRadians(f2);
            float f3 = (float)Math.cos(d);
            float f4 = (float)Math.sin(d);
            float f5 = f3 * 0.47f * f;
            float f6 = f4 * 0.47f * f;
            Paint paint = Paints.P(f5, f6, 0.0f, 0.3f * f, 0.44f * f, 0.2f).L(0.0f, 0.0f, f2 - 90.0f, f5, f6, 0.0f);
            arrayList.add(Paints.V(paint, Paints.e(f3 * 0.93f * f, f4 * 0.93f * f, 0.0f, 0.12f * f)));
        }
        Paint paint = Paints.j(arrayList.toArray(new Paint[0])).l(Fill.X(-2078596, 0.0f, 0.0f, 0.1f, 0.4f * f, -8984));
        return Paints.j(paint, Paints.e(0.0f, 0.0f, 0.16f, 0.15f * f).n(-1459895));
    }

    private static Paint I(float f, float f2, float f3, float f4, float f5) {
        float[] fArray = new float[15];
        for (int i = 0; i < 5; ++i) {
            float[] fArray2 = Sakura.X(f2 + (f3 - f2) * (float)i / 4.0f, f, 0.02f);
            System.arraycopy(fArray2, 0, fArray, i * 3, 3);
        }
        return Paints.X(f4, f5, fArray).d(2.8f, 0.0f, 28.9f, -0.3f);
    }

    private static float[] X(float f, float f2, float f3) {
        double d = Math.toRadians(f);
        double d2 = Math.toRadians(f2);
        float f4 = (float)Math.cos(d);
        float f5 = (float)Math.sin(d);
        float f6 = (float)Math.cos(d2);
        float f7 = (float)Math.sin(d2);
        float f8 = f7 * f5;
        float f9 = 0.97f * f4 + 0.24f * f6 * f5;
        float f10 = -0.24f * f4 + 0.97f * f6 * f5;
        float f11 = 1.0f / (float)Math.sqrt(f8 * f8 / 7.3984003f + f9 * f9 / 7.3984003f + f10 * f10 / 8.065599f) + f3;
        return new float[]{0.0f + f8 * f11, 28.9f + f9 * f11, -0.3f + f10 * f11};
    }

    private static Fill v() {
        return Fill.s(Sakura::lmbd$hairPaint$0);
    }

    private static void c(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.j(Paints.b(0.0f, 23.95f, -0.15f, -2.55f, 23.3f, -0.15f, 0.95f), Paints.b(0.0f, 23.95f, -0.15f, 2.55f, 23.3f, -0.15f, 0.95f));
        Paint paint2 = Paints.P(0.0f, 21.7f, 0.05f, 2.55f, 2.1f, 1.7f);
        Paint paint3 = Paints.P(0.86f, 21.6f, 0.6f, 0.92f, 0.82f, 0.98f).s();
        Paint paint4 = Paints.P(0.0f, 19.6f, 0.0f, 2.15f, 1.7f, 1.5f);
        Paint paint5 = Paints.P(0.0f, 17.8f, 0.0f, 2.2f, 1.6f, 1.55f);
        Paint paint6 = Paints.O(1.0f, paint, Paints.O(0.8f, paint2, paint3), paint4, paint5).T(Paints.I(17.2f));
        FlatMode flatMode = Paints.X(0.42f, 0.4f, 0.0f, 24.75f, -1.1f, -0.95f, 24.62f, -0.72f, -1.22f, 24.3f, 0.35f, -0.75f, 23.35f, 1.45f, 0.12f, 22.45f, 1.92f).d(2.2f, 0.0f, 22.5f, -1.2f);
        FlatMode flatMode2 = Paints.X(0.42f, 0.4f, 0.0f, 24.75f, -1.1f, 0.95f, 24.62f, -0.72f, 1.22f, 24.3f, 0.35f, 0.75f, 23.35f, 1.5f, -0.3f, 22.15f, 2.02f, -1.35f, 20.6f, 1.88f).d(2.2f, 0.0f, 22.5f, -1.2f);
        Fill sx2 = Fill.s(Sakura::lmbd$body$0);
        scaleMustBetween.T(RightArm.BODY).v(Paints.O(0.14f, paint6, flatMode, flatMode2).l(sx2)).W(-7568744, 0.1f).Z(0.85f).G(0.2f).D(Sakura.t());
        Paint paint7 = Paints.V(Paints.P(0.0f, 19.2f, 0.0f, 2.82f, 2.6f, 2.32f).T(Paints.k(0.0f, 19.2f, 0.0f, 3.2f, 0.3f, 2.7f, 0.12f)), Paints.P(0.0f, 19.2f, 0.0f, 2.4f, 2.6f, 1.9f));
        Paint paint8 = Paints.P(0.0f, 19.22f, 2.36f, 0.36f, 0.36f, 0.24f);
        Paint paint9 = Paints.P(-1.0f, 19.4f, 2.28f, 1.0f, 0.44f, 0.2f).L(0.0f, -8.0f, -12.0f, -1.0f, 19.4f, 2.28f);
        FlatMode flatMode3 = Paints.X(0.27f, 0.22f, -0.12f, 19.0f, 2.38f, -0.42f, 18.1f, 2.44f, -0.64f, 17.2f, 2.48f).F(2.2f, 0.0f, 0.0f, 1.0f);
        Paint paint10 = Paints.j(paint8, paint9, paint9.A(), flatMode3, flatMode3.A());
        scaleMustBetween.d(b[7], RightArm.BODY).v(Paints.j(paint7, paint10).n(-263689)).E(0.6f).Z(0.36f).W(-7568744, 0.09f);
    }

    private static DecalSizeMust t() {
        Height2 height2 = new Height2(92, 78);
        float[] fArray = Sakura.T(0.0f, 25.1f);
        float[] fArray2 = Sakura.T(0.0f, 23.2f);
        height2.h(MinX.c(Sakura.T(-0.95f, 25.1f, -0.84f, 24.49f, -0.41f, 23.59f, 0.02f, 23.16f, 0.4f, 23.59f, 0.84f, 24.49f, 0.95f, 25.1f)), GradientNeedsLeast.linear(0.0f, fArray[1], 0.0f, fArray2[1], -9016, -9016, -1331558));
        Sakura.E(height2, 6.6f, -2674372, -0.9f, 25.1f, -0.84f, 24.49f, -0.41f, 23.59f, 0.05f, 23.12f);
        Sakura.E(height2, 6.6f, -2674372, 0.9f, 25.1f, 0.84f, 24.49f, 0.4f, 23.59f, -0.02f, 23.1f);
        float[] fArray3 = Sakura.T(0.02f, 23.12f);
        height2.H(MinX.R(fArray3[0], fArray3[1], 4.2f), -2674372);
        int n = 1484418696;
        Sakura.E(height2, 1.8f, n, -1.65f, 24.25f, -1.6f, 24.11f, -1.13f, 23.16f, -0.6f, 22.6f);
        Sakura.E(height2, 1.8f, n, 1.65f, 24.25f, 1.6f, 24.11f, 1.09f, 23.12f, 0.55f, 22.45f);
        return DecalSizeMust.Z(height2, 0.0f, 23.8f, 2.0f, 3.8333333f, 3.25f).O(1.6f, 1.2f).u(86.0f).V(0.9f).B(0.4f);
    }

    private static float[] T(float ... fArray) {
        float[] fArray2 = new float[fArray.length];
        for (int i = 0; i < fArray.length; i += 2) {
            fArray2[i] = (fArray[i] + 1.9166666f) * 24.0f;
            fArray2[i + 1] = (25.425f - fArray[i + 1]) * 24.0f;
        }
        return fArray2;
    }

    private static void E(Height2 height2, float f, int n, float ... fArray) {
        float[] fArray2 = Sakura.T(fArray);
        int n2 = 0;
        while (n2 + 3 < fArray2.length) {
            height2.H(MinX.B(fArray2[n2], fArray2[n2 + 1], fArray2[n2 + 2], fArray2[n2 + 3], f), n);
            n2 += 2;
        }
    }

    private static void r(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.D(MinX.c(-0.3f, 20.4f, 0.3f, 20.4f, 0.0f, 16.3f), 0.7f, 0.04f).J(0.0f, 90.0f, 0.0f).B(-2.95f, 0.0f, 0.0f).n(-263689);
        Paint paint2 = Paints.V(Paints.A(Sakura::L, -5.1f, 2.25f, -3.9f, 2.1f, 20.25f, 3.9f).l(Fill.s(Sakura::n)), paint);
        FollowAmount followAmount = new FollowAmount().D(RightArm.RIGHT_LEG, 0.62f, 13.0f).m(3.0f).V(0.5f).e(80.0f, 11.0f).N(1.6f).H(24.0f);
        OutlineColorSet outlineColorSet = scaleMustBetween.d("hakama_r", RightArm.BODY).X(-1.0f, 19.6f, 0.0f).v(paint2).K(followAmount).E(1.1f).Z(0.42f).i(0.35f).G(0.2f).W(-8514270, 0.12f);
        outlineColorSet.D(Sakura.J(PLEATS[0])).D(Sakura.J(PLEATS[1]));
        scaleMustBetween.d("hakama_l", RightArm.BODY).F(outlineColorSet);
    }

    private static DecalSizeMust J(float f) {
        Height2 height2 = new Height2(10, 96);
        height2.h(MinX.D(5.0f, 1.0f, 1.2f, 5.0f, 95.0f, 6.0f), GradientNeedsLeast.linear(0.0f, 0.0f, 0.0f, 40.0f, 8262946, -1719790302));
        float f2 = (float)Math.sin(f);
        float f3 = (float)Math.cos(f);
        return DecalSizeMust.f(height2, -1.14f, 8.0f, 0.0f, 1.15f, 17.5f, 0.0f, -f2, 0.0f, f3, 3.6f, 11.0f);
    }

    private static float L(float f, float f2, float f3) {
        float f4 = Sakura.Q((20.0f - f2) / 17.5f);
        float f5 = (float)Math.pow(f4, 0.8);
        float f6 = -(0.35f + 1.15f * f4);
        float f7 = 2.05f + 1.15f * f5;
        float f8 = 1.9f + 1.5f * f5;
        float f9 = f - f6;
        float f10 = Sakura.l(f9, f3, f7, f8);
        float f11 = (float)Math.atan2(-f9, f3);
        float f12 = 0.05f + 0.17f * f4;
        for (float f13 : PLEATS) {
            f10 -= f12 * Sakura.p(f11 - f13);
        }
        float f14 = Math.max(f2 - 20.0f, 2.5f - f2);
        return Sakura.N(f10, f14, 0.2f) * 0.9f;
    }

    private static int n(float f, float f2, float f3) {
        float f4 = Sakura.Q((20.0f - f2) / 17.5f);
        float f5 = (float)Math.pow(f4, 0.8);
        float f6 = f + 0.35f + 1.15f * f4;
        if (f2 < 2.8f && Sakura.l(f6, f3, 2.05f + 1.15f * f5, 1.9f + 1.5f * f5) < -0.2f) {
            return -10087904;
        }
        float f7 = (float)Math.atan2(-f6, f3);
        float f8 = 0.0f;
        for (float f9 : PLEATS) {
            float f10 = f7 - f9;
            if (!(f10 >= 0.0f) || !(f10 < 0.16f)) continue;
            f8 = Math.max(f8, 1.0f - Sakura.g(0.02f, 0.16f, f10));
        }
        int n = Colors.S(-2674372, -5955793, Sakura.g(9.0f, 2.5f, f2) * 0.45f);
        return Colors.S(n, -5955793, f8 * 0.35f * Sakura.g(0.02f, 0.2f, f4));
    }

    private static float p(float f) {
        if (f < -0.4f || f > 0.07f) return 0.0f;
        return f < 0.0f ? Sakura.g(-0.4f, 0.0f, f) : 1.0f - Sakura.g(0.0f, 0.07f, f);
    }

    private static float l(float f, float f2, float f3, float f4) {
        float f5 = f / f3;
        float f6 = f2 / f4;
        float f7 = (float)Math.sqrt(f5 * f5 + f6 * f6);
        float f8 = f / (f3 * f3);
        float f9 = f2 / (f4 * f4);
        float f10 = (float)Math.sqrt(f8 * f8 + f9 * f9);
        return f10 < 1.0E-6f ? -Math.min(f3, f4) : f7 * (f7 - 1.0f) / f10;
    }

    private static void i(ScaleMustBetween scaleMustBetween) {
        float f = -3.62f;
        float f2 = 23.0f;
        float f3 = -0.12f;
        float f4 = -4.05f;
        float f5 = 19.45f;
        float f6 = -0.3f;
        float f7 = -4.28f;
        float f8 = 15.95f;
        float f9 = 0.45f;
        float f10 = (float)Math.sqrt((f7 - f4) * (f7 - f4) + (f8 - f5) * (f8 - f5) + (f9 - f6) * (f9 - f6));
        float f11 = (f7 - f4) / f10;
        float f12 = (f8 - f5) / f10;
        float f13 = (f9 - f6) / f10;
        Paint paint = Paints.O(0.35f, Paints.Q(f, f2, f3, 0.66f, f4, f5, f6, 0.58f), Paints.Q(f4, f5, f6, 0.58f, f7, f8, f9, 0.66f));
        Paint paint2 = Paints.e(f7 + 0.3f * f11, f8 + 0.3f * f12, f9 + 0.3f * f13, 0.46f).n(-2502430);
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_ARM).X(-3.5f, 23.25f, -0.1f).Y(-4.32f, 15.05f, 0.72f).v(Paints.N(0.08f, paint.n(-263689), paint2)).E(0.7f).Z(0.7f).W(-7568744, 0.1f).L(0.55f).g(f4, f5, f6, 0.6f);
        scaleMustBetween.T(RightArm.LEFT_ARM).F(outlineColorSet);
        Paint paint3 = Paints.A(Sakura::lmbd$arms$0, -6.1f, 13.2f, -3.9f, -3.3f, 24.7f, 1.6f).l(Fill.V(-1053966, 13.5f, -263689, 19.0f));
        Paint paint4 = Paints.j(Paints.e(-5.0f, 14.14f, -3.42f, 0.23f).n(-1816774), Paints.Q(-5.0f, 13.98f, -3.44f, 0.15f, -5.01f, 13.58f, -3.46f, 0.27f).l(Fill.V(-4705748, 13.3f, -1816774, 13.9f)));
        FollowAmount followAmount = FollowAmount.t().V(0.7f).m(8.0f).e(40.0f, 5.0f).N(1.3f).H(35.0f);
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("sleeve_r", RightArm.RIGHT_ARM).v(Paints.j(paint3, paint4)).K(followAmount).E(1.0f).Z(0.7f).W(-7568744, 0.1f).D(Sakura.W());
        scaleMustBetween.d("sleeve_l", RightArm.LEFT_ARM).F(outlineColorSet2);
        Sakura.O(scaleMustBetween, f7, f8, f9);
    }

    private static void O(ScaleMustBetween scaleMustBetween, float f, float f2, float f3) {
        float f4 = 4.3f;
        float f5 = 15.25f;
        float f6 = 0.64f;
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        arrayList.add(Paints.P(f4, f5, f6, 0.33f, 0.6f, 0.52f));
        arrayList.add(Paints.b(f4 - 0.02f, f5 + 0.45f, f6 - 0.12f, -f, f2 + 0.1f, f3, 0.32f));
        arrayList.add(Paints.X(0.15f, 0.13f, f4 + 0.02f, f5 - 0.4f, f6 + 0.36f, f4 - 0.02f, f5 - 0.86f, f6 + 0.44f, f4 - 0.2f, f5 - 1.1f, f6 + 0.4f));
        arrayList.add(Paints.X(0.15f, 0.13f, f4 + 0.03f, f5 - 0.44f, f6 + 0.12f, f4, f5 - 0.98f, f6 + 0.14f, f4 - 0.22f, f5 - 1.26f, f6 + 0.11f));
        arrayList.add(Paints.X(0.14f, 0.12f, f4 + 0.03f, f5 - 0.42f, f6 - 0.12f, f4, f5 - 0.9f, f6 - 0.13f, f4 - 0.2f, f5 - 1.16f, f6 - 0.14f));
        arrayList.add(Paints.X(0.13f, 0.11f, f4 + 0.02f, f5 - 0.36f, f6 - 0.34f, f4, f5 - 0.74f, f6 - 0.36f, f4 - 0.16f, f5 - 0.95f, f6 - 0.35f));
        arrayList.add(Paints.X(0.17f, 0.14f, f4 - 0.18f, f5 + 0.1f, f6 + 0.42f, f4 - 0.3f, f5 - 0.3f, f6 + 0.58f, f4 - 0.32f, f5 - 0.54f, f6 + 0.5f));
        OutlineColorSet outlineColorSet = scaleMustBetween.d("hand_l", RightArm.LEFT_ARM).v(Paints.O(0.12f, arrayList.toArray(new Paint[0])).n(-9016)).E(0.45f).Z(0.35f).i(1.0f).G(0.25f).W(-5740452, 0.1f);
        scaleMustBetween.d("hand_r", RightArm.RIGHT_ARM).F(outlineColorSet);
    }

    private static DecalSizeMust W() {
        Height2 height2 = new Height2(64, 24);
        float f = 16.0f;
        float[] fArray = new float[]{-0.3f, 14.75f, -1.2f, 14.3f, -2.25f, 14.05f, -2.85f, 14.25f, -3.12f, 14.8f};
        int n = 0;
        while (n + 3 < fArray.length) {
            height2.H(MinX.B((fArray[n] + 3.75f) * f, (15.3f - fArray[n + 1]) * f, (fArray[n + 2] + 3.75f) * f, (15.3f - fArray[n + 3]) * f, 3.0f), -1816774);
            n += 2;
        }
        return DecalSizeMust.h(height2, -6.1f, 15.3f - 12.0f / f, -3.75f + 32.0f / f, 64.0f / f, 24.0f / f).O(1.3f, 1.2f).u(48.0f);
    }

    private static void j(ScaleMustBetween scaleMustBetween) {
        float f = -1.3f;
        Paint paint = Paints.O(0.35f, Paints.e(f, 1.62f, -0.12f, 0.52f), Paints.P(f, 0.98f, -0.45f, 0.56f, 0.54f, 0.62f), Paints.P(f, 0.84f, 0.55f, 0.6f, 0.43f, 1.22f), Paints.P(f + 0.33f, 0.76f, 1.57f, 0.25f, 0.31f, 0.43f), Paints.P(f - 0.18f, 0.73f, 1.47f, 0.37f, 0.29f, 0.46f));
        Paint paint2 = Paints.k(f + 0.1f, 0.8f, 1.97f, 0.05f, 0.4f, 0.55f, 0.02f).n(-2305053);
        Paint paint3 = Paints.Q(f, 1.7f, -0.1f, 0.5f, f + 0.02f, 3.3f, -0.08f, 0.54f);
        Paint paint4 = Paints.V(Paints.O(0.3f, paint, paint3).n(-263689), paint2);
        Paint paint5 = Paints.k(f, 0.22f, 0.52f, 0.74f, 0.22f, 1.64f, 0.2f).l(Fill.s(Sakura::lmbd$legs$0));
        Paint paint6 = Paints.j(Paints.X(0.2f, 0.2f, f + 0.13f, 0.5f, 1.5f, f + 0.13f, 0.95f, 1.3f), Paints.X(0.2f, 0.2f, f + 0.13f, 0.95f, 1.3f, f - 0.35f, 1.08f, 0.85f, f - 0.62f, 0.55f, 0.35f), Paints.X(0.2f, 0.2f, f + 0.13f, 0.95f, 1.3f, f + 0.35f, 1.08f, 0.85f, f + 0.6f, 0.55f, 0.35f)).n(-1816774);
        Paint paint7 = Paints.j(paint4, paint5, paint6).L(0.0f, -7.0f, 0.0f, f, 0.0f, -0.1f);
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_LEG).X(f, 14.2f, 0.0f).v(paint7).E(0.6f).Z(0.5f).i(0.4f).W(-10860992, 0.1f).q(0.38f, 18.0f);
        scaleMustBetween.T(RightArm.LEFT_LEG).F(outlineColorSet);
    }

    private static float q(float f) {
        return 128.0f + f * 56.88889f;
    }

    private static float M(float f) {
        return (29.95f - f) * 56.88889f;
    }

    private static DecalSizeMust S(float[][] fArray) {
        Height2 height2 = new Height2(88, 136);
        float f = 40.0f;
        float f2 = 70.0f;
        MinX minX = MinX.f(f, f2, 27.5f, 33.0f);
        height2.h(minX, GradientNeedsLeast.linear(f, f2 - 33.0f, f, f2 + 10.0f, -923920, -1));
        height2.a(MinX.f(f, f2 - 34.0f, 34.0f, 22.0f).m(minX), -1713846054, 2.0f);
        MinX minX2 = MinX.f(f, f2 + 3.5f, 20.5f, 27.5f);
        MinX minX3 = minX2.m(minX);
        height2.h(minX3, GradientNeedsLeast.linear(f, f2 - 24.0f, f, f2 + 30.0f, -11923926, -2996102, -19508));
        height2.H(minX2.l(2.6f).m(minX), -1337323990);
        height2.H(MinX.f(f, f2 + 1.5f, 9.0f, 12.5f), -14023146);
        height2.a(MinX.f(f, f2 + 17.0f, 12.0f, 6.5f).m(minX3), -2130716956, 3.0f);
        height2.H(MinX.h(f + 26.5f, f2 - 13.0f, f + 2.0f, f2 - 46.0f, f - 30.0f, f2 - 6.0f, 4.2f, 8.4f), -13757408);
        height2.H(MinX.D(f - 25.0f, f2 - 9.0f, 6.0f, f - 35.0f, f2 - 6.0f, 1.4f), -13757408);
        height2.H(MinX.h(f - 5.0f, f2 + 32.0f, f - 20.0f, f2 + 31.0f, f - 26.5f, f2 + 16.0f, 1.6f, 2.8f), -864407480);
        height2.H(MinX.h(f + 15.0f, f2 - 38.0f, f, f2 - 48.0f, f - 23.0f, f2 - 33.0f, 1.5f, 1.5f), 2009102984);
        height2.H(MinX.h(f + 20.0f, f2 - 48.0f, f + 2.0f, f2 - 57.0f, f - 22.0f, f2 - 51.0f, 4.0f, 2.6f), -4892806);
        height2.a(MinX.f(f - 4.0f, f2 + 46.0f, 21.0f, 9.0f), 1728023196, 10.0f);
        Height2 height22 = new Height2(256, 220);
        int n = Math.round(Sakura.M(28.0f)) - 70;
        ArrayList<MinX> arrayList = new ArrayList<MinX>();
        for (float[] fArray2 : fArray) {
            float[] fArray3 = Sakura.f(fArray2);
            for (int i = 0; i < fArray3.length; i += 2) {
                fArray3[i] = Sakura.q(fArray3[i]);
                fArray3[i + 1] = Sakura.M(fArray3[i + 1]) + 14.0f;
            }
            arrayList.add(MinX.c(fArray3));
        }
        arrayList.add(MinX.J(128.0f, Sakura.M(29.75f), 130.0f, 14.222222f, 0.0f));
        height22.a(MinX.K(arrayList.toArray(new MinX[0])), -1930845035, 3.0f);
        height22.J(height2, 28, n);
        height22.J(height2.b(), 140, n);
        for (int i = -1; i <= 1; i += 2) {
            float f3 = 128.0f + (float)i * 60.0f;
            height22.H(MinX.f(f3 - 7.5f, (float)n + 60.0f, 7.0f, 8.8f), -1);
            height22.H(MinX.R(f3 + 8.0f, (float)n + 83.0f, 3.0f), -570425345);
            height22.H(MinX.R(f3 - 12.0f, (float)n + 76.0f, 1.6f), -1426063361);
        }
        height22.H(MinX.B(130.0f, (float)n + 119.0f, 127.0f, (float)n + 124.5f, 2.4f), -1713795968);
        height22.H(MinX.h(119.0f, (float)n + 157.0f, 128.0f, (float)n + 163.0f, 137.0f, (float)n + 157.0f, 2.6f, 2.6f), -4896678);
        return DecalSizeMust.Z(height22, 0.0f, Sakura.U(28.016407f), Sakura.k(2.1f), 5.04f, 4.33125f).O(2.0f, 1.8f).u(72.0f).V(1.0f).B(0.3f);
    }

    private static float N(float f, float f2, float f3) {
        float f4 = Sakura.Q(0.5f - 0.5f * (f2 - f) / f3);
        return f2 + (f - f2) * f4 + f3 * f4 * (1.0f - f4);
    }

    private static float g(float f, float f2, float f3) {
        float f4 = Sakura.Q((f3 - f) / (f2 - f));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static float Q(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        float f2 = Math.min(f, 1.0f);
        return f2;
    }

    private static int lmbd$legs$0(float f, float f2, float f3) {
        if (!(f2 > 0.36f)) return -10600144;
        return -1320012;
    }

    private static float lmbd$arms$0(float f, float f2, float f3) {
        float f4 = SLEEVE_SIDE.d(f3, f2);
        float f5 = -4.12f - 0.085f * (23.8f - f2);
        float f6 = 0.3f + 0.16f * Sakura.Q((22.0f - f2) / 8.0f) + 0.26f * Sakura.g(0.0f, 1.3f, -f4) + 0.07f * (float)Math.sin(f3 * 2.3f + 0.6f) * Sakura.g(22.0f, 17.0f, f2);
        return Sakura.N(f4, Math.abs(f - f5) - f6, 0.28f);
    }

    private static int lmbd$body$0(float f, float f2, float f3) {
        float f4 = Sakura.g(0.5f, 1.3f, f3) * Sakura.g(19.9f, 20.5f, f2) * (1.0f - Sakura.g(20.6f, 21.1f, f2));
        return Colors.S(-263689, -2305053, f4 * 0.55f);
    }

    private static int lmbd$hairPaint$0(float f, float f2, float f3) {
        float f4 = f2 - 31.2f;
        float f5 = f3 + 0.7f;
        float f6 = (float)Math.sqrt(f * f + f4 * f4 + f5 * f5);
        int n = Colors.S(-2592100, -677434, Sakura.g(0.8f, 2.9f, f6));
        return Colors.S(n, -12321, Sakura.g(5.5f, 17.5f, f6) * 0.9f);
    }

    private static int lmbd$fringe$0(Paint paint, float f, float f2, float f3) {
        int n = Colors.S(Colors.S(-2592100, -677434, 0.45f), -677434, Sakura.g(30.9f, 29.7f, f2));
        n = Colors.S(n, -12321, 0.5f * Sakura.g(29.5f, 28.5f, f2));
        return Colors.S(n, -3908470, 0.6f * (1.0f - Sakura.g(0.12f, 0.42f, paint.Q(f, f2, f3))));
    }

    private static int lmbd$head$0(float f, float f2, float f3, float f4, float f5) {
        float f6 = f + Math.max(0.0f, f2 - f5) * 0.62f;
        float f7 = Sakura.g(f6 + 0.05f, f6 - 0.2f, f4) * (0.6f + 0.4f * Sakura.g(23.4f, 24.8f, f4));
        return Colors.S(-9016, -1331558, f7);
    }

    static {
        PLEATS = new float[]{0.21f, 0.7f, 2.76f};
        LOCKS = new float[][]{{-0.08f, 28.38f, -2.0f, 0.95f, 0.12f, 0.34f},new float[]{-0.98f, 28.82f, -25.0f, 0.95f, 0.28f, 0.3f},new float[]{-1.92f, 28.5f, -47.0f, 0.92f, 0.26f, 0.3f},new float[]{0.92f, 28.9f, 24.0f, 0.95f, 0.28f, 0.3f},new float[]{1.9f, 28.62f, 46.0f, 0.92f, 0.25f, 0.3f},new float[]{-0.55f, 28.58f, -13.0f, 0.45f, 0.16f, 0.44f},new float[]{0.46f, 28.7f, 11.0f, 0.45f, 0.18f, 0.44f},new float[]{-1.46f, 28.72f, -36.0f, 0.42f, 0.2f, 0.42f},new float[]{1.42f, 28.8f, 35.0f, 0.42f, 0.2f, 0.42f}};
        SLEEVE_SIDE = MinX.c(0.85f, 23.95f, 0.62f, 19.0f, 0.12f, 15.7f, -0.2f, 14.7f, -1.2f, 14.25f, -2.25f, 14.0f, -2.9f, 14.2f, -3.2f, 14.8f, -3.25f, 16.0f, -2.2f, 22.4f, -1.0f, 24.2f).O(0.3f);
    }
}
