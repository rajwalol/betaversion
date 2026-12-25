package krispy.weapon;

import krispy.weapon.Counter;

public interface Canvas {
    public void fill(float var1, float var2, float var3, float var4, int var5);

    public void gradientV(float var1, float var2, float var3, float var4, int var5, int var6);

    public void image(Counter var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10);

    public void push();

    public void pop();

    public void translate(float var1, float var2);

    public void rotate(float var1);

    public void scale(float var1, float var2);

    public void clip(float var1, float var2, float var3, float var4);

    public void unclip();

    default public void image(Counter counter, float f, float f2, float f3, float f4, int n) {
        this.image(counter, f, f2, f3, f4, 0.0f, 0.0f, 1.0f, 1.0f, n);
    }
}
