package krispy.gui;

import krispy.gui.BaseRenderer;
import krispy.gui.GuiRenderer;
import krispy.gui.Handle;

final class InventoryRenderer
extends BaseRenderer {
    private final BaseRenderer target;

    InventoryRenderer(BaseRenderer baseRenderer) {
        this.target = baseRenderer;
        this.alpha = baseRenderer.alpha;
    }

    @Override
    protected void fillRaw(int n, int n2, int n3, int n4, int n5) {
        this.target.fillRaw(n, n2, n3, n4, n5);
    }

    @Override
    protected void gradientRaw(int n, int n2, int n3, int n4, int n5, int n6) {
        this.target.gradientRaw(n, n2, n3, n4, n5, n6);
    }

    @Override
    protected void blitRaw(Handle handle, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        this.target.blitRaw(handle, n, n2, n3, n4, n5, n6, n7, n8, n9);
    }

    @Override
    public void pushTransform(float f, float f2, float f3) {
        this.target.pushTransform(f, f2, f3);
    }

    @Override
    public void popTransform() {
        this.target.popTransform();
    }

    @Override
    public float scale() {
        return this.target.scale();
    }

    @Override
    public void pushClip(float f, float f2, float f3, float f4) {
        this.target.pushClip(f, f2, f3, f4);
    }

    @Override
    public void popClip() {
        this.target.popClip();
    }

    @Override
    public void head(float f, float f2, float f3) {
        this.target.pushAlpha(this.alpha / Math.max(1.0E-4f, this.target.alpha));
        this.target.head(f, f2, f3);
        this.target.popAlpha();
    }

    @Override
    public void item(Object object, float f, float f2, float f3) {
        this.target.pushAlpha(this.alpha / Math.max(1.0E-4f, this.target.alpha));
        this.target.item(object, f, f2, f3);
        this.target.popAlpha();
    }

    @Override
    public float text(String string, float f, float f2, float f3, int n, int n2) {
        return super.text(string, f, f2, f3, n < 2 ? n + 2 : n, n2);
    }

    @Override
    public float textWidth(String string, float f, int n) {
        return super.textWidth(string, f, n < 2 ? n + 2 : n);
    }

    @Override
    public void round(float f, float f2, float f3, float f4, float f5, int n) {
        GuiRenderer guiRenderer;
        BaseRenderer baseRenderer = this.target;
        if (baseRenderer instanceof GuiRenderer && (guiRenderer = (GuiRenderer)baseRenderer).shaderRound(f, f2, f3, f4, f5, 0.0f, this.mul(n), this.mul(n))) {
            return;
        }
        super.round(f, f2, f3, f4, f5, n);
    }

    @Override
    public void roundGradient(float f, float f2, float f3, float f4, float f5, int n, int n2) {
        GuiRenderer guiRenderer;
        BaseRenderer baseRenderer = this.target;
        if (baseRenderer instanceof GuiRenderer && (guiRenderer = (GuiRenderer)baseRenderer).shaderRound(f, f2, f3, f4, f5, 0.0f, this.mul(n), this.mul(n2))) {
            return;
        }
        super.roundGradient(f, f2, f3, f4, f5, n, n2);
    }

    @Override
    public void outline(float f, float f2, float f3, float f4, float f5, float f6, int n) {
        GuiRenderer guiRenderer;
        BaseRenderer baseRenderer = this.target;
        if (baseRenderer instanceof GuiRenderer && (guiRenderer = (GuiRenderer)baseRenderer).shaderRound(f, f2, f3, f4, f5, f6, this.mul(n), this.mul(n))) {
            return;
        }
        super.outline(f, f2, f3, f4, f5, f6, n);
    }
}
