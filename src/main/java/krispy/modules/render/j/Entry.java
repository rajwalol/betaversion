package krispy.modules.render.j;

import krispy.modules.render.j.Opposite;
import krispy.modules.render.j.SwitchMapNetMinecraftClientRenderDiffuseLightingType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2874;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(value=EnvType.CLIENT)
public final class Entry {
    private static final Vector3f LIGHT_0 = new Vector3f(0.2f, 1.0f, -0.7f).normalize();
    private static final Vector3f LIGHT_1 = new Vector3f(-0.2f, 1.0f, 0.7f).normalize();
    private static final Opposite NETHER = new Opposite(0.2f, 1.0f, -0.7f, -0.2f, -1.0f, 0.7f);
    private static final Opposite INVENTORY = new Opposite(0.2f, -1.0f, 1.0f, -0.2f, -1.0f, 0.0f);
    private static final Opposite ITEMS_FLAT = Entry.a(new Matrix4f().rotationY(-0.3926991f).rotateX(2.3561945f));
    private static final Opposite ITEMS_3D = Entry.a(new Matrix4f().scaling(1.0f, -1.0f, 1.0f).rotateYXZ(1.0821041f, 3.2375858f, 0.0f).rotateYXZ(-0.3926991f, 2.3561945f, 0.0f));
    private static class_308.class_11274 entry = class_308.class_11274.field_60025;

    private Entry() {
    }

    public static void T(class_308.class_11274 class_112742) {
        entry = class_112742;
    }

    static Opposite E() {
        Opposite opposite;
        switch (SwitchMapNetMinecraftClientRenderDiffuseLightingType.$SwitchMap$net$minecraft$client$render$DiffuseLighting$Type[entry.ordinal()]) {
            default: {
                throw new MatchException(null, null);
            }
            case 1: {
                if (Entry.L()) {
                    opposite = NETHER;
                    return opposite;
                }
                opposite = Opposite.WORLD;
                return opposite;
            }
            case 2: {
                opposite = ITEMS_FLAT;
                return opposite;
            }
            case 3: {
                opposite = ITEMS_3D;
                return opposite;
            }
            case 4:
            case 5: {
                opposite = INVENTORY;
            }
        }
        return opposite;
    }

    private static boolean L() {
        class_638 class_6382 = class_310.method_1551().field_1687;
        if (class_6382 == null) return false;
        if (class_6382.method_8597().comp_5221() != class_2874.class_12325.field_64381) return false;
        return true;
    }

    private static Opposite a(Matrix4f matrix4f) {
        Vector3f vector3f = matrix4f.transformDirection((Vector3fc)LIGHT_0, new Vector3f());
        Vector3f vector3f2 = matrix4f.transformDirection((Vector3fc)LIGHT_1, new Vector3f());
        return new Opposite(vector3f.x, vector3f.y, vector3f.z, vector3f2.x, vector3f2.y, vector3f2.z);
    }
}
