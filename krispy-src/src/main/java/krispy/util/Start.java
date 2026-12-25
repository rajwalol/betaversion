package krispy.util;

import java.awt.Color;
import net.minecraft.class_243;

public class Start {
    public final class_243 start;
    public final class_243 end;
    public final Color color;
    public final float width;

    public Start(class_243 start, class_243 end, Color color, float width) {
        this.start = start;
        this.end = end;
        this.color = color;
        this.width = width;
    }

    public class_243 start() {
        return this.start;
    }

    public class_243 end() {
        return this.end;
    }

    public Color color() {
        return this.color;
    }

    public float width() {
        return this.width;
    }
    public Start(class_243 class_2432, class_243 class_2433, Color color) {
        this(class_2432, class_2433, color, 2.0f);
    }
}
