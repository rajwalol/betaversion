package krispy.weapon;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

final class View {
    GpuTexture tex;
    GpuTextureView view;

    View() {
    }

    void close() {
        if (this.view != null) {
            this.view.close();
        }
        if (this.tex == null) return;
        this.tex.close();
    }
}
