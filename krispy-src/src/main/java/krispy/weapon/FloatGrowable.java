package krispy.weapon;

import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.util.Arrays;

final class FloatGrowable
implements FloatConsumer {
    float[] a = new float[65536];
    int n;

    public FloatGrowable() {
    }

    public void accept(float f) {
        if (this.n == this.a.length) {
            this.a = Arrays.copyOf(this.a, this.a.length * 2);
        }
        this.a[this.n++] = f;
    }

    float[] toArray() {
        return Arrays.copyOf(this.a, this.n);
    }
}
