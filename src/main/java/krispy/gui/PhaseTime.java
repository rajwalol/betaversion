package krispy.gui;

import krispy.gui.BaseRenderer;
import krispy.gui.Combat;
import krispy.gui.GuiAudio;
import krispy.gui.GuiDrawer;
import krispy.gui.GuiPanel;
import krispy.gui.HudActions;
import krispy.gui.Original;
import krispy.module.settings.ListSetting;
import krispy.modules.client.KrispyPlus;

public final class PhaseTime {
    private final HudActions host;
    private GuiDrawer original;
    private Combat dropdown;
    private GuiPanel active;
    private Original style;
    private int phase;
    private float phaseTime;
    private float opacity = 1.0f;
    private long last;

    public PhaseTime(HudActions hudActions) {
        this.host = hudActions;
    }

    private Original selected() {
        return (Original)KrispyPlus.guiStyle.getValue();
    }

    private GuiPanel engine(Original original) {
        if (original == Original.Original) {
            if (this.original != null) return this.original;
            this.original = new GuiDrawer(this.host);
            return this.original;
        }
        if (this.dropdown != null) return this.dropdown;
        this.dropdown = new Combat(this.host);
        return this.dropdown;
    }

    private GuiPanel current() {
        if (this.active != null) return this.active;
        this.style = this.selected();
        this.active = this.engine(this.style);
        return this.active;
    }

    public void onOpen(boolean bl) {
        this.style = this.selected();
        this.active = this.engine(this.style);
        this.phase = 0;
        this.phaseTime = 0.0f;
        this.opacity = 1.0f;
        this.last = 0L;
        this.active.onOpen(bl);
    }

    public void requestClose() {
        this.phase = 0;
        this.opacity = 1.0f;
        this.current().requestClose();
        GuiAudio.stopScroll();
    }

    public boolean isClosing() {
        return this.current().isClosing();
    }

    public float visibility() {
        return this.current().visibility() * this.opacity;
    }

    public boolean isTyping() {
        if (this.phase != 0) return true;
        if (!this.current().isTyping()) return false;
        return true;
    }

    public void render(BaseRenderer baseRenderer, int n, int n2, double d, double d2, float f) {
        this.current();
        long l = System.nanoTime();
        float f2 = this.last == 0L ? 0.016f : Math.min(0.05f, (float)(l - this.last) / 1.0E9f);
        this.last = l;
        if (this.phase == 0 && this.selected() != this.style && !this.active.isClosing()) {
            this.phase = 1;
            this.phaseTime = 0.0f;
            this.active.cancelInteractions();
            GuiAudio.stopScroll();
        }
        if (this.phase == 1) {
            this.phaseTime += f2 / 0.15f;
            this.opacity = 1.0f - PhaseTime.smooth(Math.min(1.0f, this.phaseTime));
            if (this.phaseTime >= 1.0f) {
                boolean bl = this.active.styleSettingsOpen();
                this.style = this.selected();
                this.active = this.engine(this.style);
                this.active.onOpen(false);
                if (bl) {
                    this.active.openStyleSettings();
                }
                this.phase = 2;
                this.phaseTime = 0.0f;
                this.opacity = 0.0f;
            }
        } else if (this.phase == 2) {
            this.phaseTime += f2 / 0.2f;
            this.opacity = PhaseTime.smooth(Math.min(1.0f, this.phaseTime));
            if (this.phaseTime >= 1.0f) {
                this.opacity = 1.0f;
                this.phase = 0;
            }
        }
        baseRenderer.pushAlpha(this.opacity);
        this.active.render(baseRenderer, n, n2, d, d2, f);
        baseRenderer.popAlpha();
    }

    private static float smooth(float f) {
        return f * f * (3.0f - 2.0f * f);
    }

    public boolean mouseClicked(double d, double d2, int n) {
        if (this.phase != 0) return true;
        if (!this.current().mouseClicked(d, d2, n)) return false;
        return true;
    }

    public void mouseReleased(double d, double d2, int n) {
        this.current().mouseReleased(d, d2, n);
    }

    public void mouseDragged(double d, double d2) {
        if (this.phase != 0) return;
        this.current().mouseDragged(d, d2);
    }

    public void mouseScrolled(double d, double d2, double d3) {
        if (this.phase != 0) return;
        this.current().mouseScrolled(d, d2, d3);
    }

    public boolean keyPressed(int n, int n2) {
        if (this.phase == 0) return this.current().keyPressed(n, n2);
        if (n != 256) return true;
        this.requestClose();
        return true;
    }

    public boolean charTyped(char c) {
        if (this.phase != 0) return false;
        if (!this.current().charTyped(c)) return false;
        return true;
    }

    public void openStorage(ListSetting listSetting) {
        this.current().openStorage(listSetting);
    }

    public Object layoutState() {
        return this.engine(Original.Original);
    }
}
