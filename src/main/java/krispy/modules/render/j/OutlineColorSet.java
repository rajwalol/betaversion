package krispy.modules.render.j;

import java.util.ArrayList;
import java.util.List;
import krispy.modules.render.j.DecalSizeMust;
import krispy.modules.render.j.FollowAmount;
import krispy.modules.render.j.Paint;
import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class OutlineColorSet {
    private static String[] a;
    final String name;
    final RightArm bone;
    final OutlineColorSet parent;
    final boolean extra;
    Paint shape;
    float pivotX;
    float pivotY;
    float pivotZ;
    boolean pivotSet;
    float gripX;
    float gripY;
    float gripZ;
    boolean gripSet;
    int outlineColor;
    float outline = -1.0f;
    boolean outlineColorSet;
    final List<DecalSizeMust> decals = new ArrayList<DecalSizeMust>();
    FollowAmount motion;
    float detail = 1.0f;
    float resolution = 1.0f;
    float flat = -1.0f;
    float occlusion = -1.0f;
    float swing = 1.0f;
    float swingLimit;
    float jointX;
    float jointY;
    float jointZ;
    float jointDirX;
    float jointDirY = -1.0f;
    float jointDirZ;
    float jointBlend;
    boolean jointSet;
    boolean neck;
    float lookPitch;
    float lookYaw;
    float lookLimit;

    OutlineColorSet(String string, RightArm rightArm, OutlineColorSet outlineColorSet, boolean bl) {
        this.name = string;
        this.bone = rightArm;
        this.parent = outlineColorSet;
        this.extra = bl;
        if (outlineColorSet == null) {
            this.pivotX = rightArm.pivotX;
            this.pivotY = rightArm.pivotY;
            this.pivotZ = rightArm.pivotZ;
            return;
        } else {
            this.pivotX = outlineColorSet.pivotX;
            this.pivotY = outlineColorSet.pivotY;
            this.pivotZ = outlineColorSet.pivotZ;
        }
    }

    public String n() {
        return this.name;
    }

    public RightArm d() {
        return this.bone;
    }

    public boolean o() {
        return this.extra;
    }

    public Paint A() {
        return this.shape;
    }

    public OutlineColorSet v(Paint paint) {
        this.shape = paint;
        return this;
    }

    public OutlineColorSet X(float f, float f2, float f3) {
        this.pivotX = f;
        this.pivotY = f2;
        this.pivotZ = f3;
        this.pivotSet = true;
        return this;
    }

    public Vec3 P() {
        return new Vec3(this.pivotX, this.pivotY, this.pivotZ);
    }

    public OutlineColorSet Y(float f, float f2, float f3) {
        this.gripX = f;
        this.gripY = f2;
        this.gripZ = f3;
        this.gripSet = true;
        return this;
    }

    public OutlineColorSet C(float f) {
        this.outline = Math.max(0.0f, f);
        return this;
    }

    public OutlineColorSet W(int n, float f) {
        this.outlineColor = n;
        this.outlineColorSet = true;
        this.outline = Math.max(0.0f, f);
        return this;
    }

    public OutlineColorSet J() {
        this.outline = 0.0f;
        return this;
    }

    public OutlineColorSet D(DecalSizeMust decalSizeMust) {
        this.decals.add(decalSizeMust);
        return this;
    }

    public OutlineColorSet K(FollowAmount followAmount) {
        this.motion = followAmount;
        return this;
    }

    public OutlineColorSet Z(float f) {
        this.detail = Math.max(0.05f, f);
        return this;
    }

    public OutlineColorSet E(float f) {
        this.resolution = Math.max(0.35f, Math.min(3.0f, f));
        return this;
    }

    public OutlineColorSet i(float f) {
        this.flat = Math.max(0.0f, Math.min(1.0f, f));
        return this;
    }

    public OutlineColorSet G(float f) {
        this.occlusion = Math.max(0.0f, Math.min(1.0f, f));
        return this;
    }

    public OutlineColorSet L(float f) {
        return this.q(f, 0.0f);
    }

    public OutlineColorSet q(float f, float f2) {
        if (this.extra || !this.bone.arm() && !this.bone.leg()) throw new IllegalStateException(this.name + ": swing() only applies to the arm and leg bone parts");
        this.swing = Math.max(0.0f, Math.min(2.0f, f));
        this.swingLimit = Math.max(0.0f, Math.min(90.0f, f2));
        return this;
    }

    public OutlineColorSet j(float f, float f2, float f3) {
        return this.g(f, f2, f3, 0.7f);
    }

    public OutlineColorSet g(float f, float f2, float f3, float f4) {
        if (this.extra || !this.bone.arm() && !this.bone.leg()) throw new IllegalStateException(this.name + ": joint() only applies to the arm and leg bone parts");
        this.jointX = f;
        this.jointY = f2;
        this.jointZ = f3;
        this.jointDirX = 0.0f;
        this.jointDirY = -1.0f;
        this.jointDirZ = 0.0f;
        this.jointBlend = Math.max(0.1f, f4);
        this.jointSet = true;
        this.neck = false;
        return this;
    }

    public OutlineColorSet h(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        if (this.bone.arm() || this.bone.leg()) throw new IllegalStateException(this.name + ": limbs bend with joint(), not neck()");
        float f8 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        if (!(f8 > 1.0E-4f)) {
            throw new IllegalArgumentException(this.name + ": neck() needs a direction");
        }
        this.jointX = f;
        this.jointY = f2;
        this.jointZ = f3;
        this.jointDirX = f4 / f8;
        this.jointDirY = f5 / f8;
        this.jointDirZ = f6 / f8;
        this.jointBlend = Math.max(0.1f, f7);
        this.jointSet = true;
        this.neck = true;
        return this;
    }

    public OutlineColorSet R(float f, float f2, float f3) {
        if (!this.neck) {
            throw new IllegalStateException(this.name + ": look() needs a neck()");
        }
        this.lookPitch = f;
        this.lookYaw = f2;
        this.lookLimit = Math.max(0.0f, f3);
        return this;
    }

    public OutlineColorSet F(OutlineColorSet outlineColorSet) {
        this.shape = outlineColorSet.shape == null ? null : outlineColorSet.shape.A();
        this.pivotX = -outlineColorSet.pivotX;
        this.pivotY = outlineColorSet.pivotY;
        this.pivotZ = outlineColorSet.pivotZ;
        this.pivotSet = true;
        if (outlineColorSet.gripSet) {
            this.gripX = -outlineColorSet.gripX;
            this.gripY = outlineColorSet.gripY;
            this.gripZ = outlineColorSet.gripZ;
            this.gripSet = true;
        }
        this.outline = outlineColorSet.outline;
        this.outlineColor = outlineColorSet.outlineColor;
        this.outlineColorSet = outlineColorSet.outlineColorSet;
        this.decals.clear();
        for (DecalSizeMust decalSizeMust : outlineColorSet.decals) {
            this.decals.add(decalSizeMust.g());
        }
        this.motion = outlineColorSet.motion == null ? null : outlineColorSet.motion.s();
        this.detail = outlineColorSet.detail;
        this.resolution = outlineColorSet.resolution;
        this.flat = outlineColorSet.flat;
        this.occlusion = outlineColorSet.occlusion;
        this.swing = outlineColorSet.swing;
        this.swingLimit = outlineColorSet.swingLimit;
        this.jointX = -outlineColorSet.jointX;
        this.jointY = outlineColorSet.jointY;
        this.jointZ = outlineColorSet.jointZ;
        this.jointDirX = -outlineColorSet.jointDirX;
        this.jointDirY = outlineColorSet.jointDirY;
        this.jointDirZ = outlineColorSet.jointDirZ;
        this.jointBlend = outlineColorSet.jointBlend;
        this.jointSet = outlineColorSet.jointSet;
        this.neck = outlineColorSet.neck;
        this.lookPitch = outlineColorSet.lookPitch;
        this.lookYaw = outlineColorSet.lookYaw;
        this.lookLimit = outlineColorSet.lookLimit;
        return this;
    }

    float e() {
        return this.gripSet ? this.gripX : this.pivotX + this.bone.gripX;
    }

    float T() {
        return this.gripSet ? this.gripY : this.pivotY + this.bone.gripY;
    }

    float k() {
        return this.gripSet ? this.gripZ : this.pivotZ + this.bone.gripZ;
    }

    static {
        a = new String[]{": swing() only applies to the arm and leg bone parts", ": look() needs a neck()", ": neck() needs a direction", ": joint() only applies to the arm and leg bone parts", ": limbs bend with joint(), not neck()"};
    }
}
