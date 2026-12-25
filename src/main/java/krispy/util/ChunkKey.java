package krispy.util;

import krispy.util.SkyMode;

class ChunkKey {
    public final long chunkKey;
    public final int sectionY;
    public final SkyMode track;

    public ChunkKey(long chunkKey, int sectionY, SkyMode track) {
        this.chunkKey = chunkKey;
        this.sectionY = sectionY;
        this.track = track;
    }

    public long chunkKey() {
        return this.chunkKey;
    }

    public int sectionY() {
        return this.sectionY;
    }

    public SkyMode track() {
        return this.track;
    }
}
