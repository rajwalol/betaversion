package krispy.gui;

import java.util.ArrayList;
import java.util.List;
import krispy.gui.ContentVisible;
import krispy.gui.ListeningModule;
import krispy.gui.TotalHeight;
import krispy.module.Module;

public final class Modules
extends ContentVisible {
    public final Object category;
    public final List<TotalHeight> rows = new ArrayList<TotalHeight>();

    public Modules(ListeningModule listeningModule, Object object, String string, String string2, int n, List<Module> list) {
        super(string, string2, n);
        this.category = object;
        for (Module module : list) {
            this.rows.add(new TotalHeight(listeningModule, module));
        }
    }

    public void settleRows(ListeningModule listeningModule) {
        for (TotalHeight totalHeight : this.rows) {
            totalHeight.settle(listeningModule);
        }
    }

    @Override
    protected float layoutContent(ListeningModule listeningModule) {
        float f = 0.0f;
        for (TotalHeight totalHeight : this.rows) {
            f += totalHeight.layout(listeningModule, this.width);
        }
        if (!this.rows.isEmpty() && !(f < 0.5f)) return f;
        return 27.5f;
    }

    @Override
    protected void renderContent(ListeningModule listeningModule, float f, float f2, float f3) {
        float f4 = f2;
        float f5 = this.y + this.height;
        boolean bl = true;
        boolean bl2 = false;
        for (TotalHeight totalHeight : this.rows) {
            float f6 = totalHeight.height();
            if (f4 + f6 >= this.y && f4 <= f5) {
                totalHeight.render(listeningModule, f, f4, f3, bl);
            }
            if (f6 > 0.05f) {
                bl = false;
                bl2 = true;
            }
            f4 += f6;
        }
        if (bl2) return;
        listeningModule.painter.text(this.rows.isEmpty() ? "No modules" : "No matches", f + 8.0f, f2 + 13.75f, -7368810);
    }

    @Override
    protected boolean contentClicked(ListeningModule listeningModule, float f, float f2, int n) {
        for (TotalHeight totalHeight : this.rows) {
            if (!totalHeight.mouseClicked(listeningModule, this.x, this.width, f, f2, n)) continue;
            return true;
        }
        return false;
    }
}
