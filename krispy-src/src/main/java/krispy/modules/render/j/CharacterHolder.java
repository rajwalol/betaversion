package krispy.modules.render.j;

import krispy.modules.render.j.Model;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public interface CharacterHolder {
    public Model krispy$character();

    public void krispy$setCharacter(Model var1);

    public float krispy$seat();

    public void krispy$setSeat(float var1);
}
