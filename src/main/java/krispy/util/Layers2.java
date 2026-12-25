package krispy.util;

import java.util.function.LongConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2804;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3562;
import net.minecraft.class_4076;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class Layers2 {
    public static final int MIN_Y = -58;
    public static final int MAX_Y = 30;
    private static final int EDGE_LIGHT = 4;
    private static final int LOW_SECTION = -4;
    private static final int HIGH_SECTION = 1;
    private static final int FIRST_CACHED = -5;
    private static final int CACHED = 8;
    private static final class_2350[] SIDES = class_2350.values();
    private final class_2804[] layers = new class_2804[72];
    private final class_2338.class_2339 cursor = new class_2338.class_2339();
    private int chunkX;
    private int chunkZ;

    public int scan(class_638 class_6382, class_2818 class_28182, LongConsumer longConsumer) {
        this.chunkX = class_28182.method_12004().field_9181;
        this.chunkZ = class_28182.method_12004().field_9180;
        if (!this.cacheLight(class_6382)) {
            return 0;
        }
        class_2826[] class_2826Array = class_28182.method_12006();
        int n = this.chunkX << 4;
        int n2 = this.chunkZ << 4;
        int n3 = 0;
        for (int i = -4; i <= 1; ++i) {
            class_2826 class_28262;
            int n4 = class_28182.method_31603(i);
            if (n4 < 0 || n4 >= class_2826Array.length || class_2826Array[n4] == null || !this.nearLight(i) || !(class_28262 = class_2826Array[n4]).method_19523(Layers2::open)) continue;
            int n5 = Math.max(-58, i << 4);
            int n6 = Math.min(30, (i << 4) + 15);
            for (int j = n5; j <= n6; ++j) {
                for (int k = 0; k < 16; ++k) {
                    for (int i2 = 0; i2 < 16; ++i2) {
                        int n7;
                        int n8;
                        if (!Layers2.open(class_28262.method_12254(i2, j & 0xF, k)) || this.lightAt(n8 = n + i2, j, n7 = n2 + k) != 0 || !this.edge(class_6382, n8, j, n7)) continue;
                        ++n3;
                        if (longConsumer == null) continue;
                        longConsumer.accept(class_2338.method_10064((int)n8, (int)j, (int)n7));
                    }
                }
            }
        }
        return n3;
    }

    private boolean cacheLight(class_638 class_6382) {
        class_3562 class_35622 = class_6382.method_22336().method_15562(class_1944.field_9282);
        boolean bl = false;
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                for (int k = 0; k < 8; ++k) {
                    class_2804 class_28042 = class_35622.method_15544(class_4076.method_18676((int)(this.chunkX + i), (int)(-5 + k), (int)(this.chunkZ + j)));
                    if (class_28042 != null && class_28042.method_12146()) {
                        class_28042 = null;
                    }
                    this.layers[Layers2.slot((int)i, (int)j, (int)k)] = class_28042;
                    bl |= class_28042 != null;
                }
            }
        }
        return bl;
    }

    private boolean nearLight(int n) {
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                for (int k = n - 1; k <= n + 1; ++k) {
                    if (this.layers[Layers2.slot(i, j, k - -5)] == null) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean edge(class_638 class_6382, int n, int n2, int n3) {
        boolean bl = false;
        int n4 = 0;
        for (class_2350 class_23502 : SIDES) {
            int n5;
            int n6;
            int n7 = n + class_23502.method_10148();
            int n8 = this.lightAt(n7, n6 = n2 + class_23502.method_10164(), n5 = n3 + class_23502.method_10165());
            if (n8 > 4) {
                return false;
            }
            n4 = Math.max(n4, n8);
            if (n8 != 4 || bl || !Layers2.open(class_6382.method_8320((class_2338)this.cursor.method_10103(n7, n6, n5)))) continue;
            bl = true;
        }
        if (n4 != 4) return false;
        if (!bl) return false;
        return true;
    }

    private int lightAt(int n, int n2, int n3) {
        int n4 = (n2 >> 4) - -5;
        if (n4 < 0) return 0;
        if (n4 >= 8) return 0;
        class_2804 class_28042 = this.layers[Layers2.slot((n >> 4) - this.chunkX, (n3 >> 4) - this.chunkZ, n4)];
        if (class_28042 == null) {
            return 0;
        }
        int n5 = class_28042.method_12139(n & 0xF, n2 & 0xF, n3 & 0xF);
        return n5;
    }

    private static int slot(int n, int n2, int n3) {
        return ((n + 1) * 3 + n2 + 1) * 8 + n3;
    }

    private static boolean open(class_2680 class_26802) {
        if (class_26802.method_26215()) return true;
        if (!class_26802.method_27852(class_2246.field_27161)) return false;
        return true;
    }
}
