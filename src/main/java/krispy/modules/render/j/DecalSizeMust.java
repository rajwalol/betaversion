package krispy.modules.render.j;

import krispy.modules.render.j.Height2;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class DecalSizeMust {
    final Height2 canvas;
    final boolean wrap;
    final float cx;
    final float cy;
    final float cz;
    final float dx;
    final float dy;
    final float dz;
    final float ux;
    final float uy;
    final float uz;
    final float rx;
    final float ry;
    final float rz;
    final float width;
    final float height;
    float near = -3.4028235E38f;
    float far = Float.MAX_VALUE;
    float cosLimit = (float)Math.cos(Math.toRadians(78.0));
    float offset = 0.035f;
    boolean glow;
    float flat = Float.NaN;
    float occlusion = 1.0f;
    private static final String[] a = new String[]{"decal needs a canvas", "decal size must be positive", "decal direction must not be zero", "decal up/front direction must not be parallel to its axis"};

    private DecalSizeMust(Height2 height2, boolean bl, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
        if (height2 == null) {
            String[] stringArray = a;
            throw new IllegalArgumentException("decal needs a canvas");
        }
        if (f10 <= 0.0f || f11 <= 0.0f) throw new IllegalArgumentException("decal size must be positive");
        this.canvas = height2;
        this.wrap = bl;
        this.cx = f;
        this.cy = f2;
        this.cz = f3;
        float f12 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        if (f12 < 1.0E-6f) {
            String[] stringArray = a;
            throw new IllegalArgumentException("decal direction must not be zero");
        }
        this.dx = f4 / f12;
        this.dy = f5 / f12;
        this.dz = f6 / f12;
        float f13 = f7 * this.dx + f8 * this.dy + f9 * this.dz;
        float f14 = f7 - f13 * this.dx;
        float f15 = f8 - f13 * this.dy;
        float f16 = f9 - f13 * this.dz;
        float f17 = (float)Math.sqrt(f14 * f14 + f15 * f15 + f16 * f16);
        if (f17 < 1.0E-6f) {
            throw new IllegalArgumentException("decal up/front direction must not be parallel to its axis");
        }
        this.ux = f14 / f17;
        this.uy = f15 / f17;
        this.uz = f16 / f17;
        if (bl) {
            this.rx = this.dy * this.uz - this.dz * this.uy;
            this.ry = this.dz * this.ux - this.dx * this.uz;
            this.rz = this.dx * this.uy - this.dy * this.ux;
        } else {
            this.rx = this.uy * this.dz - this.uz * this.dy;
            this.ry = this.uz * this.dx - this.ux * this.dz;
            this.rz = this.ux * this.dy - this.uy * this.dx;
        }
        this.width = f10;
        this.height = f11;
    }

    public static DecalSizeMust Z(Height2 height2, float f, float f2, float f3, float f4, float f5) {
        return new DecalSizeMust(height2, false, f, f2, f3, 0.0f, 0.0f, 1.0f, 0.0f, 1.0f, 0.0f, f4, f5);
    }

    public static DecalSizeMust J(Height2 height2, float f, float f2, float f3, float f4, float f5) {
        return new DecalSizeMust(height2, false, f, f2, f3, 0.0f, 0.0f, -1.0f, 0.0f, 1.0f, 0.0f, f4, f5);
    }

    public static DecalSizeMust C(Height2 height2, float f, float f2, float f3, float f4, float f5) {
        return new DecalSizeMust(height2, false, f, f2, f3, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, f4, f5);
    }

    public static DecalSizeMust h(Height2 height2, float f, float f2, float f3, float f4, float f5) {
        return new DecalSizeMust(height2, false, f, f2, f3, -1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, f4, f5);
    }

    public static DecalSizeMust Y(Height2 height2, float f, float f2, float f3, float f4, float f5) {
        return new DecalSizeMust(height2, false, f, f2, f3, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, -1.0f, f4, f5);
    }

    public static DecalSizeMust p(Height2 height2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
        return new DecalSizeMust(height2, false, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11);
    }

    public static DecalSizeMust f(Height2 height2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
        return new DecalSizeMust(height2, true, f, f2, f3, f4, f5, f6, f7, f8, f9, Math.min(360.0f, f10), f11);
    }

    public DecalSizeMust O(float f, float f2) {
        this.near = -Math.abs(f);
        this.far = Math.abs(f2);
        return this;
    }

    public DecalSizeMust H(float f, float f2) {
        this.near = f;
        this.far = f2;
        return this;
    }

    public DecalSizeMust u(float f) {
        this.cosLimit = (float)Math.cos(Math.toRadians(Math.max(1.0f, Math.min(89.5f, f))));
        return this;
    }

    public DecalSizeMust T(float f) {
        this.offset = f;
        return this;
    }

    public DecalSizeMust R() {
        this.glow = true;
        return this;
    }

    public DecalSizeMust V(float f) {
        this.flat = Math.max(0.0f, Math.min(1.0f, f));
        return this;
    }

    public DecalSizeMust B(float f) {
        this.occlusion = Math.max(0.0f, Math.min(1.0f, f));
        return this;
    }

    DecalSizeMust g() {
        DecalSizeMust decalSizeMust = this.wrap ? new DecalSizeMust(this.canvas.b(), true, -this.cx, this.cy, this.cz, -this.dx, this.dy, this.dz, -this.ux, this.uy, this.uz, this.width, this.height) : new DecalSizeMust(this.canvas.b(), false, -this.cx, this.cy, this.cz, -this.dx, this.dy, this.dz, -this.ux, this.uy, this.uz, this.width, this.height);
        decalSizeMust.near = this.near;
        decalSizeMust.far = this.far;
        decalSizeMust.cosLimit = this.cosLimit;
        decalSizeMust.offset = this.offset;
        decalSizeMust.glow = this.glow;
        decalSizeMust.flat = this.flat;
        decalSizeMust.occlusion = this.occlusion;
        return decalSizeMust;
    }
}
