package krispy.weapon;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.class_1044;

public final class Owned
extends class_1044 {
    private final boolean owned;

    Owned(GpuTexture gpuTexture, GpuTextureView gpuTextureView, boolean bl, boolean bl2) {
        this.field_56974 = gpuTexture;
        this.field_60597 = gpuTextureView;
        this.owned = bl2;
        this.field_63613 = RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, bl ? FilterMode.LINEAR : FilterMode.NEAREST, bl ? FilterMode.LINEAR : FilterMode.NEAREST, false);
    }

    void wrap(GpuTexture gpuTexture, GpuTextureView gpuTextureView) {
        this.field_56974 = gpuTexture;
        this.field_60597 = gpuTextureView;
    }

    public void close() {
        if (this.owned) {
            super.close();
            return;
        } else {
            this.field_56974 = null;
            this.field_60597 = null;
        }
    }
}
