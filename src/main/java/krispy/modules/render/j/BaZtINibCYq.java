package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
class BaZtINibCYq {
    public final double cost;
    public final int from;
    public final int to;
    public final int vf;
    public final int vt;

    public BaZtINibCYq(double cost, int from, int to, int vf, int vt) {
        this.cost = cost;
        this.from = from;
        this.to = to;
        this.vf = vf;
        this.vt = vt;
    }

    public double cost() {
        return this.cost;
    }

    public int from() {
        return this.from;
    }

    public int to() {
        return this.to;
    }

    public int vf() {
        return this.vf;
    }

    public int vt() {
        return this.vt;
    }
    private static int BAZtINibCYq;
}
