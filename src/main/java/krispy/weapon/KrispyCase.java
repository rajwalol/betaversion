package krispy.weapon;

import krispy.weapon.Case;
import krispy.weapon.Counter;
import krispy.weapon.KnifeManager;
import krispy.weapon.CsgoCanvas;
import krispy.weapon.StopAll;
import krispy.weapon.This0;
import net.minecraft.class_1041;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class KrispyCase
extends class_437 {
    private final Case ui;
    private long last;
    public boolean equipped;
    public final Counter knifeTex = new Counter("reveal", 1, 1, new int[1], true);

    public KrispyCase() {
        super((class_2561)class_2561.method_43470((String)"Krispy Case"));
        this.knifeTex.flipV = true;
        this.ui = new Case(new This0(this));
    }

    public Case ui() {
        return this.ui;
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
        this.method_57734(class_3322);
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        if (this.field_22787 == null) {
            return;
        }
        class_1041 class_10412 = this.field_22787.method_22683();
        int n3 = class_10412.method_4489();
        int n4 = class_10412.method_4506();
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        long l = System.nanoTime();
        float f2 = this.last == 0L ? 0.0f : (float)(l - this.last) / 1.0E9f;
        this.last = l;
        double d = this.field_22787.field_1729.method_1603() * (double)n3 / (double)Math.max(1, class_10412.method_4480());
        double d2 = this.field_22787.field_1729.method_1604() * (double)n4 / (double)Math.max(1, class_10412.method_4507());
        this.ui.mouseMoved(d, d2);
        float f3 = class_10412.method_4495();
        class_3322.method_51448().pushMatrix();
        class_3322.method_51448().scale(1.0f / f3, 1.0f / f3);
        try {
            this.ui.render(new CsgoCanvas(class_3322), f2, n3, n4);
            return;
        }
        finally {
            class_3322.method_51448().popMatrix();
        }
    }

    private double sx(double d) {
        return d * (this.field_22787 == null ? 1.0 : (double)this.field_22787.method_22683().method_4495());
    }

    public boolean method_25402(class_11909 class_119092, boolean bl) {
        return this.ui.mouseClicked(this.sx(class_119092.comp_4798()), this.sx(class_119092.comp_4799()), class_119092.method_74245());
    }

    public boolean method_25406(class_11909 class_119092) {
        this.ui.mouseReleased();
        return true;
    }

    public boolean method_25403(class_11909 class_119092, double d, double d2) {
        this.ui.mouseDragged(this.sx(class_119092.comp_4798()), this.sx(class_119092.comp_4799()));
        return true;
    }

    public boolean method_25404(class_11908 class_119082) {
        return super.method_25404(class_119082);
    }

    public void method_25432() {
        if (this.ui.opening()) {
            StopAll.stop();
        }
        if (!this.equipped) {
            KnifeManager.caseClosed();
        }
        super.method_25432();
    }
}
