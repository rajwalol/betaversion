package krispy.gui;

import krispy.gui.GuiAudio;
import krispy.gui.GuiSoundType;
import krispy.module.Module;
import krispy.modules.client.KrispyPlus;

public final class ModuleToggle {
    private ModuleToggle() {
    }

    public static void toggle(Module module) {
        boolean bl = module.isEnabled();
        module.toggle();
        if (bl == module.isEnabled() || module instanceof KrispyPlus) return;
        GuiAudio.play(module.isEnabled() ? GuiSoundType.ON : GuiSoundType.OFF);
    }
}
