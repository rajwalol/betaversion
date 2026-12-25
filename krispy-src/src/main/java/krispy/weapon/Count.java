package krispy.weapon;

import com.mojang.blaze3d.buffers.GpuBuffer;

final class Count {
    GpuBuffer vbo;
    GpuBuffer ibo;
    int count;

    Count() {
    }

    void close() {
        if (this.vbo != null) {
            this.vbo.close();
        }
        if (this.ibo == null) return;
        this.ibo.close();
    }
}
