package krispy.util;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import krispy.util.ViewProjection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1923;
import net.minecraft.class_243;

@Environment(value=EnvType.CLIENT)
public final class AreasSize {
    private final DoubleArrayList areaX = new DoubleArrayList();
    private final DoubleArrayList areaZ = new DoubleArrayList();
    private int areasSize = -1;
    private int areasHash;
    private final LongOpenHashSet seen = new LongOpenHashSet();
    private final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    private final LongArrayList area = new LongArrayList();

    public void drawTracers(LongSet longSet, double d, int n) {
        if (longSet.isEmpty()) return;
        this.find(longSet);
        for (int i = 0; i < this.areaX.size(); ++i) {
            ViewProjection.draw(new class_243(this.areaX.getDouble(i), d, this.areaZ.getDouble(i)), n);
        }
    }

    private void find(LongSet longSet) {
        int n = longSet.hashCode();
        if (longSet.size() == this.areasSize && n == this.areasHash) return;
        this.areasSize = longSet.size();
        this.areasHash = n;
        this.areaX.clear();
        this.areaZ.clear();
        this.seen.clear();
        LongIterator longIterator = longSet.iterator();
        while (longIterator.hasNext()) {
            long l = longIterator.next();
            if (!this.seen.add(l)) continue;
            this.area.clear();
            this.queue.enqueue(l);
            double d = 0.0;
            double d2 = 0.0;
            while (!this.queue.isEmpty()) {
                long l2 = this.queue.dequeueLong();
                this.area.add(l2);
                int n2 = class_1923.method_8325((long)l2);
                int n3 = class_1923.method_8332((long)l2);
                d += (double)(n2 << 4) + 8.0;
                d2 += (double)(n3 << 4) + 8.0;
                for (int i = -1; i <= 1; ++i) {
                    for (int j = -1; j <= 1; ++j) {
                        long l3 = class_1923.method_8331((int)(n2 + i), (int)(n3 + j));
                        if (!longSet.contains(l3) || !this.seen.add(l3)) continue;
                        this.queue.enqueue(l3);
                    }
                }
            }
            double d3 = d / (double)this.area.size();
            double d4 = d2 / (double)this.area.size();
            if (!longSet.contains(class_1923.method_8331((int)((int)Math.floor(d3) >> 4), (int)((int)Math.floor(d4) >> 4)))) {
                double d5 = Double.MAX_VALUE;
                double d6 = d3;
                double d7 = d4;
                for (int i = 0; i < this.area.size(); ++i) {
                    double d8;
                    long l4 = this.area.getLong(i);
                    double d9 = (double)(class_1923.method_8325((long)l4) << 4) + 8.0;
                    double d10 = (d9 - d3) * (d9 - d3) + ((d8 = (double)(class_1923.method_8332((long)l4) << 4) + 8.0) - d4) * (d8 - d4);
                    if (!(d10 < d5)) continue;
                    d5 = d10;
                    d6 = d9;
                    d7 = d8;
                }
                d3 = d6;
                d4 = d7;
            }
            this.areaX.add(d3);
            this.areaZ.add(d4);
        }
    }
}
