package krispy.util;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import krispy.util.OriginX;
import krispy.util.PixelPerDepth;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12179;
import net.minecraft.class_12180;
import net.minecraft.class_1923;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_9848;

@Environment(value=EnvType.CLIENT)
public final class ChunkOutlineRenderer {
    public static final double MARKER_Y = 63.0;
    private static final float EDGE_SHADE = 0.77f;
    private static final float LINE_WIDTH = 1.5f;

    private ChunkOutlineRenderer() {
    }

    public static void draw(LongSet longSet, int n, float f) {
        if (longSet.isEmpty()) return;
        class_12179 class_121792 = class_12179.method_75539((int)n);
        int n2 = class_9848.method_61330((int)Math.min(255, class_9848.method_61320((int)n) * 3 / 2), (int)class_9848.method_61321((int)n, 0.77f));
        PixelPerDepth pixelPerDepth = PixelPerDepth.forFrame(f);
        LongIterator longIterator = longSet.iterator();
        while (longIterator.hasNext()) {
            double d;
            double d2;
            int n3;
            double d3;
            long l = longIterator.next();
            int n4 = class_1923.method_8325((long)l);
            double d4 = n4 << 4;
            if (!OriginX.box(d4, 63.0, d3 = (double)((n3 = class_1923.method_8332((long)l)) << 4), d2 = d4 + 16.0, 63.0, d = d3 + 16.0)) continue;
            class_12180.method_75541((class_238)new class_238(d4, 63.0, d3, d2, 63.0, d), (class_12179)class_121792).method_75533();
            if (!longSet.contains(class_1923.method_8331((int)n4, (int)(n3 - 1)))) {
                ChunkOutlineRenderer.edge(pixelPerDepth, d4, d3, d2, d3, n2);
            }
            if (!longSet.contains(class_1923.method_8331((int)n4, (int)(n3 + 1)))) {
                ChunkOutlineRenderer.edge(pixelPerDepth, d4, d, d2, d, n2);
            }
            if (!longSet.contains(class_1923.method_8331((int)(n4 - 1), (int)n3))) {
                ChunkOutlineRenderer.edge(pixelPerDepth, d4, d3, d4, d, n2);
            }
            if (longSet.contains(class_1923.method_8331((int)(n4 + 1), (int)n3))) continue;
            ChunkOutlineRenderer.edge(pixelPerDepth, d2, d3, d2, d, n2);
        }
    }

    private static void edge(PixelPerDepth pixelPerDepth, double d, double d2, double d3, double d4, int n) {
        pixelPerDepth.line(new class_243(d, 63.0, d2), new class_243(d3, 63.0, d4), n, 1.5f);
    }
}
