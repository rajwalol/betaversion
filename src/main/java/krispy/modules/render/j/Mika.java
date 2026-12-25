package krispy.modules.render.j;

import java.util.ArrayList;
import krispy.modules.render.j.DecalSizeMust;
import krispy.modules.render.j.FlatMode;
import krispy.modules.render.j.FollowAmount;
import krispy.modules.render.j.GradientNeedsLeast;
import krispy.modules.render.j.Height2;
import krispy.modules.render.j.MinX;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.CurvePath;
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
public final class Mika
extends Name {
    private static final int SKIN = -9532;
    private static final int SKIN_SHADE = -1331558;
    private static final int SKIN_LINE = -5740966;
    private static final int HAIR = -681403;
    private static final int HAIR_DARK = -3647457;
    private static final int HAIR_TIP = -15750;
    private static final int HAIR_LINE = -6142180;
    private static final int EAR_TIP = -4697060;
    private static final int EAR_PINK = -22088;
    private static final int TUFT = -5162;
    private static final int HOODIE = -4200487;
    private static final int HOODIE_SHADE = -7092297;
    private static final int RIB = -5710645;
    private static final int CUFF_IN = -9461870;
    private static final int HOODIE_LINE = -10774650;
    private static final int LINING = -744532;
    private static final int SKIRT = -12892555;
    private static final int SKIRT_DARK = -14275250;
    private static final int SKIRT_LINE = -14999232;
    private static final int TIGHTS = -12965330;
    private static final int TIGHTS_SHEEN = -9808288;
    private static final int TIGHTS_LINE = -15068908;
    private static final int SHOE = -542005;
    private static final int SOLE = -264207;
    private static final int MINT = -5839921;
    private static final int FISH = -8398652;
    private static final int FISH_LINE = -12811148;
    private static final int SHOE_LINE = -6659470;
    private static final int GOLD = -867761;
    private static final int TAIL_TIP = -3618;
    private static final int LASH = -13887470;
    private static final int BROW = -4691398;
    private static final float HX = 0.0f;
    private static final float HY = 27.95f;
    private static final float HZ = -0.15f;
    private static final float RX = 2.3f;
    private static final float RY = 2.3f;
    private static final float RZ = 2.35f;
    private static final float DROP = 0.4f;
    private static final float HS = 1.12f;
    private static final float NY = 24.9f;
    private static final float NZ = -0.3f;
    private static final float PPU = 55.652176f;
    private static final float TOP = 29.0f;
    private static final int PLEATS = 16;
    private static float[][] FRINGE;
    private static float[][] CROWN;
    private static String[] b;

    public Mika() {
        super("mika", "Mika");
    }

    @Override
    protected void D(ScaleMustBetween scaleMustBetween) {
        scaleMustBetween.v(1.0f).H(-12967400, 0.12f).A(0.3f);
        Mika.A(scaleMustBetween);
        Mika.O(scaleMustBetween);
        Mika.Oe(scaleMustBetween);
        Mika.w(scaleMustBetween);
        Mika.N(scaleMustBetween);
        Mika.U(scaleMustBetween);
        Mika.E(scaleMustBetween);
    }

    private static Paint j(Paint paint) {
        return paint.B(0.0f, -0.4f, 0.0f).X(1.12f, 0.0f, 24.9f, -0.3f);
    }

    private static float M(float f) {
        return f * 1.12f;
    }

    private static float n(float f) {
        return 24.9f + (f - 0.4f - 24.9f) * 1.12f;
    }

    private static float W(float f) {
        return -0.3f + (f - -0.3f) * 1.12f;
    }

    private static float P(float f) {
        return 128.0f + f * 55.652176f;
    }

    private static float K(float f) {
        return (29.0f - f) * 55.652176f;
    }

    private static float p(float f, float f2, float f3) {
        float f4 = f / (2.72f + f3);
        float f5 = (f2 - 28.25f) / (2.8f + f3);
        return -0.28f + (2.85f + f3) * (float)Math.sqrt(Math.max(0.02f, 1.0f - f4 * f4 - f5 * f5));
    }

    private static float[] o(float f, float f2, float f3, float f4) {
        float f5 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
        float f6 = (f /= f5) / (2.72f + f4);
        float f7 = (f2 /= f5) / (2.8f + f4);
        float f8 = (f3 /= f5) / (2.85f + f4);
        float f9 = 1.0f / (float)Math.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
        return new float[]{f * f9, 28.25f + f2 * f9, -0.28f + f3 * f9};
    }

    private static Paint g(float[] fArray, float f) {
        float f2 = 0.15f;
        float f3 = 0.93f;
        float f4 = -0.35f;
        float[] fArray2 = new float[16];
        float[] fArray3 = new float[]{0.0f, 0.38f, 0.72f, 1.0f};
        float[] fArray4 = new float[]{0.2f, 0.85f * f, 0.8f * f, 0.3f};
        float[] fArray5 = new float[]{-0.12f, -0.07f, -0.07f, -0.14f};
        for (int i = 0; i < 4; ++i) {
            float[] fArray6 = Mika.o(f2 + (fArray[0] - f2) * fArray3[i], f3 + (fArray[1] - f3) * fArray3[i], f4 + (fArray[2] - f4) * fArray3[i], fArray5[i]);
            fArray2[i * 4] = fArray6[0];
            fArray2[i * 4 + 1] = fArray6[1];
            fArray2[i * 4 + 2] = fArray6[2];
            fArray2[i * 4 + 3] = fArray4[i];
        }
        return Paints.u(fArray2).d(3.2f, 0.0f, 28.25f, -0.28f);
    }

    private static float Y(float f, float f2, float f3) {
        float f4 = f / (2.3f + f3);
        float f5 = (f2 - 27.95f) / (2.3f + f3);
        return -0.15f + (2.35f + f3) * (float)Math.sqrt(Math.max(0.02f, 1.0f - f4 * f4 - f5 * f5));
    }

    private static void O(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.P(0.0f, 27.95f, -0.15f, 2.3f, 2.3f, 2.35f);
        Paint paint2 = Paints.P(0.0f, 26.72f, 0.35f, 1.93f, 1.3f, 1.7f);
        Paint paint3 = Paints.Q(0.0f, 26.2f, 0.45f, 1.2f, 0.0f, 25.25f, 0.98f, 0.3f);
        Paint paint4 = Paints.j(Paints.h(0.0f, 29.0f, -1.8f, 3.0f, 2.3f, 1.5f), Paints.h(0.0f, 30.3f, 0.5f, 3.0f, 1.3f, 3.0f));
        Paint paint5 = Paints.V(Paints.O(0.7f, paint, paint2, paint3), paint4).n(-9532);
        scaleMustBetween.T(RightArm.HEAD).X(0.0f, 24.9f, -0.3f).v(Mika.j(paint5)).Z(1.5f).i(1.0f).G(0.2f).W(-5740966, 0.1f).D(Mika.S());
        Fill sx2 = Fill.V(-9532, 23.7f, -1331558, 24.3f).K(1.0f).T(0.25f);
        scaleMustBetween.d("neck", RightArm.BODY).v(Paints.b(0.0f, 23.1f, -0.28f, 0.0f, 25.2f, -0.2f, 0.62f).l(sx2)).W(-5740966, 0.08f);
    }

    private static void Oe(ScaleMustBetween scaleMustBetween) {
        int paint3;
        Fill sx2 = Fill.s(Mika::YP);
        Paint paint = Paints.P(0.0f, 28.25f, -0.28f, 2.72f, 2.8f, 2.85f).T(Paints.E(0.0f, 27.4f, 1.2f, 0.0f, -0.6f, 1.0f)).T(Paints.I(26.4f));
        Paint[] paintArray = new Paint[CROWN.length];
        for (int i = 0; i < CROWN.length; ++i) {
            paintArray[i] = Mika.g(CROWN[i], i % 2 == 0 ? 1.0f : 0.9f);
        }
        Paint paint2 = Paints.O(0.3f, paint, Paints.j(paintArray));
        String[] stringArray = b;
        OutlineColorSet outlineColorSet = scaleMustBetween.d("hair", RightArm.HEAD).v(Mika.j(Paints.j(paint2, Mika.a(180.0f, 24.95f, 1.05f, 0.25f)).l(sx2))).Z(0.9f).E(0.95f).i(0.5f).G(0.3f).W(-6142180, 0.09f);
        float[][] fArrayArray = new float[][]{{-54.0f, 25.95f, 0.9f, 0.3f},new float[]{-75.0f, 25.45f, 1.0f, -0.3f},new float[]{-97.0f, 25.8f, 1.05f, 0.25f},new float[]{-119.0f, 25.3f, 1.05f, -0.2f},new float[]{-140.0f, 25.5f, 1.05f, 0.3f},new float[]{-161.0f, 25.1f, 1.0f, -0.3f}};
        ArrayList<Paint> arrayList = new ArrayList<Paint>();
        float[][] object3 = fArrayArray;
        int paintArray2 = object3.length;
        for (paint3 = 0; paint3 < paintArray2; ++paint3) {
            float[] fArray = object3[paint3];
            arrayList.add(Mika.a(fArray[0], fArray[1], fArray[2], fArray[3]));
        }
        arrayList.add(Mika.J(-84.0f, 26.25f));
        arrayList.add(Mika.J(-128.0f, 26.5f));
        stringArray = b;
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("hair_r", RightArm.HEAD).X(0.0f, Mika.n(29.8f), Mika.W(-0.4f)).v(Mika.j(Paints.j(arrayList.toArray(new Paint[0])).l(sx2))).Z(1.0f).E(0.85f).i(0.5f).G(0.35f).W(-6142180, 0.09f).K(FollowAmount.O().o(1.2f, 0.0f, 1.0f, 0.35f).F(2.5f, 0.0f, 2.0f, 2.0f).m(6.0f).V(0.2f).R(5.0f, 0.0f).e(60.0f, 8.0f).N(1.6f));
        scaleMustBetween.d("hair_l", RightArm.HEAD).F(outlineColorSet2);
        Paint[] paintArray3 = new Paint[FRINGE.length];
        for (paint3 = 0; paint3 < FRINGE.length; ++paint3) {
            paintArray3[paint3] = Mika.d(FRINGE[paint3]);
        }
        Paint paint4 = Paints.P(0.0f, 28.25f, -0.28f, 2.56f, 2.64f, 2.69f).T(Paints.I(29.3f));
        Paint paint5 = Paints.V(Paints.j(paintArray3), paint4);
        OutlineColorSet outlineColorSet3 = scaleMustBetween.d("fringe", RightArm.HEAD).v(Mika.j(paint5.l(Fill.V(-15750, 26.9f, -681403, 29.2f)))).Z(1.3f).E(0.5f).i(0.5f).G(0.25f).W(-6142180, 0.08f);
        Mika.L(outlineColorSet, outlineColorSet3);
        Mika.I(scaleMustBetween);
        FlatMode flatMode = Paints.u(-1.95f, 29.5f, 0.85f, 0.42f, -2.36f, 28.4f, 1.05f, 0.56f, -2.42f, 27.1f, 1.08f, 0.6f, -2.3f, 25.9f, 1.02f, 0.5f, -2.26f, 25.0f, 0.98f, 0.34f, -2.5f, 24.45f, 0.95f, 0.05f).F(2.3f, -0.55f, 0.0f, 0.83f);
        OutlineColorSet outlineColorSet4 = scaleMustBetween.d("lock_r", RightArm.HEAD).X(Mika.M(-1.95f), Mika.n(29.4f), Mika.W(0.85f)).v(Mika.j(Mika.nq(flatMode, -2.5f, 24.45f, 0.95f, 0.4f, 1.0f, 0.3f).l(sx2))).Z(0.8f).E(0.55f).i(0.5f).G(0.35f).W(-6142180, 0.09f).K(FollowAmount.O().m(10.0f).V(0.35f));
        scaleMustBetween.d("lock_l", RightArm.HEAD).F(outlineColorSet4);
        FlatMode flatMode2 = Paints.u(0.05f, 30.8f, 0.1f, 0.24f, 0.03f, 31.45f, 0.2f, 0.26f, 0.3f, 32.05f, 0.32f, 0.22f, 0.8f, 32.38f, 0.42f, 0.17f, 1.34f, 32.35f, 0.5f, 0.11f, 1.72f, 32.02f, 0.55f, 0.05f).F(1.6f, 0.0f, 0.0f, 1.0f);
        scaleMustBetween.d("ahoge", RightArm.HEAD).X(Mika.M(0.05f), Mika.n(30.85f), Mika.W(0.1f)).v(Mika.j(flatMode2.l(Fill.V(-681403, 31.2f, -15750, 32.1f)))).E(0.5f).Z(0.9f).i(0.5f).G(0.3f).W(-6142180, 0.08f).K(FollowAmount.O().o(4.0f, 0.0f, 6.0f, 0.5f).F(8.0f, 0.0f, 8.0f, 2.0f).m(6.0f).V(0.3f).e(70.0f, 5.0f).N(1.2f));
    }

    private static int YP(float f, float f2, float f3) {
        int n = Colors.S(-15750, -681403, Mika.k(25.0f, 27.6f, f2));
        float f4 = (float)Math.sqrt(f * f + (f3 + 0.25f) * (f3 + 0.25f));
        float f5 = (1.0f - Mika.k(1.9f, 2.55f, f4)) * (1.0f - Mika.k(26.4f, 27.6f, f2));
        return Colors.S(n, -3647457, f5 * 0.75f);
    }

    private static Paint d(float[] fArray) {
        float f = fArray[0] < 0.7f ? 0.52f : (fArray[9] > 0.0f ? 0.4f : 0.28f);
        FlatMode flatMode = Paints.X(fArray[0], 0.05f, fArray[1], fArray[2], Mika.p(fArray[1], fArray[2], -0.3f), fArray[3], fArray[4], Mika.p(fArray[3], fArray[4], 0.1f), fArray[5], fArray[6], Mika.Y(fArray[5], fArray[6], f), fArray[7], fArray[8], Mika.Y(fArray[7], fArray[8], 0.12f)).d(2.8f, 0.0f, 27.95f, -0.15f);
        float f2 = fArray[5] - fArray[7];
        float f3 = fArray[6] - fArray[8];
        float f4 = (float)Math.sqrt(f2 * f2 + f3 * f3);
        float f5 = 0.9f * (1.0f + fArray[9]);
        float f6 = 0.9f * (1.0f - fArray[9]);
        float f7 = 0.34f;
        MinX minX = MinX.c(fArray[7], fArray[8], fArray[7] + (f2 /= f4) * f5 - (f3 /= f4) * f7, fArray[8] + f3 * f5 + f2 * f7, fArray[7] + f2 * 8.0f - f3 * 5.0f, fArray[8] + f3 * 8.0f + f2 * 5.0f, fArray[7] + f2 * 8.0f + f3 * 5.0f, fArray[8] + f3 * 8.0f - f2 * 5.0f, fArray[7] + f2 * f6 + f3 * f7, fArray[8] + f3 * f6 - f2 * f7);
        return flatMode.T(Paints.D(minX, 6.0f, 0.0f));
    }

    private static void I(ScaleMustBetween scaleMustBetween) {
        MinX minX = MinX.n(0.08f, MinX.f(-0.1f, 0.0f, 0.5f, 0.32f), MinX.c(0.3f, 0.0f, 0.86f, 0.36f, 0.66f, 0.0f, 0.86f, -0.36f));
        Paint paint = Paints.D(minX, 0.15f, 0.11f).S(1.3f).l(Fill.S(-3869978, 0.0f, 0.35f, 0.0f, -8398652, 0.0f, -0.35f, 0.0f));
        float f = 1.62f;
        float f2 = 28.7f;
        float f3 = 0.75f;
        float f4 = Mika.Y(f, f2, f3);
        float f5 = 2.3f + f3;
        float f6 = 2.3f + f3;
        float f7 = 2.35f + f3;
        float f8 = f / (f5 * f5);
        float f9 = (f2 - 27.95f) / (f6 * f6);
        float f10 = (f4 - -0.15f) / (f7 * f7);
        float f11 = (float)Math.sqrt(f8 * f8 + f9 * f9 + f10 * f10);
        float f12 = (float)Math.toDegrees(Math.atan2(f8, f10));
        float f13 = (float)(-Math.toDegrees(Math.asin(f9 / f11)));
        Paint paint2 = paint.J(0.0f, 0.0f, 35.0f).J(f13, f12, 0.0f).B(f, f2, f4);
        Vec3 vn = new Vec3(-0.5f, 0.08f, 0.2f).rotate(0.0f, 0.0f, 35.0f).rotate(f13, f12, 0.0f).add(f, f2, f4);
        Vec3 vn2 = new Vec3(0.0f, 0.0f, 1.0f).rotate(0.0f, 0.0f, 35.0f).rotate(f13, f12, 0.0f);
        Height2 height2 = new Height2(32, 32);
        height2.H(MinX.R(16.0f, 16.0f, 7.0f), -14796236);
        height2.H(MinX.R(13.5f, 13.5f, 2.2f), -855638017);
        DecalSizeMust decalSizeMust = DecalSizeMust.p(height2, Mika.M(vn.x()), Mika.n(vn.y()), Mika.W(vn.z()), vn2.x(), vn2.y(), vn2.z(), 0.0f, 1.0f, 0.0f, 0.33600003f, 0.33600003f).O(0.25f, 0.25f);
        scaleMustBetween.d("clip", RightArm.HEAD).v(Mika.j(paint2)).E(0.4f).Z(0.5f).i(0.4f).W(-12811148, 0.1f).D(decalSizeMust);
    }

    private static void L(OutlineColorSet outlineColorSet, OutlineColorSet outlineColorSet2) {
        float[][] fArrayArray;
        Height2 height2 = new Height2(96, 24);
        height2.a(MinX.K(MinX.D(3.0f, 12.0f, 1.0f, 48.0f, 12.0f, 17.0f), MinX.D(48.0f, 12.0f, 17.0f, 93.0f, 12.0f, 1.0f)), -419442022, 1.5f);
        for (float[] fArray : fArrayArray = new float[][]{{-52.0f, 0.72f, 0.12f, 6.0f},new float[]{-24.0f, 0.9f, -0.06f, -4.0f},new float[]{4.0f, 0.66f, 0.08f, 5.0f},new float[]{27.0f, 0.82f, -0.08f, -6.0f},new float[]{57.0f, 0.7f, 0.1f, 3.0f}}) {
            double d = Math.toRadians(fArray[0]);
            float f = (float)Math.sin(d);
            float f2 = (float)Math.cos(d);
            float[] fArray2 = Mika.o(f, 0.36f + 0.3f * (1.0f - f2) + fArray[2], f2, 0.28f);
            float f3 = fArray2[0];
            float f4 = fArray2[1] - 28.25f;
            float f5 = fArray2[2] + 0.28f;
            Vec3 vn = new Vec3(0.0f, 1.0f, 0.0f).rotate(0.0f, 0.0f, fArray[3]);
            DecalSizeMust decalSizeMust = DecalSizeMust.p(height2, Mika.M(fArray2[0]), Mika.n(fArray2[1]), Mika.W(fArray2[2]), f3, f4 * 0.6f, f5, vn.x(), vn.y(), vn.z(), fArray[1] * 1.12f, 0.2464f).O(0.896f, 0.896f).u(80.0f).V(0.8f).B(0.0f);
            outlineColorSet.D(decalSizeMust);
            outlineColorSet2.D(decalSizeMust);
        }
    }

    private static Paint nq(FlatMode flatMode, float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = -0.25f;
        float f8 = (float)Math.toDegrees(Math.atan2(f, f3 - f7));
        float f9 = f5 * (1.0f + f6);
        float f10 = f5 * (1.0f - f6);
        MinX minX = MinX.c(-5.0f, f2 + 8.0f, 5.0f, f2 + 8.0f, f4, f2 + f9, 0.0f, f2, -f4, f2 + f10);
        return flatMode.T(Paints.D(minX, 5.0f, 0.0f).L(0.0f, f8, 0.0f, 0.0f, 0.0f, f7));
    }

    private static Paint a(float f, float f2, float f3, float f4) {
        double d = Math.toRadians(f);
        float f5 = (float)Math.sin(d);
        float f6 = (float)Math.cos(d);
        float f7 = Math.max(0.0f, Math.min(1.0f, (Math.abs(f) - 100.0f) / 70.0f));
        float[] fArray = new float[]{30.1f, 29.1f, 27.9f, 26.9f, (26.9f + f2) * 0.5f - 0.1f, f2};
        float[] fArray2 = new float[]{2.04f, 2.59f, 2.7f, 2.52f, 2.42f, 2.32f};
        float[] fArray3 = new float[]{2.14f, 2.72f, 2.83f, 2.62f, 2.48f, 2.35f};
        float[] fArray4 = new float[]{-0.34f, -0.06f, 0.04f, 0.04f, 0.02f, -0.06f - 0.24f * f7};
        float[] fArray5 = new float[]{0.7f, 1.05f, 1.05f, 0.95f, 0.64f, 0.06f};
        float[] fArray6 = new float[24];
        for (int i = 0; i < 6; ++i) {
            fArray6[i * 4] = f5 * (fArray2[i] + fArray4[i]);
            fArray6[i * 4 + 1] = fArray[i];
            fArray6[i * 4 + 2] = -0.28f + f6 * (fArray3[i] + fArray4[i]);
            fArray6[i * 4 + 3] = fArray5[i] * (i == 5 ? 1.0f : f3);
        }
        return Mika.nq(Paints.u(fArray6).d(2.1f, 0.0f, 27.95f, -0.15f), fArray6[20], f2, fArray6[22], 0.62f, 1.25f, f4);
    }

    private static Paint J(float f, float f2) {
        double d = Math.toRadians(f);
        float f3 = (float)Math.sin(d);
        float f4 = (float)Math.cos(d);
        float[] fArray = new float[]{2.2f, 2.8f, 2.98f, 3.0f};
        float[] fArray2 = new float[]{29.4f, 28.2f, 27.2f, f2};
        float[] fArray3 = new float[]{0.55f, 0.75f, 0.55f, 0.08f};
        float[] fArray4 = new float[16];
        for (int i = 0; i < 4; ++i) {
            fArray4[i * 4] = f3 * fArray[i];
            fArray4[i * 4 + 1] = fArray2[i];
            fArray4[i * 4 + 2] = -0.25f + f4 * fArray[i] * 1.05f;
            fArray4[i * 4 + 3] = fArray3[i];
        }
        return Mika.nq(Paints.u(fArray4).d(2.2f, 0.0f, 27.95f, -0.15f), fArray4[12], f2, fArray4[14], 0.6f, 1.15f, 0.2f);
    }

    private static void w(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.D(MinX.c(-1.1f, 0.0f, 1.1f, 0.0f, 0.08f, 2.55f), 0.64f, 0.32f);
        Paint paint2 = Paints.D(MinX.c(0.6f, -0.3f, -0.62f, -0.3f, -0.15f, 2.7f, 0.2f, 2.7f), 1.3f, 0.2f).J(0.0f, 90.0f, 0.0f);
        Paint paint3 = Paints.T(paint, paint2).l(Fill.V(-681403, 1.45f, -4697060, 2.25f));
        Paint paint4 = Paints.D(MinX.c(-0.66f, 0.3f, 0.68f, 0.3f, 0.07f, 1.95f), 0.5f, 0.14f).B(0.0f, 0.0f, 0.62f).l(Fill.Z(-22088).K(0.7f));
        Paint paint5 = Paints.j(Paints.X(0.14f, 0.05f, -0.34f, 0.28f, 0.25f, -0.46f, 0.6f, 0.44f, -0.38f, 0.9f, 0.5f), Paints.X(0.14f, 0.05f, 0.3f, 0.28f, 0.25f, 0.46f, 0.58f, 0.44f, 0.56f, 0.86f, 0.48f)).l(Fill.Z(-5162).K(0.7f));
        Paint paint6 = Paints.j(Paints.N(0.1f, paint3, paint4), paint5).S(1.18f).J(-6.0f, -18.0f, 24.0f).B(-1.6f, 29.75f, -0.15f);
        OutlineColorSet outlineColorSet = scaleMustBetween.d("ear_r", RightArm.HEAD).X(Mika.M(-1.6f), Mika.n(29.9f), Mika.W(-0.15f)).v(Mika.j(paint6)).E(0.58f).Z(0.9f).i(0.4f).W(-6142180, 0.09f).K(Mika.q(0.0f, -1.0f));
        scaleMustBetween.d("ear_l", RightArm.HEAD).F(outlineColorSet).K(Mika.q(140.0f, 1.0f));
    }

    private static FollowAmount q(float f, float f2) {
        return FollowAmount.S().o(2.5f, 0.0f, 5.0f * f2, 0.55f).c(f).F(3.0f, 0.0f, 3.0f * f2, 2.0f).e(90.0f, 7.0f);
    }

    private static void A(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.j(Paints.Q(0.0f, 22.6f, -0.2f, 1.02f, -1.95f, 22.2f, -0.2f, 0.9f), Paints.Q(0.0f, 22.6f, -0.2f, 1.02f, 1.95f, 22.2f, -0.2f, 0.9f));
        Paint paint2 = Paints.P(0.0f, 20.5f, -0.1f, 2.3f, 2.4f, 1.72f);
        Paint paint3 = Paints.P(0.0f, 17.8f, -0.02f, 2.25f, 2.9f, 1.7f);
        Paint paint4 = Paints.P(0.0f, 15.25f, -0.05f, 2.45f, 1.25f, 1.86f);
        Paint paint5 = Paints.O(1.0f, paint, paint2, paint3, paint4).l(Fill.s(Mika::m));
        Paint paint6 = Paints.T(Paints.P(0.0f, 16.3f, -0.02f, 2.6f, 2.9f, 2.02f), Paints.D(MinX.c(-1.6f, 17.3f, 1.6f, 17.3f, 2.15f, 14.75f, -2.15f, 14.75f), 2.0f, 0.0f).B(0.0f, 0.0f, 2.0f)).n(-4200487);
        Paint paint7 = Paints.D(MinX.f(0.0f, 0.0f, 2.42f, 1.8f), 0.4f, 0.3f).J(90.0f, 0.0f, 0.0f).B(0.0f, 14.2f, -0.05f).n(-5710645);
        scaleMustBetween.T(RightArm.BODY).X(0.0f, 23.4f, -0.1f).v(Paints.j(Paints.O(0.25f, paint5, paint6), paint7)).E(1.15f).Z(1.0f).W(-10774650, 0.12f).G(0.3f).i(0.2f).D(Mika.X()).D(Mika.T()).D(Mika.t());
        scaleMustBetween.d("collar", RightArm.BODY).v(Mika.F().l(Fill.s(Mika::f))).E(0.7f).Z(0.8f).G(0.3f).i(0.2f).W(-10774650, 0.1f);
        Paint paint8 = Paints.O(0.8f, Paints.P(0.0f, 21.7f, -1.85f, 2.2f, 2.2f, 0.85f), Paints.Q(0.0f, 20.6f, -2.3f, 0.8f, 0.0f, 19.1f, -2.2f, 0.28f));
        Paint paint9 = Paints.P(0.0f, 0.0f, 0.0f, 1.55f, 0.35f, 0.85f).J(-26.6f, 0.0f, 0.0f).B(0.0f, 22.95f, -1.95f);
        Paint paint10 = Paints.N(0.15f, paint8.T(Paints.E(0.0f, 22.7f, -2.2f, 0.0f, 1.0f, -0.5f)), paint9).l(Fill.s(Mika::c));
        scaleMustBetween.d("hood", RightArm.BODY).v(paint10).E(0.85f).Z(0.6f).G(0.3f).i(0.2f).W(-10774650, 0.12f);
        scaleMustBetween.d("skirt", RightArm.BODY).X(0.0f, 14.6f, 0.0f).v(Mika.S6()).E(0.9f).Z(0.8f).G(0.35f).W(-14999232, 0.12f).D(Mika.H()).K(FollowAmount.S().F(0.0f, 8.0f, 0.0f, 1.0f).f(-90.0f).m(2.0f).e(80.0f, 10.0f));
        Paint paint11 = Paints.u(-0.32f, 23.5f, 1.45f, 0.13f, -0.38f, 22.6f, 1.75f, 0.13f, -0.44f, 21.3f, 1.95f, 0.13f, -0.48f, 20.1f, 2.0f, 0.12f).n(-264984);
        Paint paint12 = Paints.e(-0.48f, 19.6f, 2.05f, 0.45f).l(Fill.X(-3920, -0.62f, 19.8f, 2.35f, 0.6f, -867761));
        OutlineColorSet outlineColorSet = scaleMustBetween.d("cord_r", RightArm.BODY).X(-0.32f, 23.5f, 1.45f).v(Paints.j(paint11, paint12)).E(0.5f).Z(0.5f).W(-10774650, 0.08f).D(Mika.R(-0.48f)).K(FollowAmount.S().W(-3.0f, 0.0f, 0.0f).o(1.5f, 0.0f, 2.0f, 0.5f).F(5.0f, 0.0f, 6.0f, 2.0f).m(-4.0f).V(0.9f).e(60.0f, 6.0f).N(0.8f));
        scaleMustBetween.d("cord_l", RightArm.BODY).F(outlineColorSet);
    }

    private static Paint F() {
        return Paints.u(0.02f, 23.64f, 1.44f, 0.36f, -0.5f, 23.84f, 1.3f, 0.41f, -1.12f, 24.08f, 0.8f, 0.43f, -1.42f, 24.2f, -0.18f, 0.43f, -1.1f, 24.3f, -1.14f, 0.43f, 0.1f, 24.34f, -1.68f, 0.43f).d(1.25f, 0.0f, 24.1f, -0.25f).s();
    }

    private static int m(float f, float f2, float f3) {
        float f4 = (float)Math.sqrt(f * f + (f3 + 0.2f) * (f3 + 0.2f));
        float f5 = Mika.k(22.4f, 23.3f, f2) * (1.0f - Mika.k(1.7f, 2.3f, f4)) * 0.6f;
        float f6 = (1.0f - Mika.k(14.6f, 15.3f, f2)) * 0.55f;
        return Colors.S(-4200487, -7092297, Math.max(f5, f6));
    }

    private static int f(float f, float f2, float f3) {
        float f4 = (float)Math.sqrt(f * f + (f3 + 0.2f) * (f3 + 0.2f));
        float f5 = Mika.k(0.28f, 0.36f, f2 - 24.0f + 0.22f * f3);
        return Colors.S(-4200487, -744532, Math.max(f5, 1.0f - Mika.k(1.12f, 1.38f, f4)));
    }

    private static int c(float f, float f2, float f3) {
        float f4 = f / 2.2f;
        float f5 = (f2 - 21.7f) / 2.2f;
        float f6 = (f3 + 1.85f) / 0.85f;
        float f7 = (f2 - 22.7f - 0.5f * (f3 + 2.2f)) * 0.894f;
        if (!(f7 > -0.5f)) return -4200487;
        if (!(f4 * f4 + f5 * f5 + f6 * f6 < 0.8f)) return -4200487;
        return -744532;
    }

    private static Paint S6() {
        return Paints.A(Mika::v, -3.3f, 11.8f, -2.8f, 3.3f, 14.4f, 2.8f).l(Fill.s(Mika::h));
    }

    private static float Pl(float f) {
        float f2 = Math.max(0.0f, Math.min(1.0f, (14.0f - f) / 2.1f));
        return f2 * (2.0f - f2);
    }

    private static float i(float f, float f2, float f3) {
        float f4 = 2.2f + 0.75f * f3;
        float f5 = 1.66f + 0.84f * f3;
        double d = Math.atan2(f / f4, f2 / f5) * 16.0 / (Math.PI * 2);
        d -= Math.floor(d);
        return (float)Math.abs(2.0 * d - 1.0);
    }

    private static float v(float f, float f2, float f3) {
        float f4 = Mika.Pl(f2);
        float f5 = 2.2f + 0.75f * f4;
        float f6 = 1.66f + 0.84f * f4;
        float f7 = f / f5;
        float f8 = f3 / f6;
        float f9 = (float)Math.sqrt(f7 * f7 + f8 * f8);
        float f10 = (f9 - 1.0f) * Math.min(f5, f6) * 0.72f - 0.2f * f4 * (Mika.i(f, f3, f4) - 0.5f);
        return Math.max(f10, Math.max(f2 - 14.3f, 11.9f - f2));
    }

    private static int h(float f, float f2, float f3) {
        float f4 = Mika.Pl(f2);
        return Colors.S(-14275250, -12892555, 0.45f + 0.55f * (1.0f - f4 + f4 * Mika.i(f, f3, f4)));
    }

    private static DecalSizeMust H() {
        Height2 height2 = new Height2(512, 24);
        height2.H(MinX.J(256.0f, 12.0f, 256.0f, 7.0f, 0.0f), -5839921);
        return DecalSizeMust.f(height2, 0.0f, 12.35f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 360.0f, 0.16f).H(2.2f, 3.2f);
    }

    private static void N(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.e(-2.72f, 21.95f, -0.15f, 0.95f);
        Paint paint2 = Paints.Q(-2.85f, 21.6f, -0.15f, 0.9f, -3.35f, 18.4f, -0.2f, 0.88f);
        Paint paint3 = Paints.e(-3.38f, 18.3f, -0.18f, 0.9f);
        Paint paint4 = Paints.Q(-3.38f, 18.2f, -0.18f, 0.9f, -3.72f, 15.0f, 0.45f, 1.12f);
        Paint paint5 = Paints.O(0.4f, paint, paint2, paint3, paint4).l(Fill.s(Mika::s));
        Paint paint6 = Paints.Z(-3.74f, 15.05f, 0.47f, -3.8f, 13.4f, 0.69f, 0.9f, 0.28f).l(Fill.s(Mika::Q));
        Paint paint7 = Paints.O(0.15f, paint5, paint6);
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_ARM).X(-2.72f, 21.95f, -0.15f).Y(-3.8f, 12.9f, 0.9f).v(paint7).Z(0.9f).E(1.05f).W(-10774650, 0.12f).G(0.3f).i(0.2f).q(0.65f, 40.0f).g(-3.38f, 18.3f, -0.18f, 0.7f).D(Mika.b());
        scaleMustBetween.T(RightArm.LEFT_ARM).F(outlineColorSet);
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("hand_r", RightArm.RIGHT_ARM).v(Mika.r()).E(0.4f).Z(2.6f).i(1.0f).G(0.25f).W(-5740966, 0.08f);
        scaleMustBetween.d("hand_l", RightArm.LEFT_ARM).F(outlineColorSet2);
    }

    private static int s(float f, float f2, float f3) {
        float f4 = Math.max(0.0f, Math.min(1.0f, (21.9f - f2) / 6.9f));
        float f5 = Mika.k(0.25f, 0.85f, f + 2.8f + 0.94f * f4) * 0.5f;
        float f6 = (1.0f - Mika.k(0.2f, 0.55f, Math.abs(f2 - 18.25f))) * Mika.k(0.2f, 0.7f, f3) * 0.45f;
        return Colors.S(-4200487, -7092297, Math.max(f5, f6));
    }

    private static int Q(float f, float f2, float f3) {
        float f4 = -0.06f;
        float f5 = -1.65f;
        float f6 = 0.22f;
        float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        float f8 = f + 3.8f;
        float f9 = f2 - 13.4f;
        float f10 = f3 - 0.69f;
        float f11 = -(f8 * f4 + f9 * f5 + f10 * f6) / f7;
        float f12 = f8 + f11 * f4 / f7;
        float f13 = f9 + f11 * f5 / f7;
        float f14 = f10 + f11 * f6 / f7;
        float f15 = (float)Math.sqrt(f12 * f12 + f13 * f13 + f14 * f14);
        return Colors.S(-5710645, -9461870, (1.0f - Mika.k(0.04f, 0.12f, f11)) * (1.0f - Mika.k(0.55f, 0.68f, f15)));
    }

    private static Paint r() {
        float[][] fArrayArray = new float[][]{{-3.47f, 0.86f, 13.06f},new float[]{-3.79f, 0.95f, 12.97f},new float[]{-4.1f, 0.86f, 13.04f}};
        Paint[] paintArray = new Paint[fArrayArray.length];
        for (int i = 0; i < fArrayArray.length; ++i) {
            paintArray[i] = Paints.b(fArrayArray[i][0], 13.5f, fArrayArray[i][1] - 0.12f, fArrayArray[i][0], fArrayArray[i][2], fArrayArray[i][1], 0.16f);
        }
        Paint paint = Paints.b(-3.36f, 13.48f, 0.64f, -3.3f, 13.2f, 0.76f, 0.15f);
        return Paints.j(Paints.j(paintArray), paint).l(Fill.Z(-9532));
    }

    private static void U(ScaleMustBetween scaleMustBetween) {
        Paint paint = Paints.e(-1.12f, 13.2f, -0.05f, 1.0f);
        Paint paint2 = Paints.Q(-1.18f, 12.8f, 0.0f, 1.13f, -1.1f, 7.9f, 0.1f, 0.88f);
        Paint paint3 = Paints.e(-1.08f, 7.45f, 0.12f, 0.82f);
        Paint paint4 = Paints.e(-1.07f, 7.5f, 0.48f, 0.5f);
        FlatMode flatMode = Paints.u(-1.08f, 7.2f, 0.1f, 0.84f, -1.1f, 5.6f, -0.15f, 0.93f, -1.13f, 3.6f, -0.02f, 0.64f, -1.15f, 2.2f, 0.0f, 0.52f);
        Paint paint5 = Paints.O(0.45f, paint, paint2, paint3, paint4, flatMode).l(Fill.s(Mika::l));
        OutlineColorSet outlineColorSet = scaleMustBetween.T(RightArm.RIGHT_LEG).X(-1.2f, 13.7f, 0.0f).v(paint5).Z(0.85f).E(1.1f).W(-15068908, 0.12f).G(0.35f).q(0.55f, 30.0f).g(-1.08f, 7.45f, 0.12f, 0.8f);
        scaleMustBetween.T(RightArm.LEFT_LEG).F(outlineColorSet);
        OutlineColorSet outlineColorSet2 = scaleMustBetween.d("shoe_r", RightArm.RIGHT_LEG).v(Mika.V().L(0.0f, -7.0f, 0.0f, -1.2f, 0.0f, 0.2f)).E(0.75f).Z(1.0f).W(-6659470, 0.12f).D(Mika.e());
        scaleMustBetween.d("shoe_l", RightArm.LEFT_LEG).F(outlineColorSet2);
    }

    private static int l(float f, float f2, float f3) {
        double d = Math.atan2(-(f + 1.1f), f3 - 0.02f) - 0.35;
        float f4 = Mika.k(0.6f, 0.95f, (float)Math.cos(d)) * Mika.k(2.4f, 4.5f, f2) * 0.5f;
        float f5 = (float)Math.sqrt((f2 - 7.5f) * (f2 - 7.5f) + (f + 1.07f) * (f + 1.07f) * 1.4f);
        float f6 = (1.0f - Mika.k(0.3f, 0.8f, f5)) * Mika.k(0.2f, 0.7f, f3) * 0.55f;
        return Colors.S(-12965330, -9808288, Math.max(f4, f6));
    }

    private static Paint V() {
        Paint paint = Paints.O(0.25f, Paints.k(-1.2f, 0.3f, 0.5f, 0.9f, 0.3f, 1.84f, 0.26f), Paints.P(-1.2f, 0.36f, 2.05f, 0.82f, 0.34f, 0.5f)).T(Paints.I(0.0f)).l(Fill.Z(-264207).n(-1011800, 0.0f, 0.46f, 0.0f, 0.0f, 1.0f, 0.0f, 0.07f, 0.05f));
        Paint paint2 = Paints.P(-1.2f, 0.9f, 1.15f, 0.74f, 0.55f, 1.12f);
        Paint paint3 = Paints.P(-1.2f, 1.28f, -0.48f, 0.75f, 0.95f, 0.84f);
        Paint paint4 = Paints.O(0.45f, paint2, paint3).n(-542005);
        Paint paint5 = Paints.P(-1.2f, 0.72f, 1.86f, 0.68f, 0.36f, 0.5f).n(-264207);
        Paint paint6 = Paints.p(-1.2f, 2.1f, -0.4f, 0.6f, 0.26f).n(-5839921);
        Paint paint7 = Paints.k(-1.2f, 1.75f, 0.35f, 0.42f, 0.42f, 0.3f, 0.18f).L(-25.0f, 0.0f, 0.0f, -1.2f, 1.75f, 0.35f).n(-207907);
        Paint paint8 = Paints.b(-1.2f, 1.8f, -1.2f, -1.2f, 2.45f, -1.02f, 0.17f).n(-5839921);
        return Paints.j(paint, Paints.O(0.12f, paint4, paint5), paint6, paint7, paint8);
    }

    private static void E(ScaleMustBetween scaleMustBetween) {
        float[] fArray = new float[]{0.0f, 13.95f, -1.45f, 0.58f, 0.15f, 13.35f, -2.7f, 0.76f, 0.6f, 13.2f, -4.1f, 0.92f, 1.6f, 14.0f, -5.15f, 1.06f, 2.6f, 15.9f, -5.5f, 1.15f, 3.2f, 18.1f, -5.15f, 1.15f, 3.35f, 19.9f, -4.35f, 1.04f, 3.0f, 21.0f, -3.45f, 0.72f, 2.55f, 21.45f, -2.85f, 0.26f};
        CurvePath mw = new CurvePath(fArray);
        Paint paint = Paints.j(Paints.X(0.24f, 0.04f, 2.68f, 21.32f, -3.02f, 2.36f, 21.62f, -2.68f, 1.96f, 21.62f, -2.62f), Paints.X(0.24f, 0.04f, 2.68f, 21.32f, -3.02f, 2.46f, 21.6f, -2.62f, 2.42f, 21.62f, -2.2f), Paints.X(0.24f, 0.04f, 2.68f, 21.32f, -3.02f, 2.44f, 21.7f, -2.72f, 2.4f, 22.12f, -2.62f));
        OutlineColorSet outlineColorSet = scaleMustBetween.d("tail", RightArm.BODY).X(0.0f, 13.95f, -1.45f).v(Paints.j(Paints.u(fArray), paint).l(Fill.s(mw::A))).Z(1.0f).E(1.1f).i(0.3f).W(-6142180, 0.1f).K(FollowAmount.v().o(3.0f, 14.0f, 4.0f, 0.4f).F(4.0f, 12.0f, 3.0f, 1.0f).e(30.0f, 4.0f).N(1.4f));
        Height2 height2 = new Height2(128, 96);
        height2.a(MinX.K(MinX.B(10.0f, 80.0f, 64.0f, 26.0f, 24.0f), MinX.B(64.0f, 26.0f, 118.0f, 80.0f, 24.0f)), -1999082968, 6.0f);
        for (float f : new float[]{0.3f, 0.43f, 0.56f}) {
            outlineColorSet.D(mw.W(height2, f));
        }
    }

    public static float k(float f, float f2, float f3) {
        float f4 = Math.max(0.0f, Math.min(1.0f, (f3 - f) / (f2 - f)));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    private static DecalSizeMust S() {
        int n;
        Height2 height2 = new Height2(256, 200);
        float f = 13.356522f;
        MinX[] minXArray = new MinX[FRINGE.length];
        for (n = 0; n < FRINGE.length; ++n) {
            float[] fArray = FRINGE[n];
            float f2 = fArray[7] + (fArray[5] - fArray[7]) * 0.12f;
            float f3 = fArray[8] + (fArray[6] - fArray[8]) * 0.12f;
            minXArray[n] = MinX.i(fArray[0] * 1.7f * 55.652176f, 9.0f, Mika.P(fArray[3]), Mika.K(fArray[4]) + f, Mika.P(fArray[5]), Mika.K(fArray[6]) + f, Mika.P(f2), Mika.K(f3) + f);
        }
        height2.a(MinX.K(minXArray), -1713793398, 3.0f);
        for (n = -1; n <= 1; n += 2) {
            Mika.Z(height2, 128.0f + (float)n * 53.0f, 114.0f, n);
        }
        height2.H(MinX.h(125.5f, 146.5f, 128.5f, 150.5f, 131.5f, 149.0f, 2.2f, 1.4f), -1713795968);
        height2.H(MinX.i(3.0f, 3.0f, 117.0f, 177.0f, 122.5f, 182.5f, 128.0f, 178.5f, 133.5f, 182.5f, 139.0f, 177.0f), -7455954);
        return DecalSizeMust.Z(height2, 0.0f, Mika.n(27.203125f), Mika.W(2.1f), 5.152f, 4.0249996f).O(1.4f, 1.4f).u(72.0f).V(1.0f).B(0.3f);
    }

    private static void Z(Height2 height2, float f, float f2, int n) {
        MinX minX = MinX.f(f, f2 + 10.0f, 31.0f, 40.0f).s((float)n * 12.0f, f, f2 + 10.0f);
        MinX minX2 = MinX.f(f, f2 + 2.0f, 26.0f, 31.0f).m(minX);
        height2.h(minX2, GradientNeedsLeast.linear(f, f2 - 28.0f, f, f2 + 4.0f, -2571046, -776));
        MinX minX3 = MinX.f(f + (float)n, f2 + 5.0f, 21.0f, 27.0f);
        height2.h(minX3.m(minX2), GradientNeedsLeast.linear(f, f2 - 22.0f, f, f2 + 32.0f, -11920890, -5748206, -1535446, -11414));
        height2.a(MinX.f(f + (float)n, f2 + 6.0f, 9.0f, 21.0f).m(minX2), -1711287446, 4.0f);
        height2.H(minX3.l(2.5f).m(minX2), -1338371580);
        float f3 = f + (float)n;
        float f4 = f2 + 6.0f;
        height2.H(MinX.R(f3 - 42.2f, f4, 46.7f).m(MinX.R(f3 + 42.2f, f4, 46.7f)), -14414846);
        height2.H(MinX.f(f - 8.0f, f2 - 8.0f, 7.5f, 9.0f).s(-20.0f, f - 8.0f, f2 - 8.0f), -1);
        height2.H(MinX.R(f + 9.0f, f2 + 17.0f, 3.5f), -419430401);
        height2.H(MinX.h(f - (float)n * 28.0f, f2 - 8.0f, f - (float)n * 2.0f, f2 - 42.0f, f + (float)n * 30.0f, f2 - 24.0f, 4.0f, 9.5f), -13887470);
        height2.H(MinX.D(f + (float)n * 24.0f, f2 - 24.0f, 7.0f, f + (float)n * 40.0f, f2 - 36.0f, 1.5f), -13887470);
        height2.H(MinX.h(f + (float)n * 8.0f, f2 + 34.0f, f + (float)n * 21.0f, f2 + 31.0f, f + (float)n * 26.0f, f2 + 17.0f, 1.2f, 3.0f), -866506210);
        height2.H(MinX.h(f - (float)n * 17.0f, f2 - 38.0f, f + (float)n * 2.0f, f2 - 48.0f, f + (float)n * 24.0f, f2 - 38.0f, 1.5f, 2.2f), 1721786442);
        height2.H(MinX.h(f - (float)n * 16.0f, f2 - 50.0f, f + (float)n * 2.0f, f2 - 58.0f, f + (float)n * 22.0f, f2 - 53.0f, 3.0f, 2.0f), -4691398);
        float f5 = f + (float)n * 10.0f;
        float f6 = f2 + 42.0f;
        height2.a(MinX.f(f5, f6, 20.0f, 9.0f), 1627357068, 9.0f);
        for (int i = 0; i < 3; ++i) {
            height2.H(MinX.B(f5 - 8.0f + (float)i * 7.0f, f6 - 4.0f, f5 - 12.0f + (float)i * 7.0f, f6 + 4.0f, 1.6f), 1894277230);
        }
    }

    private static DecalSizeMust X() {
        int n;
        Height2 height2 = new Height2(240, 144);
        int n2 = -1722777742;
        for (n = 0; n < 18; ++n) {
            height2.H(MinX.J(43.5f + (float)n * 9.0f, 16.5f, 2.6f, 0.75f, 0.7f), n2);
        }
        for (n = 0; n < 23; ++n) {
            height2.H(MinX.J(21.0f + (float)n * 9.0f, 129.0f, 2.6f, 0.75f, 0.7f), n2);
        }
        for (n = -1; n <= 1; n += 2) {
            float f = 120.0f + (float)n * 78.0f;
            float f2 = 120.0f + (float)n * 102.75f;
            height2.H(MinX.D(f, 13.5f, 6.0f, f2, 132.0f, 3.75f), -1872719998);
            height2.H(MinX.D(f + (float)n * 2.25f, 13.5f, 2.25f, f2 + (float)n * 2.25f, 132.0f, 1.5f), -1605733274);
            height2.H(MinX.D(f - (float)n * 4.5f, 16.5f, 1.9f, f2 - (float)n * 4.5f, 129.0f, 1.5f), 0x60FFFFFF);
        }
        return DecalSizeMust.Z(height2, 0.0f, 16.03f, 2.3f, 5.0f, 3.0f).O(1.2f, 1.2f).u(75.0f);
    }

    private static DecalSizeMust T() {
        Height2 height2 = new Height2(128, 128);
        int n = -877910;
        MinX minX = MinX.n(8.0f, MinX.f(64.0f, 90.0f, 27.0f, 19.0f), MinX.R(48.0f, 78.0f, 15.0f), MinX.R(80.0f, 78.0f, 15.0f));
        height2.H(minX, n);
        height2.H(MinX.f(28.0f, 52.0f, 11.0f, 14.0f).s(-25.0f, 28.0f, 52.0f), n);
        height2.H(MinX.f(51.0f, 33.0f, 11.0f, 14.5f).s(-8.0f, 51.0f, 33.0f), n);
        height2.H(MinX.f(77.0f, 33.0f, 11.0f, 14.5f).s(8.0f, 77.0f, 33.0f), n);
        height2.H(MinX.f(100.0f, 52.0f, 11.0f, 14.0f).s(25.0f, 100.0f, 52.0f), n);
        return DecalSizeMust.Z(height2, 1.2f, 20.6f, 1.6f, 1.5f, 1.5f).O(1.5f, 1.5f).u(70.0f);
    }

    private static Height2 u(int n, int n2) {
        Height2 height2 = new Height2(n2, 16);
        float f = (float)n2 / (float)n;
        for (int i = 0; i < n; ++i) {
            float f2 = (float)i * f + f * 0.5f;
            height2.H(MinX.J(f2, 8.0f, f * 0.18f, 8.0f, 0.0f), 1078491756);
        }
        return height2;
    }

    private static DecalSizeMust t() {
        return DecalSizeMust.f(Mika.u(64, 506), 0.0f, 14.2f, -0.05f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 360.0f, 0.62f).H(1.2f, 3.3f);
    }

    private static DecalSizeMust b() {
        return DecalSizeMust.f(Mika.u(24, 256), -3.77f, 14.3f, 0.57f, 0.06f, 1.65f, -0.22f, 0.0f, 0.0f, 1.0f, 360.0f, 1.2f).H(0.6f, 1.4f);
    }

    private static DecalSizeMust R(float f) {
        Height2 height2 = new Height2(64, 64);
        height2.H(MinX.J(32.0f, 30.0f, 30.0f, 2.0f, 1.0f), -5737444);
        height2.H(MinX.R(32.0f, 40.0f, 4.5f), -11915254);
        height2.H(MinX.B(32.0f, 40.0f, 32.0f, 60.0f, 3.5f), -11915254);
        height2.H(MinX.f(24.0f, 20.0f, 5.0f, 3.5f), -1426063361);
        return DecalSizeMust.Z(height2, f, 19.6f, 2.5f, 1.0f, 1.0f).O(0.6f, 0.6f).u(70.0f);
    }

    private static DecalSizeMust e() {
        Height2 height2 = new Height2(96, 128);
        int n = -7710102;
        for (int i = 0; i < 4; ++i) {
            float f = 30.0f + (float)i * 22.0f;
            height2.H(MinX.B(24.0f, f, 72.0f, f + 14.0f, 6.0f), -1);
            height2.H(MinX.B(72.0f, f, 24.0f, f + 14.0f, 6.0f), -1);
            height2.H(MinX.R(20.0f, f, 3.5f), n);
            height2.H(MinX.R(76.0f, f, 3.5f), n);
        }
        height2.H(MinX.f(36.0f, 14.0f, 11.0f, 6.0f).l(4.0f), -1);
        height2.H(MinX.f(60.0f, 14.0f, 11.0f, 6.0f).l(4.0f), -1);
        height2.H(MinX.R(48.0f, 16.0f, 4.0f), -1);
        Vec3 vn = new Vec3(-1.2f, 0.0f, 0.2f);
        Vec3 vn2 = new Vec3(-1.2f, 1.62f, 0.72f).rotate(0.0f, -7.0f, 0.0f, vn);
        Vec3 vn3 = new Vec3(0.0f, 0.8f, 0.6f).rotate(0.0f, -7.0f, 0.0f);
        Vec3 vn4 = new Vec3(0.0f, 0.6f, -0.8f).rotate(0.0f, -7.0f, 0.0f);
        return DecalSizeMust.p(height2, vn2.x(), vn2.y(), vn2.z(), vn3.x(), vn3.y(), vn3.z(), vn4.x(), vn4.y(), vn4.z(), 0.95f, 1.25f).O(0.6f, 0.6f).u(65.0f);
    }

    static {
        b = new String[]{"ear_r", "hair", "skirt", "cord_l", "lock_l", "hand_l", "fringe", "shoe_l", "shoe_r", "collar", "hood", "hand_r", "mika", "ahoge", "ear_l", "clip", "tail", "neck", "lock_r", "hair_r", "cord_r", "hair_l", "Mika"};
        FRINGE = new float[][]{{1.0f, -1.0f, 30.15f, -1.5f, 29.6f, -2.0f, 28.3f, -1.8f, 27.0f, 0.3f},new float[]{0.95f, -0.42f, 30.25f, -0.75f, 29.75f, -1.05f, 28.6f, -0.85f, 27.9f, -0.35f},new float[]{1.05f, -0.28f, 30.3f, 0.0f, 29.8f, 0.5f, 28.4f, 0.42f, 27.2f, 0.4f},new float[]{0.95f, 0.55f, 30.25f, 0.9f, 29.75f, 1.25f, 28.6f, 1.02f, 27.65f, -0.3f},new float[]{1.0f, 1.1f, 30.15f, 1.6f, 29.6f, 2.05f, 28.3f, 1.85f, 26.75f, 0.35f},new float[]{0.65f, -0.75f, 30.2f, -1.2f, 29.6f, -1.5f, 28.3f, -1.3f, 27.45f, 0.3f},new float[]{0.5f, 0.28f, 30.25f, 0.6f, 29.7f, 0.88f, 28.5f, 0.75f, 27.5f, -0.3f},new float[]{0.5f, -0.45f, 30.25f, -0.4f, 29.7f, -0.3f, 28.3f, -0.18f, 27.6f, 0.3f}};
        CROWN = new float[][]{{-0.413f, 0.766f, 0.492f},new float[]{-0.992f, 0.087f, -0.087f},new float[]{-0.539f, -0.342f, -0.77f},new float[]{0.464f, -0.375f, -0.803f},new float[]{0.975f, 0.139f, -0.172f},new float[]{0.353f, 0.788f, 0.504f}};
    }
}
