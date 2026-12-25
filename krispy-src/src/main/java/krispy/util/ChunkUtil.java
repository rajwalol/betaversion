package krispy.util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import krispy.client.KrispyClient;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2769;
import net.minecraft.class_2818;
import net.minecraft.class_3965;
import net.minecraft.class_4969;

public final class ChunkUtil {
    public static Stream<class_2818> getLoadedChunks() {
        return ChunkUtil.getLoadedChunksList().stream();
    }

    public static List<class_2818> getLoadedChunksList() {
        int n = Math.max(2, KrispyClient.mc.field_1690.method_38521()) + 3;
        class_1923 class_19232 = KrispyClient.mc.field_1724.method_31476();
        ArrayList<class_2818> arrayList = new ArrayList<class_2818>((n * 2 + 1) * (n * 2 + 1));
        for (int i = class_19232.field_9181 - n; i <= class_19232.field_9181 + n; ++i) {
            for (int j = class_19232.field_9180 - n; j <= class_19232.field_9180 + n; ++j) {
                class_2818 class_28182;
                if (!KrispyClient.mc.field_1687.method_8393(i, j) || (class_28182 = KrispyClient.mc.field_1687.method_8497(i, j)) == null) continue;
                arrayList.add(class_28182);
            }
        }
        return arrayList;
    }

    public static boolean isBlockAtPosition(class_2338 class_23382, class_2248 class_22482) {
        if (KrispyClient.mc.field_1687.method_8320(class_23382).method_26204() != class_22482) return false;
        return true;
    }

    public static boolean isRespawnAnchorCharged(class_2338 class_23382) {
        if (!ChunkUtil.isBlockAtPosition(class_23382, class_2246.field_23152)) return false;
        if ((Integer)KrispyClient.mc.field_1687.method_8320(class_23382).method_11654((class_2769)class_4969.field_23153) == 0) return false;
        return true;
    }

    public static boolean isRespawnAnchorUncharged(class_2338 class_23382) {
        if (!ChunkUtil.isBlockAtPosition(class_23382, class_2246.field_23152)) return false;
        if ((Integer)KrispyClient.mc.field_1687.method_8320(class_23382).method_11654((class_2769)class_4969.field_23153) != 0) return false;
        return true;
    }

    public static void interactWithBlock(class_3965 class_39652, boolean bl) {
        class_1269 class_12692 = KrispyClient.mc.field_1761.method_2896(KrispyClient.mc.field_1724, class_1268.field_5808, class_39652);
        if (!class_12692.method_23665() || !bl) return;
        KrispyClient.mc.field_1724.method_6104(class_1268.field_5808);
    }
}
