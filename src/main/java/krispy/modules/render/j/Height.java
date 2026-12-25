package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public class Height {
    public final int width;
    public final int height;
    public final int[] argb;

    public Height(int width, int height, int[] argb) {
        this.width = width;
        this.height = height;
        this.argb = argb;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public int[] argb() {
        return this.argb;
    }
}
