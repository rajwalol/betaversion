package krispy.modules.render.y;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2480;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;

public final class Selected {
    private final Set<class_2248> selected;
    private final Executor executor;
    private final Map<Long, Set<class_2338>> found = new ConcurrentHashMap<Long, Set<class_2338>>();
    private volatile boolean active = true;

    public Selected(Collection<class_2248> collection, Executor executor) {
        this.selected = Set.copyOf(collection);
        this.executor = executor;
    }

    public static class_2248 S(class_2248 class_22482) {
        return class_22482 instanceof class_2480 ? class_2246.field_10603 : class_22482;
    }

    public boolean W(class_2680 class_26802) {
        return this.selected.contains(Selected.S(class_26802.method_26204()));
    }

    public Map<Long, Set<class_2338>> X() {
        return this.found;
    }

    public void G(class_2818 class_28182) {
        this.executor.execute(() -> this.lmbd$scanAsync$0(class_28182));
    }

    public void I(class_2818 class_28182) {
        if (!this.active) {
            return;
        }
        ConcurrentHashMap.KeySetView keySetView = ConcurrentHashMap.newKeySet();
        class_1923 class_19232 = class_28182.method_12004();
        class_2826[] class_2826Array = class_28182.method_12006();
        for (int i = 0; i < class_2826Array.length; ++i) {
            class_2826 class_28262 = class_2826Array[i];
            if (class_28262 == null || class_28262.method_38292() || !class_28262.method_19523(this::W)) continue;
            int n = class_28182.method_31604(i) << 4;
            for (int j = 0; j < 16; ++j) {
                for (int k = 0; k < 16; ++k) {
                    for (int i2 = 0; i2 < 16; ++i2) {
                        if (!this.W(class_28262.method_12254(j, k, i2))) continue;
                        keySetView.add(new class_2338(class_19232.method_8326() + j, n + k, class_19232.method_8328() + i2));
                    }
                }
            }
        }
        Selected selected = this;
        synchronized (selected) {
            if (!this.active) {
                return;
            }
            if (keySetView.isEmpty()) {
                this.found.remove(class_19232.method_8324());
            } else {
                this.found.put(class_19232.method_8324(), keySetView);
            }
            return;
        }
    }

    public void M(class_2338 class_23382, class_2680 class_26802) {
        if (!this.active) {
            return;
        }
        long l = class_1923.method_8331((int)(class_23382.method_10263() >> 4), (int)(class_23382.method_10260() >> 4));
        if (this.W(class_26802)) {
            this.found.computeIfAbsent(l, Selected::lmbd$onBlockUpdate$0).add(class_23382.method_10062());
            return;
        } else {
            Set<class_2338> set = this.found.get(l);
            if (set == null) return;
            set.remove(class_23382);
        }
    }

    public synchronized void Y() {
        this.active = false;
        this.found.clear();
    }

    private static Set lmbd$onBlockUpdate$0(Long l) {
        return ConcurrentHashMap.newKeySet();
    }

    private void lmbd$scanAsync$0(class_2818 class_28182) {
        this.I(class_28182);
    }
}
