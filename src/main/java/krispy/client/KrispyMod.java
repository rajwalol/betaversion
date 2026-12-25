package krispy.client;

import krispy.client.KrispyClient;
import net.fabricmc.api.ModInitializer;

public final class KrispyMod
implements ModInitializer {
    public void onInitialize() {
        new KrispyClient();
    }
}
