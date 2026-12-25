package krispy.util;

import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Objects;
import krispy.event.WorldRenderEvent;
import krispy.util.Color;
import krispy.util.InverseProjectionScratch;
import krispy.util.Start;
import net.minecraft.class_1923;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class CachedThickness {
    private final ArrayList<Color> boxes = new ArrayList();
    private final ArrayList<Start> lines = new ArrayList();
    private final LongOpenHashSet cachedChunks = new LongOpenHashSet();
    private java.awt.Color cachedFill;
    private java.awt.Color cachedEdge;
    private float cachedWidth;
    private double cachedY;
    private double cachedThickness;

    public void draw(WorldRenderEvent worldRenderEvent, LongSet longSet, java.awt.Color color, java.awt.Color color2, float f) {
        this.draw(worldRenderEvent, longSet, color, color2, f, 63.0, 0.025);
    }

    public void draw(WorldRenderEvent worldRenderEvent, LongSet longSet, java.awt.Color color, java.awt.Color color2, float f, double d, double d2) {
        if (longSet.isEmpty() || color.getAlpha() == 0) {
            return;
        }
        class_4184 class_41842 = InverseProjectionScratch.getCamera();
        if (class_41842 == null || !class_41842.method_19332()) {
            return;
        }
        this.prepare(longSet, color, color2, f, d, d2);
        class_4587 class_45872 = worldRenderEvent.matrixStack;
        class_45872.method_22903();
        try {
            InverseProjectionScratch.applyCameraTransform(class_45872, class_41842);
            InverseProjectionScratch.renderFilledBoxes(class_45872, this.boxes);
            if (this.lines.isEmpty()) return;
            InverseProjectionScratch.renderLines(class_45872, this.lines);
            return;
        }
        finally {
            class_45872.method_22909();
        }
    }

    private void prepare(LongSet longSet, java.awt.Color color, java.awt.Color color2, float f, double d, double d2) {
        int n;
        int n2;
        if (color.equals(this.cachedFill) && Objects.equals(color2, this.cachedEdge) && f == this.cachedWidth && d == this.cachedY && d2 == this.cachedThickness && this.cachedChunks.equals((Object)longSet)) {
            return;
        }
        this.cachedChunks.clear();
        this.cachedChunks.addAll((LongCollection)longSet);
        this.cachedFill = color;
        this.cachedEdge = color2;
        this.cachedWidth = f;
        this.cachedY = d;
        this.cachedThickness = d2;
        this.boxes.clear();
        this.lines.clear();
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet((LongCollection)longSet);
        while (!longOpenHashSet.isEmpty()) {
            long l = longOpenHashSet.iterator().nextLong();
            int n3 = class_1923.method_8325((long)l);
            int n4 = class_1923.method_8332((long)l);
            int n5 = n3;
            n2 = n3;
            n = n4;
            int n6 = n4;
            while (longOpenHashSet.contains(class_1923.method_8331((int)(n5 - 1), (int)n4))) {
                --n5;
            }
            while (longOpenHashSet.contains(class_1923.method_8331((int)(n2 + 1), (int)n4))) {
                ++n2;
            }
            while (CachedThickness.hasRow((LongSet)longOpenHashSet, n5, n2, n - 1)) {
                --n;
            }
            while (CachedThickness.hasRow((LongSet)longOpenHashSet, n5, n2, n6 + 1)) {
                ++n6;
            }
            for (int i = n5; i <= n2; ++i) {
                for (int j = n; j <= n6; ++j) {
                    longOpenHashSet.remove(class_1923.method_8331((int)i, (int)j));
                }
            }
            this.boxes.add(new Color((double)n5 * 16.0, d, (double)n * 16.0, (double)(n2 + 1) * 16.0, d + d2, (double)(n6 + 1) * 16.0, color));
        }
        if (color2 == null || color2.getAlpha() == 0) {
            return;
        }
        LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
        LongOpenHashSet longOpenHashSet3 = new LongOpenHashSet();
        LongIterator longIterator = longSet.iterator();
        while (longIterator.hasNext()) {
            long l = (Long)longIterator.next();
            n2 = class_1923.method_8325((long)l);
            n = class_1923.method_8332((long)l);
            longOpenHashSet2.add(l);
            longOpenHashSet3.add(class_1923.method_8331((int)n, (int)n2));
            if (!longSet.contains(class_1923.method_8331((int)n2, (int)(n + 1)))) {
                longOpenHashSet2.add(class_1923.method_8331((int)n2, (int)(n + 1)));
            }
            if (longSet.contains(class_1923.method_8331((int)(n2 + 1), (int)n))) continue;
            longOpenHashSet3.add(class_1923.method_8331((int)n, (int)(n2 + 1)));
        }
        this.mergeLines(longOpenHashSet2, false, d + d2 + 0.003, color2, f);
        this.mergeLines(longOpenHashSet3, true, d + d2 + 0.003, color2, f);
    }

    private static boolean hasRow(LongSet longSet, int n, int n2, int n3) {
        for (int i = n; i <= n2; ++i) {
            if (longSet.contains(class_1923.method_8331((int)i, (int)n3))) continue;
            return false;
        }
        return true;
    }

    private void mergeLines(LongOpenHashSet longOpenHashSet, boolean bl, double d, java.awt.Color color, float f) {
        while (!longOpenHashSet.isEmpty()) {
            long l = longOpenHashSet.iterator().nextLong();
            int n = class_1923.method_8325((long)l);
            int n2 = class_1923.method_8332((long)l);
            int n3 = n;
            int n4 = n;
            while (longOpenHashSet.contains(class_1923.method_8331((int)(n3 - 1), (int)n2))) {
                --n3;
            }
            while (longOpenHashSet.contains(class_1923.method_8331((int)(n4 + 1), (int)n2))) {
                ++n4;
            }
            for (int i = n3; i <= n4; ++i) {
                longOpenHashSet.remove(class_1923.method_8331((int)i, (int)n2));
            }
            class_243 class_2432 = bl ? new class_243((double)n2 * 16.0, d, (double)n3 * 16.0) : new class_243((double)n3 * 16.0, d, (double)n2 * 16.0);
            class_243 class_2433 = bl ? new class_243((double)n2 * 16.0, d, (double)(n4 + 1) * 16.0) : new class_243((double)(n4 + 1) * 16.0, d, (double)n2 * 16.0);
            this.lines.add(new Start(class_2432, class_2433, color, f));
        }
    }
}
