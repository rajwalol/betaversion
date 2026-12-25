package krispy.util;

import java.util.LinkedHashMap;
import java.util.Map;
import krispy.util.ChunkLightClassifier;
import krispy.util.ChunkColumnData;

class BoundedCache
extends LinkedHashMap<Long, ChunkColumnData> {
    final ChunkLightClassifier Z;

    BoundedCache(ChunkLightClassifier chunkLightClassifier, int n, float f, boolean bl) {
        super(n, f, bl);
        this.Z = chunkLightClassifier;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<Long,ChunkColumnData> entry) {
        if (this.size() <= 8192) return false;
        return true;
    }
}
