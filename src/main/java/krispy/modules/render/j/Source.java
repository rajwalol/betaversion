package krispy.modules.render.j;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class Source {
    final int bone;
    final int layer;
    final List<Integer> source = new ArrayList<Integer>();
    int[][] levels;

    Source(int n, int n2) {
        this.bone = n;
        this.layer = n2;
    }
}
