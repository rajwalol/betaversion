package krispy.module;

import krispy.client.KrispyClient;
import krispy.module.Module;

public final class StaticModules {
    private StaticModules() {
    }

    public static <T extends Module> T get(Class<T> clazz) {
        try {
            Module module = KrispyClient.INSTANCE.getModuleManager().getModuleByClass(clazz);
            return (T)(clazz.isInstance(module) ? (Module)clazz.cast(module) : null);
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}
