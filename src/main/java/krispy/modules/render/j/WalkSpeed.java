package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class WalkSpeed {
    public float time;
    public float walkPos;
    public float walkSpeed;
    public float turnRate;
    public final float[] pitch = new float[6];
    public final float[] yaw = new float[6];
    public final float[] roll = new float[6];
}
