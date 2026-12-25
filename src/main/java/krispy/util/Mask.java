package krispy.util;

import java.util.List;
import krispy.util.Start;

class Mask {
    public final List<Start> mask;
    public final List<Start> core;

    public Mask(List<Start> mask, List<Start> core) {
        this.mask = mask;
        this.core = core;
    }

    public List<Start> mask() {
        return this.mask;
    }

    public List<Start> core() {
        return this.core;
    }
}
