package krispy.util;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import krispy.util.Shade;
import krispy.util.Mixer;
import krispy.util.Width;
import net.minecraft.class_1923;
import net.minecraft.class_2338;

public final class Pattern {
    public final class_2338 anchor;
    public final Width pattern;
    public final LongSet chunks;

    public Pattern(class_2338 class_23382) {
        this.anchor = class_23382.method_10062();
        this.pattern = Mixer.create(class_23382.method_10063());
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        int n = (class_23382.method_10263() >> 4) - this.pattern.width() / 2;
        int n2 = (class_23382.method_10260() >> 4) - this.pattern.depth() / 2;
        for (Shade shade : this.pattern.cells()) {
            longOpenHashSet.add(class_1923.method_8331((int)(n + shade.x()), (int)(n2 + shade.z())));
        }
        this.chunks = LongSets.unmodifiable((LongSet)longOpenHashSet);
    }
}
