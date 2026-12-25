package krispy.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_5250;

@Environment(value=EnvType.CLIENT)
public final class Root {
    private final class_5250 root = class_2561.method_43473().method_54663(0xAAAAAA);

    public Root() {
    }

    public Root text(String string) {
        this.root.method_10852((class_2561)class_2561.method_43470((String)string));
        return this;
    }

    public Root name(String string) {
        return this.part(string, 0xFFFFFF);
    }

    public Root danger(String string) {
        return this.part(string, 0xFF5555);
    }

    public Root good(String string) {
        return this.part(string, 0x55FF55);
    }

    public Root warn(String string) {
        return this.part(string, 0xFFAA00);
    }

    public Root value(Object object) {
        return this.part(String.valueOf(object), 0x55FFFF);
    }

    public Root coords(int n, int n2, int n3) {
        return this.part(n + ", " + n2 + ", " + n3, 0x55FFFF);
    }

    public Root append(class_2561 class_25612) {
        this.root.method_10852(class_25612);
        return this;
    }

    public class_2561 build() {
        return this.root.method_27661();
    }

    private Root part(String string, int n) {
        this.root.method_10852((class_2561)class_2561.method_43470((String)string).method_54663(n));
        return this;
    }
}
