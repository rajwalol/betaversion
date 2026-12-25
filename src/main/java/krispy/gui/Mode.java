package krispy.gui;

import krispy.gui.ListeningModule;
import krispy.gui.StepSettingRow;
import krispy.module.Module;
import krispy.module.settings.CycleSetting;
import krispy.module.settings.Setting;

final class Mode
extends StepSettingRow {
    private final CycleSetting<?> mode;

    Mode(Module module, CycleSetting<?> cycleSetting) {
        super(module, (Setting)((Object)cycleSetting));
        this.mode = cycleSetting;
    }

    @Override
    String value() {
        Enum<?> enum_ = this.mode.getValue();
        if (enum_ == null) {
            return "";
        }
        String string = ListeningModule.pretty(enum_.toString());
        return string;
    }

    @Override
    void step(int n) {
        if (n > 0) {
            this.mode.cycleUp();
            return;
        } else {
            this.mode.cycleDown();
        }
    }
}
