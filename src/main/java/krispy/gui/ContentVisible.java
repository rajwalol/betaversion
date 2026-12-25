package krispy.gui;

import krispy.gui.Tween;
import krispy.gui.GuiWidgets;
import krispy.gui.LastSource;
import krispy.gui.ListeningModule;
import krispy.gui.SquareCorners;

public abstract class ContentVisible {
    public final String title;
    public final String icon;
    public final int column;
    public float dragX;
    public float dragY;
    public boolean collapsed;
    protected float x;
    protected float y;
    protected float width = 210.0f;
    protected float height;
    private float collapse;
    private float minusHover;
    private float scroll;
    private float scrollTarget;
    private float contentVisible;
    private float contentFull;
    private float grabX;
    private float grabY;

    protected ContentVisible(String string, String string2, int n) {
        this.title = string;
        this.icon = string2;
        this.column = n;
    }

    protected abstract float layoutContent(ListeningModule var1);

    protected abstract void renderContent(ListeningModule var1, float var2, float var3, float var4);

    protected abstract boolean contentClicked(ListeningModule var1, float var2, float var3, int var4);

    public float defaultX(ListeningModule listeningModule) {
        float f = 1584.0f;
        return (listeningModule.width - f) / 2.0f + (float)this.column * 229.0f;
    }

    public void settle() {
        this.collapse = this.collapsed ? 1.0f : 0.0f;
        this.scroll = this.scrollTarget;
    }

    public float centerX() {
        return this.x + this.width / 2.0f;
    }

    public float centerY() {
        return this.y + this.height / 2.0f;
    }

    public void render(ListeningModule listeningModule) {
        SquareCorners squareCorners = listeningModule.painter;
        if (listeningModule.captured == this) {
            if (listeningModule.mouseDown) {
                this.dragX = listeningModule.mouseX - this.grabX - this.defaultX(listeningModule);
                this.dragY = listeningModule.mouseY - this.grabY - 65.0f;
            } else {
                listeningModule.captured = null;
            }
        }
        this.x = Math.max(-this.width + 40.0f, Math.min(listeningModule.width - 40.0f, this.defaultX(listeningModule) + this.dragX));
        this.y = Math.max(0.0f, Math.min(listeningModule.height - 26.0f, 65.0f + this.dragY));
        this.collapse = Tween.approach(this.collapse, this.collapsed ? 1.0f : 0.0f, 14.0f, listeningModule.dt);
        float f = 1.0f - Tween.easeInOut(this.collapse);
        this.contentFull = this.layoutContent(listeningModule);
        float f2 = Math.max(55.0f, listeningModule.height - this.y - 26.0f - 2.5f - 10.0f);
        this.contentVisible = Math.min(this.contentFull, f2);
        this.scrollTarget = Math.max(0.0f, Math.min(this.contentFull - this.contentVisible, this.scrollTarget));
        this.scroll = Tween.approach(this.scroll, this.scrollTarget, 18.0f, listeningModule.dt);
        this.height = 26.0f + (this.contentVisible + 2.5f) * f;
        squareCorners.shadow(this.x, this.y + 3.0f, this.x + this.width, this.y + this.height + 4.0f, 7.0f, 12.0f, 0x66000000);
        squareCorners.glass(this.x, this.y, this.x + this.width, this.y + this.height, 7.0f, -1004988385);
        boolean bl = listeningModule.over(this.x, this.y, this.x + this.width, this.y + this.height) && GuiWidgets.overMinus(this.x, this.y, this.width, listeningModule.mouseX, listeningModule.mouseY);
        this.minusHover = Tween.approach(this.minusHover, bl ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        GuiWidgets.header(squareCorners, this.x, this.y, this.width, this.title, this.icon, this.collapse, this.minusHover);
        if (!(f > 0.001f)) return;
        float f3 = this.y + 26.0f;
        squareCorners.rect(this.x, f3, this.x + this.width, f3 + squareCorners.pixel(), LastSource.withAlpha(0x10FFFFFF, f * 1.4f));
        int n = squareCorners.clipState();
        squareCorners.clip(f3, this.y + this.height - 0.5f);
        boolean bl2 = listeningModule.hoverEnabled;
        if (listeningModule.mouseY < f3 || listeningModule.mouseY > this.y + this.height) {
            listeningModule.hoverEnabled = false;
        }
        this.renderContent(listeningModule, this.x, f3 - this.scroll, this.width);
        listeningModule.hoverEnabled = bl2;
        squareCorners.restoreClip(n);
        if (!(this.contentFull > this.contentVisible + 0.5f)) return;
        float f4 = this.contentVisible - 8.0f;
        float f5 = Math.max(18.0f, f4 * this.contentVisible / this.contentFull);
        float f6 = f3 + 4.0f + (f4 - f5) * (this.scroll / (this.contentFull - this.contentVisible));
        squareCorners.roundRect(this.x + this.width - 4.0f, f6, this.x + this.width - 2.0f, f6 + f5, 1.0f, LastSource.withAlpha(0x60FFFFFF, f));
    }

    public boolean contains(float f, float f2) {
        if (!(f >= this.x)) return false;
        if (!(f < this.x + this.width)) return false;
        if (!(f2 >= this.y)) return false;
        if (!(f2 < this.y + this.height)) return false;
        return true;
    }

    public boolean mouseClicked(ListeningModule listeningModule, float f, float f2, int n) {
        if (!this.contains(f, f2)) {
            return false;
        }
        if (f2 < this.y + 26.0f) {
            if (n == 1 || GuiWidgets.overMinus(this.x, this.y, this.width, f, f2)) {
                this.collapsed = !this.collapsed;
                listeningModule.host.sound(this.collapsed ? "BACK" : "OPEN");
                return true;
            } else {
                if (n != 0) return true;
                this.grabX = f - this.x;
                this.grabY = f2 - this.y;
                listeningModule.captured = this;
            }
            return true;
        }
        if (this.collapsed || f2 > this.y + this.height) return true;
        this.contentClicked(listeningModule, f, f2, n);
        return true;
    }

    public boolean mouseScrolled(float f, float f2, double d) {
        if (!this.contains(f, f2) || this.collapsed || this.contentFull <= this.contentVisible) return this.contains(f, f2);
        this.scrollTarget -= (float)d * 27.5f * 1.5f;
        this.scrollTarget = Math.max(0.0f, Math.min(this.contentFull - this.contentVisible, this.scrollTarget));
        return true;
    }
}
