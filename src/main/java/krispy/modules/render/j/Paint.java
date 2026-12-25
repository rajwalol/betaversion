package krispy.modules.render.j;

import java.util.function.UnaryOperator;
import krispy.modules.render.j.Child10;
import krispy.modules.render.j.Child11;
import krispy.modules.render.j.Child4;
import krispy.modules.render.j.Child5;
import krispy.modules.render.j.Child6;
import krispy.modules.render.j.Child7;
import krispy.modules.render.j.Child8;
import krispy.modules.render.j.Child9;
import krispy.modules.render.j.Paints;
import krispy.modules.render.j.OcclusionWeight;
import krispy.modules.render.j.Mat3;
import krispy.modules.render.j.Fill;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public abstract class Paint {
    static final float FAR = 100000.0f;
    float minX = -100000.0f;
    float minY = -100000.0f;
    float minZ = -100000.0f;
    float maxX = 100000.0f;
    float maxY = 100000.0f;
    float maxZ = 100000.0f;
    Fill paint;

    protected Paint() {
    }

    public abstract float Q(float var1, float var2, float var3);

    float G(float f, float f2, float f3, float f4) {
        return this.Q(f, f2, f3);
    }

    float R(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        float f4 = this.Q(f, f2, f3);
        Fill.DEFAULT.B(f, f2, f3, occlusionWeight);
        return f4;
    }

    public final float I(float f, float f2, float f3, OcclusionWeight occlusionWeight) {
        if (this.paint == null) return this.R(f, f2, f3, occlusionWeight);
        float f4 = this.Q(f, f2, f3);
        this.paint.B(f, f2, f3, occlusionWeight);
        return f4;
    }

    protected final void c(float f, float f2, float f3, float f4, float f5, float f6) {
        this.minX = Math.min(f, f4);
        this.minY = Math.min(f2, f5);
        this.minZ = Math.min(f3, f6);
        this.maxX = Math.max(f, f4);
        this.maxY = Math.max(f2, f5);
        this.maxZ = Math.max(f3, f6);
    }

    final void i(Paint paint, float f) {
        if (!paint.M()) {
            this.minZ = -100000.0f;
            this.minY = -100000.0f;
            this.minX = -100000.0f;
            this.maxZ = 100000.0f;
            this.maxY = 100000.0f;
            this.maxX = 100000.0f;
            return;
        } else {
            this.c(paint.minX - f, paint.minY - f, paint.minZ - f, paint.maxX + f, paint.maxY + f, paint.maxZ + f);
        }
    }

    public final boolean M() {
        if (!(this.maxX - this.minX < 100000.0f)) return false;
        if (!(this.maxY - this.minY < 100000.0f)) return false;
        if (!(this.maxZ - this.minZ < 100000.0f)) return false;
        return true;
    }

    public final float o() {
        return this.minX;
    }

    public final float j() {
        return this.minY;
    }

    public final float Z() {
        return this.minZ;
    }

    public final float u() {
        return this.maxX;
    }

    public final float Y() {
        return this.maxY;
    }

    public final float p() {
        return this.maxZ;
    }

    Paint N(float f, float f2, float f3, float f4, float f5, float f6) {
        return this;
    }

    Paint h(UnaryOperator<Paint> unaryOperator) {
        return (Paint)unaryOperator.apply(this);
    }

    final Paint t(Paint paint) {
        if (paint.paint == null || this.paint != null) return this;
        this.paint = paint.paint;
        return this;
    }

    final float U(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = Math.max(0.0f, Math.max(this.minX - f4, f - this.maxX));
        float f8 = Math.max(0.0f, Math.max(this.minY - f5, f2 - this.maxY));
        float f9 = Math.max(0.0f, Math.max(this.minZ - f6, f3 - this.maxZ));
        return (float)Math.sqrt(f7 * f7 + f8 * f8 + f9 * f9);
    }

    final float a(float f, float f2, float f3) {
        float f5 = f < this.minX ? this.minX - f : (f > this.maxX ? f - this.maxX : 0.0f);
        float f4 = f2 < this.minY ? this.minY - f2 : (f2 > this.maxY ? f2 - this.maxY : 0.0f);
        float f6 = f3 < this.minZ ? this.minZ - f3 : (f3 > this.maxZ ? f3 - this.maxZ : 0.0f);
        return (float)Math.sqrt(f5 * f5 + f4 * f4 + f6 * f6);
    }

    public Paint n(int n) {
        this.paint = Fill.Z(n);
        return this;
    }

    public Paint l(Fill sx2) {
        this.paint = sx2;
        return this;
    }

    public Paint B(float f, float f2, float f3) {
        return new Child9(this, f, f2, f3);
    }

    public Paint J(float f, float f2, float f3) {
        return this.L(f, f2, f3, 0.0f, 0.0f, 0.0f);
    }

    public Paint L(float f, float f2, float f3, float f4, float f5, float f6) {
        return new Child5(this, Mat3.r(f, f2, f3), f4, f5, f6);
    }

    public Paint b(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return new Child5(this, Mat3.P(f, f2, f3, f4), f5, f6, f7);
    }

    public Paint S(float f) {
        return this.X(f, 0.0f, 0.0f, 0.0f);
    }

    public Paint X(float f, float f2, float f3, float f4) {
        return new Child8(this, f, f2, f3, f4);
    }

    public Paint s() {
        return new Child6(this, true);
    }

    public Paint A() {
        return new Child6(this, false);
    }

    public Paint C(float f) {
        return new Child4(this, f);
    }

    public Paint W(float f) {
        return new Child10(this, f);
    }

    public Paint g(float f, float f2) {
        return new Child7(this, f, f2);
    }

    public Paint D(float f, float f2, float f3) {
        return new Child11(this, f, f2, f3);
    }

    public Paint r(Paint ... paintArray) {
        return Paints.j(this.K(paintArray));
    }

    public Paint E(float f, Paint ... paintArray) {
        return Paints.O(f, this.K(paintArray));
    }

    public Paint P(Paint paint) {
        return Paints.V(this, paint);
    }

    public Paint V(float f, Paint paint) {
        return Paints.N(f, this, paint);
    }

    public Paint T(Paint paint) {
        return Paints.T(this, paint);
    }

    public Paint w(float f, Paint paint) {
        return Paints.R(f, this, paint);
    }

    private Paint[] K(Paint[] paintArray) {
        Paint[] paintArray2 = new Paint[paintArray.length + 1];
        paintArray2[0] = this;
        System.arraycopy(paintArray, 0, paintArray2, 1, paintArray.length);
        return paintArray2;
    }
}
