package krispy.util;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import krispy.util.OriginX;
import krispy.util.PixelPerDepth;
import net.minecraft.class_12179;
import net.minecraft.class_12180;
import net.minecraft.class_1923;
import net.minecraft.class_238;
import net.minecraft.class_243;

public final class Visible {
    private final Long2FloatOpenHashMap visible = new Long2FloatOpenHashMap();
    private long last;

    public void draw(LongSet longSet, int n, float f) {
        float f2;
        long l = System.nanoTime();
        float f3 = f2 = this.last == 0L ? 0.016f : Math.min(0.08f, (float)(l - this.last) / 1.0E9f);
        if (this.last != 0L && l - this.last > 1000000000L) {
            this.visible.clear();
        }
        this.last = l;
        LongIterator object = longSet.iterator();
        while (object.hasNext()) {
            long l2 = object.nextLong();
            this.visible.putIfAbsent(l2, 0.0f);
        }
        PixelPerDepth pixelPerDepth = PixelPerDepth.forFrame(f);
        int n2 = 0;
        LongIterator longIterator = this.visible.keySet().iterator();
        while (longIterator.hasNext()) {
            double d;
            double d2;
            long l3 = longIterator.nextLong();
            float f4 = this.visible.get(l3);
            float f5 = longSet.contains(l3) ? 1.0f : 0.0f;
            if ((f4 += (f5 - f4) * (1.0f - (float)Math.exp(-10.0f * f2))) < 0.005f && f5 == 0.0f) {
                longIterator.remove();
                continue;
            }
            this.visible.put(l3, f4);
            double d3 = (class_1923.method_8325((long)l3) << 4) + 8;
            if (!OriginX.box(d3 - 8.0, 62.94, (d = (double)((class_1923.method_8332((long)l3) << 4) + 8)) - 8.0, d3 + 8.0, 63.14, d + 8.0) || n2++ >= 512) continue;
            double d4 = 6.8 * (0.85 + 0.15 * (double)f4);
            int n3 = (int)((float)(n >>> 24) * f4);
            int n4 = n3 << 24 | n & 0xFFFFFF;
            int n5 = Math.min(210, (int)(185.0f * f4)) << 24 | n & 0xFFFFFF;
            class_12180.method_75541((class_238)new class_238(d3 - d4, 63.04, d - d4, d3 + d4, 63.058, d + d4), (class_12179)class_12179.method_75539((int)n4)).method_75533();
            class_12180.method_75541((class_238)new class_238(d3 - d4 + 0.65, 63.06, d - d4 + 0.65, d3 + d4 - 0.65, 63.065, d + d4 - 0.65), (class_12179)class_12179.method_75539((int)((int)((double)n3 * 0.24) << 24 | n & 0xFFFFFF))).method_75533();
            for (int n6 : new int[]{-1, 1}) {
                for (int n7 : new int[]{-1, 1}) {
                    double d5 = d3 + (double)n6 * d4;
                    double d6 = d + (double)n7 * d4;
                    pixelPerDepth.line(new class_243(d5 - (double)n6 * 2.5, 63.089999999999996, d6), new class_243(d5, 63.089999999999996, d6), n5, 1.05f);
                    pixelPerDepth.line(new class_243(d5, 63.089999999999996, d6), new class_243(d5, 63.089999999999996, d6 - (double)n7 * 2.5), n5, 1.05f);
                }
            }
            double d7 = 1.15;
            class_243[] class_243Array = new class_243[]{new class_243(d3, 63.11, d - d7), new class_243(d3 + d7, 63.11, d), new class_243(d3, 63.11, d + d7), new class_243(d3 - d7, 63.11, d)};
            for (int n6 = 0; n6 < 4; ++n6) {
                pixelPerDepth.line(class_243Array[n6], class_243Array[n6 + 1 & 3], n5, 1.1f);
            }
        }
    }
}
