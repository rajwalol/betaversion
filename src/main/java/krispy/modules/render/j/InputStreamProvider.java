package krispy.modules.render.j;

import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public interface InputStreamProvider {
    public InputStream open() throws IOException;
}
