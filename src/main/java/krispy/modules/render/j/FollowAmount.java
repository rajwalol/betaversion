package krispy.modules.render.j;

import krispy.modules.render.j.RightArm;
import krispy.modules.render.j.WalkSpeed;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class FollowAmount {
    private static final float DEG = (float)Math.PI / 180;
    private static final float TAU = (float)Math.PI * 2;
    private static final float STRIDE = 0.6662f;
    float restPitch;
    float restYaw;
    float restRoll;
    float idlePitch;
    float idleYaw;
    float idleRoll;
    float idleRate = 0.4f;
    float idlePhase;
    float walkPitch;
    float walkYaw;
    float walkRoll;
    float walkRate = 1.0f;
    float walkPhase;
    float drag;
    float hang;
    float turnRoll;
    float turnYaw;
    RightArm follow;
    float followAmount;
    float followLimit;
    float stiffness;
    float damping;
    float bend;
    float limit = 80.0f;

    public static FollowAmount S() {
        return new FollowAmount();
    }

    public static FollowAmount O() {
        return new FollowAmount().o(2.5f, 0.0f, 2.0f, 0.35f).F(4.0f, 0.0f, 3.0f, 2.0f).m(16.0f).V(0.75f).R(12.0f, 0.0f).e(55.0f, 7.0f).N(1.3f);
    }

    public static FollowAmount v() {
        return new FollowAmount().o(2.0f, 10.0f, 0.0f, 0.45f).F(3.0f, 9.0f, 0.0f, 1.0f).m(8.0f).V(0.25f).R(0.0f, 18.0f).e(35.0f, 5.0f).N(1.2f);
    }

    public static FollowAmount J(RightArm rightArm) {
        return new FollowAmount().u(rightArm, 0.45f).m(4.0f).e(90.0f, 12.0f).N(1.0f);
    }

    public static FollowAmount t() {
        return new FollowAmount().o(1.5f, 0.0f, 1.5f, 0.3f).F(5.0f, 0.0f, 2.0f, 2.0f).m(10.0f).V(0.6f).R(8.0f, 0.0f).e(45.0f, 6.0f).N(1.4f);
    }

    public FollowAmount W(float f, float f2, float f3) {
        this.restPitch = f;
        this.restYaw = f2;
        this.restRoll = f3;
        return this;
    }

    public FollowAmount o(float f, float f2, float f3, float f4) {
        this.idlePitch = f;
        this.idleYaw = f2;
        this.idleRoll = f3;
        this.idleRate = f4;
        return this;
    }

    public FollowAmount c(float f) {
        this.idlePhase = f * ((float)Math.PI / 180);
        return this;
    }

    public FollowAmount F(float f, float f2, float f3, float f4) {
        this.walkPitch = f;
        this.walkYaw = f2;
        this.walkRoll = f3;
        this.walkRate = f4;
        return this;
    }

    public FollowAmount f(float f) {
        this.walkPhase = f * ((float)Math.PI / 180);
        return this;
    }

    public FollowAmount m(float f) {
        this.drag = f;
        return this;
    }

    public FollowAmount V(float f) {
        this.hang = f;
        return this;
    }

    public FollowAmount R(float f, float f2) {
        this.turnRoll = f;
        this.turnYaw = f2;
        return this;
    }

    public FollowAmount u(RightArm rightArm, float f) {
        return this.D(rightArm, f, 0.0f);
    }

    public FollowAmount D(RightArm rightArm, float f, float f2) {
        this.follow = rightArm;
        this.followAmount = f;
        this.followLimit = Math.max(0.0f, f2);
        return this;
    }

    public FollowAmount e(float f, float f2) {
        this.stiffness = Math.max(0.0f, f);
        this.damping = Math.max(0.0f, f2);
        return this;
    }

    public FollowAmount N(float f) {
        this.bend = Math.max(0.0f, f);
        return this;
    }

    public FollowAmount H(float f) {
        this.limit = Math.abs(f);
        return this;
    }

    public FollowAmount s() {
        FollowAmount followAmount = this.E();
        followAmount.restYaw = -this.restYaw;
        followAmount.restRoll = -this.restRoll;
        followAmount.follow = this.follow == null ? null : this.follow.opposite();
        return followAmount;
    }

    public FollowAmount E() {
        FollowAmount followAmount = new FollowAmount();
        followAmount.restPitch = this.restPitch;
        followAmount.restYaw = this.restYaw;
        followAmount.restRoll = this.restRoll;
        followAmount.idlePitch = this.idlePitch;
        followAmount.idleYaw = this.idleYaw;
        followAmount.idleRoll = this.idleRoll;
        followAmount.idleRate = this.idleRate;
        followAmount.idlePhase = this.idlePhase;
        followAmount.walkPitch = this.walkPitch;
        followAmount.walkYaw = this.walkYaw;
        followAmount.walkRoll = this.walkRoll;
        followAmount.walkRate = this.walkRate;
        followAmount.walkPhase = this.walkPhase;
        followAmount.drag = this.drag;
        followAmount.hang = this.hang;
        followAmount.turnRoll = this.turnRoll;
        followAmount.turnYaw = this.turnYaw;
        followAmount.follow = this.follow;
        followAmount.followAmount = this.followAmount;
        followAmount.followLimit = this.followLimit;
        followAmount.stiffness = this.stiffness;
        followAmount.damping = this.damping;
        followAmount.bend = this.bend;
        followAmount.limit = this.limit;
        return followAmount;
    }

    public float a() {
        return this.bend;
    }

    public boolean T() {
        if (!(this.stiffness > 0.0f)) return false;
        return true;
    }

    public void k(WalkSpeed walkSpeed, RightArm rightArm, float[] fArray) {
        float f = Math.min(1.0f, Math.max(0.0f, walkSpeed.walkSpeed));
        float f2 = (float)Math.sin(walkSpeed.time * this.idleRate * ((float)Math.PI * 2) + this.idlePhase);
        float f3 = (float)Math.sin(walkSpeed.walkPos * 0.6662f * this.walkRate + this.walkPhase) * f;
        float f4 = Math.max(-1.5f, Math.min(1.5f, walkSpeed.turnRate / 180.0f));
        int n = rightArm.ordinal();
        float f5 = (this.restPitch + this.idlePitch * f2 + this.walkPitch * f3 + this.drag * f) * ((float)Math.PI / 180) - this.hang * walkSpeed.pitch[n];
        float f6 = (this.restYaw + this.idleYaw * f2 + this.walkYaw * f3 + this.turnYaw * f4) * ((float)Math.PI / 180);
        float f7 = (this.restRoll + this.idleRoll * f2 + this.walkRoll * f3 + this.turnRoll * f4) * ((float)Math.PI / 180);
        if (this.follow != null) {
            int n2 = this.follow.ordinal();
            f5 += FollowAmount.I(this.followAmount * (walkSpeed.pitch[n2] - walkSpeed.pitch[n]), this.followLimit);
            f6 += FollowAmount.I(this.followAmount * (walkSpeed.yaw[n2] - walkSpeed.yaw[n]), this.followLimit);
            f7 += FollowAmount.I(this.followAmount * (walkSpeed.roll[n2] - walkSpeed.roll[n]), this.followLimit);
        }
        float f8 = this.limit * ((float)Math.PI / 180);
        fArray[0] = Math.max(-f8, Math.min(f8, f5));
        fArray[1] = Math.max(-f8, Math.min(f8, f6));
        fArray[2] = Math.max(-f8, Math.min(f8, f7));
    }

    static float I(float f, float f2) {
        if (f2 <= 0.0f) {
            return f;
        }
        float f3 = f2 * ((float)Math.PI / 180);
        return f3 * (float)Math.tanh(f / f3);
    }

    public void Y(float[] fArray, int n, float[] fArray2, float f) {
        if (!(this.stiffness <= 0.0f || f <= 0.0f || f > 0.25f || Float.isNaN(fArray[n]))) {
            int n2 = Math.max(1, (int)Math.ceil(f * 120.0f));
            float f2 = f / (float)n2;
            for (int i = 0; i < n2; ++i) {
                for (int j = 0; j < 3; ++j) {
                    float f3 = fArray[n + j];
                    float f4 = fArray[n + 3 + j];
                    f4 += (this.stiffness * (fArray2[j] - f3) - this.damping * f4) * f2;
                    fArray[n + 3 + j] = f4;
                    fArray[n + j] = f3 + f4 * f2;
                }
            }
            return;
        } else {
            for (int i = 0; i < 3; ++i) {
                fArray[n + i] = fArray2[i];
                fArray[n + 3 + i] = 0.0f;
            }
        }
    }
}
