package krispy.gui;

import krispy.gui.ListeningModule;
import krispy.gui.StepSettingRow;
import krispy.module.Module;
import krispy.module.settings.ModeSetting;

final class Choice
extends StepSettingRow {
    private final ModeSetting choice;

    Choice(Module module, ModeSetting modeSetting) {
        super(module, modeSetting);
        this.choice = modeSetting;
    }

    @Override
    String value() {
        return ListeningModule.pretty(this.choice.getMode());
    }

    @Override
    void step(int n) {
        if (n > 0) {
            this.choice.cycleUp();
            return;
        } else {
            this.choice.cycleDown();
        }
    }
}
