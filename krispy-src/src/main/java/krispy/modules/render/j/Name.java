package krispy.modules.render.j;

import krispy.modules.render.j.ScaleMustBetween;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public abstract class Name {
    private static String[] a;
    private final String id;
    private final String name;

    protected Name(String string, String string2) {
        if (string == null || !string.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("character id must match [a-z0-9_]+: " + string);
        }
        this.id = string;
        this.name = string2;
    }

    public final String C() {
        return this.id;
    }

    public final String B() {
        return this.name;
    }

    protected abstract void D(ScaleMustBetween var1);

    public final ScaleMustBetween G() {
        ScaleMustBetween scaleMustBetween = new ScaleMustBetween();
        this.D(scaleMustBetween);
        return scaleMustBetween;
    }

    static {
        a = new String[]{"[a-z0-9_]+", "character id must match [a-z0-9_]+: "};
    }
}
