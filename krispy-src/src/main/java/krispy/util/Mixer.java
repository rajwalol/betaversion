package krispy.util;

import java.util.ArrayList;
import java.util.List;
import krispy.util.Shade;
import krispy.util.Width;

public final class Mixer {
    private Mixer() {
    }

    public static Width create(long l) {
        long l2 = Mixer.mix(l);
        int n = 7 + (int)(l2 & 3L);
        int n2 = 7 + (int)(l2 >>> 6 & 3L);
        ArrayList<Shade> arrayList = new ArrayList<Shade>();
        for (int i = 0; i < n2; ++i) {
            int n3 = Math.min(i, n2 - 1 - i);
            int n4 = n3 == 0 ? 2 : (n3 == 1 ? 1 : 0);
            long l3 = Mixer.mix(l2 + (long)i * -7046029254386353131L);
            int n5 = n4 + ((l3 & 3L) == 0L ? 1 : 0);
            int n6 = n4 + ((l3 >>> 3 & 3L) == 0L ? 1 : 0);
            if (i == n2 / 2) {
                n5 = 0;
                n6 = 0;
            }
            for (int j = n5; j < n - n6; ++j) {
                arrayList.add(new Shade(j, i, 0));
            }
        }
        return new Width(n, n2, List.copyOf(arrayList));
    }

    private static long mix(long l) {
        l = (l ^ l >>> 30) * -4658895280553007687L;
        l = (l ^ l >>> 27) * -7723592293110705685L;
        return l ^ l >>> 31;
    }
}
