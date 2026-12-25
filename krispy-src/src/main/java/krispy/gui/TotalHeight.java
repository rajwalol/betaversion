package krispy.gui;

import java.util.ArrayList;
import java.util.List;
import krispy.gui.Tween;
import krispy.gui.GuiWidgets;
import krispy.gui.LastSource;
import krispy.gui.LinesWidth;
import krispy.gui.ListeningModule;
import krispy.gui.SquareCorners;
import krispy.module.Module;
import krispy.module.settings.Setting;

public final class TotalHeight {
    public final Module module;
    public final String name;
    public final List<LinesWidth> settings = new ArrayList<LinesWidth>();
    public boolean expanded;
    private float enabled;
    private float hover;
    private float expand;
    private float visible = 1.0f;
    private float top;
    private float totalHeight;

    public TotalHeight(ListeningModule listeningModule, Module module) {
        this.module = module;
        this.name = ListeningModule.name(module.getName());
        for (Setting setting : module.getSettings()) {
            LinesWidth linesWidth = LinesWidth.of(listeningModule, module, setting);
            if (linesWidth == null) continue;
            this.settings.add(linesWidth);
        }
        this.enabled = module.isEnabled() ? 1.0f : 0.0f;
    }

    public void settle(ListeningModule listeningModule) {
        this.enabled = this.module.isEnabled() ? 1.0f : 0.0f;
        this.expand = this.expanded ? 1.0f : 0.0f;
        this.visible = listeningModule.matches(this.module) ? 1.0f : 0.0f;
        for (LinesWidth linesWidth : this.settings) {
            linesWidth.settle();
        }
    }

    public float layout(ListeningModule listeningModule, float f) {
        this.visible = Tween.approach(this.visible, listeningModule.matches(this.module) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        this.expand = Tween.approach(this.expand, this.expanded ? 1.0f : 0.0f, 14.0f, listeningModule.dt);
        this.enabled = Tween.approach(this.enabled, this.module.isEnabled() ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        float f2 = 0.0f;
        if (this.expand > 0.001f) {
            for (LinesWidth linesWidth : this.settings) {
                linesWidth.tick(listeningModule);
                f2 += linesWidth.height(listeningModule, f);
            }
        }
        this.totalHeight = (27.5f + f2 * Tween.easeInOut(this.expand)) * Tween.easeInOut(this.visible);
        return this.totalHeight;
    }

    public float height() {
        return this.totalHeight;
    }

    public void render(ListeningModule listeningModule, float f, float f2, float f3, boolean bl) {
        boolean bl2;
        boolean bl3;
        this.top = f2;
        if (this.totalHeight < 0.05f) return;
        SquareCorners squareCorners = listeningModule.painter;
        int n = squareCorners.clipState();
        float f4 = squareCorners.alpha();
        boolean bl4 = bl3 = this.visible < 0.999f;
        if (bl3) {
            squareCorners.clip(f2, f2 + this.totalHeight);
            squareCorners.alpha(f4 * Tween.easeInOut(this.visible));
        }
        float f5 = 27.5f;
        if (!bl) {
            squareCorners.rect(f, f2, f + f3, f2 + squareCorners.pixel(), 0x10FFFFFF);
        }
        this.hover = Tween.approach(this.hover, (bl2 = listeningModule.over(f, f2, f + f3, f2 + Math.min(f5, this.totalHeight))) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        if (this.hover > 0.01f) {
            squareCorners.rect(f, f2, f + f3, f2 + f5, LastSource.withAlpha(0x10FFFFFF, this.hover));
        }
        if (bl2) {
            String string = ListeningModule.name(this.module.getDescription());
            listeningModule.tooltip.offer(this.module, (String)(string.isEmpty() ? this.name : this.name + ": " + string));
        }
        float f6 = Tween.easeInOut(this.enabled);
        float f7 = f2 + f5 / 2.0f;
        if (f6 > 0.01f) {
            float f8 = 3.5f + (1.0f - f6) * 6.0f;
            squareCorners.roundRect(f + 0.5f, f2 + f8, f + 0.5f + 3.0f, f2 + f5 - f8, 1.5f, LastSource.withAlpha(LastSource.ACCENT, f6));
        }
        int n2 = LastSource.mix(LastSource.mix(-3553071, -1776662, this.hover), LastSource.mix(LastSource.TEXT_ACTIVE, LastSource.TEXT_ACTIVE_HOVER, this.hover), f6);
        float f9 = f3 - 8.0f - 10.0f - 32.0f - 7.0f;
        squareCorners.text(this.name, f + 8.0f, f7, n2, f9);
        GuiWidgets.toggle(squareCorners, f + f3 - 10.0f, f7, this.enabled, this.hover);
        float f10 = f2 + f5;
        if (this.expand > 0.001f) {
            int n3 = squareCorners.clipState();
            squareCorners.clip(f10, f2 + this.totalHeight);
            squareCorners.rect(f, f10, f + f3, f2 + this.totalHeight, LastSource.withAlpha(0x14000000, Tween.easeInOut(this.expand)));
            float f11 = f10;
            for (LinesWidth linesWidth : this.settings) {
                float f12 = linesWidth.height(listeningModule, f3);
                if (f11 > f2 + this.totalHeight) break;
                linesWidth.render(listeningModule, f, f11, f3, f12);
                f11 += f12;
            }
            squareCorners.restoreClip(n3);
        }
        if (!bl3) return;
        squareCorners.restoreClip(n);
        squareCorners.alpha(f4);
    }

    public boolean mouseClicked(ListeningModule listeningModule, float f, float f2, float f3, float f4, int n) {
        if (this.totalHeight < 1.0f || this.visible < 0.5f || f4 < this.top || f4 >= this.top + this.totalHeight) return false;
        if (f4 < this.top + 27.5f) {
            if (n == 0) {
                listeningModule.host.toggle(this.module);
                return true;
            } else {
                if (n != 1) {
                    return false;
                }
                this.expanded = !this.expanded;
                listeningModule.host.sound(this.expanded ? "OPEN" : "BACK");
            }
            return true;
        }
        if (!this.expanded) {
            return true;
        }
        float f5 = this.top + 27.5f;
        for (LinesWidth linesWidth : this.settings) {
            float f6 = linesWidth.height(listeningModule, f2);
            if (f6 > 0.5f && f4 >= f5 && f4 < f5 + f6) {
                return linesWidth.mouseClicked(listeningModule, f, f5, f2, f6, f3, f4, n);
            }
            f5 += f6;
        }
        return true;
    }
}
