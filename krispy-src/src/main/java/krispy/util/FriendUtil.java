package krispy.util;

import krispy.modules.client.Friends;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public final class FriendUtil {
    private FriendUtil() {
    }

    public static boolean isFriend(class_1297 class_12972) {
        Friends friends = Friends.A();
        if (friends == null) return false;
        if (!(class_12972 instanceof class_1657)) return false;
        class_1657 class_16572 = (class_1657)class_12972;
        if (class_16572.method_7334() == null) return false;
        if (!friends.p(class_16572.method_7334().name())) return false;
        return true;
    }
}
