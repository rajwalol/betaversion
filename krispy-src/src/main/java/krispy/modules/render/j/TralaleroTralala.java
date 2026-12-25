package krispy.modules.render.j;

import krispy.modules.render.j.DecalSizeMust;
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
import krispy.modules.render.j.Vec3;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class TralaleroTralala
extends Name {
    private static final float YJ = 17.9f;
    private static final float PIVOT_Z = -1.5f;
    private static final float SHIFT = 0.8f;
    private static final float LEG_X = 2.9f;
    private static final float HIP = 12.0f;
    private static final float LEG_Z = 3.4f;
    private static final float KNEE = 6.4f;
    private static final float MID_HIP = 14.2f;
    private static final float MID_Z = -7.0f;
    private static final float SHOE_SCALE = 1.15f;
    private static float[] BODY_Z;
    private static float[] BODY_Y;
    private static float[] BODY_RY;
    private static float[] BODY_RX;
    private static float[] LINE_Z;
    private static float[] LINE_Y;
    private static final float MOUTH_DEG = 152.0f;
    private static final int MOUTH_W = 284;
    private static final int MOUTH_H = 120;
    private static final float MOUTH_PX = 25.0f;
    private static final float MOUTH_Z = 9.45f;
    private static final float CORNER = 74.0f;
    private static final float LIP_FRONT = 11.0f;
    private static final float LIP_BACK = 7.4f;
    private static final int BACK_TOP = -12621165;
    private static final int BACK = -10515274;
    private static final int BELLY = -920330;
    private static final int FIN_TIP = -13346176;
    private static final int SKIN = -10055494;
    private static final int SKIN_LIGHT = -8674358;
    private static final int SKIN_DARK = -11634525;
    private static final int SHOE = -13933608;
    private static final int SHOE_DARK = -14989656;
    private static final int SHOE_LIGHT = -9593609;
    private static final int SOLE = -657935;
    private static final int SOLE_GREY = -4604218;
    private static final int LINE = -15194566;
    private static final int MOUTH = -12972264;
    private static final int GUM = -10872282;
    private static final int TEETH = -263436;

    public TralaleroTralala() {
        super("tralalero", "Tralalero Tralala");
    }

    @Override
    protected void D(ScaleMustBetween scaleMustBetween) {
        scaleMustBetween.v(1.0f).H(-15194566, 0.16f).A(0.5f).q(false);
        scaleMustBetween.T(RightArm.BODY).X(0.0f, 15.9f, 0.0f);
        Paint paint = Paints.A(TralaleroTralala::p, -5.8f, 11.7f, -14.6f, 5.8f, 24.099998f, 14.2f);
        Paint paint2 = Paints.A(TralaleroTralala::lmbd$define$0, -6.0f, 10.9f, -14.0f, 6.0f, 24.9f, 15.0f);
        Paint paint3 = Paints.O(1.1f, Paints.R(0.5f, paint, paint2).l(Fill.s(TralaleroTralala::d)), TralaleroTralala.K()).B(0.0f, 0.0f, 0.8f);
        Height2 height2 = TralaleroTralala.U();
        Height2 height22 = TralaleroTralala.W();
        Height2 height23 = TralaleroTralala.F();
        Height2 height24 = TralaleroTralala.m();
        OutlineColorSet outlineColorSet = scaleMustBetween.d("shark", RightArm.BODY).X(0.0f, 17.9f, -1.5f).v(paint3).E(1.2f).Z(0.78f).C(0.1f).h(0.0f, 17.9f, 6.8f, 0.0f, 0.0f, 1.0f, 3.0f).R(0.45f, 0.45f, 28.0f).K(FollowAmount.S().o(0.7f, 0.8f, 0.0f, 0.28f).F(2.0f, 0.0f, 4.0f, 1.0f).u(RightArm.HEAD, 0.25f).e(70.0f, 10.0f).H(12.0f)).D(TralaleroTralala.j(height2, 1.0f)).D(TralaleroTralala.j(height2.b(), -1.0f)).D(TralaleroTralala.r(height22, 1.0f)).D(TralaleroTralala.r(height22.b(), -1.0f));
        Paint paint4 = Paints.A(TralaleroTralala::lmbd$define$1, -6.0f, 10.9f, -14.0f, 6.0f, 24.9f, 15.0f);
        Paint paint5 = Paints.T(paint.C(-0.15f), paint4).l(Fill.Z(-920330).K(0.4f).T(0.35f)).B(0.0f, 0.0f, 0.8f);
        scaleMustBetween.D("belly", outlineColorSet).v(paint5).E(1.0f).Z(1.0f).D(TralaleroTralala.E());
        scaleMustBetween.D("tail", outlineColorSet).X(0.0f, 19.199999f, -9.9f).v(TralaleroTralala.c()).E(1.0f).K(FollowAmount.v().o(1.0f, 9.0f, 0.0f, 0.45f).F(2.0f, 14.0f, 0.0f, 1.0f).m(5.0f).V(0.3f).R(0.0f, 16.0f).e(40.0f, 5.5f).N(1.2f));
        OutlineColorSet outlineColorSet2 = scaleMustBetween.T(RightArm.RIGHT_ARM).X(-4.3f, 15.4f, 4.0f).Y(-6.8f, 13.4f, 2.7f).v(TralaleroTralala.N()).E(0.9f).Z(0.8f).L(0.35f);
        scaleMustBetween.T(RightArm.LEFT_ARM).F(outlineColorSet2);
        OutlineColorSet outlineColorSet3 = scaleMustBetween.T(RightArm.RIGHT_LEG).X(-2.9f, 12.0f, 3.4f).v(TralaleroTralala.w(-2.9f, 12.0f, 3.4f, -1.0f)).E(1.0f).Z(1.4f).q(0.5f, 35.0f).g(-2.8000002f, 6.5f, 3.5500002f, 0.8f);
        scaleMustBetween.T(RightArm.LEFT_LEG).F(outlineColorSet3);
        OutlineColorSet outlineColorSet4 = scaleMustBetween.d("shoe_r", RightArm.RIGHT_LEG).v(TralaleroTralala.l(-2.9f, 3.4f)).E(1.0f).Z(1.6f).D(TralaleroTralala.T(height23, -2.9f, 3.4f)).D(TralaleroTralala.u(height24, -2.9f, 3.4f, -1.0f));
        scaleMustBetween.d("shoe_l", RightArm.LEFT_LEG).F(outlineColorSet4);
        OutlineColorSet outlineColorSet5 = scaleMustBetween.d("leg_mid", RightArm.BODY).X(0.0f, 14.2f, -7.0f).v(TralaleroTralala.w(0.0f, 14.2f, -7.0f, 1.0f)).E(1.0f).Z(1.4f).K(FollowAmount.S().u(RightArm.LEFT_LEG, 0.5f).F(22.0f, 0.0f, 0.0f, 1.0f).V(0.5f).H(45.0f));
        scaleMustBetween.D("shoe_mid", outlineColorSet5).v(TralaleroTralala.l(0.0f, -7.0f)).E(1.0f).Z(1.6f).D(TralaleroTralala.T(height23, 0.0f, -7.0f)).D(TralaleroTralala.u(height24, 0.0f, -7.0f, -1.0f)).D(TralaleroTralala.u(height24.b(), 0.0f, -7.0f, 1.0f));
    }

    private static float J(float f, float f2, float f3) {
        float f4 = (f3 - f) / (f2 - f);
        if (f4 < 0.0f) {
            return 0.0f;
        }
        float f5 = Math.min(f4, 1.0f);
        f4 = f5;
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static int i(float[] fArray, float f) {
        int n;
        for (n = 0; n < fArray.length - 2 && f > fArray[n + 1]; ++n) {
        }
        return n;
    }

    private static float R(float[] fArray, float[] fArray2, int n, float f, boolean bl) {
        int n2 = fArray.length;
        float f2 = fArray[n + 1] - fArray[n];
        float f3 = Math.max(0.0f, Math.min(1.0f, (f - fArray[n]) / f2));
        float f4 = fArray2[Math.max(0, n - 1)];
        float f5 = fArray2[n];
        float f6 = fArray2[n + 1];
        float f7 = fArray2[Math.min(n2 - 1, n + 2)];
        float f8 = 2.0f * f4 - 5.0f * f5 + 4.0f * f6 - f7;
        float f9 = 3.0f * f5 - f4 - 3.0f * f6 + f7;
        return bl ? 0.5f * (f6 - f4 + 2.0f * f8 * f3 + 3.0f * f9 * f3 * f3) / f2 : 0.5f * (2.0f * f5 + (f6 - f4) * f3 + f8 * f3 * f3 + f9 * f3 * f3 * f3);
    }

    private static float A(float f) {
        return TralaleroTralala.R(LINE_Z, LINE_Y, TralaleroTralala.i(LINE_Z, f), f, false);
    }

    private static float p(float f, float f2, float f3) {
        int n = BODY_Z.length;
        if (f3 > BODY_Z[n - 1]) {
            float f4 = f2 - 17.9f - BODY_Y[n - 1];
            float f5 = f3 - BODY_Z[n - 1];
            return (float)Math.sqrt(f * f + f4 * f4 + f5 * f5) - BODY_RY[n - 1];
        }
        if (f3 < BODY_Z[0]) {
            float f6 = f2 - 17.9f - BODY_Y[0];
            float f7 = f3 - BODY_Z[0];
            return (float)Math.sqrt(f * f + f6 * f6 + f7 * f7) - BODY_RX[0];
        }
        int n2 = TralaleroTralala.i(BODY_Z, f3);
        float f8 = 17.9f + TralaleroTralala.R(BODY_Z, BODY_Y, n2, f3, false);
        float f9 = TralaleroTralala.R(BODY_Z, BODY_RY, n2, f3, false);
        float f10 = TralaleroTralala.R(BODY_Z, BODY_RX, n2, f3, false);
        float f11 = TralaleroTralala.R(BODY_Z, BODY_RY, n2, f3, true);
        float f12 = TralaleroTralala.R(BODY_Z, BODY_RX, n2, f3, true);
        float f13 = TralaleroTralala.R(BODY_Z, BODY_Y, n2, f3, true);
        float f14 = Math.max(Math.abs(f12), Math.abs(f11)) + Math.abs(f13);
        float f15 = f / f10;
        float f16 = (f2 - f8) / f9;
        float f17 = (float)Math.sqrt(f15 * f15 + f16 * f16);
        float f18 = (float)Math.sqrt(f15 * f15 / (f10 * f10) + f16 * f16 / (f9 * f9));
        float f19 = f18 < 1.0E-6f ? -Math.min(f10, f9) : f17 * (f17 - 1.0f) / f18;
        return f19 / (float)Math.sqrt(1.0f + f14 * f14);
    }

    private static int d(float f, float f2, float f3) {
        return Colors.S(-10515274, -12621165, TralaleroTralala.J(TralaleroTralala.A(f3) + 0.5f, 23.4f, f2));
    }

    private static MinX V(float f, float ... fArray) {
        float[] fArray2 = (float[])fArray.clone();
        for (int i = 1; i < fArray2.length; i += 2) {
            int n = i;
            fArray2[n] = fArray2[n] + f;
        }
        return MinX.c(fArray2);
    }

    private static Paint s(MinX minX, float f, float f2, float f3, float f4) {
        Paint paint = Paints.D(minX, f3, f3);
        float f5 = (float)Math.sqrt(1.0f + f4 * f4);
        return Paints.A((arg_0, arg_1, arg_2) -> TralaleroTralala.lmbd$blade$0(f, f2, paint, f3, f4, f5, arg_0, arg_1, arg_2), minX.M(), minX.W(), -f3, minX.v(), minX.Z(), f3);
    }

    private static Paint Q(Paint paint) {
        return TralaleroTralala.O(paint, 0.0f, 0.0f, 0.0f, new Vec3(0.0f, 0.0f, -1.0f), Vec3.UP);
    }

    private static Paint K() {
        MinX minX = TralaleroTralala.V(17.9f, -2.6f, 4.2f, -1.9f, 6.2f, -1.0f, 7.9f, 0.1f, 9.4f, 1.4f, 10.6f, 2.6f, 11.5f, 3.7f, 12.1f, 3.2f, 11.2f, 2.75f, 10.0f, 2.45f, 8.7f, 2.4f, 7.4f, 2.6f, 6.2f, 3.1f, 5.0f, 3.6f, 4.2f);
        MinX minX2 = TralaleroTralala.V(17.9f, 8.3f, 2.2f, 8.9f, 3.6f, 9.7f, 4.7f, 10.6f, 5.5f, 10.2f, 4.5f, 10.1f, 3.4f, 10.4f, 2.2f);
        Paint paint = Paints.j(TralaleroTralala.Q(TralaleroTralala.s(minX.O(0.1f), 0.4f, 22.5f, 1.5f, 0.125f)), TralaleroTralala.Q(TralaleroTralala.s(minX2, 9.4f, 20.699999f, 0.72f, 0.14f)));
        return paint.l(Fill.V(-12621165, 22.9f, -13346176, 29.4f));
    }

    private static Paint c() {
        MinX minX = TralaleroTralala.V(17.9f, 12.0f, 1.4f, 11.7f, 2.2f, 12.4f, 3.8f, 13.2f, 5.4f, 14.0f, 7.0f, 14.8f, 8.3f, 15.4f, 9.1f, 15.0f, 7.9f, 14.6f, 6.3f, 14.3f, 4.6f, 14.1f, 3.0f, 14.2f, 1.6f, 14.4f, 0.2f, 14.7f, -1.3f, 14.95f, -2.7f, 15.2f, -3.9f, 14.5f, -3.2f, 13.6f, -2.2f, 12.8f, -1.0f, 11.9f, 0.4f);
        Paint paint = TralaleroTralala.Q(TralaleroTralala.s(minX.O(0.08f), 12.0f, 19.3f, 0.82f, 0.062f));
        Paint paint2 = Paints.Q(0.0f, 19.1f, -10.3f, 1.5f, 0.0f, 19.3f, -12.5f, 1.0f);
        Paint paint3 = Paints.P(0.0f, 19.3f, -12.2f, 1.3f, 0.55f, 1.4f);
        return Paints.O(0.7f, paint2, paint3, paint).l(Fill.X(-10515274, 0.0f, 19.3f, -12.2f, 5.5f, -13346176)).B(0.0f, 0.0f, 0.8f);
    }

    private static Paint N() {
        MinX minX = MinX.c(-1.2f, 2.0f, 0.5f, 2.1f, 2.0f, 1.7f, 3.5f, 1.0f, 5.0f, 0.1f, 6.3f, -0.9f, 7.0f, -1.6f, 6.0f, -1.5f, 4.6f, -1.35f, 3.2f, -1.3f, 1.8f, -1.5f, 0.4f, -1.9f, -1.2f, -2.2f);
        Paint paint = TralaleroTralala.O(TralaleroTralala.s(minX, 0.0f, 0.0f, 0.62f, 0.05f), -4.3f, 15.4f, 3.2f, new Vec3(-0.8f, -0.5f, -0.33f), new Vec3(0.25f, 0.05f, 1.0f));
        return paint.l(Fill.X(-10515274, -4.3f, 15.4f, 3.2f, 6.0f, -13346176)).B(0.0f, 0.0f, 0.8f);
    }

    private static Fill P(float f) {
        return Fill.s((arg_0, arg_1, arg_2) -> TralaleroTralala.lmbd$legPaint$0(f, arg_0, arg_1, arg_2));
    }

    private static Paint w(float f, float f2, float f3, float f4) {
        float f5 = 6.4f;
        float f6 = f2 - 6.4f;
        Paint paint = Paints.b(f, f2, f3, f, f2 + 2.8f, f3, 1.85f);
        Paint paint2 = Paints.Q(f, f2 + 0.3f, f3, 2.0f, f - f4 * 0.15f, f5 + 0.9f, f3 + 0.15f, 1.12f);
        Paint paint3 = Paints.P(f + f4 * 0.05f, f5 + 0.56f * f6, f3 + 0.85f, 1.18f, 0.42f * f6, 1.08f);
        Paint paint4 = Paints.P(f + f4 * 0.7f, f5 + 0.55f * f6, f3, 0.85f, 0.45f * f6, 1.05f);
        Paint paint5 = Paints.P(f - f4 * 0.6f, f5 + 1.35f, f3 + 0.55f, 0.8f, 1.0f, 0.78f);
        Paint paint6 = Paints.P(f, f5 + 0.55f * f6, f3 - 0.7f, 1.2f, 0.45f * f6, 0.95f);
        Paint paint7 = Paints.e(f - f4 * 0.1f, f5 + 0.1f, f3 + 0.15f, 0.9f);
        Paint paint8 = Paints.P(f - f4 * 0.05f, f5 + 0.25f, f3 + 0.95f, 0.55f, 0.62f, 0.4f);
        Paint paint9 = Paints.Q(f - f4 * 0.1f, f5 - 0.3f, f3 + 0.25f, 0.86f, f, 2.4f, f3 + 0.05f, 0.56f);
        Paint paint10 = Paints.P(f - f4 * 0.36f, f5 - 1.55f, f3 - 0.62f, 0.84f, 1.55f, 0.98f);
        Paint paint11 = Paints.P(f + f4 * 0.36f, f5 - 1.25f, f3 - 0.55f, 0.76f, 1.35f, 0.88f);
        Paint paint12 = Paints.Q(f, f5 - 2.7f, f3 - 0.55f, 0.5f, f, 2.2f, f3 - 0.5f, 0.42f);
        Paint paint13 = Paints.e(f, 2.3f, f3, 0.58f);
        Paint paint14 = Paints.j(paint, Paints.O(0.3f, paint2, paint3, paint4, paint5, paint6, paint7, paint8, paint9, paint10, paint11, paint12, paint13)).l(TralaleroTralala.P(f3));
        Paint paint15 = TralaleroTralala.v(TralaleroTralala.H(0.0f), f, 0.6f, f3, 0.6f, 0.52f).l(Fill.V(-4604218, 0.2f, -657935, 0.3f));
        return Paints.j(paint14, paint15.X(1.15f, f, 0.0f, f3));
    }

    private static Paint O(Paint paint, float f, float f2, float f3, Vec3 vn, Vec3 vn2) {
        Vec3 vn3 = vn.normalize();
        Vec3 vn4 = vn3.cross(vn2).normalize();
        Vec3 vn5 = vn4.cross(vn3);
        float f4 = (float)Math.acos(Math.max(-1.0f, Math.min(1.0f, (vn3.x() + vn5.y() + vn4.z() - 1.0f) * 0.5f)));
        Paint paint2 = f4 < 1.0E-4f ? paint : paint.b(vn5.z() - vn4.y(), vn4.x() - vn3.z(), vn3.y() - vn5.x(), (float)Math.toDegrees(f4), 0.0f, 0.0f, 0.0f);
        return paint2.B(f, f2, f3);
    }

    private static Paint v(MinX minX, float f, float f2, float f3, float f4, float f5) {
        return TralaleroTralala.O(Paints.D(minX, f4, f5), f, f2, f3, Vec3.LEFT, Vec3.FORWARD);
    }

    private static MinX H(float f) {
        MinX minX = MinX.R(0.0f, -1.05f, 1.0f);
        MinX minX2 = MinX.R(0.0f, 1.4f, 1.22f);
        MinX minX3 = MinX.R(0.0f, 2.35f, 1.05f);
        MinX minX4 = MinX.n(2.2f, minX, minX2, minX3);
        return f > 0.0f ? minX4.O(-f) : minX4;
    }

    private static Paint l(float f, float f2) {
        Paint paint = Paints.O(0.8f, Paints.Q(f, 1.55f, f2 - 0.85f, 1.3f, f, 1.25f, f2 + 1.1f, 1.3f), Paints.P(f, 0.95f, f2 + 1.95f, 1.22f, 0.92f, 1.5f));
        Fill sx2 = Fill.s((arg_0, arg_1, arg_2) -> TralaleroTralala.lmbd$shoe$0(f2, arg_0, arg_1, arg_2));
        Paint paint2 = Paints.R(0.15f, paint, TralaleroTralala.v(TralaleroTralala.H(0.1f), f, 2.0f, f2, 1.3f, 0.25f)).l(sx2);
        Paint paint3 = Paints.p(f, 2.95f, f2 - 0.5f, 0.78f, 0.34f).L(-14.0f, 0.0f, 0.0f, f, 2.95f, f2 - 0.5f).n(-14989656);
        Paint paint4 = Paints.P(f, 2.9f, f2 + 0.35f, 0.52f, 0.4f, 0.7f).L(20.0f, 0.0f, 0.0f, f, 2.9f, f2 + 0.35f).n(-9593609);
        Paint paint5 = Paints.P(f, 3.15f, f2 - 1.25f, 0.26f, 0.45f, 0.2f).n(-14989656);
        return Paints.O(0.2f, paint2, paint3, paint4, paint5).X(1.15f, f, 0.0f, f2);
    }

    private static Height2 F() {
        Height2 height2 = new Height2(60, 76);
        for (int i = 0; i < 4; ++i) {
            float f = 6.5f + (float)i * 20.25f;
            float f2 = 22.5f - (float)i * 1.9f;
            height2.H(MinX.J(30.0f, f, f2, 4.1f, 4.1f), -1);
            height2.H(MinX.R(30.0f - f2 - 2.3f, f, 2.4f), -14274500);
            height2.H(MinX.R(30.0f + f2 + 2.3f, f, 2.4f), -14274500);
        }
        return height2;
    }

    private static Height2 m() {
        Height2 height2 = new Height2(160, 30);
        height2.H(MinX.B(20.0f, 9.0f, 140.0f, 21.0f, 13.0f), -1);
        return height2;
    }

    private static DecalSizeMust u(Height2 height2, float f, float f2, float f3) {
        float f4 = 1.15f;
        return DecalSizeMust.p(height2, f + f3 * 1.3f * f4, 1.55f * f4, f2 + 0.35f * f4, f3, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 3.6f * f4, 0.68f * f4).O(0.9f, 0.9f).u(70.0f).V(0.6f).B(0.4f);
    }

    private static DecalSizeMust T(Height2 height2, float f, float f2) {
        float f3 = 1.15f;
        return DecalSizeMust.p(height2, f, 2.7f * f3, f2 + 1.3f * f3, 0.0f, 0.79f, 0.61f, 0.0f, 1.0f, 0.0f, 1.25f * f3, 1.58f * f3).O(0.9f, 0.9f).V(0.6f).B(0.4f);
    }

    private static Height2 U() {
        Height2 height2 = new Height2(96, 96);
        float f = 48.0f;
        float f2 = 50.0f;
        MinX minX = MinX.f(f, f2, 21.0f, 20.0f);
        height2.a(minX.O(4.0f), 1428832344, 3.0f);
        height2.h(minX, GradientNeedsLeast.radial(f - 4.5f, f2 - 6.0f, 26.0f, -14011322, -16316147));
        height2.H(MinX.R(f - 7.5f, f2 - 7.0f, 5.6f), -1);
        height2.H(MinX.R(f + 7.5f, f2 + 8.0f, 2.4f), -1325400065);
        height2.a(MinX.q(f, f2 + 2.0f, 22.0f, 200.0f, 340.0f, 4.0f), -2144713630, 2.0f);
        return height2;
    }

    private static DecalSizeMust j(Height2 height2, float f) {
        return DecalSizeMust.p(height2, f * 3.3f, 20.1f, 10.2f, f * 0.84f, 0.36f, 0.4f, 0.0f, 1.0f, 0.0f, 2.2f, 2.2f).O(1.2f, 1.2f).u(75.0f).V(0.7f);
    }

    private static Height2 W() {
        Height2 height2 = new Height2(120, 120);
        for (int i = 0; i < 5; ++i) {
            float f = 16.0f + (float)i * 22.0f;
            float f2 = 42.0f - (float)i * 3.0f;
            height2.H(MinX.h(f, 58.0f - f2, f + 7.0f, 58.0f, f, 58.0f + f2, 3.4f, 3.4f), -802799780);
        }
        return height2;
    }

    private static DecalSizeMust r(Height2 height2, float f) {
        return DecalSizeMust.p(height2, f * 5.1f, 18.5f, 6.0f, f, 0.05f, 0.2f, 0.0f, 1.0f, 0.0f, 2.8f, 2.8f).O(1.5f, 1.5f);
    }

    private static float M(float f) {
        return 142.0f + f * 284.0f / 152.0f;
    }

    private static float n(float f) {
        float f2 = Math.min(1.0f, Math.abs(f) / 74.0f);
        float f3 = 11.0f - 3.6f * (float)Math.pow(f2, 1.8);
        return 60.0f - (f3 - 9.45f) * 25.0f;
    }

    private static float e(float f) {
        float f2 = Math.min(1.0f, Math.abs(f) / 74.0f);
        return 15.000001f * (1.0f - f2 * f2);
    }

    private static DecalSizeMust E() {
        float f;
        float f2;
        Height2 height2 = new Height2(284, 120);
        float f3 = 0.53521127f;
        float[] fArray = new float[284];
        float[] fArray2 = new float[284];
        float[] fArray3 = new float[284];
        for (int i = 0; i < 284; ++i) {
            f2 = ((float)i + 0.5f - 142.0f) * f3;
            f = (TralaleroTralala.n(f2 + 0.5f) - TralaleroTralala.n(f2 - 0.5f)) * f3;
            fArray[i] = TralaleroTralala.n(f2);
            fArray2[i] = Math.abs(f2) > 75.0f ? -1.0f : TralaleroTralala.e(f2);
            fArray3[i] = 1.0f / (float)Math.sqrt(1.0f + f * f);
        }
        MinX minX = MinX.P((arg_0, arg_1) -> TralaleroTralala.lmbd$mouth$0(fArray2, fArray, fArray3, arg_0, arg_1), TralaleroTralala.M(-76.0f), 3.0f, TralaleroTralala.M(76.0f), 117.0f);
        height2.h(minX, GradientNeedsLeast.linear(0.0f, 0.0f, 0.0f, 120.0f, -10872282, -12972264));
        f2 = 0.75f;
        f = 2.5f;
        for (int i = -4; i <= 4; ++i) {
            float f4 = (float)i * 15.0f;
            float f5 = TralaleroTralala.e(f4);
            if (f5 < f) continue;
            MinX minX2 = MinX.c(TralaleroTralala.M(f4 - 6.0f), TralaleroTralala.n(f4 - 6.0f) - TralaleroTralala.e(f4 - 6.0f) - f2, TralaleroTralala.M(f4 + 6.0f), TralaleroTralala.n(f4 + 6.0f) - TralaleroTralala.e(f4 + 6.0f) - f2, TralaleroTralala.M(f4), TralaleroTralala.n(f4) + f5 * 0.5f);
            height2.H(minX2.m(minX), -263436);
            float f6 = f4 + 7.5f;
            float f7 = TralaleroTralala.e(f6);
            if (f7 < f || i == 4) continue;
            MinX minX3 = MinX.c(TralaleroTralala.M(f6 - 5.0f), TralaleroTralala.n(f6 - 5.0f) + TralaleroTralala.e(f6 - 5.0f) + f2, TralaleroTralala.M(f6 + 5.0f), TralaleroTralala.n(f6 + 5.0f) + TralaleroTralala.e(f6 + 5.0f) + f2, TralaleroTralala.M(f6), TralaleroTralala.n(f6) - f7 * 0.35f);
            height2.H(minX3.m(minX), -1185056);
        }
        height2.H(minX.l(2.5f), -15194566);
        return DecalSizeMust.f(height2, 0.0f, 18.35f, 10.25f, 0.0f, 0.0f, 1.0f, 0.0f, -1.0f, 0.0f, 152.0f, 4.8f).u(80.0f).V(1.0f).B(0.3f);
    }

    private static float lmbd$mouth$0(float[] fArray, float[] fArray2, float[] fArray3, float f, float f2) {
        int n = Math.max(0, Math.min(283, (int)f));
        if (fArray[n] < 0.0f) {
            return 4.0f;
        }
        float f3 = (Math.abs(f2 - fArray2[n]) - fArray[n]) * fArray3[n];
        return f3;
    }

    private static int lmbd$shoe$0(float f, float f2, float f3, float f4) {
        return Colors.S(-13933608, -14989656, TralaleroTralala.J(f - 0.6f, f - 1.3f, f4));
    }

    private static int lmbd$legPaint$0(float f, float f2, float f3, float f4) {
        float f5 = TralaleroTralala.J(f + 0.3f, f + 1.2f, f4);
        float f6 = TralaleroTralala.J(1.3f, 0.3f, Math.abs(f3 - 6.4f)) * TralaleroTralala.J(f - 0.2f, f - 0.8f, f4);
        return Colors.S(Colors.S(-10055494, -8674358, f5), -11634525, f6);
    }

    private static float lmbd$blade$0(float f, float f2, Paint paint, float f3, float f4, float f5, float f6, float f7, float f8) {
        float f9 = (float)Math.sqrt((f6 - f) * (f6 - f) + (f7 - f2) * (f7 - f2));
        return Math.max(paint.Q(f6, f7, f8), (Math.abs(f8) - f3 + f4 * f9) / f5);
    }

    private static float lmbd$define$1(float f, float f2, float f3) {
        return f2 - TralaleroTralala.A(f3) - 0.4f;
    }

    private static float lmbd$define$0(float f, float f2, float f3) {
        return TralaleroTralala.A(f3) - f2;
    }

    private static String[] b;

    static {
        b = new String[]{"shoe_mid", "shoe_l", "shark", "tail", "Tralalero Tralala", "tralalero", "belly", "shoe_r", "leg_mid"};
        BODY_Z = new float[]{-12.4f, -10.7f, -8.4f, -5.7f, -2.9f, 0.0f, 2.9f, 5.8f, 8.3f, 10.3f, 11.8f, 12.8f, 13.4f};
        BODY_Y = new float[]{1.4f, 1.15f, 0.8f, 0.4f, 0.1f, 0.0f, 0.05f, 0.25f, 0.5f, 0.75f, 0.95f, 1.05f, 1.1f};
        BODY_RY = new float[]{1.0f, 2.1f, 3.3f, 4.6f, 5.5f, 5.85f, 5.75f, 5.2f, 4.35f, 3.35f, 2.3f, 1.35f, 0.45f};
        BODY_RX = new float[]{0.9f, 1.8f, 2.9f, 4.2f, 5.1f, 5.45f, 5.35f, 4.8f, 3.95f, 3.0f, 2.1f, 1.25f, 0.45f};
        LINE_Z = new float[]{-14.5f, -11.0f, -8.0f, -5.0f, -2.0f, 1.0f, 3.5f, 5.5f, 7.0f, 9.0f, 11.0f, 14.5f};
        LINE_Y = new float[]{19.699999f, 19.1f, 18.1f, 17.1f, 16.4f, 16.3f, 16.9f, 17.65f, 17.4f, 17.6f, 18.1f, 18.4f};
    }
}
