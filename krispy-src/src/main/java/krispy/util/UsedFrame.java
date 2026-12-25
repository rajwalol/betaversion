package krispy.util;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;

@Environment(value=EnvType.CLIENT)
final class UsedFrame {
    final class_243[] outline;
    final class_243[] curves;
    final class_243[] edges;
    private final double x0;
    private final double z0;
    private final double x1;
    private final double z1;
    private final double radius;
    private final int mask;
    public long usedFrame;

    public UsedFrame(double d, double d2, double d3, double d4, double d5, int n) {
        this.x0 = d;
        this.z0 = d2;
        this.x1 = d3;
        this.z1 = d4;
        this.radius = d5;
        this.mask = n;
        boolean bl = (n & 1) != 0;
        boolean bl2 = (n & 2) != 0;
        boolean bl3 = (n & 4) != 0;
        boolean bl4 = (n & 8) != 0;
        double d6 = bl && bl3 ? d5 : 0.0;
        double d7 = bl && bl4 ? d5 : 0.0;
        double d8 = bl2 && bl4 ? d5 : 0.0;
        double d9 = bl2 && bl3 ? d5 : 0.0;
        ArrayList<class_243> arrayList = new ArrayList<class_243>(20);
        ArrayList<class_243> arrayList2 = new ArrayList<class_243>(32);
        ArrayList<class_243> arrayList3 = new ArrayList<class_243>(8);
        UsedFrame.corner(arrayList, arrayList2, d + d6, d2 + d6, d6, 180.0);
        UsedFrame.corner(arrayList, arrayList2, d3 - d7, d2 + d7, d7, 270.0);
        UsedFrame.corner(arrayList, arrayList2, d3 - d8, d4 - d8, d8, 0.0);
        UsedFrame.corner(arrayList, arrayList2, d + d9, d4 - d9, d9, 90.0);
        if (bl) {
            UsedFrame.edge(arrayList3, d + d6, d2, d3 - d7, d2);
        }
        if (bl2) {
            UsedFrame.edge(arrayList3, d + d9, d4, d3 - d8, d4);
        }
        if (bl3) {
            UsedFrame.edge(arrayList3, d, d2 + d6, d, d4 - d9);
        }
        if (bl4) {
            UsedFrame.edge(arrayList3, d3, d2 + d7, d3, d4 - d8);
        }
        this.outline = arrayList.toArray(new class_243[0]);
        this.curves = arrayList2.toArray(new class_243[0]);
        this.edges = arrayList3.toArray(new class_243[0]);
    }

    public boolean matches(double d, double d2, double d3, double d4, double d5, int n) {
        if (this.mask != n) return false;
        if (Double.compare(this.x0, d) != 0) return false;
        if (Double.compare(this.z0, d2) != 0) return false;
        if (Double.compare(this.x1, d3) != 0) return false;
        if (Double.compare(this.z1, d4) != 0) return false;
        if (Double.compare(this.radius, d5) != 0) return false;
        return true;
    }

    private static void corner(List<class_243> list, List<class_243> list2, double d, double d2, double d3, double d4) {
        if (d3 <= 0.0) {
            list.add(new class_243(d, 63.0, d2));
            return;
        } else {
            class_243 class_2432 = null;
            for (int i = 0; i <= 4; ++i) {
                double d5 = Math.toRadians(d4 + 90.0 * (double)i / 4.0);
                class_243 class_2433 = new class_243(d + Math.cos(d5) * d3, 63.0, d2 + Math.sin(d5) * d3);
                list.add(class_2433);
                if (class_2432 != null) {
                    list2.add(class_2432);
                    list2.add(class_2433);
                }
                class_2432 = class_2433;
            }
        }
    }

    private static void edge(List<class_243> list, double d, double d2, double d3, double d4) {
        list.add(new class_243(d, 63.0, d2));
        list.add(new class_243(d3, 63.0, d4));
    }
}
