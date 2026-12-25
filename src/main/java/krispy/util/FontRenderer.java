package krispy.util;

import krispy.client.KrispyClient;
import krispy.gui.GuiRenderer;
import krispy.gui.FallbackFont;
import krispy.util.InverseProjectionScratch;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public final class FontRenderer {
    private static final float SIZE = 17.0f;
    private static final int WEIGHT = 1;

    private FontRenderer() {
    }

    private static float guiScale() {
        try {
            return KrispyClient.mc.method_22683().method_4495();
        }
        catch (Throwable throwable) {
            return 1.0f;
        }
    }

    public static void drawString(CharSequence charSequence, class_332 class_3322, int n, int n2, int n3) {
        InverseProjectionScratch.setContext(class_3322);
        if (FallbackFont.available()) {
            new GuiRenderer(class_3322, FontRenderer.guiScale()).text(charSequence.toString(), n, n2, 17.0f, 1, n3);
            return;
        } else {
            FontRenderer.drawLargeString(charSequence, class_3322, n, n2, n3);
        }
    }

    public static int getWidth(CharSequence charSequence) {
        String string = charSequence.toString();
        return FallbackFont.available() ? Math.round(FallbackFont.width(string, 17.0f, 1)) : KrispyClient.mc.field_1772.method_1727(string) * 2;
    }

    public static void drawCenteredString(CharSequence charSequence, class_332 class_3322, int n, int n2, int n3) {
        if (FallbackFont.available()) {
            FontRenderer.drawString(charSequence, class_3322, n - FontRenderer.getWidth(charSequence) / 2, n2, n3);
            return;
        } else {
            FontRenderer.drawCenteredMinecraftText(charSequence, class_3322, n, n2, n3);
        }
    }

    public static void drawLargeString(CharSequence charSequence, class_332 class_3322, int n, int n2, int n3) {
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.scale(2.0f, 2.0f);
        class_3322.method_51433(KrispyClient.mc.field_1772, charSequence.toString(), n / 2, n2 / 2, n3, false);
        matrix3x2fStack.popMatrix();
    }

    public static void drawCenteredMinecraftText(CharSequence charSequence, class_332 class_3322, int n, int n2, int n3) {
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.scale(2.0f, 2.0f);
        class_3322.method_51433(KrispyClient.mc.field_1772, charSequence.toString(), n / 2 - KrispyClient.mc.field_1772.method_1727(charSequence.toString()) / 2, n2 / 2, n3, false);
        matrix3x2fStack.popMatrix();
    }
}
