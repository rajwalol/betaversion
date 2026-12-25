package krispy.modules.render.j;

import krispy.modules.render.j.Mat3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public class Vec3 {
    public final float x;
    public final float y;
    public final float z;

    public Vec3(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float x() {
        return this.x;
    }

    public float y() {
        return this.y;
    }

    public float z() {
        return this.z;
    }
    public static final Vec3 ZERO = new Vec3(0.0f, 0.0f, 0.0f);
    public static final Vec3 UP = new Vec3(0.0f, 1.0f, 0.0f);
    public static final Vec3 FORWARD = new Vec3(0.0f, 0.0f, 1.0f);
    public static final Vec3 LEFT = new Vec3(1.0f, 0.0f, 0.0f);

    public static Vec3 of(float f, float f2, float f3) {
        return new Vec3(f, f2, f3);
    }

    public Vec3 add(Vec3 vn) {
        return new Vec3(this.x + vn.x, this.y + vn.y, this.z + vn.z);
    }

    public Vec3 add(float f, float f2, float f3) {
        return new Vec3(this.x + f, this.y + f2, this.z + f3);
    }

    public Vec3 sub(Vec3 vn) {
        return new Vec3(this.x - vn.x, this.y - vn.y, this.z - vn.z);
    }

    public Vec3 mul(float f) {
        return new Vec3(this.x * f, this.y * f, this.z * f);
    }

    public float dot(Vec3 vn) {
        return this.x * vn.x + this.y * vn.y + this.z * vn.z;
    }

    public Vec3 cross(Vec3 vn) {
        return new Vec3(this.y * vn.z - this.z * vn.y, this.z * vn.x - this.x * vn.z, this.x * vn.y - this.y * vn.x);
    }

    public float length() {
        return (float)Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }

    public float distance(Vec3 vn) {
        return this.sub(vn).length();
    }

    public Vec3 normalize() {
        float f = this.length();
        return f < 1.0E-8f ? ZERO : this.mul(1.0f / f);
    }

    public Vec3 lerp(Vec3 vn, float f) {
        return new Vec3(this.x + (vn.x - this.x) * f, this.y + (vn.y - this.y) * f, this.z + (vn.z - this.z) * f);
    }

    public Vec3 mirrorX() {
        return new Vec3(-this.x, this.y, this.z);
    }

    public Vec3 rotate(float f, float f2, float f3) {
        return Mat3.r(f, f2, f3).C(this);
    }

    public Vec3 rotate(float f, float f2, float f3, Vec3 vn) {
        return Mat3.r(f, f2, f3).C(this.sub(vn)).add(vn);
    }
}
