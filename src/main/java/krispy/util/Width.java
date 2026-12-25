package krispy.util;

import java.util.List;
import krispy.util.Shade;

public class Width {
    public final int width;
    public final int depth;
    public final List<Shade> cells;

    public Width(int width, int depth, List<Shade> cells) {
        this.width = width;
        this.depth = depth;
        this.cells = cells;
    }

    public int width() {
        return this.width;
    }

    public int depth() {
        return this.depth;
    }

    public List<Shade> cells() {
        return this.cells;
    }
    public boolean has(int n, int n2) {
        for (Shade shade : this.cells) {
            if (shade.x() != n || shade.z() != n2) continue;
            return true;
        }
        return false;
    }
}
