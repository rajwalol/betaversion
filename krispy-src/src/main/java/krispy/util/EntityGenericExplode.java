package krispy.util;

import java.util.Iterator;
import krispy.modules.render.AntiLag;
import krispy.util.ValOriginal;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1308;
import net.minecraft.class_1530;
import net.minecraft.class_1531;
import net.minecraft.class_1540;
import net.minecraft.class_1541;
import net.minecraft.class_1542;
import net.minecraft.class_1671;
import net.minecraft.class_1676;
import net.minecraft.class_1688;
import net.minecraft.class_1701;
import net.minecraft.class_2246;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_2680;
import net.minecraft.class_673;
import net.minecraft.class_677;
import net.minecraft.class_689;
import net.minecraft.class_691;
import net.minecraft.class_703;
import net.minecraft.class_8113;

public final class EntityGenericExplode {
    public static final int TNT = 1;
    public static final int TNT_BLOCKS = 2;
    public static final int MINECARTS = 4;
    public static final int EXPLOSIONS = 8;
    public static final int PARTICLES = 16;
    public static final int FIREWORKS = 32;
    public static final int ITEMS = 64;
    public static final int XP = 128;
    public static final int DECORATIONS = 256;
    public static final int FALLING = 512;
    public static final int PROJECTILES = 1024;
    public static final int MOBS = 2048;
    public static final int WEATHER = 4096;
    public static final int CLOUDS = 8192;
    public static final int SOUNDS = 16384;
    private static final int ENTITIES = 4069;

    private EntityGenericExplode() {
    }

    public static boolean enabled(int n) {
        if ((AntiLag.O() & n) == 0) return false;
        return true;
    }

    public static boolean hideEntity(class_1297 class_12972) {
        return EntityGenericExplode.hideEntity(class_12972, AntiLag.O());
    }

    public static boolean hideEntity(class_1297 class_12972, int n) {
        if (n == 0) return false;
        if (class_12972 == null) {
            return false;
        }
        if ((n & 1) != 0) {
            if (class_12972 instanceof class_1541) return true;
            if (class_12972 instanceof class_1701) {
                return true;
            }
        }
        if ((n & 4) != 0 && class_12972 instanceof class_1688) {
            return true;
        }
        if ((n & 0x20) != 0 && class_12972 instanceof class_1671) {
            return true;
        }
        if ((n & 0x40) != 0 && class_12972 instanceof class_1542) {
            return true;
        }
        if ((n & 0x80) != 0 && class_12972 instanceof class_1303) {
            return true;
        }
        if ((n & 0x100) != 0) {
            if (class_12972 instanceof class_1530) return true;
            if (class_12972 instanceof class_1531) return true;
            if (class_12972 instanceof class_8113) {
                return true;
            }
        }
        if (class_12972 instanceof class_1540) {
            class_1540 class_15402 = (class_1540)class_12972;
            if ((n & 0x200) != 0) {
                return true;
            }
            if ((n & 1) != 0 && class_15402.method_6962().method_27852(class_2246.field_10375)) {
                return true;
            }
        }
        if ((n & 0x400) != 0 && class_12972 instanceof class_1676) {
            return true;
        }
        if ((n & 0x800) == 0) return false;
        if (!(class_12972 instanceof class_1308)) return false;
        return true;
    }

    public static Iterable<class_1297> renderEntities(Iterable<class_1297> iterable) {
        return EntityGenericExplode.renderEntities(iterable, AntiLag.O());
    }

    public static Iterable<class_1297> renderEntities(Iterable<class_1297> iterable, int n) {
        if ((n & 0xFE5) != 0) return () -> EntityGenericExplode.lmbd$renderEntities$0(iterable, n);
        return iterable;
    }

    public static boolean hideBlock(class_2680 class_26802) {
        if (!EntityGenericExplode.enabled(2)) return false;
        if (!class_26802.method_27852(class_2246.field_10375)) return false;
        return true;
    }

    public static boolean hideEffect(class_2394 class_23942) {
        int n = AntiLag.O();
        if ((n & 0x10) != 0) {
            return true;
        }
        if (n == 0) return false;
        if (class_23942 == null) {
            return false;
        }
        class_2396 class_23962 = class_23942.method_10295();
        if ((n & 8) != 0) {
            if (class_23962 == class_2398.field_11236) return true;
            if (class_23962 == class_2398.field_11221) return true;
            if (class_23962 == class_2398.field_17909) return true;
            if (class_23962 == class_2398.field_49140) return true;
            if (class_23962 == class_2398.field_49139) {
                return true;
            }
        }
        if ((n & 0x20) == 0) return false;
        if (class_23962 == class_2398.field_11248) return true;
        if (class_23962 != class_2398.field_17909) return false;
        return true;
    }

    public static boolean hideParticle(class_703 class_7032) {
        int n = AntiLag.O();
        if ((n & 0x10) != 0) {
            return true;
        }
        if (class_7032 == null) return false;
        if (n == 0) {
            return false;
        }
        if ((n & 8) != 0) {
            if (class_7032 instanceof class_691) return true;
            if (class_7032 instanceof class_689) return true;
            if (class_7032 instanceof class_673) return true;
            if (class_7032 instanceof class_677.class_678) return true;
        }
        if ((n & 0x20) == 0) return false;
        if (class_7032 instanceof class_677.class_681) return true;
        if (!(class_7032 instanceof class_677.class_678)) return false;
        return true;
    }

    public static boolean hideSound(class_1113 class_11132) {
        if (!EntityGenericExplode.enabled(16384)) return false;
        if (class_11132 == null) return false;
        if (class_11132.method_4775() == null) return false;
        if (!class_11132.method_4775().method_12836().equals("minecraft")) {
            return false;
        }
        String string = class_11132.method_4775().method_12832();
        if (string.equals("entity.generic.explode")) return true;
        if (string.equals("entity.tnt.primed")) return true;
        if (!string.startsWith("entity.firework_rocket.")) return false;
        return true;
    }

    private static Iterator lmbd$renderEntities$0(Iterable iterable, int n) {
        return new ValOriginal(iterable, n);
    }
}
