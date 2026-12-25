package krispy.util;

import java.util.Arrays;
import krispy.util.EmptyMask;

final class BottomSectionY {
    final int bottomSectionY;
    final EmptyMask[] sky;

    BottomSectionY(int n, int n2) {
        this.bottomSectionY = n2;
        this.sky = new EmptyMask[n + 2];
        Arrays.fill((Object[])this.sky, (Object)EmptyMask.UNKNOWN);
    }
}
