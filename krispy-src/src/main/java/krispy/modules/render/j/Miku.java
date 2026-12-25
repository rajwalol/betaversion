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
public final class Miku
extends Name {
    private static final int SKIN = -8241;
    private static final int SKIN_SHADE = -1198942;
    private static final int SKIN_LINE = -5740452;
    private static final int HAIR_ROOT = -14705514;
    private static final int HAIR = -12793152;
    private static final int HAIR_TIP = -7936291;
    private static final int HAIR_SHADE = -15368325;
    private static final int HAIR_LINE = -15903662;
    private static final int SHINE = -857866245;
    private static final int SHIRT = -2499360;
    private static final int SHIRT_SHADE = -5525063;
    private static final int SHIRT_LINE = -10788500;
    private static final int BLACK = -13618373;
    private static final int BLACK_SHADE = -14934492;
    private static final int BLACK_IN = -15592681;
    private static final int BLACK_LINE = -16119026;
    private static final int TEAL = -13645638;
    private static final int TEAL_DARK = -14971002;
    private static final int MAGENTA = -1882484;
    private static final int TATTOO = -2608065;
    private static final float SKIRT_TOP = 17.9f;
    private static final float SKIRT_HEM = 13.3f;
    private static final int PLEATS = 18;
    private static final float HS = 1.12f;
    private static final float DROP = 0.4f;
    private static final float HX = 0.0f;
    private static final float HY = 28.9f;
    private static final float HZ = -0.3f;
    private static final float PPU = 56.88889f;
    private static final float FACE_TOP = 29.95f;
    private static float[][] LOCKS;

    public Miku() {
        super("miku", "Miku");
    }

    @Override
    protected void D(ScaleMustBetween scaleMustBetween) {
        scaleMustBetween.v(1.0f).H(-14011336, 0.12f).A(0.3f).N(0.55f);
        float[][] fArray = Miku.N();
        Fill sx2 = Miku.m();
        Miku.e(scaleMustBetween, fArray);
        Miku.d(scaleMustBetween, sx2);
        Miku.p(scaleMustBetween, fArray);
        Miku.o(scaleMustBetween);
        Miku.F(scaleMustBetween);
        Miku.h(scaleMustBetween);
        Miku.Q(scaleMustBetween);
        Miku.K(scaleMustBetween);
        Miku.w(scaleMustBetween);
    }

    private static Paint v(Paint paint) {
        return paint.X(1.12f, 0.0f, 24.6f, -0.2f).B(0.0f, -0.4f, 0.0f);
    }

    private static float T(float f) {
        return f * 1.12f;
    }

    private static float c(float f) {
        return 24.6f + (f - 24.6f) * 1.12f - 0.4f;
    }

    private static float a(float f) {
        return -0.2f + (f + 0.2f) * 1.12f;
    }

    private static Paint P() {
        return Paints.O(0.85f, Paints.P(0.0f, 28.72f, -0.15f, 2.28f, 2.4f, 2.35f), Paints.P(0.0f, 27.75f, 0.55f, 2.05f, 1.3f, 1.75f), Paints.Q(0.0f, 27.3f, 0.62f, 1.35f, 0.0f, 26.05f, 1.2f, 0.3f));
    }

    private static void e(ScaleMustBetween scaleMustBetween, float[][] fArray) {
        Paint paint = Paints.b(0.0f, 23.3f, -0.45f, 0.0f, 25.9f, -0.3f, 0.58f);
        float f = Miku.c(25.82f);
        float f2 = Miku.a(1.2f);
        Fill sx2 = Fill.s((arg_0, arg_1, arg_2) -> Miku.lmbd$head$0(f, f2, arg_0, arg_1, arg_2));
        Paint paint2 = Miku.v(Miku.P().T(Paints.d(30.2f)));
        scaleMustBetween.T(RightArm.HEAD).X(0.0f, 24.6f, -0.2f).v(Paints.O(0.45f, paint2, paint).l(sx2)).Z(2.0f).i(1.0f).G(0.22f).W(-5740452, 0.1f).D(Miku.j(fArray));
    }

    private static float[][] N() {
        Paint paint = Miku.P();
        float[][] fArrayArray = new float[LOCKS.length][];
        for (int i = 0; i < LOCKS.length; ++i) {
            float[] fArray = LOCKS[i];
            float[] fArray2 = Miku.M(36.0f, fArray[2], -0.15f);
            float[] fArray3 = Miku.M(58.0f, fArray[2], 0.05f);
            float f = fArray3[0] + (fArray[0] - fArray3[0]) * 0.75f;
            float f2 = fArray[1] + 0.68f;
            float f3 = fArray[0] - Math.signum(fArray[0]) * fArray[4];
            fArrayArray[i] = new float[]{fArray2[0], fArray2[1], fArray2[2], fArray3[0], fArray3[1], fArray3[2], f, 0.0f, Miku.Z(paint, f, 0.0f) + fArray[5], f3, fArray[1], Miku.Z(paint, f3, fArray[1]) + 0.22f, fArray[3]};
        }
        return fArrayArray;
    }

    private static float Z(Paint paint, float f, float f2) {
        float f3;
        for (f3 = 3.5f; f3 > -1.0f && paint.Q(f, f2, f3) > 0.0f; f3 -= 0.02f) {
        }
        return f3;
    }

    private static void p(ScaleMustBetween scaleMustBetween, float[][] fArray) {
        float[] object;
        Paint[] paintArray = new Paint[fArray.length];
        Paint[] paintArray2 = new Paint[fArray.length];
        for (int i = 0; i < fArray.length; ++i) {
            object = fArray[i];
            float f = object[12];
            FlatMode flatMode = Paints.u(object[0], object[1], object[2], 0.9f * f, object[3], object[4], object[5], 1.15f * f, object[6], object[7], object[8], 0.95f * f, object[9], object[10], object[11], 0.12f).d(3.0f, 0.0f, 28.7f, -0.15f);
            paintArray2[i] = Paints.D(MinX.c(Miku.Y(object)), 5.0f, 0.0f);
            paintArray[i] = Paints.T(flatMode, paintArray2[i]);
        }
        Paint paint = Paints.T(Paints.O(0.15f, paintArray), Paints.j(paintArray2));
        Object object2 = Miku.P();        Fill sx2 = Fill.s((arg_0, arg_1, arg_2) -> Miku.lmbd$fringe$0((Paint)object2, arg_0, arg_1, arg_2));
        scaleMustBetween.d("fringe", RightArm.HEAD).v(Miku.v(paint.l(sx2))).E(0.45f).Z(1.05f).i(0.7f).G(0.1f).W(-15903662, 0.09f).D(Miku.A());
    }

    private static float[] Y(float[] fArray) {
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
            float f17 = f * (1.0f - Miku.l(0.6f, 1.0f, f8));
            float f18 = f * (1.0f - (float)Math.pow(Miku.l(0.3f, 1.0f, f8), 0.75));
            fArray2[i * 2] = f10 + f15 * f17;
            fArray2[i * 2 + 1] = f11 + f16 * f17;
            if (i >= n) continue;
            fArray2[(2 * n - i) * 2] = f10 - f15 * f18;
            fArray2[(2 * n - i) * 2 + 1] = f11 - f16 * f18;
        }
        return fArray2;
    }

    private static DecalSizeMust A() {
        float[][] fArrayArray;
        Height2 height2 = new Height2(280, 22);
        for (float[] fArray : fArrayArray = new float[][]{{-68.0f, -54.0f},new float[]{-45.0f, -25.0f},new float[]{-13.0f, 9.0f},new float[]{20.0f, 38.0f},new float[]{48.0f, 64.0f}}) {
            float f = fArray[0];
            float f2 = fArray[1];
            float f3 = (f + f2) * 0.5f;
            float f4 = 6.5f - Math.abs(f3) * 0.025f;
            height2.H(MinX.h(140.0f + f * 2.0f, Miku.E(f), 140.0f + f + f3, Miku.E((f + f3) * 0.5f), 140.0f + f3 * 2.0f, Miku.E(f3), 1.0f, f4), -857866245);
            height2.H(MinX.h(140.0f + f3 * 2.0f, Miku.E(f3), 140.0f + f3 + f2, Miku.E((f3 + f2) * 0.5f), 140.0f + f2 * 2.0f, Miku.E(f2), f4, 1.0f), -857866245);
        }
        return DecalSizeMust.f(height2, 0.0f, Miku.c(30.16f), Miku.a(-0.3f), 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 140.0f, 0.6272f).H(1.2f, 3.8f).T(0.03f);
    }

    private static float E(float f) {
        float f2 = 30.4f - 0.36f * (1.0f - (float)Math.cos(Math.toRadians(f)));
        return (30.44f - f2) * 40.0f;
    }

    private static void d(ScaleMustBetween scaleMustBetween, Fill sx2) {
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        arrayList.add(Paints.P(0.0f, 28.9f, -0.3f, 2.58f, 2.62f, 2.7f));
        for (float f : new float[]{64.0f, 88.0f, 272.0f, 296.0f}) {
            arrayList.add(Miku.U(f, 5.0f, 98.0f, 0.8f, 0.62f));
        }
        for (float f = 130.0f; f <= 230.0f; f += 25.0f) {
            arrayList.add(Miku.U(f, 20.0f, 118.0f, 0.85f, 0.5f));
        }
        Paint paint = Paints.k(0.0f, 26.3f, 2.3f, 2.95f, 3.3f, 2.8f, 0.9f);
        Paint paint2 = Paints.O(0.3f, Paints.X(0.62f, 0.44f, -2.3f, 29.6f, -0.05f, -2.48f, 28.1f, -0.12f, -2.45f, 26.5f, -0.22f).F(1.6f, 1.0f, 0.0f, 0.0f), Paints.X(0.68f, 0.44f, -2.25f, 29.5f, -0.95f, -2.46f, 27.9f, -1.05f, -2.45f, 26.3f, -1.12f).F(1.6f, 1.0f, 0.0f, 0.0f)).s();
        FlatMode flatMode = Paints.X(0.9f, 0.3f, 0.0f, 28.0f, -2.35f, 0.0f, 26.6f, -2.2f, 0.0f, 25.6f, -1.95f).F(2.2f, 0.0f, 0.0f, 1.0f);
        Paint paint3 = Paints.O(0.25f, Paints.V(Paints.O(0.3f, arrayList.toArray(new Paint[0])), paint).l(sx2), paint2.l(sx2.T(0.35f)), flatMode.l(sx2));
        scaleMustBetween.d("hair", RightArm.HEAD).v(Miku.v(paint3)).Z(1.1f).i(0.55f).G(0.22f).W(-15903662, 0.09f).D(Miku.A());
        FlatMode flatMode2 = Paints.u(-1.95f, 30.4f, 0.92f, 0.55f, -2.3f, 29.3f, 1.12f, 0.6f, -2.42f, 27.8f, 1.0f, 0.55f, -2.4f, 25.9f, 0.8f, 0.46f, -2.3f, 24.0f, 0.78f, 0.36f, -2.15f, 22.6f, 0.82f, 0.05f).F(1.8f, 1.0f, 0.0f, 0.3f);
        FlatMode flatMode3 = Paints.u(-2.2f, 30.2f, 0.1f, 0.58f, -2.52f, 28.9f, 0.24f, 0.62f, -2.58f, 27.3f, 0.32f, 0.55f, -2.45f, 25.6f, 0.5f, 0.42f, -2.36f, 23.8f, 0.52f, 0.25f, -2.3f, 23.0f, 0.55f, 0.04f).F(1.8f, 1.0f, 0.0f, 0.15f);
        FollowAmount followAmount = new FollowAmount().o(1.5f, 0.0f, 0.6f, 0.35f).F(3.0f, 0.0f, 1.0f, 2.0f).m(8.0f).V(0.6f).e(60.0f, 8.0f).N(1.4f);
        OutlineColorSet outlineColorSet = scaleMustBetween.d("sidelock_r", RightArm.HEAD).X(Miku.T(-2.3f), Miku.c(30.0f), Miku.a(0.6f)).v(Miku.v(Paints.O(0.25f, flatMode2, flatMode3).l(sx2))).K(followAmount).E(0.7f).Z(0.6f).i(0.5f).G(0.35f).W(-15903662, 0.09f);
        scaleMustBetween.d("sidelock_l", RightArm.HEAD).F(outlineColorSet);
    }

    private static void o(ScaleMustBetween scaleMustBetween) {
        float[] object;
        float[] object2;
        float f = Miku.T(-2.62f);
        float f2 = Miku.c(30.2f);
        float f3 = Miku.a(-1.35f);
        float[][] fArrayArray = new float[][]{{0.0f, 0.0f, 1.0f, -0.9f, -0.5f, 1.35f, -1.5f, -2.6f, 1.5f, -1.75f, -6.5f, 1.45f, -1.75f, -11.5f, 1.3f, -1.6f, -16.5f, 1.05f, -1.45f, -20.5f, 0.7f, -1.35f, -23.4f, 0.06f},new float[]{0.0f, 0.1f, 0.8f, -1.0f, -0.4f, 1.0f, -1.9f, -2.8f, 1.1f, -2.2f, -7.0f, 1.0f, -2.25f, -12.0f, 0.9f, -2.05f, -17.0f, 0.7f, -1.85f, -20.8f, 0.45f, -1.95f, -22.8f, 0.04f},new float[]{0.0f, 0.1f, 0.8f, -0.7f, -0.6f, 1.0f, -1.0f, -2.9f, 1.05f, -1.15f, -7.2f, 1.0f, -1.1f, -12.2f, 0.9f, -0.95f, -16.8f, 0.7f, -0.9f, -20.2f, 0.45f, -0.75f, -22.2f, 0.04f}};
        float[] fArray = new float[]{0.0f, -0.25f, 0.2f};
        Paint[] paintArray = new Paint[fArrayArray.length];
        for (int i = 0; i < fArrayArray.length; ++i) {
            object2 = fArrayArray[i];
            object = new float[((float[])object2).length / 3 * 4];
            for (int j = 0; j < ((float[])object2).length / 3; ++j) {
                float f4 = (float)j / ((float)((float[])object2).length / 3.0f - 1.0f);
                object[j * 4] = f + object2[j * 3];
                object[j * 4 + 1] = f2 + object2[j * 3 + 1] * 1.12f;
                object[j * 4 + 2] = f3 - 1.15f * (float)Math.sin((double)Math.min(1.0f, f4 * 3.0f) * Math.PI * 0.5) + fArray[i] * f4;
                object[j * 4 + 3] = object2[j * 3 + 2];
            }
            paintArray[i] = Paints.u(object).F(1.7f, 0.25f, 0.0f, 1.0f);
        }
        float f5 = f2 - 26.208f;
        Fill sxVar = Fill.s((arg_0, arg_1, arg_2) -> Miku.lmbd$twinTails$0(f2, f5, f, arg_0, arg_1, arg_2));
        Paint paintVar = Paints.j(Paints.k(f - 0.3f, f2, f3, 0.34f, 1.0f, 0.75f, 0.14f).n(-13618373), Paints.k(f - 0.62f, f2, f3 + 0.38f, 0.06f, 0.86f, 0.09f, 0.03f).n(-1882484), Paints.k(f - 0.62f, f2, f3 - 0.38f, 0.06f, 0.86f, 0.09f, 0.03f).n(-1882484)).L(0.0f, 0.0f, -12.0f, f, f2, f3);
        FollowAmount followAmount = FollowAmount.O().V(0.25f).u(RightArm.BODY, 0.8f).m(12.0f).R(6.0f, 0.0f).e(40.0f, 6.0f).N(1.6f).H(35.0f);
        OutlineColorSet outlineColorSet = scaleMustBetween.d("tail_r", RightArm.HEAD).X(f, f2, f3).v(Paints.j(new Paint[]{Paints.O(0.35f, paintArray).l(sxVar), paintVar})).K(followAmount).E(1.0f).Z(0.9f).i(0.5f).G(0.3f).W(-15903662, 0.1f);
        scaleMustBetween.d("tail_l", RightArm.HEAD).F(outlineColorSet);
    }

    private static void F(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.j(Paints.Z(-2.45f, 28.0f, 0.05f, -2.85f, 28.0f, 0.05f, 0.62f, 0.12f).n(-13618373), Paints.Z(-2.8f, 28.0f, 0.05f, -2.95f, 28.0f, 0.05f, 0.38f, 0.06f).n(-13645638));
        Paint paint2 = Paints.j(Paints.u(-2.7f, 27.7f, 0.45f, 0.08f, -2.45f, 26.8f, 1.3f, 0.08f, -1.7f, 26.25f, 2.05f, 0.08f, -0.95f, 26.15f, 2.25f, 0.08f).n(-13618373), Paints.P(-0.85f, 26.15f, 2.28f, 0.22f, 0.16f, 0.16f).n(-14934492));
        scaleMustBetween.d("headset", RightArm.HEAD).v(Miku.v(Paints.j(paint, paint.A(), paint2))).E(0.4f).Z(0.6f).i(0.4f).W(-16119026, 0.08f);
    }

    private static Paint U(float f, float f2, float f3, float f4, float f5) {
        float[] fArray = new float[15];
        for (int i = 0; i < 5; ++i) {
            float[] fArray2 = Miku.M(f2 + (f3 - f2) * (float)i / 4.0f, f, 0.02f);
            System.arraycopy(fArray2, 0, fArray, i * 3, 3);
        }
        return Paints.X(f4, f5, fArray).d(2.8f, 0.0f, 28.9f, -0.3f);
    }

    private static float[] M(float f, float f2, float f3) {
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

    private static Fill m() {
        return Fill.s(Miku::lmbd$hairPaint$0);
    }

    private static void h(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.j(Paints.b(0.0f, 23.95f, -0.15f, -2.45f, 23.3f, -0.15f, 0.9f), Paints.b(0.0f, 23.95f, -0.15f, 2.45f, 23.3f, -0.15f, 0.9f));
        Paint paint2 = Paints.P(0.0f, 21.7f, 0.05f, 2.45f, 2.1f, 1.65f);
        Paint paint3 = Paints.P(0.84f, 21.6f, 0.6f, 0.9f, 0.8f, 0.95f).s();
        Paint paint4 = Paints.P(0.0f, 19.6f, 0.0f, 2.0f, 1.7f, 1.45f);
        Paint paint5 = Paints.P(0.0f, 17.8f, 0.0f, 2.15f, 1.6f, 1.5f);
        Paint paint6 = Paints.O(1.0f, paint, Paints.O(0.8f, paint2, paint3), paint4, paint5).T(Paints.I(17.2f));
        Fill sx2 = Fill.s(Miku::lmbd$body$0);
        scaleMustBetween.T(RightArm.BODY).v(paint6.l(sx2)).W(-10788500, 0.1f).Z(0.85f).G(0.2f);
        MinX minX = MinX.c(0.05f, 24.5f, 1.15f, 24.55f, 1.35f, 23.7f, 0.6f, 23.15f, 0.08f, 23.55f);
        Paint paint7 = Paints.D(minX, 0.14f, 0.07f).L(-25.0f, -20.0f, 0.0f, 0.5f, 23.9f, 0.0f).B(0.0f, 0.0f, Miku.Z(paint6, 0.6f, 23.8f) + 0.02f);
        Paint paint8 = Paints.j(paint7, paint7.A()).n(-2499360);
        scaleMustBetween.d("collar", RightArm.BODY).v(paint8).E(0.35f).Z(0.8f).i(0.3f).W(-13645638, 0.1f);
        float[] fArray = new float[]{23.35f, 22.4f, 21.3f, 20.2f, 19.3f};
        float[] fArray2 = new float[]{0.26f, 0.32f, 0.38f, 0.42f, 0.44f};
        float[] fArray3 = new float[fArray.length * 4];
        for (int i = 0; i < fArray.length; ++i) {
            fArray3[i * 4 + 1] = fArray[i];
            fArray3[i * 4 + 2] = Miku.Z(paint6, 0.0f, fArray[i]) + 0.1f;
            fArray3[i * 4 + 3] = fArray2[i];
        }
        MinX minX2 = MinX.c(-1.0f, 24.0f, 1.0f, 24.0f, 1.0f, 19.7f, 0.0f, 19.1f, -1.0f, 19.7f);
        Paint paint9 = Paints.T(Paints.u(fArray3).F(3.5f, 0.0f, 0.0f, 1.0f), Paints.D(minX2, 4.0f, 0.0f));
        Paint paint10 = Paints.P(0.0f, 23.45f, Miku.Z(paint6, 0.0f, 23.45f) + 0.12f, 0.36f, 0.3f, 0.22f);
        scaleMustBetween.d("tie", RightArm.BODY).X(0.0f, 23.45f, 1.6f).v(Paints.j(paint9, paint10).l(Fill.V(-14971002, 19.3f, -13645638, 22.5f))).K(FollowAmount.S().F(3.0f, 0.0f, 2.0f, 2.0f).m(4.0f).e(80.0f, 8.0f)).E(0.4f).Z(0.5f).i(0.4f).W(-15835560, 0.08f);
    }

    private static void Q(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.A(Miku::V, -3.4f, 13.1f, -3.0f, 3.4f, 18.1f, 3.0f).l(Fill.s(Miku::s));
        scaleMustBetween.d("skirt", RightArm.BODY).X(0.0f, 17.9f, 0.0f).v(paint).E(0.9f).Z(0.8f).G(0.35f).W(-16119026, 0.12f).D(Miku.k(13.650001f, 0.26f)).K(FollowAmount.S().F(0.0f, 8.0f, 0.0f, 1.0f).f(-90.0f).m(2.0f).e(80.0f, 10.0f));
    }

    private static float u(float f) {
        float f2 = Miku.X((17.6f - f) / 4.299999f);
        return f2 * (2.0f - f2) * 0.8f + f2 * 0.2f;
    }

    private static float f(float f, float f2, float f3) {
        float f4 = 2.25f + 0.95f * f3;
        float f5 = 1.62f + 0.95f * f3;
        double d = Math.atan2(f / f4, f2 / f5) * 18.0 / (Math.PI * 2);
        d -= Math.floor(d);
        return (float)Math.abs(2.0 * d - 1.0);
    }

    private static float V(float f, float f2, float f3) {
        float f4 = Miku.u(f2);
        float f5 = 2.25f + 0.95f * f4;
        float f6 = 1.62f + 0.95f * f4;
        float f7 = f / f5;
        float f8 = f3 / f6;
        float f9 = (float)Math.sqrt(f7 * f7 + f8 * f8);
        float f10 = (f9 - 1.0f) * Math.min(f5, f6) * 0.72f - 0.2f * f4 * (Miku.f(f, f3, f4) - 0.5f);
        return Math.max(f10, Math.max(f2 - 17.9f, 13.3f - f2));
    }

    private static int s(float f, float f2, float f3) {
        float f4 = Miku.u(f2);
        return Colors.S(-14934492, -13618373, 0.35f + 0.65f * (1.0f - f4 + f4 * Miku.f(f, f3, f4)));
    }

    private static DecalSizeMust k(float f, float f2) {
        Height2 height2 = new Height2(512, 24);
        height2.H(MinX.J(256.0f, 12.0f, 256.0f, 8.0f, 0.0f), -13645638);
        return DecalSizeMust.f(height2, 0.0f, f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 360.0f, f2).H(1.8f, 3.4f);
    }

    private static void K(ScaleMustBetween scaleMustBetween) {
        float f = -3.5f;
        float f2 = 23.1f;
        float f3 = -0.12f;
        float f4 = -3.95f;
        float f5 = 19.5f;
        float f6 = -0.3f;
        float f7 = -4.2f;
        float f8 = 16.0f;
        float f9 = 0.4f;
        Paint paint = Paints.O(0.35f, Paints.e(f + 0.1f, f2, f3, 0.66f), Paints.Q(f, f2, f3, 0.62f, f4, f5, f6, 0.52f), Paints.Q(f4, f5, f6, 0.52f, f7, f8, f9, 0.44f)).l(Fill.s(Miku::lmbd$arms$0));
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_ARM).X(-3.5f, 23.25f, -0.1f).Y(-4.32f, 15.05f, 0.72f).v(paint).E(0.7f).Z(0.8f).i(0.8f).W(-5740452, 0.1f).L(0.55f).g(f4, f5, f6, 0.55f);
        scaleMustBetween.T(RightArm.LEFT_ARM).F(outlineColorSet).D(Miku.i(-f, f2, f3, -f4, f5, f6));
        float f10 = (float)Math.sqrt((f7 - f4) * (f7 - f4) + (f8 - f5) * (f8 - f5) + (f9 - f6) * (f9 - f6));
        float f11 = (f7 - f4) / f10;
        float f12 = (f8 - f5) / f10;
        float f13 = (f9 - f6) / f10;
        float f14 = f4 + 0.35f * (f7 - f4);
        float f15 = f5 + 0.35f * (f8 - f5) + 0.9f;
        float f16 = f6 + 0.35f * (f9 - f6);
        float f17 = f7 + 1.1f * f11;
        float f18 = f8 + 1.1f * f12;
        float f19 = f9 + 1.1f * f13;
        Paint paint2 = Paints.Q(f14, f15 + 0.3f, f16, 0.62f, f17, f18, f19, 1.15f);
        Paint paint3 = Paints.e(f17 + 0.25f * f11, f18 + 0.25f * f12, f19 + 0.25f * f13, 0.95f);
        float f20 = f14;
        float f21 = f15 + 0.3f;
        float f22 = f16;
        float f23 = (float)Math.sqrt((f17 - f20) * (f17 - f20) + (f18 - f21) * (f18 - f21) + (f19 - f22) * (f19 - f22));
        Paint paint4 = Paints.N(0.1f, paint2, paint3).l(Fill.s((arg_0, arg_1, arg_2) -> Miku.lmbd$arms$1(f20, f17, f21, f18, f22, f19, f23, arg_0, arg_1, arg_2)));
        Height2 height2 = new Height2(256, 16);
        height2.H(MinX.J(128.0f, 8.0f, 128.0f, 6.0f, 0.0f), -13645638);
        float f24 = f17 - f20;
        float f25 = f18 - f21;
        float f26 = f19 - f22;
        DecalSizeMust decalSizeMust = DecalSizeMust.f(height2, f20 + f24 * 0.93f, f21 + f25 * 0.93f, f22 + f26 * 0.93f, f24, f25, f26, 0.0f, 0.0f, 1.0f, 360.0f, f23 * 0.1f).H(0.7f, 1.4f);
        DecalSizeMust decalSizeMust2 = DecalSizeMust.f(height2, f20 + f24 * 0.05f, f21 + f25 * 0.05f, f22 + f26 * 0.05f, f24, f25, f26, 0.0f, 0.0f, 1.0f, 360.0f, f23 * 0.08f).H(0.4f, 1.0f);
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("sleeve_r", RightArm.RIGHT_ARM).v(paint4).E(1.1f).Z(0.8f).i(0.3f).G(0.4f).W(-16119026, 0.1f).D(decalSizeMust).D(decalSizeMust2);
        scaleMustBetween.d("sleeve_l", RightArm.LEFT_ARM).F(outlineColorSet2);
        Miku.J(scaleMustBetween, f7, f8, f9);
    }

    private static DecalSizeMust i(float f, float f2, float f3, float f4, float f5, float f6) {
        Height2 height2 = new Height2(64, 40);
        height2.H(MinX.f(44.0f, 20.0f, 9.0f, 14.0f).l(4.5f), -2608065);
        height2.H(MinX.B(20.0f, 7.0f, 20.0f, 34.0f, 4.5f), -2608065);
        height2.H(MinX.B(20.0f, 7.0f, 14.0f, 13.0f, 4.0f), -2608065);
        float f7 = 0.22f;
        float f8 = f + (f4 - f) * f7;
        float f9 = f2 + (f5 - f2) * f7;
        float f10 = f3 + (f6 - f3) * f7;
        return DecalSizeMust.C(height2, f8 + 0.55f, f9, f10 + 0.05f, 1.0f, 0.62f).O(0.6f, 0.6f).u(70.0f).V(0.8f);
    }

    private static void J(ScaleMustBetween scaleMustBetween, float f, float f2, float f3) {
        float f4 = 4.3f;
        float f5 = 15.25f;
        float f6 = 0.6f;
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        arrayList.add(Paints.P(f4, f5, f6, 0.33f, 0.6f, 0.52f));
        arrayList.add(Paints.b(f4 - 0.02f, f5 + 0.45f, f6 - 0.12f, -f, f2 + 0.1f, f3, 0.32f));
        arrayList.add(Paints.X(0.15f, 0.13f, f4 + 0.02f, f5 - 0.4f, f6 + 0.36f, f4 - 0.02f, f5 - 0.86f, f6 + 0.44f, f4 - 0.2f, f5 - 1.1f, f6 + 0.4f));
        arrayList.add(Paints.X(0.15f, 0.13f, f4 + 0.03f, f5 - 0.44f, f6 + 0.12f, f4, f5 - 0.98f, f6 + 0.14f, f4 - 0.22f, f5 - 1.26f, f6 + 0.11f));
        arrayList.add(Paints.X(0.14f, 0.12f, f4 + 0.03f, f5 - 0.42f, f6 - 0.12f, f4, f5 - 0.9f, f6 - 0.13f, f4 - 0.2f, f5 - 1.16f, f6 - 0.14f));
        arrayList.add(Paints.X(0.13f, 0.11f, f4 + 0.02f, f5 - 0.36f, f6 - 0.34f, f4, f5 - 0.74f, f6 - 0.36f, f4 - 0.16f, f5 - 0.95f, f6 - 0.35f));
        arrayList.add(Paints.X(0.17f, 0.14f, f4 - 0.18f, f5 + 0.1f, f6 + 0.42f, f4 - 0.3f, f5 - 0.3f, f6 + 0.58f, f4 - 0.32f, f5 - 0.54f, f6 + 0.5f));
        OutlineColorSet outlineColorSet = scaleMustBetween.d("hand_l", RightArm.LEFT_ARM).v(Paints.O(0.12f, arrayList.toArray(new Paint[0])).n(-8241)).E(0.45f).Z(0.35f).i(1.0f).G(0.25f).W(-5740452, 0.1f);
        scaleMustBetween.d("hand_r", RightArm.RIGHT_ARM).F(outlineColorSet);
    }

    private static void w(ScaleMustBetween scaleMustBetween) {
        float f = -1.1f;
        Paint paint = Paints.e(f, 14.6f, -0.05f, 1.02f);
        Paint paint2 = Paints.Q(f - 0.05f, 14.3f, 0.0f, 1.02f, f, 8.4f, 0.08f, 0.76f);
        Paint paint3 = Paints.e(f, 7.9f, 0.1f, 0.72f);
        FlatMode flatMode = Paints.u(f, 7.6f, 0.08f, 0.72f, f - 0.02f, 5.8f, -0.12f, 0.8f, f - 0.04f, 3.6f, -0.02f, 0.56f, f - 0.05f, 2.0f, 0.0f, 0.48f);
        Paint paint4 = Paints.O(0.45f, paint, paint2, paint3, flatMode);
        Paint paint5 = paint4.T(Paints.I(10.6f)).l(Fill.V(-1198942, 10.8f, -8241, 12.5f));
        Paint paint6 = Paints.Z(f, 11.05f, 0.03f, f, 10.35f, 0.05f, 0.9f, 0.12f).n(-13645638);
        Paint paint7 = Paints.O(0.3f, paint4.T(Paints.d(10.4f)).C(0.09f), Miku.g(f)).l(Fill.s(Miku::lmbd$legs$0));
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_LEG).X(f, 14.2f, 0.0f).v(paint5).Z(0.6f).E(1.0f).i(0.8f).W(-5740452, 0.1f).G(0.3f).q(0.55f, 30.0f).g(f, 7.9f, 0.1f, 0.8f);
        scaleMustBetween.T(RightArm.LEFT_LEG).F(outlineColorSet);
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("boot_r", RightArm.RIGHT_LEG).v(paint7).Z(0.8f).E(1.0f).W(-16119026, 0.11f).G(0.3f);
        scaleMustBetween.d("boot_l", RightArm.LEFT_LEG).F(outlineColorSet2);
        OutlineColorSet outlineColorSet3 = scaleMustBetween.d("boot_trim_r", RightArm.RIGHT_LEG).v(Paints.j(paint6, Miku.O(f))).Z(0.4f).E(0.6f).i(0.3f).W(-15835560, 0.09f);
        scaleMustBetween.d("boot_trim_l", RightArm.LEFT_LEG).F(outlineColorSet3);
    }

    private static Paint g(float f) {
        return Paints.O(0.4f, Paints.P(f, 1.1f, 0.95f, 0.62f, 0.6f, 1.15f), Paints.P(f, 1.4f, -0.35f, 0.62f, 0.9f, 0.72f), Paints.Q(f, 2.3f, -0.05f, 0.5f, f, 1.2f, 0.0f, 0.6f));
    }

    private static Paint O(float f) {
        Paint paint = Paints.k(f, 0.62f, 0.85f, 0.64f, 0.14f, 1.3f, 0.12f);
        Paint paint2 = Paints.k(f, 0.3f, -0.55f, 0.46f, 0.3f, 0.4f, 0.1f);
        return Paints.O(0.12f, paint, paint2).T(Paints.I(0.0f)).l(Fill.V(-14971002, 0.0f, -13645638, 0.7f));
    }

    private static float b(float f) {
        return 128.0f + f * 56.88889f;
    }

    private static float S(float f) {
        return (29.95f - f) * 56.88889f;
    }

    private static DecalSizeMust j(float[][] fArray) {
        Height2 height2 = new Height2(88, 136);
        float f = 40.0f;
        float f2 = 70.0f;
        MinX minX = MinX.f(f, f2, 27.5f, 33.0f);
        height2.h(minX, GradientNeedsLeast.linear(f, f2 - 33.0f, f, f2 + 10.0f, -1904912, -1));
        height2.a(MinX.f(f, f2 - 34.0f, 34.0f, 22.0f).m(minX), -1715153190, 2.0f);
        MinX minX2 = MinX.f(f, f2 + 3.5f, 20.5f, 27.5f);
        MinX minX3 = minX2.m(minX);
        height2.h(minX3, GradientNeedsLeast.linear(f, f2 - 24.0f, f, f2 + 30.0f, -16106432, -14504024, -6491416));
        height2.H(minX2.l(2.6f).m(minX), -1341506496);
        height2.H(MinX.f(f, f2 + 1.5f, 9.0f, 12.5f), -16439768);
        height2.a(MinX.f(f, f2 + 17.0f, 12.0f, 6.5f).m(minX3), -2133655560, 3.0f);
        height2.H(MinX.h(f + 26.5f, f2 - 13.0f, f + 2.0f, f2 - 46.0f, f - 30.0f, f2 - 6.0f, 4.2f, 8.4f), -14800336);
        height2.H(MinX.D(f - 25.0f, f2 - 9.0f, 6.0f, f - 35.0f, f2 - 6.0f, 1.4f), -14800336);
        height2.H(MinX.h(f - 5.0f, f2 + 32.0f, f - 20.0f, f2 + 31.0f, f - 26.5f, f2 + 16.0f, 1.6f, 2.8f), -868591010);
        height2.H(MinX.h(f + 15.0f, f2 - 38.0f, f, f2 - 48.0f, f - 23.0f, f2 - 33.0f, 1.5f, 1.5f), 2005965984);
        height2.H(MinX.h(f + 20.0f, f2 - 48.0f, f + 2.0f, f2 - 57.0f, f - 22.0f, f2 - 51.0f, 4.0f, 2.6f), -13989243);
        height2.a(MinX.f(f - 4.0f, f2 + 46.0f, 21.0f, 9.0f), 1442810524, 10.0f);
        Height2 height22 = new Height2(256, 220);
        int n = Math.round(Miku.S(28.0f)) - 70;
        ArrayList<MinX> arrayList = new ArrayList<MinX>();
        for (float[] fArray2 : fArray) {
            float[] fArray3 = Miku.Y(fArray2);
            for (int i = 0; i < fArray3.length; i += 2) {
                fArray3[i] = Miku.b(fArray3[i]);
                fArray3[i + 1] = Miku.S(fArray3[i + 1]) + 14.0f;
            }
            arrayList.add(MinX.c(fArray3));
        }
        arrayList.add(MinX.J(128.0f, Miku.S(29.75f), 130.0f, 14.222222f, 0.0f));
        height22.a(MinX.K(arrayList.toArray(new MinX[0])), -1931434602, 3.0f);
        height22.J(height2, 28, n);
        height22.J(height2.b(), 140, n);
        for (int i = -1; i <= 1; i += 2) {
            float f3 = 128.0f + (float)i * 60.0f;
            height22.H(MinX.f(f3 - 7.5f, (float)n + 60.0f, 7.0f, 8.8f), -1);
            height22.H(MinX.R(f3 + 8.0f, (float)n + 83.0f, 3.0f), -570425345);
            height22.H(MinX.R(f3 - 12.0f, (float)n + 76.0f, 1.6f), -1426063361);
        }
        height22.H(MinX.B(130.0f, (float)n + 119.0f, 127.0f, (float)n + 124.5f, 2.4f), -1713795968);
        height22.H(MinX.i(3.0f, 3.0f, 118.0f, (float)n + 156.0f, 123.0f, (float)n + 161.0f, 128.0f, (float)n + 157.5f, 133.0f, (float)n + 161.0f, 138.0f, (float)n + 156.0f), -6668728);
        return DecalSizeMust.Z(height22, 0.0f, Miku.c(28.016407f), Miku.a(2.1f), 5.04f, 4.33125f).O(2.0f, 1.8f).u(72.0f).V(1.0f).B(0.3f);
    }

    private static float l(float f, float f2, float f3) {
        float f4 = Miku.X((f3 - f) / (f2 - f));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static float X(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        float f2 = Math.min(f, 1.0f);
        return f2;
    }

    private static int lmbd$legs$0(float f, float f2, float f3) {
        return Colors.S(-13618373, -14934492, Miku.l(-0.2f, -0.8f, f3) * 0.6f);
    }

    private static int lmbd$arms$1(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        float f11 = ((f8 - f) * (f2 - f) + (f9 - f3) * (f4 - f3) + (f10 - f5) * (f6 - f5)) / (f7 * f7);
        return Colors.S(-13618373, -14934492, Miku.l(0.2f, 1.0f, f11) * 0.5f);
    }

    private static int lmbd$arms$0(float f, float f2, float f3) {
        float f4 = Miku.l(23.4f, 21.8f, f2);
        return Colors.S(-1198942, -8241, 0.4f + 0.6f * f4);
    }

    private static int lmbd$body$0(float f, float f2, float f3) {
        float f4 = Miku.l(0.5f, 1.3f, f3) * Miku.l(19.9f, 20.5f, f2) * (1.0f - Miku.l(20.6f, 21.1f, f2));
        float f5 = Miku.l(1.6f, 2.3f, Math.abs(f)) * 0.35f;
        return Colors.S(-2499360, -5525063, Math.max(f4 * 0.55f, f5));
    }

    private static int lmbd$hairPaint$0(float f, float f2, float f3) {
        float f4 = f2 - 31.2f;
        float f5 = f3 + 0.7f;
        float f6 = (float)Math.sqrt(f * f + f4 * f4 + f5 * f5);
        int n = Colors.S(-14705514, -12793152, Miku.l(0.8f, 2.9f, f6));
        return Colors.S(n, -7936291, Miku.l(5.5f, 17.5f, f6) * 0.9f);
    }

    private static int lmbd$twinTails$0(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = Miku.X((f - f5) / (f - f2));
        int n = Colors.S(-14705514, -12793152, Miku.l(0.0f, 0.18f, f7));
        n = Colors.S(n, -7936291, 0.6f * Miku.l(0.55f, 1.0f, f7));
        float f8 = Miku.l(0.4f, -0.6f, f4 - f3 + 1.6f) * 0.35f;
        return Colors.S(n, -15368325, f8);
    }

    private static int lmbd$fringe$0(Paint paint, float f, float f2, float f3) {
        int n = Colors.S(Colors.S(-14705514, -12793152, 0.45f), -12793152, Miku.l(30.9f, 29.7f, f2));
        n = Colors.S(n, -7936291, 0.45f * Miku.l(29.5f, 28.5f, f2));
        return Colors.S(n, -15368325, 0.6f * (1.0f - Miku.l(0.12f, 0.42f, paint.Q(f, f2, f3))));
    }

    private static int lmbd$head$0(float f, float f2, float f3, float f4, float f5) {
        float f6 = f + Math.max(0.0f, f2 - f5) * 0.62f;
        float f7 = Miku.l(f6 + 0.05f, f6 - 0.2f, f4) * (0.6f + 0.4f * Miku.l(23.4f, 24.8f, f4));
        return Colors.S(-8241, -1198942, f7);
    }

    private static String[] b;

    static {
        b = new String[]{"tail_r", "boot_trim_r", "miku", "boot_trim_l", "tail_l", "hair", "collar", "fringe", "hand_l", "sleeve_r", "skirt", "boot_l", "sleeve_l", "boot_r", "headset", "hand_r", "Miku", "sidelock_l", "tie", "sidelock_r"};
        LOCKS = new float[][]{{-0.1f, 28.3f, -2.0f, 0.95f, 0.12f, 0.34f},new float[]{-1.0f, 28.75f, -25.0f, 0.95f, 0.28f, 0.3f},new float[]{-1.92f, 28.4f, -47.0f, 0.92f, 0.26f, 0.3f},new float[]{0.9f, 28.85f, 24.0f, 0.95f, 0.28f, 0.3f},new float[]{1.9f, 28.5f, 46.0f, 0.92f, 0.25f, 0.3f},new float[]{-0.55f, 28.5f, -13.0f, 0.45f, 0.16f, 0.44f},new float[]{0.46f, 28.62f, 11.0f, 0.45f, 0.18f, 0.44f},new float[]{-1.46f, 28.65f, -36.0f, 0.42f, 0.2f, 0.42f},new float[]{1.42f, 28.7f, 35.0f, 0.42f, 0.2f, 0.42f}};
    }
}
