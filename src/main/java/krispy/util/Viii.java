package krispy.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_5455;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_9334;

@Environment(value=EnvType.CLIENT)
public final class Viii {
    private static final String[] ROMAN = new String[]{"i", "ii", "iii", "iv", "v", "vi", "vii", "viii", "ix", "x"};
    private static class_5455 cachedFor;
    private static List<class_6880<class_1887>> cached;

    private Viii() {
    }

    public static class_1792 resolve(String string) {
        class_2960 class_29602;
        Object object;
        Object object2 = object = string == null ? "" : string.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        if (((String)object).isEmpty()) {
            return null;
        }
        if (((String)object).indexOf(58) < 0) {
            object = "minecraft:" + (String)object;
        }
        if ((class_29602 = class_2960.method_12829((String)object)) == null) return null;
        if (!class_7923.field_41178.method_10250(class_29602)) return null;
        class_1792 class_17922 = (class_1792)class_7923.field_41178.method_63535(class_29602);
        if (class_17922 == class_1802.field_8162) {
            return null;
        }
        class_1792 class_17923 = class_17922;
        return class_17923;
    }

    public static String stored(class_1792 class_17922) {
        class_2960 class_29602 = class_7923.field_41178.method_10221((class_1792)class_17922);
        return "minecraft".equals(class_29602.method_12836()) ? class_29602.method_12832() : class_29602.toString();
    }

    public static boolean supports(class_1792 class_17922) {
        if (class_17922 == null) {
            return false;
        }
        if (class_17922 == class_1802.field_8598) {
            return true;
        }
        List<class_6880<class_1887>> list = Viii.all();
        class_1799 class_17992 = class_17922.method_7854();
        if (list.isEmpty()) {
            return class_17992.method_57826(class_9334.field_53695);
        }
        for (class_6880<class_1887> class_68802 : list) {
            if (!((class_1887)class_68802.comp_349()).method_60046(class_17992)) continue;
            return true;
        }
        return false;
    }

    public static List<class_6880<class_1887>> applicable(class_1792 class_17922) {
        ArrayList<class_6880<class_1887>> arrayList = new ArrayList<class_6880<class_1887>>();
        if (class_17922 == null) {
            return arrayList;
        }
        class_1799 class_17992 = class_17922.method_7854();
        boolean bl = class_17922 == class_1802.field_8598;
        for (class_6880<class_1887> class_68802 : Viii.all()) {
            if (!bl && !((class_1887)class_68802.comp_349()).method_60046(class_17992)) continue;
            arrayList.add(class_68802);
        }
        arrayList.sort(Comparator.comparing(Viii::lmbd$applicable$0, String.CASE_INSENSITIVE_ORDER));
        return arrayList;
    }

    public static List<class_6880<class_1887>> all() {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1687 == null) {
            return List.of();
        }
        class_5455 class_54552 = class_3102.field_1687.method_30349();
        if (class_54552 == cachedFor) return cached;
        ArrayList arrayList = new ArrayList();
        class_54552.method_30530(class_7924.field_41265).method_42017().forEach(arrayList::add);
        cached = List.copyOf(arrayList);
        cachedFor = class_54552;
        return cached;
    }

    public static String path(class_6880<class_1887> class_68802) {
        return class_68802.method_40230().map(Viii::lmbd$path$0).orElse("");
    }

    public static String key(String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        StringBuilder stringBuilder = new StringBuilder(string2.length());
        for (int i = 0; i < string2.length(); ++i) {
            char c = string2.charAt(i);
            if ((c < 'a' || c > 'z') && (c < '0' || c > '9')) continue;
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    public static Map<String, Integer> parse(String string) {
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        if (string == null) {
            return linkedHashMap;
        }
        for (String string2 : string.split("[,;]")) {
            String string3;
            int n;
            String string4 = string2.trim();
            if (string4.isEmpty()) continue;
            int n2 = 1;
            int n3 = string4.lastIndexOf(32);
            if (n3 > 0 && (n = Viii.level(string4.substring(n3 + 1).trim())) > 0) {
                n2 = n;
                string4 = string4.substring(0, n3).trim();
            }
            if ((string3 = Viii.key(string4)).isEmpty()) continue;
            linkedHashMap.put(string3, n2);
        }
        return linkedHashMap;
    }

    private static int level(String string) {
        try {
            int n = Integer.parseInt(string);
            if (n < 1) return 0;
            if (n > 10) return 0;
            int n2 = n;
            return n2;
        }
        catch (NumberFormatException numberFormatException) {
            String string2 = string.toLowerCase(Locale.ROOT);
            int n = 0;
            while (n < ROMAN.length) {
                if (ROMAN[n].equals(string2)) {
                    return n + 1;
                }
                ++n;
            }
            return 0;
        }
    }

    public static String roman(int n) {
        return n >= 1 && n <= ROMAN.length ? ROMAN[n - 1].toUpperCase(Locale.ROOT) : Integer.toString(n);
    }

    private static String lmbd$path$0(class_5321 class_53212) {
        return class_53212.method_29177().method_12832();
    }

    private static String lmbd$applicable$0(class_6880 class_68802) {
        return ((class_1887)class_68802.comp_349()).comp_2686().getString();
    }

    static {
        cached = List.of();
    }
}
