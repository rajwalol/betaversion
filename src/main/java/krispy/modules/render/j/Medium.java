package krispy.modules.render.j;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public enum Medium {
    LOW("Low", 7500, 0.42f),
    MEDIUM("Medium", 15000, 0.3f),
    HIGH("High", 30000, 0.21f);

    public final String label;
    public final int budget;
    public final float step;

    private Medium(String string2, int n2, float f) {
        this.label = string2;
        this.budget = n2;
        this.step = f;
    }

    public static Medium byLabel(String string) {
        for (Medium medium : Medium.values()) {
            if (!medium.label.equalsIgnoreCase(string) && !medium.name().equalsIgnoreCase(string)) continue;
            return medium;
        }
        return MEDIUM;
    }
}
