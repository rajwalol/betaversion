package krispy.module.settings;

import krispy.module.settings.ActionSetting;
import krispy.module.settings.MacroSetting;
import krispy.module.settings.Setting;
import krispy.util.SecureString;

public final class MacroActionSetting
extends MacroSetting {
    private final ActionSetting backing;

    public MacroActionSetting(String string, Runnable runnable) {
        super(string);
        this.backing = new ActionSetting(SecureString.of(string), runnable);
    }

    public void run() {
        this.backing.run();
    }

    @Override
    public Setting krispy() {
        return this.backing;
    }

    @Override
    protected Object snapshot() {
        return Boolean.TRUE;
    }
}
