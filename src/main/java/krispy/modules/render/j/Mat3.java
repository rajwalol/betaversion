package krispy.modules.render.j;

import krispy.modules.render.j.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class Mat3 {
    public static final Mat3 IDENTITY = new Mat3(1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f);
    public final float m00;
    public final float m01;
    public final float m02;
    public final float m10;
    public final float m11;
    public final float m12;
    public final float m20;
    public final float m21;
    public final float m22;

    public Mat3(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9) {
        this.m00 = f;
        this.m01 = f2;
        this.m02 = f3;
        this.m10 = f4;
        this.m11 = f5;
        this.m12 = f6;
        this.m20 = f7;
        this.m21 = f8;
        this.m22 = f9;
    }

    public static Mat3 r(float f, float f2, float f3) {
        return Mat3.K((float)Math.toRadians(f), (float)Math.toRadians(f2), (float)Math.toRadians(f3));
    }

    public static Mat3 K(float f, float f2, float f3) {
        float f4 = (float)Math.cos(f);
        float f5 = (float)Math.sin(f);
        float f6 = (float)Math.cos(f2);
        float f7 = (float)Math.sin(f2);
        float f8 = (float)Math.cos(f3);
        float f9 = (float)Math.sin(f3);
        return new Mat3(f8 * f6, f8 * f7 * f5 - f9 * f4, f8 * f7 * f4 + f9 * f5, f9 * f6, f9 * f7 * f5 + f8 * f4, f9 * f7 * f4 - f8 * f5, -f7, f6 * f5, f6 * f4);
    }

    public static Mat3 P(float f, float f2, float f3, float f4) {
        float f5 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
        if (f5 < 1.0E-8f) {
            return IDENTITY;
        }
        float f6 = (float)Math.toRadians(f4);
        float f7 = (float)Math.cos(f6);
        float f8 = (float)Math.sin(f6);
        float f9 = 1.0f - f7;
        return new Mat3(f9 * f * f + f7, f9 * f * f2 - f8 * (f3 /= f5), f9 * f * f3 + f8 * (f2 /= f5), f9 * (f /= f5) * f2 + f8 * f3, f9 * f2 * f2 + f7, f9 * f2 * f3 - f8 * f, f9 * f * f3 - f8 * f2, f9 * f2 * f3 + f8 * f, f9 * f3 * f3 + f7);
    }

    public Mat3 O(Mat3 p) {
        return new Mat3(this.m00 * p.m00 + this.m01 * p.m10 + this.m02 * p.m20, this.m00 * p.m01 + this.m01 * p.m11 + this.m02 * p.m21, this.m00 * p.m02 + this.m01 * p.m12 + this.m02 * p.m22, this.m10 * p.m00 + this.m11 * p.m10 + this.m12 * p.m20, this.m10 * p.m01 + this.m11 * p.m11 + this.m12 * p.m21, this.m10 * p.m02 + this.m11 * p.m12 + this.m12 * p.m22, this.m20 * p.m00 + this.m21 * p.m10 + this.m22 * p.m20, this.m20 * p.m01 + this.m21 * p.m11 + this.m22 * p.m21, this.m20 * p.m02 + this.m21 * p.m12 + this.m22 * p.m22);
    }

    public Mat3 j() {
        return new Mat3(this.m00, this.m10, this.m20, this.m01, this.m11, this.m21, this.m02, this.m12, this.m22);
    }

    public Vec3 C(Vec3 vn) {
        return new Vec3(this.I(vn.x(), vn.y(), vn.z()), this.p(vn.x(), vn.y(), vn.z()), this.o(vn.x(), vn.y(), vn.z()));
    }

    public float I(float f, float f2, float f3) {
        return this.m00 * f + this.m01 * f2 + this.m02 * f3;
    }

    public float p(float f, float f2, float f3) {
        return this.m10 * f + this.m11 * f2 + this.m12 * f3;
    }

    public float o(float f, float f2, float f3) {
        return this.m20 * f + this.m21 * f2 + this.m22 * f3;
    }
}
