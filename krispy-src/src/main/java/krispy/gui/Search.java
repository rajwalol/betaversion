package krispy.gui;

import krispy.gui.ContentVisible;
import krispy.gui.Tween;
import krispy.gui.GuiWidgets;
import krispy.gui.LastSource;
import krispy.gui.ListeningModule;
import krispy.gui.SquareCorners;

public final class Search
extends ContentVisible {
    public static final String PLACEHOLDER = "srced by bob";
    private static final int MAX_LENGTH = 32;
    private static final float FIELD_TOP = 6.0f;
    private static final float STYLE_TOP = 39.0f;
    private static final float STYLE_HEIGHT = 24.0f;
    private static final float HUD_TOP = 69.0f;
    private static final float CONFIG_TOP = 98.0f;
    private static final float CONTENT = 127.5f;
    private float focus;
    private float hover;
    private float styleHover;
    private float hudHover;
    private float configHover;
    private float top;

    public Search(int n) {
        super("Search", "search", n);
    }

    @Override
    protected float layoutContent(ListeningModule listeningModule) {
        return 127.5f;
    }

    @Override
    protected void renderContent(ListeningModule listeningModule, float f, float f2, float f3) {
        float f4;
        boolean bl;
        float f5;
        boolean bl2;
        float f6;
        float f7;
        boolean bl3;
        float f8;
        boolean bl4;
        this.top = f2;
        SquareCorners squareCorners = listeningModule.painter;
        float f9 = f + 6.0f;
        float f10 = f2 + 6.0f;
        float f11 = f + f3 - 6.0f;
        float f12 = f10 + 24.0f;
        this.hover = Tween.approach(this.hover, listeningModule.over(f9, f10, f11, f12) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        this.focus = Tween.approach(this.focus, listeningModule.searchFocused ? 1.0f : 0.0f, 14.0f, listeningModule.dt);
        float f13 = 5.0f;
        squareCorners.roundRect(f9, f10, f11, f12, f13, LastSource.mix(0x47000000, 0x5A000000, this.hover * 0.5f));
        int n = LastSource.mix(LastSource.mix(0xEFFFFFF, 0x1CFFFFFF, this.hover), LastSource.withAlpha(LastSource.SWITCH_ON, 0.44f), this.focus);
        squareCorners.stroke(f9, f10, f11, f12, f13, 1.0f, n);
        float f14 = (f10 + f12) / 2.0f;
        GuiWidgets.magnifier(squareCorners, f9 + 9.5f, f14, LastSource.mix(-9539978, LastSource.ICON, this.focus));
        float f15 = f9 + 23.0f;
        float f16 = f11 - f15 - 6.0f;
        boolean bl5 = bl4 = listeningModule.searchFocused && listeningModule.caretTime % 1.0f < 0.55f;
        if (listeningModule.query.isEmpty()) {
            squareCorners.text(PLACEHOLDER, f15, f14, -7368810, f16);
            if (bl4) {
                squareCorners.rect(f15, f14 - 6.5f, f15 + 1.2f, f14 + 6.5f, LastSource.withAlpha(-723976, 0.8f));
            }
        } else {
            String string = listeningModule.query;
            while (string.length() > 1 && squareCorners.textWidth(string) > f16) {
                string = string.substring(1);
            }
            squareCorners.text(string, f15, f14, -723976);
            f8 = f15 + squareCorners.textWidth(string) + 1.5f;
            if (bl4) {
                squareCorners.rect(f8, f14 - 6.5f, f8 + 1.2f, f14 + 6.5f, LastSource.withAlpha(-723976, 0.8f));
            }
        }
        this.styleHover = Tween.approach(this.styleHover, (bl3 = listeningModule.over(f9, f7 = f2 + 39.0f, f6 = (f9 + f11) / 2.0f, f8 = f7 + 24.0f)) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        squareCorners.roundRect(f9, f7, f11, f8, 5.0f, 0x47000000);
        squareCorners.stroke(f9, f7, f11, f8, 5.0f, 1.0f, 0xEFFFFFF);
        if (this.styleHover > 0.01f) {
            squareCorners.roundRect(f9 + 2.0f, f7 + 2.0f, f6 - 1.0f, f8 - 2.0f, 4.0f, LastSource.withAlpha(0x1AFFFFFF, this.styleHover));
        }
        squareCorners.shadow(f6 + 2.0f, f7 + 3.0f, f11 - 3.0f, f8 - 3.0f, 4.0f, 5.0f, LastSource.withAlpha(LastSource.GLOW, 0.8f));
        squareCorners.roundRect(f6 + 1.0f, f7 + 2.0f, f11 - 2.0f, f8 - 2.0f, 4.0f, LastSource.withAlpha(LastSource.SWITCH_ON, 0.85f));
        float f17 = (f7 + f8) / 2.0f;
        String string = "Original";
        String string2 = "Dropdown";
        float f18 = f6 - f9 - 8.0f;
        squareCorners.text(string, (f9 + f6) / 2.0f - Math.min(squareCorners.textWidth(string), f18) / 2.0f, f17, LastSource.mix(-3553071, -723976, this.styleHover), f18);
        squareCorners.text(string2, (f6 + f11) / 2.0f - Math.min(squareCorners.textWidth(string2), f18) / 2.0f, f17, -15461348, f18);
        if (bl3) {
            listeningModule.tooltip.offer("style", "Switch to the Original Krispy GUI (also in Client > Krispy+ > GUI Style)");
        }
        this.hudHover = Tween.approach(this.hudHover, (bl2 = listeningModule.over(f, f5 = f2 + 69.0f, f + f3, f5 + 27.5f)) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        if (this.hudHover > 0.01f) {
            squareCorners.rect(f, f5, f + f3, f5 + 27.5f, LastSource.withAlpha(0x10FFFFFF, this.hudHover));
        }
        squareCorners.rect(f, f5, f + f3, f5 + squareCorners.pixel(), 0x10FFFFFF);
        squareCorners.text("HUD Editor", f + 8.0f, f5 + 13.75f, LastSource.mix(-3553071, -1776662, this.hudHover));
        GuiWidgets.chevron(squareCorners, f + f3 - 10.0f - 1.0f, f5 + 13.75f, 1.0f, LastSource.withAlpha(LastSource.VALUE, 0.55f + 0.45f * this.hudHover));
        if (bl2) {
            listeningModule.tooltip.offer("hud", "Move the HUD elements (closes the menu and opens chat)");
        }
        this.configHover = Tween.approach(this.configHover, (bl = listeningModule.over(f, f4 = f2 + 98.0f, f + f3, f4 + 27.5f)) ? 1.0f : 0.0f, 16.0f, listeningModule.dt);
        if (this.configHover > 0.01f) {
            squareCorners.rect(f, f4, f + f3, f4 + 27.5f, LastSource.withAlpha(0x10FFFFFF, this.configHover));
        }
        squareCorners.rect(f, f4, f + f3, f4 + squareCorners.pixel(), 0x10FFFFFF);
        squareCorners.text("Configs", f + 8.0f, f4 + 13.75f, LastSource.mix(-3553071, -1776662, this.configHover));
        GuiWidgets.chevron(squareCorners, f + f3 - 11.0f, f4 + 13.75f, 1.0f, LastSource.withAlpha(LastSource.VALUE, 0.55f + 0.45f * this.configHover));
        if (!bl) return;
        listeningModule.tooltip.offer("configs", "Save, load and share configs");
    }

    @Override
    protected boolean contentClicked(ListeningModule listeningModule, float f, float f2, int n) {
        if (f2 >= this.top + 98.0f && f2 < this.top + 98.0f + 27.5f) {
            if (n != 0) return true;
            listeningModule.host.openConfigs();
            return true;
        }
        float f3 = this.x + 6.0f;
        float f4 = this.x + this.width - 6.0f;
        float f5 = this.top + 39.0f;
        float f6 = this.top + 69.0f;
        if (f2 >= f5 && f2 < f5 + 24.0f) {
            if (!(f < (f3 + f4) / 2.0f)) return true;
            listeningModule.host.sound("THEME");
            listeningModule.host.switchToOriginal();
            return true;
        } else if (f2 >= f6 && f2 < f6 + 27.5f) {
            listeningModule.host.sound("CONFIRM");
            listeningModule.host.openHudEditor();
            return true;
        } else {
            listeningModule.searchFocused = true;
            listeningModule.editing = null;
            listeningModule.caretTime = 0.0f;
        }
        return true;
    }

    public void type(ListeningModule listeningModule, String string) {
        if (listeningModule.query.length() + string.length() <= 32) {
            listeningModule.query = listeningModule.query + string;
        }
        listeningModule.caretTime = 0.0f;
    }

    public void backspace(ListeningModule listeningModule, boolean bl) {
        String string;
        int n;
        if (listeningModule.query.isEmpty()) return;
        listeningModule.query = bl ? ((n = (string = listeningModule.query.stripTrailing()).lastIndexOf(32)) < 0 ? "" : string.substring(0, n + 1)) : listeningModule.query.substring(0, listeningModule.query.length() - 1);
        listeningModule.caretTime = 0.0f;
    }
}
