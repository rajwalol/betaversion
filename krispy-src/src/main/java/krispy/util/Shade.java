package krispy.util;

public class Shade {
    public final int x;
    public final int z;
    public final int shade;

    public Shade(int x, int z, int shade) {
        this.x = x;
        this.z = z;
        this.shade = shade;
    }

    public int x() {
        return this.x;
    }

    public int z() {
        return this.z;
    }

    public int shade() {
        return this.shade;
    }
}
