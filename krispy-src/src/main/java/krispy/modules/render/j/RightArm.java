package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public enum RightArm {
    HEAD(0.0f, 24.0f, 0.0f, 0.0f, 0.0f, 0.0f),
    BODY(0.0f, 24.0f, 0.0f, 0.0f, 0.0f, 0.0f),
    RIGHT_ARM(-5.0f, 22.0f, 0.0f, -1.0f, -10.0f, 2.0f),
    LEFT_ARM(5.0f, 22.0f, 0.0f, 1.0f, -10.0f, 2.0f),
    RIGHT_LEG(-1.9f, 12.0f, 0.0f, 0.0f, 0.0f, 0.0f),
    LEFT_LEG(1.9f, 12.0f, 0.0f, 0.0f, 0.0f, 0.0f);

    public final float pivotX;
    public final float pivotY;
    public final float pivotZ;
    final float gripX;
    final float gripY;
    final float gripZ;

    private RightArm(float f, float f2, float f3, float f4, float f5, float f6) {
        this.pivotX = f;
        this.pivotY = f2;
        this.pivotZ = f3;
        this.gripX = f4;
        this.gripY = f5;
        this.gripZ = f6;
    }

    public boolean arm() {
        if (this == RIGHT_ARM) return true;
        if (this != LEFT_ARM) return false;
        return true;
    }

    public boolean leg() {
        if (this == RIGHT_LEG) return true;
        if (this != LEFT_LEG) return false;
        return true;
    }

    public RightArm opposite() {
        RightArm rightArm;
        switch (this.ordinal()) {
            case 2: {
                rightArm = LEFT_ARM;
                return rightArm;
            }
            case 3: {
                rightArm = RIGHT_ARM;
                return rightArm;
            }
            case 4: {
                rightArm = LEFT_LEG;
                return rightArm;
            }
            case 5: {
                rightArm = RIGHT_LEG;
                return rightArm;
            }
            default: {
                rightArm = this;
            }
        }
        return rightArm;
    }
}
