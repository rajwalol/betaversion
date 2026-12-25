package krispy.modules.render.j;

import krispy.modules.render.j.Child;
import krispy.modules.render.j.Child2;
import krispy.modules.render.j.Child3;
import krispy.modules.render.j.Circle;
import krispy.modules.render.j.Count;
import krispy.modules.render.j.Field;
import krispy.modules.render.j.RoundedRect;
import krispy.modules.render.j.Kids;
import krispy.modules.render.j.Mode;
import krispy.modules.render.j.Rmin;
import krispy.modules.render.j.Size;
import krispy.modules.render.j.DistanceFn;
import krispy.modules.render.j.Polygon;
import krispy.modules.render.j.Disc;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public abstract class MinX {
    static final float FAR = 100000.0f;
    float minX = -100000.0f;
    float minY = -100000.0f;
    float maxX = 100000.0f;
    float maxY = 100000.0f;

    protected MinX() {
    }

    public abstract float d(float var1, float var2);

    protected final void L(float f, float f2, float f3, float f4) {
        this.minX = Math.min(f, f3);
        this.minY = Math.min(f2, f4);
        this.maxX = Math.max(f, f3);
        this.maxY = Math.max(f2, f4);
    }

    public final float M() {
        return this.minX;
    }

    public final float W() {
        return this.minY;
    }

    public final float v() {
        return this.maxX;
    }

    public final float Z() {
        return this.maxY;
    }

    public static MinX R(float f, float f2, float f3) {
        return new Disc(f, f2, f3);
    }

    public static MinX f(float f, float f2, float f3, float f4) {
        return new Rmin(f, f2, f3, f4);
    }

    public static MinX J(float f, float f2, float f3, float f4, float f5) {
        return new RoundedRect(f, f2, f3, f4, f5);
    }

    public static MinX B(float f, float f2, float f3, float f4, float f5) {
        return new Circle(f, f2, f5 * 0.5f, f3, f4, f5 * 0.5f);
    }

    public static MinX D(float f, float f2, float f3, float f4, float f5, float f6) {
        return new Circle(f, f2, f3 * 0.5f, f4, f5, f6 * 0.5f);
    }

    public static MinX h(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new Count(new float[]{f, f2, f3, f4, f5, f6}, f7 * 0.5f, f8 * 0.5f, true);
    }

    public static MinX i(float f, float f2, float ... fArray) {
        return new Count(fArray, f * 0.5f, f2 * 0.5f, false);
    }

    public static MinX c(float ... fArray) {
        return new Polygon(fArray);
    }

    public static MinX q(float f, float f2, float f3, float f4, float f5, float f6) {
        int n = Math.max(3, (int)Math.ceil(Math.abs(f5 - f4) / 20.0f) + 1);
        float[] fArray = new float[(n + 1) * 2];
        for (int i = 0; i <= n; ++i) {
            double d = Math.toRadians(f4 + (f5 - f4) * (float)i / (float)n);
            fArray[i * 2] = f + f3 * (float)Math.cos(d);
            fArray[i * 2 + 1] = f2 + f3 * (float)Math.sin(d);
        }
        return new Count(fArray, f6 * 0.5f, f6 * 0.5f, false);
    }

    public static MinX t(float f, float f2, float f3, float f4, int n) {
        float[] fArray = new float[n * 4];
        for (int i = 0; i < n * 2; ++i) {
            double d = Math.PI * (double)i / (double)n - 1.5707963267948966;
            float f5 = (i & 1) == 0 ? f3 : f4;
            fArray[i * 2] = f + f5 * (float)Math.cos(d);
            fArray[i * 2 + 1] = f2 + f5 * (float)Math.sin(d);
        }
        return new Polygon(fArray);
    }

    public static MinX k(float f, float f2, float f3) {
        return new Size(f, f2, f3);
    }

    public static MinX P(DistanceFn c92, float f, float f2, float f3, float f4) {
        return new Field(c92, f, f2, f3, f4);
    }

    public static MinX K(MinX ... minXArray) {
        return minXArray.length == 1 ? minXArray[0] : new Kids(0.0f, minXArray);
    }

    public static MinX n(float f, MinX ... minXArray) {
        return minXArray.length == 1 ? minXArray[0] : new Kids(f, minXArray);
    }

    public MinX j(MinX minX) {
        return new Kids(0.0f, new MinX[]{this, minX});
    }

    public MinX H(float f, MinX minX) {
        return new Kids(f, new MinX[]{this, minX});
    }

    public MinX o(MinX minX) {
        return new Mode(this, minX, 1, 0.0f);
    }

    public MinX F(float f, MinX minX) {
        return new Mode(this, minX, 1, f);
    }

    public MinX m(MinX minX) {
        return new Mode(this, minX, 2, 0.0f);
    }

    public MinX A(float f, MinX minX) {
        return new Mode(this, minX, 2, f);
    }

    public MinX O(float f) {
        return new Child2(this, f, false);
    }

    public MinX l(float f) {
        return new Child2(this, f * 0.5f, true);
    }

    public MinX Y(float f, float f2) {
        return new Child(this, 1.0f, 0.0f, f, f2, 0.0f, 0.0f, 1.0f);
    }

    public MinX s(float f, float f2, float f3) {
        double d = Math.toRadians(f);
        return new Child(this, (float)Math.cos(d), (float)Math.sin(d), 0.0f, 0.0f, f2, f3, 1.0f);
    }

    public MinX U(float f, float f2, float f3) {
        return new Child(this, 1.0f, 0.0f, 0.0f, 0.0f, f2, f3, f);
    }

    public MinX I(float f) {
        return new Child3(this, f);
    }

    static float N(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        float f2 = Math.min(f, 1.0f);
        return f2;
    }
}
