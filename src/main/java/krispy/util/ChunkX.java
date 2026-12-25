package krispy.util;

import net.minecraft.class_6606;

class ChunkX {
    public final int chunkX;
    public final int chunkZ;
    public final class_6606 data;

    public ChunkX(int chunkX, int chunkZ, class_6606 data) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.data = data;
    }

    public int chunkX() {
        return this.chunkX;
    }

    public int chunkZ() {
        return this.chunkZ;
    }

    public class_6606 data() {
        return this.data;
    }
}
