package krispy.modules.render.j;

import krispy.modules.render.j.Character3D;
import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.SwitchMapNetMinecraftClientRenderEntityModelBipedEntityModelArmPose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_12122;
import net.minecraft.class_1306;
import net.minecraft.class_3532;
import net.minecraft.class_572;

@Environment(value=EnvType.CLIENT)
final class CharacterPose {
    static final float CROUCH_HIP = 0.5f;
    static final float SADDLE_KNEE = 1.35f;
    static final float SEAT_KNEE = 0.3f;
    private static final float CROUCH_KNEE = 0.62f;
    private static final float CROUCH_ELBOW = 0.2f;
    private static final float MAX_KNEE = 1.7f;
    private static final float MAX_ELBOW = 1.6f;

    private CharacterPose() {
    }

    static float u(class_10055 class_100552, RightArm rightArm, float f) {
        float f2;
        float f3 = f2 = !class_100552.field_53411 && !class_100552.field_53459 ? 1.0f - class_100552.field_53403 * 0.8f : 0.0f;
        if (f2 <= 0.0f) {
            return 0.0f;
        }
        if (rightArm.leg()) {
            return CharacterPose.r(class_100552, rightArm) * f2;
        }
        if (!rightArm.arm()) return 0.0f;
        float f4 = -CharacterPose.U(class_100552, rightArm, f) * f2;
        return f4;
    }

    private static float r(class_10055 class_100552, RightArm rightArm) {
        if (class_100552.field_53413) {
            return Character3D.u((class_10017)class_100552);
        }
        float f = Math.min(1.0f, class_100552.field_53451 / class_100552.field_53405);
        float f2 = class_100552.field_53450 * 0.6662f + (rightArm == RightArm.LEFT_LEG ? (float)Math.PI : 0.0f);
        float f3 = f * (0.1f + 0.85f * Math.max(0.0f, class_3532.method_15374((double)f2)));
        if (!class_100552.field_53410) return Math.min(1.7f, f3);
        f3 += 0.62f;
        return Math.min(1.7f, f3);
    }

    private static float U(class_10055 class_100552, RightArm rightArm, float f) {
        class_1306 class_13062;
        float f2;
        class_572.class_573 class_5732;
        boolean bl = rightArm == RightArm.RIGHT_ARM;
        class_572.class_573 class_5733 = bl ? class_100552.field_55304 : class_100552.field_55306;
        class_572.class_573 class_5734 = class_5732 = bl ? class_100552.field_55306 : class_100552.field_55304;
        if (class_5732.method_30156()) {
            return 0.0f;
        }
        float f3 = Math.min(1.0f, class_100552.field_53451 / class_100552.field_53405);
        switch (SwitchMapNetMinecraftClientRenderEntityModelBipedEntityModelArmPose.$SwitchMap$net$minecraft$client$render$entity$model$BipedEntityModel$ArmPose[class_5733.ordinal()]) {
            case 1: {
                f2 = 0.16f + 0.45f * Math.max(0.0f, -f) + 0.3f * f3;
                break;
            }
            case 2: {
                f2 = 0.3f + 0.2f * f3;
                break;
            }
            case 3: {
                f2 = 0.55f;
                break;
            }
            case 4: {
                f2 = 0.4f;
                break;
            }
            default: {
                f2 = 0.0f;
            }
        }
        if (f2 <= 0.0f) {
            return 0.0f;
        }
        if (class_100552.field_53410) {
            f2 += 0.2f;
        }
        class_1306 class_13063 = class_13062 = bl ? class_1306.field_6183 : class_1306.field_6182;
        if (!(class_100552.field_63604 > 0.0f) || class_100552.field_53408 != class_13062 || class_100552.field_63603 != class_12122.field_63399) return Math.min(1.6f, f2);
        f2 += 0.6f * class_3532.method_15374((double)(class_100552.field_63604 * (float)Math.PI));
        return Math.min(1.6f, f2);
    }
}
