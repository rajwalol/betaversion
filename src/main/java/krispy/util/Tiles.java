package krispy.util;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import krispy.util.UsedFrame;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Tiles {
    private static final int CAPACITY = 512;
    private final LinkedHashMap<Long, UsedFrame> tiles = new LinkedHashMap(64, 0.75f, true);
    private long frame;

    Tiles() {
    }

    void beginFrame() {
        ++this.frame;
    }

    void clear() {
        this.tiles.clear();
    }

    int size() {
        return this.tiles.size();
    }

    UsedFrame get(long l, double d, double d2, double d3, double d4, double d5, int n) {
        UsedFrame usedFrame = this.tiles.get(l);
        if (usedFrame != null && usedFrame.matches(d, d2, d3, d4, d5, n)) {
            usedFrame.usedFrame = this.frame;
            return usedFrame;
        }
        UsedFrame usedFrame2 = new UsedFrame(d, d2, d3, d4, d5, n);
        usedFrame2.usedFrame = this.frame;
        if (usedFrame == null && this.tiles.size() >= 512) {
            Iterator<Map.Entry<Long, UsedFrame>> iterator = this.tiles.entrySet().iterator();
            Map.Entry<Long, UsedFrame> entry = iterator.next();
            if (entry.getValue().usedFrame >= this.frame - 1L) return usedFrame2;
            iterator.remove();
            this.tiles.put(l, usedFrame2);
            return usedFrame2;
        } else {
            this.tiles.put(l, usedFrame2);
        }
        return usedFrame2;
    }
}
