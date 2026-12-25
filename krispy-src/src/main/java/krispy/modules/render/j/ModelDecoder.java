package krispy.modules.render.j;

import java.io.IOException;
import krispy.modules.render.j.Height;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public interface ModelDecoder {
    public Height decode(byte[] var1) throws IOException;
}
