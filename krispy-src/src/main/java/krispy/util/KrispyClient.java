package krispy.util;

import krispy.gui.Theme;
import krispy.modules.misc.MacroModule;
import krispy.util.Root;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_5250;

@Environment(value=EnvType.CLIENT)
public final class KrispyClient {
    private static final String HEADER = "Krispy Client";
    private static final int DARK_GREY = 0x555555;
    private static final int GREY = 0xAAAAAA;
    private static final int WHITE = 0xFFFFFF;
    private static final int DANGER = 0xFF5555;
    private static final int GOOD = 0x55FF55;
    private static final int WARN = 0xFFAA00;
    private static final int VALUE = 0x55FFFF;

    private KrispyClient() {
    }

    public static Root body() {
        return new Root();
    }

    public static void send(MacroModule macroModule, class_2561 class_25612) {
        KrispyClient.onClientThread(() -> KrispyClient.lmbd$send$0(macroModule, class_25612));
    }

    public static void send(MacroModule macroModule, Root root) {
        KrispyClient.send(macroModule, root.build());
    }

    public static void send(MacroModule macroModule, String string) {
        KrispyClient.send(macroModule, (class_2561)class_2561.method_43470((String)string));
    }

    public static void actionBar(MacroModule macroModule, Root root) {
        class_2561 class_25612 = root.build();
        KrispyClient.onClientThread(() -> KrispyClient.lmbd$actionBar$0(macroModule, class_25612));
    }

    private static void addLine(MacroModule macroModule, class_2561 class_25612) {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1705 == null) return;
        class_3102.field_1705.method_1743().method_1812((class_2561)KrispyClient.line(macroModule, class_25612));
    }

    private static class_5250 line(MacroModule macroModule, class_2561 class_25612) {
        return class_2561.method_43473().method_10852((class_2561)class_2561.method_43470((String)"[").method_54663(0x555555)).method_10852((class_2561)class_2561.method_43470((String)HEADER).method_54663(Theme.accent(1.0f) & 0xFFFFFF)).method_10852((class_2561)class_2561.method_43470((String)"] ").method_54663(0x555555)).method_10852((class_2561)class_2561.method_43470((String)macroModule.name()).method_54663(0xFFFFFF)).method_10852((class_2561)class_2561.method_43470((String)" : ").method_54663(0x555555)).method_10852((class_2561)class_2561.method_43473().method_54663(0xAAAAAA).method_10852(class_25612));
    }

    private static void onClientThread(Runnable runnable) {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.method_18854()) {
            runnable.run();
            return;
        } else {
            class_3102.execute(runnable);
        }
    }

    private static void lmbd$actionBar$0(MacroModule macroModule, class_2561 class_25612) {
        class_310 class_3102 = class_310.method_1551();
        if (!macroModule.notificationsOn() || class_3102.field_1705 == null) return;
        class_3102.field_1705.method_1758((class_2561)KrispyClient.line(macroModule, class_25612), false);
    }

    private static void lmbd$send$0(MacroModule macroModule, class_2561 class_25612) {
        if (!macroModule.notificationsOn()) return;
        KrispyClient.addLine(macroModule, class_25612);
    }
}
