package krispy.modules.render.j;

import krispy.modules.render.j.Character3D;
import krispy.modules.render.j.CharacterPose;
import krispy.modules.render.j.Entry;
import krispy.modules.render.j.FirstPersonArms;
import krispy.modules.render.j.Model;
import krispy.modules.render.j.MotionSlot;
import krispy.modules.render.j.Opposite;
import krispy.modules.render.j.PrunedAt;
import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.ArmPoseSwitchMap;
import krispy.modules.render.j.Triangles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_5603;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_922;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@Environment(value=EnvType.CLIENT)
final class Scratch {
    private static final int GHOST_ALPHA = 38;
    private static final RightArm[] BONES = RightArm.values();
    private static final Quaternionf ROTATION = new Quaternionf();
    private static final float[] LEVELS = new float[153];
    private static final float[] PITCH = new float[BONES.length];
    private static final float[] JOINT = new float[BONES.length];
    private static final float[] JOINT_LEVELS = new float[153];
    private static float[] scratch = new float[24576];

    private Scratch() {
    }

    static void K(Model model, class_591 class_5912, class_4587 class_45872, class_11659 class_116592, int n, class_10055 class_100552) {
        FirstPersonArms firstPersonArms = model.model;
        MotionSlot[] motionSlotArray = firstPersonArms.parts;
        boolean bl = class_100552.field_53333;
        int n2 = class_922.method_23622((class_10042)class_100552, 0.0f);
        float[] fArray = Scratch.A(class_100552, firstPersonArms, class_5912);
        float[] fArray2 = Scratch.v(class_100552, firstPersonArms);
        float f = class_5912.field_3398.field_3654;
        float f2 = -class_5912.field_3398.field_3675;
        float[] fArray3 = PrunedAt.p(class_100552, firstPersonArms, class_5912, fArray);
        class_45872.method_22903();
        class_5912.method_63512().method_22703(class_45872);
        Scratch.E(class_45872, class_100552, firstPersonArms);
        for (int i = 0; i < motionSlotArray.length; ++i) {
            MotionSlot motionSlot = motionSlotArray[i];
            if (motionSlot.base == null && motionSlot.outline == null && motionSlot.decals == null) continue;
            boolean bl2 = motionSlot.q() && fArray3 != null;
            float f3 = bl2 ? fArray3[motionSlot.motionSlot * 3] : 0.0f;
            float f4 = bl2 ? fArray3[motionSlot.motionSlot * 3 + 1] : 0.0f;
            float f5 = bl2 ? fArray3[motionSlot.motionSlot * 3 + 2] : 0.0f;
            float f6 = 0.0f;
            float f7 = 0.0f;
            if (motionSlot.neck) {
                f6 = Scratch.J(motionSlot.lookPitch * f, motionSlot.lookLimit);
                f7 = Scratch.J(motionSlot.lookYaw * f2, motionSlot.lookLimit);
            } else if (motionSlot.jointed) {
                f6 = fArray2[motionSlot.bone.ordinal()];
            }
            class_45872.method_22903();
            Scratch.w(class_45872, class_5912, firstPersonArms, i, fArray3, !bl2, null, fArray);
            Scratch.e(model, motionSlot, class_45872, class_116592, n, n2, bl, bl2, f3, f4, f5, f6, f7);
            class_45872.method_22909();
        }
        class_45872.method_22909();
    }

    static boolean G(class_591 class_5912, class_4587 class_45872, class_11659 class_116592, int n, class_630 class_6302) {
        Model model = Character3D.o();
        if (model == null) {
            return false;
        }
        FirstPersonArms firstPersonArms = model.model;
        RightArm rightArm = class_6302 == class_5912.field_3401 ? RightArm.RIGHT_ARM : RightArm.LEFT_ARM;
        MotionSlot motionSlot = firstPersonArms.f(rightArm);
        if (motionSlot == null || motionSlot.base == null) return false;
        class_6302.method_41923();
        class_6302.field_3674 = rightArm == RightArm.RIGHT_ARM ? 0.1f : -0.1f;
        MotionSlot[] motionSlotArray = firstPersonArms.parts;
        for (int i = 0; i < motionSlotArray.length; ++i) {
            MotionSlot motionSlot2 = motionSlotArray[i];
            if (motionSlot2.bone != rightArm || motionSlot2.base == null && motionSlot2.outline == null && motionSlot2.decals == null) continue;
            class_45872.method_22903();
            Scratch.w(class_45872, class_5912, firstPersonArms, i, null, true, class_6302, null);
            Scratch.e(model, motionSlot2, class_45872, class_116592, n, class_4608.field_21444, false, false, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
            class_45872.method_22909();
        }
        return true;
    }

    private static void e(Model model, MotionSlot motionSlot, class_4587 class_45872, class_11659 class_116592, int n, int n2, boolean bl, boolean bl2, float f, float f2, float f3, float f4, float f5) {
        if (bl) {
            if (motionSlot.base == null) return;
            class_116592.method_73529(1).method_73483(class_45872, model.ghost, (arg_0, arg_1) -> Scratch.lmbd$submitPart$0(motionSlot, n, n2, bl2, f, f2, f3, f4, f5, arg_0, arg_1));
            return;
        } else {
            if (motionSlot.base != null || motionSlot.outline != null) {
                class_116592.method_73483(class_45872, model.solid, (arg_0, arg_1) -> Scratch.lmbd$submitPart$1(motionSlot, n, n2, bl2, f, f2, f3, f4, f5, arg_0, arg_1));
            }
            if (motionSlot.decals == null) return;
            class_116592.method_73529(1).method_73483(class_45872, model.decal, (arg_0, arg_1) -> Scratch.lmbd$submitPart$2(motionSlot, n, n2, bl2, f, f2, f3, f4, f5, arg_0, arg_1));
        }
    }

    static boolean D(class_591 class_5912, class_10055 class_100552, class_1306 class_13062, class_4587 class_45872) {
        float f;
        Model model = Character3D.q((class_10017)class_100552);
        if (model == null) {
            return false;
        }
        FirstPersonArms firstPersonArms = model.model;
        RightArm rightArm = class_13062 == class_1306.field_6183 ? RightArm.RIGHT_ARM : RightArm.LEFT_ARM;
        MotionSlot motionSlot = firstPersonArms.f(rightArm);
        if (motionSlot == null) {
            return false;
        }
        float f2 = firstPersonArms.scale;
        class_630 class_6302 = Scratch.q(class_5912, rightArm);
        class_5912.method_63512().method_22703(class_45872);
        Scratch.E(class_45872, class_100552, firstPersonArms);
        Scratch.X(class_45872, class_6302, motionSlot, f2, Scratch.R(class_100552, motionSlot, class_6302.field_3654));
        float f3 = f = motionSlot.jointed ? CharacterPose.u(class_100552, rightArm, Scratch.t(class_100552, rightArm) * Scratch.p(class_100552, rightArm)) : 0.0f;
        if (f != 0.0f) {
            float f4 = motionSlot.jointY * f2 / 16.0f;
            float f5 = motionSlot.jointZ * f2 / 16.0f;
            class_45872.method_46416(0.0f, -f4, -f5);
            class_45872.method_22907((Quaternionfc)ROTATION.rotationX(f));
            class_45872.method_46416(0.0f, f4, f5);
        }
        class_45872.method_46416((motionSlot.gripX - motionSlot.pivotX) * f2 / 16.0f, -(motionSlot.gripY - motionSlot.pivotY) * f2 / 16.0f, -(motionSlot.gripZ - motionSlot.pivotZ) * f2 / 16.0f);
        class_45872.method_22905(f2, f2, f2);
        class_45872.method_46416((class_13062 == class_1306.field_6183 ? 1.0f : -1.0f) / 16.0f, -0.625f, 0.125f);
        return true;
    }

    private static float[] A(class_10055 class_100552, FirstPersonArms firstPersonArms, class_591 class_5912) {
        float[] fArray = PITCH;
        for (RightArm rightArm : BONES) {
            float f = Scratch.q((class_591)class_5912, (RightArm)rightArm).field_3654;
            MotionSlot motionSlot = !rightArm.arm() && !rightArm.leg() ? null : firstPersonArms.f(rightArm);
            fArray[rightArm.ordinal()] = motionSlot == null ? f : Scratch.R(class_100552, motionSlot, f);
        }
        return fArray;
    }

    private static float R(class_10055 class_100552, MotionSlot motionSlot, float f) {
        float f2 = motionSlot.Y(f, Scratch.t(class_100552, motionSlot.bone), Scratch.p(class_100552, motionSlot.bone));
        if (!motionSlot.jointed || !motionSlot.bone.leg() || !class_100552.field_53410 || class_100552.field_53413) return f2;
        f2 -= 0.5f * (1.0f - class_100552.field_53403);
        return f2;
    }

    private static float[] v(class_10055 class_100552, FirstPersonArms firstPersonArms) {
        float[] fArray = JOINT;
        for (RightArm rightArm : BONES) {
            MotionSlot motionSlot = !rightArm.arm() && !rightArm.leg() ? null : firstPersonArms.f(rightArm);
            fArray[rightArm.ordinal()] = motionSlot != null && motionSlot.jointed ? CharacterPose.u(class_100552, rightArm, Scratch.t(class_100552, rightArm) * Scratch.p(class_100552, rightArm)) : 0.0f;
        }
        return fArray;
    }

    private static float J(float f, float f2) {
        float f3 = f2 * ((float)Math.PI / 180);
        return class_3532.method_15363((float)f, (float)(-f3), (float)f3);
    }

    private static float t(class_10055 class_100552, RightArm rightArm) {
        float f = class_100552.field_53450 * 0.6662f;
        float f2 = class_100552.field_53451 / class_100552.field_53405;
        switch (rightArm) {
            case RIGHT_LEG: {
                float f3 = class_3532.method_15362((double)f) * 1.4f * f2;
                return f3;
            }
            case LEFT_LEG: {
                float f3 = class_3532.method_15362((double)(f + (float)Math.PI)) * 1.4f * f2;
                return f3;
            }
            case RIGHT_ARM: {
                float f3 = class_3532.method_15362((double)(f + (float)Math.PI)) * f2;
                return f3;
            }
            case LEFT_ARM: {
                float f3 = class_3532.method_15362((double)f) * f2;
                return f3;
            }
            default: {
                return 0.0f;
            }
        }
    }

    private static float p(class_10055 class_100552, RightArm rightArm) {
        class_572.class_573 class_5732;
        if (rightArm.leg()) {
            if (class_100552.field_53413) {
                return 0.0f;
            }
            float f = 1.0f - class_100552.field_53403;
            return f;
        }
        if (!rightArm.arm()) {
            return 0.0f;
        }
        class_572.class_573 class_5733 = rightArm == RightArm.RIGHT_ARM ? class_100552.field_55304 : class_100552.field_55306;
        class_572.class_573 class_5734 = class_5732 = rightArm == RightArm.RIGHT_ARM ? class_100552.field_55306 : class_100552.field_55304;
        if (class_5732.method_30156()) {
            return 0.0f;
        }
        float f = switch (class_5733) {
            case class_572.class_573.field_3409 -> 1.0f;
            case class_572.class_573.field_3410, class_572.class_573.field_3406, class_572.class_573.field_42877, class_572.class_573.field_63542 -> 0.5f;
            default -> 0.0f;
        };
        return class_100552.field_53414 ? f : f * (1.0f - class_100552.field_53403);
    }

    private static void E(class_4587 class_45872, class_10055 class_100552, FirstPersonArms firstPersonArms) {
        float f;
        if (!class_100552.field_53413 || (f = 12.0f - firstPersonArms.scale * firstPersonArms.hipY) == 0.0f) return;
        class_45872.method_46416(0.0f, -f / 16.0f, 0.0f);
    }

    private static void w(class_4587 class_45872, class_591 class_5912, FirstPersonArms firstPersonArms, int n, float[] fArray, boolean bl, class_630 class_6302, float[] fArray2) {
        MotionSlot motionSlot = firstPersonArms.parts[n];
        float f = firstPersonArms.scale;
        if (!motionSlot.extra) {
            if (class_6302 == null) {
                class_630 class_6303 = Scratch.q(class_5912, motionSlot.bone);
                Scratch.X(class_45872, class_6303, motionSlot, f, fArray2 == null ? class_6303.field_3654 : fArray2[motionSlot.bone.ordinal()]);
            } else {
                class_45872.method_46416(class_6302.field_3657 / 16.0f, class_6302.field_3656 / 16.0f, class_6302.field_3655 / 16.0f);
                class_45872.method_22907((Quaternionfc)ROTATION.rotationZYX(class_6302.field_3674, class_6302.field_3675, class_6302.field_3654));
                float f2 = motionSlot.bone == RightArm.RIGHT_ARM ? -1.0f : 1.0f;
                class_45872.method_46416((f2 - (motionSlot.gripX - motionSlot.pivotX) * f) / 16.0f, (10.0f + (motionSlot.gripY - motionSlot.pivotY) * f) / 16.0f, (-2.0f + (motionSlot.gripZ - motionSlot.pivotZ) * f) / 16.0f);
            }
            float f3 = f / 16.0f;
            class_45872.method_22905(f3, -f3, -f3);
            return;
        } else {
            int n2;
            Scratch.w(class_45872, class_5912, firstPersonArms, motionSlot.parent, fArray, true, class_6302, fArray2);
            MotionSlot motionSlot2 = firstPersonArms.parts[motionSlot.parent];
            class_45872.method_46416(motionSlot.pivotX - motionSlot2.pivotX, motionSlot.pivotY - motionSlot2.pivotY, motionSlot.pivotZ - motionSlot2.pivotZ);
            if (!bl || fArray == null || motionSlot.motionSlot < 0 || fArray[n2 = motionSlot.motionSlot * 3] == 0.0f && fArray[n2 + 1] == 0.0f && fArray[n2 + 2] == 0.0f) return;
            class_45872.method_22907((Quaternionfc)ROTATION.rotationZYX(fArray[n2 + 2], fArray[n2 + 1], fArray[n2]));
        }
    }

    private static void X(class_4587 class_45872, class_630 class_6302, MotionSlot motionSlot, float f, float f2) {
        class_5603 class_56032 = class_6302.method_41921();
        class_45872.method_46416((f * motionSlot.pivotX + (class_6302.field_3657 - class_56032.comp_2997()) * f) / 16.0f, (24.0f - f * motionSlot.pivotY + (class_6302.field_3656 - class_56032.comp_2998()) * f) / 16.0f, (-f * motionSlot.pivotZ + (class_6302.field_3655 - class_56032.comp_2999()) * f) / 16.0f);
        if (f2 != 0.0f || class_6302.field_3675 != 0.0f || class_6302.field_3674 != 0.0f) {
            class_45872.method_22907((Quaternionfc)ROTATION.rotationZYX(class_6302.field_3674, class_6302.field_3675, f2));
        }
        if (class_6302.field_37938 == 1.0f && class_6302.field_37939 == 1.0f && class_6302.field_37940 == 1.0f) return;
        class_45872.method_22905(class_6302.field_37938, class_6302.field_37939, class_6302.field_37940);
    }

    private static class_630 q(class_591 class_5912, RightArm rightArm) {
        class_630 class_6302;
        switch (ArmPoseSwitchMap.$SwitchMap$krispy$krispy$module$modules$render$character$kit$Bone[rightArm.ordinal()]) {
            default: {
                throw new MatchException(null, null);
            }
            case 1: {
                class_6302 = class_5912.field_3392;
                return class_6302;
            }
            case 2: {
                class_6302 = class_5912.field_3397;
                return class_6302;
            }
            case 3: {
                class_6302 = class_5912.field_3401;
                return class_6302;
            }
            case 4: {
                class_6302 = class_5912.field_27433;
                return class_6302;
            }
            case 5: {
                class_6302 = class_5912.field_3398;
                return class_6302;
            }
            case 6: {
                class_6302 = class_5912.field_3391;
            }
        }
        return class_6302;
    }

    private static void Q(class_4587.class_4665 class_46652, class_4588 class_45882, Triangles triangles, int n, int n2, int n3, boolean bl, float f, float f2, float f3, MotionSlot motionSlot, float f4, float f5) {
        int n4;
        Opposite opposite;
        int n5 = triangles.M();
        if (scratch.length < n5 * 6) {
            scratch = new float[Math.max(n5 * 6, scratch.length * 2)];
        }
        float[] fArray = scratch;
        Matrix4f matrix4f = class_46652.method_23761();
        Matrix3f matrix3f = class_46652.method_23762();
        float f6 = matrix4f.m00();
        float f7 = matrix4f.m10();
        float f8 = matrix4f.m20();
        float f9 = matrix4f.m30();
        float f10 = matrix4f.m01();
        float f11 = matrix4f.m11();
        float f12 = matrix4f.m21();
        float f13 = matrix4f.m31();
        float f14 = matrix4f.m02();
        float f15 = matrix4f.m12();
        float f16 = matrix4f.m22();
        float f17 = matrix4f.m32();
        float f18 = matrix3f.m00();
        float f19 = matrix3f.m10();
        float f20 = matrix3f.m20();
        float f21 = matrix3f.m01();
        float f22 = matrix3f.m11();
        float f23 = matrix3f.m21();
        float f24 = matrix3f.m02();
        float f25 = matrix3f.m12();
        float f26 = matrix3f.m22();
        float[] fArray2 = triangles.pos;
        float[] fArray3 = triangles.nrm;
        float[] fArray4 = bl ? triangles.weight : null;
        float[] fArray5 = triangles.flat;
        Opposite opposite2 = opposite = fArray5 != null ? Entry.E() : null;
        if (fArray4 != null) {
            Scratch.h(LEVELS, f, f2, f3);
        }
        float[] fArray6 = (float[])(f4 == 0.0f && f5 == 0.0f ? null : triangles.joint);
        float f27 = motionSlot.jointX;
        float f28 = motionSlot.jointY;
        float f29 = motionSlot.jointZ;
        if (fArray6 != null) {
            Scratch.h(JOINT_LEVELS, f4, f5, 0.0f);
        }
        for (int i = 0; i < n5; ++i) {
            float f30;
            float f31;
            float f32;
            float f33;
            float f34;
            float[] fArray7;
            float f35 = fArray2[i * 3];
            float f36 = fArray2[i * 3 + 1];
            float f37 = fArray2[i * 3 + 2];
            float f38 = fArray3[i * 3];
            float f39 = fArray3[i * 3 + 1];
            float f40 = fArray3[i * 3 + 2];
            if (fArray6 != null && (n4 = Math.round(fArray6[i] * 16.0f)) > 0) {
                fArray7 = JOINT_LEVELS;
                int n6 = n4 * 9;
                f34 = f35 - f27;
                f33 = f36 - f28;
                f32 = f37 - f29;
                f35 = f27 + fArray7[n6] * f34 + fArray7[n6 + 1] * f33 + fArray7[n6 + 2] * f32;
                f36 = f28 + fArray7[n6 + 3] * f34 + fArray7[n6 + 4] * f33 + fArray7[n6 + 5] * f32;
                f37 = f29 + fArray7[n6 + 6] * f34 + fArray7[n6 + 7] * f33 + fArray7[n6 + 8] * f32;
                f31 = fArray7[n6] * f38 + fArray7[n6 + 1] * f39 + fArray7[n6 + 2] * f40;
                f30 = fArray7[n6 + 3] * f38 + fArray7[n6 + 4] * f39 + fArray7[n6 + 5] * f40;
                f40 = fArray7[n6 + 6] * f38 + fArray7[n6 + 7] * f39 + fArray7[n6 + 8] * f40;
                f38 = f31;
                f39 = f30;
            }
            if (fArray4 != null) {
                n4 = Math.round(fArray4[i] * 16.0f) * 9;
                fArray7 = LEVELS;
                float f41 = fArray7[n4] * f35 + fArray7[n4 + 1] * f36 + fArray7[n4 + 2] * f37;
                f34 = fArray7[n4 + 3] * f35 + fArray7[n4 + 4] * f36 + fArray7[n4 + 5] * f37;
                f33 = fArray7[n4 + 6] * f35 + fArray7[n4 + 7] * f36 + fArray7[n4 + 8] * f37;
                f32 = fArray7[n4] * f38 + fArray7[n4 + 1] * f39 + fArray7[n4 + 2] * f40;
                f31 = fArray7[n4 + 3] * f38 + fArray7[n4 + 4] * f39 + fArray7[n4 + 5] * f40;
                f30 = fArray7[n4 + 6] * f38 + fArray7[n4 + 7] * f39 + fArray7[n4 + 8] * f40;
                f35 = f41;
                f36 = f34;
                f37 = f33;
                f38 = f32;
                f39 = f31;
                f40 = f30;
            }
            n4 = i * 6;
            fArray[n4] = f6 * f35 + f7 * f36 + f8 * f37 + f9;
            fArray[n4 + 1] = f10 * f35 + f11 * f36 + f12 * f37 + f13;
            fArray[n4 + 2] = f14 * f35 + f15 * f36 + f16 * f37 + f17;
            float f42 = f18 * f38 + f19 * f39 + f20 * f40;
            float f43 = f21 * f38 + f22 * f39 + f23 * f40;
            f34 = f24 * f38 + f25 * f39 + f26 * f40;
            f33 = f42 * f42 + f43 * f43 + f34 * f34;
            if (f33 > 1.0E-12f && Math.abs(f33 - 1.0f) > 0.001f) {
                f33 = 1.0f / (float)Math.sqrt(f33);
                f42 *= f33;
                f43 *= f33;
                f34 *= f33;
            }
            fArray[n4 + 3] = f42;
            fArray[n4 + 4] = f43;
            fArray[n4 + 5] = f34;
            if (opposite == null || !(fArray5[i] > 0.0f)) continue;
            opposite.Z(fArray, n4 + 3, fArray5[i]);
        }
        int[] nArray = triangles.quads;
        int[] nArray2 = triangles.color;
        float[] fArray8 = triangles.uv;
        byte[] byArray = triangles.glow;
        for (int i = 0; i < nArray.length; ++i) {
            int n7 = nArray[i];
            int n8 = n7 * 6;
            n4 = n3 == 255 ? nArray2[n7] : nArray2[n7] & 0xFFFFFF | n3 << 24;
            int n9 = byArray != null && byArray[n7] != 0 ? 0xF000F0 : n;
            class_45882.method_23919(fArray[n8], fArray[n8 + 1], fArray[n8 + 2], n4, fArray8[n7 * 2], fArray8[n7 * 2 + 1], n2, n9, fArray[n8 + 3], fArray[n8 + 4], fArray[n8 + 5]);
        }
    }

    private static void h(float[] fArray, float f, float f2, float f3) {
        for (int i = 0; i <= 16; ++i) {
            float f4 = (float)i / 16.0f;
            float f5 = (float)Math.cos(f * f4);
            float f6 = (float)Math.sin(f * f4);
            float f7 = (float)Math.cos(f2 * f4);
            float f8 = (float)Math.sin(f2 * f4);
            float f9 = (float)Math.cos(f3 * f4);
            float f10 = (float)Math.sin(f3 * f4);
            int n = i * 9;
            fArray[n] = f9 * f7;
            fArray[n + 1] = f9 * f8 * f6 - f10 * f5;
            fArray[n + 2] = f9 * f8 * f5 + f10 * f6;
            fArray[n + 3] = f10 * f7;
            fArray[n + 4] = f10 * f8 * f6 + f9 * f5;
            fArray[n + 5] = f10 * f8 * f5 - f9 * f6;
            fArray[n + 6] = -f8;
            fArray[n + 7] = f7 * f6;
            fArray[n + 8] = f7 * f5;
        }
    }

    private static void lmbd$submitPart$2(MotionSlot motionSlot, int n, int n2, boolean bl, float f, float f2, float f3, float f4, float f5, class_4587.class_4665 class_46652, class_4588 class_45882) {
        Scratch.Q(class_46652, class_45882, motionSlot.decals, n, n2, 255, bl, f, f2, f3, motionSlot, f4, f5);
    }

    private static void lmbd$submitPart$1(MotionSlot motionSlot, int n, int n2, boolean bl, float f, float f2, float f3, float f4, float f5, class_4587.class_4665 class_46652, class_4588 class_45882) {
        if (motionSlot.base != null) {
            Scratch.Q(class_46652, class_45882, motionSlot.base, n, n2, 255, bl, f, f2, f3, motionSlot, f4, f5);
        }
        if (motionSlot.outline == null) return;
        Scratch.Q(class_46652, class_45882, motionSlot.outline, n, n2, 255, bl, f, f2, f3, motionSlot, f4, f5);
    }

    private static void lmbd$submitPart$0(MotionSlot motionSlot, int n, int n2, boolean bl, float f, float f2, float f3, float f4, float f5, class_4587.class_4665 class_46652, class_4588 class_45882) {
        Scratch.Q(class_46652, class_45882, motionSlot.base, n, n2, 38, bl, f, f2, f3, motionSlot, f4, f5);
    }
}
