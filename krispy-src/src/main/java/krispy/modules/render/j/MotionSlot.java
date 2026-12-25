package krispy.modules.render.j;

import krispy.modules.render.j.FollowAmount;
import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.Triangles;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class MotionSlot {
    public final String name;
    public final RightArm bone;
    public final int parent;
    public final boolean extra;
    public final float pivotX;
    public final float pivotY;
    public final float pivotZ;
    public final float gripX;
    public final float gripY;
    public final float gripZ;
    public final FollowAmount motion;
    public final Triangles base;
    public final Triangles outline;
    public final Triangles decals;
    public final int motionSlot;
    public final float swingScale;
    public final float swingLimit;
    public final boolean jointed;
    public final float jointX;
    public final float jointY;
    public final float jointZ;
    public final boolean neck;
    public final float lookPitch;
    public final float lookYaw;
    public final float lookLimit;

    MotionSlot(String string, RightArm rightArm, int n, boolean bl, float f, float f2, float f3, float f4, float f5, float f6, FollowAmount followAmount, Triangles triangles, Triangles triangles2, Triangles triangles3, int n2, float f7, float f8, boolean bl2, float f9, float f10, float f11, boolean bl3, float f12, float f13, float f14) {
        this.name = string;
        this.bone = rightArm;
        this.parent = n;
        this.extra = bl;
        this.pivotX = f;
        this.pivotY = f2;
        this.pivotZ = f3;
        this.gripX = f4;
        this.gripY = f5;
        this.gripZ = f6;
        this.motion = followAmount;
        this.base = triangles;
        this.outline = triangles2;
        this.decals = triangles3;
        this.motionSlot = n2;
        this.swingScale = f7;
        this.swingLimit = f8;
        this.jointed = bl2;
        this.jointX = f9;
        this.jointY = f10;
        this.jointZ = f11;
        this.neck = bl3;
        this.lookPitch = f12;
        this.lookYaw = f13;
        this.lookLimit = f14;
    }

    public boolean q() {
        if (this.motion == null) return false;
        if (!(this.motion.a() > 0.0f)) return false;
        return true;
    }

    public boolean v() {
        if (this.swingScale != 1.0f) return true;
        if (!(this.swingLimit > 0.0f)) return false;
        return true;
    }

    public float Y(float f, float f2, float f3) {
        if (!(f3 > 0.0f) || !this.v()) return f;
        float f4 = FollowAmount.I(f2 * this.swingScale, this.swingLimit);
        return f + Math.min(1.0f, f3) * (f4 - f2);
    }

    public int l() {
        return (this.base == null ? 0 : this.base.triangles) + (this.outline == null ? 0 : this.outline.triangles) + (this.decals == null ? 0 : this.decals.triangles);
    }
}
