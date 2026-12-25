package krispy.util;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import krispy.util.Mask;
import krispy.util.Start;
import krispy.util.Strength;
import net.minecraft.class_243;

public final class Cache {
    private static final int MAX_CACHE = 4096;
    private static final int[] EDGES = new int[]{0, 1, 1, 3, 3, 2, 2, 0, 4, 5, 5, 7, 7, 6, 6, 4, 0, 4, 1, 5, 2, 6, 3, 7};
    private final LinkedHashMap<Strength, Mask> cache = new LinkedHashMap(256, 0.75f, true);

    public void clear() {
        this.cache.clear();
    }

    public void append(List<Start> list, List<Start> list2, double d, double d2, double d3, double d4, double d5, double d6, Color color, int n) {
        if (color.getAlpha() == 0 || n <= 0) {
            return;
        }
        Strength strength = new Strength(d, d2, d3, d4, d5, d6, color.getRGB(), Math.min(100, n));
        Mask mask = this.cache.get(strength);
        if (mask == null) {
            mask = Cache.build(strength);
            if (this.cache.size() >= 4096) {
                this.cache.remove(this.cache.keySet().iterator().next());
            }
            this.cache.put(strength, mask);
        }
        if (mask.mask().isEmpty()) return;
        list.addAll(mask.mask());
        list2.addAll(mask.core());
    }

    private static Mask build(Strength strength) {
        Color color = new Color(strength.color(), true);
        double d = Math.min(1.0, (double)color.getAlpha() / 53.0);
        class_243[] class_243Array = new class_243[]{new class_243(strength.x1(), strength.y1(), strength.z1()), new class_243(strength.x2(), strength.y1(), strength.z1()), new class_243(strength.x1(), strength.y1(), strength.z2()), new class_243(strength.x2(), strength.y1(), strength.z2()), new class_243(strength.x1(), strength.y2(), strength.z1()), new class_243(strength.x2(), strength.y2(), strength.z1()), new class_243(strength.x1(), strength.y2(), strength.z2()), new class_243(strength.x2(), strength.y2(), strength.z2())};
        ArrayList<Start> arrayList = new ArrayList<Start>(12);
        ArrayList<Start> arrayList2 = new ArrayList<Start>(12);
        int n = (int)Math.round(230.0 * d);
        int n2 = (int)Math.round(180.0 * d * (double)strength.strength() / 100.0);
        if (n <= 0) return new Mask(List.copyOf(arrayList), List.copyOf(arrayList2));
        Color color2 = new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
        Color color3 = new Color(Cache.lift(color.getRed(), 0.1), Cache.lift(color.getGreen(), 0.1), Cache.lift(color.getBlue(), 0.1), n2);
        for (int i = 0; i < EDGES.length; i += 2) {
            class_243 class_2432 = class_243Array[EDGES[i]];
            class_243 class_2433 = class_243Array[EDGES[i + 1]];
            arrayList.add(new Start(class_2432, class_2433, color2, 3.2f));
            if (n2 <= 0) continue;
            arrayList2.add(new Start(class_2432, class_2433, color3, 1.05f));
        }
        return new Mask(List.copyOf(arrayList), List.copyOf(arrayList2));
    }

    private static int lift(int n, double d) {
        return Math.min(255, (int)Math.round((double)n + (double)(255 - n) * d));
    }
}
