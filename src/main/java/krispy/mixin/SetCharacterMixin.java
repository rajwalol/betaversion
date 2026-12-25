package krispy.mixin;

import krispy.modules.render.j.Model;
import krispy.modules.render.j.CharacterHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10055;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_10055.class})
public abstract class SetCharacterMixin
implements CharacterHolder {
    @Unique
    private Model krispy$character;
    @Unique
    private float krispy$seat;

    @Override
    public Model krispy$character() {
        return this.krispy$character;
    }

    @Override
    public void krispy$setCharacter(Model model) {
        this.krispy$character = model;
    }

    @Override
    public float krispy$seat() {
        return this.krispy$seat;
    }

    @Override
    public void krispy$setSeat(float f) {
        this.krispy$seat = f;
    }
}
