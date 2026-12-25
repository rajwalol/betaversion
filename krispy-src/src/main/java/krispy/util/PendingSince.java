package krispy.util;

import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import krispy.util.Outline;
import krispy.util.PixelPerDepth;
import krispy.util.Tiles;
import krispy.util.UsedFrame;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12175;
import net.minecraft.class_12180;
import net.minecraft.class_1923;
import net.minecraft.class_243;
import net.minecraft.class_9848;

@Environment(value=EnvType.CLIENT)
public final class PendingSince {
    public static final double MARKER_Y = 63.0;
    private static final float EDGE_SHADE = 0.77f;
    private static final float LINE_WIDTH = 1.5f;
    private static final double CORNER_RADIUS = 2.0;
    private static final int ARC_SEGMENTS = 4;
    private static final float GROW_SECONDS = 0.3f;
    private static final float SHRINK_SECONDS = 0.25f;
    private static final float SETTLE_SECONDS = 0.25f;
    private static final float MAX_WAIT_SECONDS = 1.0f;
    private static final float RESET_GAP_SECONDS = 0.5f;
    private final Long2FloatOpenHashMap shown = new Long2FloatOpenHashMap();
    private final LongOpenHashSet pending = new LongOpenHashSet();
    private final LongOpenHashSet done = new LongOpenHashSet();
    private final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    private final LongArrayList group = new LongArrayList();
    private final Tiles mobileTiles = new Tiles();
    private long lastNanos;
    private long pendingSince;
    private long lastAdded;

    public void draw(LongSet longSet, int n, float f) {
        boolean bl = true;
        if (bl) {
            this.mobileTiles.beginFrame();
        } else {
            this.mobileTiles.clear();
        }
        long l = System.nanoTime();
        float f2 = this.lastNanos == 0L ? 0.0f : (float)(l - this.lastNanos) / 1.0E9f;
        this.lastNanos = l;
        if (f2 > 0.5f) {
            this.shown.clear();
            this.pending.clear();
            this.mobileTiles.clear();
        }
        this.collect(longSet, l);
        this.step(longSet, f2);
        if (this.shown.isEmpty()) {
            this.mobileTiles.clear();
            return;
        } else {
            int n2 = class_9848.method_61330((int)Math.min(255, class_9848.method_61320((int)n) * 3 / 2), (int)class_9848.method_61321((int)n, 0.77f));
            PixelPerDepth pixelPerDepth = PixelPerDepth.forFrame(f);
            this.done.clear();
            LongIterator longIterator = this.shown.keySet().iterator();
            while (longIterator.hasNext()) {
                long l2 = longIterator.nextLong();
                if (!this.done.add(l2)) continue;
                this.drawGroup(pixelPerDepth, longSet, l2, n, n2);
            }
        }
    }

    private void collect(LongSet longSet, long l) {
        LongIterator longIterator = longSet.iterator();
        while (longIterator.hasNext()) {
            long l2 = longIterator.nextLong();
            if (this.shown.containsKey(l2) || this.pending.contains(l2)) continue;
            if (this.pending.isEmpty()) {
                this.pendingSince = l;
            }
            this.pending.add(l2);
            this.lastAdded = l;
        }
        longIterator = this.pending.iterator();
        while (longIterator.hasNext()) {
            if (longSet.contains(longIterator.nextLong())) continue;
            longIterator.remove();
        }
        if (this.pending.isEmpty() || (float)(l - this.lastAdded) / 1.0E9f < 0.25f && (float)(l - this.pendingSince) / 1.0E9f < 1.0f) return;
        longIterator = this.pending.iterator();
        while (longIterator.hasNext()) {
            this.shown.put(longIterator.nextLong(), 0.0f);
        }
        this.pending.clear();
    }

    private void step(LongSet longSet, float f) {
        ObjectIterator objectIterator = this.shown.long2FloatEntrySet().fastIterator();
        while (objectIterator.hasNext()) {
            Long2FloatMap.Entry entry = (Long2FloatMap.Entry)objectIterator.next();
            if (longSet.contains(entry.getLongKey())) {
                entry.setValue(Math.min(1.0f, entry.getFloatValue() + f / 0.3f));
                continue;
            }
            float f2 = entry.getFloatValue() - f / 0.25f;
            if (f2 <= 0.0f) {
                objectIterator.remove();
                continue;
            }
            entry.setValue(f2);
        }
    }

    private void drawGroup(PixelPerDepth pixelPerDepth, LongSet longSet, long l, int n, int n2) {
        float f = this.shown.get(l);
        boolean bl = longSet.contains(l);
        this.group.clear();
        this.queue.enqueue(l);
        double d = 0.0;
        double d2 = 0.0;
        while (!this.queue.isEmpty()) {
            long l2 = this.queue.dequeueLong();
            this.group.add(l2);
            int n3 = class_1923.method_8325((long)l2);
            int n4 = class_1923.method_8332((long)l2);
            d += (double)(n3 << 4) + 8.0;
            d2 += (double)(n4 << 4) + 8.0;
            this.visit(longSet, class_1923.method_8331((int)n3, (int)(n4 - 1)), f, bl);
            this.visit(longSet, class_1923.method_8331((int)n3, (int)(n4 + 1)), f, bl);
            this.visit(longSet, class_1923.method_8331((int)(n3 - 1), (int)n4), f, bl);
            this.visit(longSet, class_1923.method_8331((int)(n3 + 1), (int)n4), f, bl);
        }
        float f2 = PendingSince.easeOut(f);
        if (f2 <= 0.001f) return;
        double d3 = d / (double)this.group.size();
        double d4 = d2 / (double)this.group.size();
        int n5 = f2 >= 1.0f ? n : PendingSince.fade(n, f2);
        int n6 = f2 >= 1.0f ? n2 : PendingSince.fade(n2, f2);
        for (int i = 0; i < this.group.size(); ++i) {
            boolean bl2;
            long l3 = this.group.getLong(i);
            int n7 = class_1923.method_8325((long)l3);
            int n8 = class_1923.method_8332((long)l3);
            double d5 = d3 + ((double)(n7 << 4) - d3) * (double)f2;
            double d6 = d4 + ((double)(n8 << 4) - d4) * (double)f2;
            double d7 = d5 + 16.0 * (double)f2;
            double d8 = d6 + 16.0 * (double)f2;
            boolean bl3 = !this.joined(longSet, class_1923.method_8331((int)n7, (int)(n8 - 1)), f, bl);
            boolean bl4 = !this.joined(longSet, class_1923.method_8331((int)n7, (int)(n8 + 1)), f, bl);
            boolean bl5 = !this.joined(longSet, class_1923.method_8331((int)(n7 - 1), (int)n8), f, bl);
            boolean bl6 = bl2 = !this.joined(longSet, class_1923.method_8331((int)(n7 + 1), (int)n8), f, bl);
            if (f2 >= 1.0f) {
                int n9;
                int n10 = (bl3 ? 1 : 0) | (bl4 ? 2 : 0) | (bl5 ? 4 : 0) | (bl2 ? 8 : 0);
                UsedFrame usedFrame = this.mobileTiles.get(l3, d5, d6, d7, d8, 2.0 * (double)f2, n10);
                for (n9 = 0; n9 < usedFrame.curves.length; n9 += 2) {
                    pixelPerDepth.line(usedFrame.curves[n9], usedFrame.curves[n9 + 1], n6, 1.5f);
                }
                class_12180.method_75553((class_12175)new Outline(usedFrame.outline, n5)).method_75533();
                for (n9 = 0; n9 < usedFrame.edges.length; n9 += 2) {
                    pixelPerDepth.line(usedFrame.edges[n9], usedFrame.edges[n9 + 1], n6, 1.5f);
                }
                continue;
            }
            PendingSince.tile(pixelPerDepth, d5, d6, d7, d8, 2.0 * (double)f2, bl3, bl4, bl5, bl2, n5, n6);
        }
    }

    private void visit(LongSet longSet, long l, float f, boolean bl) {
        if (!this.joined(longSet, l, f, bl) || !this.done.add(l)) return;
        this.queue.enqueue(l);
    }

    private boolean joined(LongSet longSet, long l, float f, boolean bl) {
        if (!this.shown.containsKey(l)) return false;
        if (this.shown.get(l) != f) return false;
        if (longSet.contains(l) != bl) return false;
        return true;
    }

    private static void tile(PixelPerDepth pixelPerDepth, double d, double d2, double d3, double d4, double d5, boolean bl, boolean bl2, boolean bl3, boolean bl4, int n, int n2) {
        double d6 = bl && bl3 ? d5 : 0.0;
        double d7 = bl && bl4 ? d5 : 0.0;
        double d8 = bl2 && bl4 ? d5 : 0.0;
        double d9 = bl2 && bl3 ? d5 : 0.0;
        ArrayList<class_243> arrayList = new ArrayList<class_243>(20);
        PendingSince.corner(arrayList, pixelPerDepth, d + d6, d2 + d6, d6, 180.0, n2);
        PendingSince.corner(arrayList, pixelPerDepth, d3 - d7, d2 + d7, d7, 270.0, n2);
        PendingSince.corner(arrayList, pixelPerDepth, d3 - d8, d4 - d8, d8, 0.0, n2);
        PendingSince.corner(arrayList, pixelPerDepth, d + d9, d4 - d9, d9, 90.0, n2);
        class_12180.method_75553((class_12175)new Outline(arrayList.toArray(new class_243[0]), n)).method_75533();
        if (bl) {
            PendingSince.edge(pixelPerDepth, d + d6, d2, d3 - d7, d2, n2);
        }
        if (bl2) {
            PendingSince.edge(pixelPerDepth, d + d9, d4, d3 - d8, d4, n2);
        }
        if (bl3) {
            PendingSince.edge(pixelPerDepth, d, d2 + d6, d, d4 - d9, n2);
        }
        if (!bl4) return;
        PendingSince.edge(pixelPerDepth, d3, d2 + d7, d3, d4 - d8, n2);
    }

    private static void corner(List<class_243> list, PixelPerDepth pixelPerDepth, double d, double d2, double d3, double d4, int n) {
        if (d3 <= 0.0) {
            list.add(new class_243(d, 63.0, d2));
            return;
        } else {
            class_243 class_2432 = null;
            for (int i = 0; i <= 4; ++i) {
                double d5 = Math.toRadians(d4 + 90.0 * (double)i / 4.0);
                class_243 class_2433 = new class_243(d + Math.cos(d5) * d3, 63.0, d2 + Math.sin(d5) * d3);
                list.add(class_2433);
                if (class_2432 != null) {
                    pixelPerDepth.line(class_2432, class_2433, n, 1.5f);
                }
                class_2432 = class_2433;
            }
        }
    }

    private static float easeOut(float f) {
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2;
    }

    public static int fade(int n, float f) {
        return class_9848.method_61330((int)Math.round((float)class_9848.method_61320((int)n) * f), (int)n);
    }

    private static void edge(PixelPerDepth pixelPerDepth, double d, double d2, double d3, double d4, int n) {
        pixelPerDepth.line(new class_243(d, 63.0, d2), new class_243(d3, 63.0, d4), n, 1.5f);
    }
}
