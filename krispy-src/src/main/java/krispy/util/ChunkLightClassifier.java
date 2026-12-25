package krispy.util;

import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import krispy.util.ChunkKey;
import krispy.util.ChunkX;
import krispy.util.EmptyMask2;
import krispy.util.SkyMode;
import krispy.util.ChunkFoundListener;
import krispy.util.BoundedCache;
import krispy.util.ChunkColumnData;
import krispy.util.ChunkMasks;
import net.minecraft.class_6606;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChunkLightClassifier {
    private static final Logger g = LoggerFactory.getLogger("Krispy ChunkFinder");
    private static final int w = 1;
    private static final int E = 4096;
    private static final int M = 8192;
    private final Queue<ChunkX> V = new ConcurrentLinkedQueue<ChunkX>();
    private final Map<Long,ChunkColumnData> h = new BoundedCache(this, 256, 0.75f, true);
    private final Set<Long> q = new HashSet<Long>();
    private final Set<ChunkKey> Y = new HashSet<ChunkKey>();
    private final ChunkFoundListener r;
    private long U;
    private static final long jpcvZHhjrbZ = 7562832050578444845L;

    public ChunkLightClassifier(ChunkFoundListener mQ) {
        this.r = mQ;
    }

    public void T(int n, int n2, class_6606 class_66062) {
        if (class_66062 == null) return;
        this.V.offer(new ChunkX(n, n2, class_66062));
    }

    public void e() {
        this.V.clear();
        this.h.clear();
        this.q.clear();
        this.Y.clear();
    }

    public void C(int n, int n2) {
        long l = System.nanoTime() + 3000000L;
        for (int i = 0; i < 4096; ++i) {
            if (i > 0 && (i & 7) == 0 && System.nanoTime() >= l) {
                return;
            }
            ChunkX chunkX = this.V.poll();
            if (chunkX == null) {
                return;
            }
            this.h(chunkX, n, n2);
        }
    }

    private void h(ChunkX chunkX, int n, int n2) {
        long l = ChunkLightClassifier.i(chunkX.chunkX(), chunkX.chunkZ());
        ChunkColumnData dJ2 = this.h.get(l);
        if (dJ2 == null || dJ2.H != n || dJ2.s != n2) {
            dJ2 = new ChunkColumnData(n, n2);
            this.h.put(l, dJ2);
        }
        long l2 = ++this.U;
        try {
            ChunkMasks.F(chunkX.data(), dJ2, l2);
        }
        catch (Throwable throwable) {
            g.error("[Chunk Finder] Light classifier crashed on chunk " + chunkX.chunkX() + "," + chunkX.chunkZ(), throwable);
            return;
        }
        this.k(chunkX.chunkX(), chunkX.chunkZ(), l, dJ2, l2);
    }

    private void k(int n, int n2, long l, ChunkColumnData dJ2, long l2) {
        int n3;
        for (int i = 1; i <= dJ2.H && (n3 = (dJ2.s + i - 1) * 16) < 1; ++i) {
            if (dJ2.p[i] == l2) {
                this.J(SkyMode.SKY, n, n2, l, n3, dJ2.r[i]);
            }
            if (dJ2.L[i] != l2) continue;
            this.J(SkyMode.BLOCK, n, n2, l, n3, dJ2.F[i]);
        }
    }

    private void J(SkyMode k8, int n, int n2, long l, int n3, EmptyMask2 emptyMask2) {
        if (emptyMask2 != EmptyMask2.ZEROED_PRESENT && emptyMask2 != EmptyMask2.UNIFORM_MAX || !this.Y.add(new ChunkKey(l, n3, k8)) || !this.q.add(l)) return;
        this.r.onChunkFound(n, n2, n3);
    }

    private static long i(int n, int n2) {
        return (long)n & 0xFFFFFFFFL | ((long)n2 & 0xFFFFFFFFL) << 32;
    }
}
