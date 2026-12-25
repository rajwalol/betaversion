package krispy.weapon;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Random;
import krispy.modules.render.CSGOKnifes;
import krispy.util.Unknown2;
import krispy.weapon.ButterflyKcm;
import krispy.weapon.Clip;
import krispy.weapon.Extra;
import krispy.weapon.KnifeRenderer;
import krispy.weapon.KrispyCase;
import krispy.weapon.Rest;
import krispy.weapon.StopAll;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_765;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class KnifeManager {
    private static final Extra frame = new Extra();
    private static final Matrix4f arm = new Matrix4f();
    private static final Matrix4f[] knife = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
    private static final Rest anim = new Rest();
    private static final Random random = new Random();
    private static boolean equipped;
    private static boolean wantIntro;
    private static boolean pendingCase;
    private static boolean enabledThisSession;
    private static boolean equipOnStart;
    private static long lastNanos;
    private static boolean inspectWasDown;
    private static volatile boolean inspectRequested;
    private static boolean wasShown;
    private static int lastSlot;
    private static class_1792 lastItem;
    private static long lastShownNanos;

    private KnifeManager() {
    }

    public static void enable() {
        ButterflyKcm.load();
        StopAll.preload();
        equipOnStart = !enabledThisSession && KnifeManager.savedEquipped();
        enabledThisSession = true;
        wantIntro = !equipOnStart;
        equipped = equipOnStart;
        pendingCase = false;
        lastNanos = 0L;
        KnifeManager.resetMotion();
    }

    private static Path stateFile() {
        return class_310.method_1551().field_1697.toPath().resolve("config").resolve("krispy-csgo.txt");
    }

    private static boolean savedEquipped() {
        try {
            return Files.readString(KnifeManager.stateFile()).contains("equipped=true");
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void saveEquipped(boolean bl) {
        try {
            Files.createDirectories(KnifeManager.stateFile().getParent(), new FileAttribute[0]);
            Files.writeString(KnifeManager.stateFile(), (CharSequence)("equipped=" + bl + "\n"), new OpenOption[0]);
            return;
        }
        catch (Throwable throwable) {

        }
    }

    public static void disable() {
        wantIntro = false;
        pendingCase = false;
        KnifeManager.resetMotion();
        StopAll.stop();
        class_310 class_3102 = class_310.method_1551();
        class_3102.execute(() -> KnifeManager.lmbd$disable$0(class_3102));
    }

    private static void resetMotion() {
        anim.reset();
        wasShown = false;
        lastSlot = -1;
        lastItem = null;
        lastShownNanos = 0L;
        inspectWasDown = false;
        inspectRequested = false;
    }

    public static void requestInspect() {
        inspectRequested = true;
    }

    public static String debugState() {
        return "equipped=" + equipped + " anim=" + anim.current();
    }

    public static boolean equipped() {
        return equipped;
    }

    public static void openCase() {
        if (!CSGOKnifes.H()) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        class_3102.execute(() -> KnifeManager.lmbd$openCase$0(class_3102));
    }

    public static void equip() {
        equipped = true;
        KnifeManager.saveEquipped(true);
        class_310 class_3102 = class_310.method_1551();
        class_3102.execute(() -> KnifeManager.lmbd$equip$0(class_3102));
    }

    public static void caseClosed() {
    }

    public static float volume() {
        class_310 class_3102 = class_310.method_1551();
        return (float)(CSGOKnifes.volume.getValue() / 100.0) * class_3102.field_1690.method_71978(class_3419.field_15250);
    }

    public static int blurRadius(int n) {
        class_310 class_3102 = class_310.method_1551();
        return class_3102.field_1755 instanceof KrispyCase && n > 0 ? Math.max(n, 10) : n;
    }

    private static boolean shows(class_1799 class_17992) {
        boolean bl;
        switch (CSGOKnifes.show.getModeIndex()) {
            case 1: {
                return true;
            }
            case 2: {
                bl = class_17992.method_31573(class_3489.field_42611);
                return bl;
            }
            case 3: {
                bl = class_17992.method_7960();
                return bl;
            }
            case 4: {
                if (class_17992.method_7960()) return true;
                if (!class_17992.method_31573(class_3489.field_42611)) return false;
                return true;
            }
            default: {
                bl = class_17992.method_31573(class_3489.field_42614);
            }
        }
        return bl;
    }

    public static boolean ownsMainHand(class_1799 class_17992) {
        if (!CSGOKnifes.H()) return false;
        if (!equipped) return false;
        if (!KnifeManager.shows(class_17992)) return false;
        return true;
    }

    public static boolean renderMainHand(class_742 class_7422, float f, float f2, class_1799 class_17992, float f3, class_4587 class_45872, int n) {
        boolean bl;
        boolean bl2;
        boolean bl3;
        if (!CSGOKnifes.H() || class_7422 == null) {
            return false;
        }
        class_310 class_3102 = class_310.method_1551();
        if (wantIntro) {
            wantIntro = false;
            if (CSGOKnifes.intro.getValue()) {
                pendingCase = true;
            } else {
                equipped = true;
            }
        }
        if (pendingCase && class_3102.field_1755 == null) {
            pendingCase = false;
            KnifeManager.openCase();
        }
        long l = System.nanoTime();
        float f4 = lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(l - lastNanos) / 1.0E9f);
        lastNanos = l;
        boolean bl4 = bl3 = equipped && KnifeManager.shows(class_17992);
        if (!bl3) {
            wasShown = false;
            anim.syncSwing(f2);
            return false;
        }
        ButterflyKcm butterflyKcm = ButterflyKcm.now();
        if (butterflyKcm == null || KnifeRenderer.failed() || !KnifeRenderer.ensure()) {
            anim.syncSwing(f2);
            return false;
        }
        int n2 = class_7422.method_31548().method_67532();
        boolean bl5 = bl2 = l - lastShownNanos > 400000000L;
        if (!wasShown && bl2 || n2 != lastSlot || class_17992.method_7909() != lastItem) {
            anim.equip(random);
            anim.syncSwing(f2);
        }
        wasShown = true;
        lastSlot = n2;
        lastItem = class_17992.method_7909();
        lastShownNanos = l;
        boolean bl6 = false;
        int n3 = CSGOKnifes.inspectKey.getValue();
        if (n3 >= 0 && class_3102.field_1755 == null) {
            bl = Unknown2.isKeyPressed(n3);
            bl6 = bl && !inspectWasDown;
            inspectWasDown = bl;
        }
        if (inspectRequested) {
            inspectRequested = false;
            bl6 = true;
        }
        if (!(bl = anim.observeSwing(f2, class_3102.field_1755 == null)) && bl6 && !anim.playing()) {
            anim.inspect(random, CSGOKnifes.spinInspectOnly.getValue());
        }
        anim.update(f4);
        int n4 = Math.max(1, class_3102.method_22683().method_4489());
        int n5 = Math.max(1, class_3102.method_22683().method_4506());
        KnifeManager.frame.proj = new Matrix4f().perspective((float)Math.toRadians(70.0), (float)n4 / (float)n5, 0.05f, 100.0f);
        KnifeManager.frame.extra = new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix()).mul((Matrix4fc)class_45872.method_23760().method_23761());
        KnifeManager.frame.block = class_765.method_24186((int)n);
        KnifeManager.frame.sky = class_765.method_24187((int)n);
        Clip.matrices(KnifeManager.anim.pose, anim.renderedSwing(f2), arm, knife, anim.stabilizesDepth());
        KnifeRenderer.drawHold(frame, arm, knife);
        return true;
    }

    private static void lmbd$equip$0(class_310 class_3102) {
        if (!(class_3102.field_1755 instanceof KrispyCase)) return;
        class_3102.method_1507(null);
    }

    private static void lmbd$openCase$0(class_310 class_3102) {
        if (class_3102.field_1687 == null || class_3102.field_1755 instanceof KrispyCase) return;
        class_3102.method_1507((class_437)new KrispyCase());
    }

    private static void lmbd$disable$0(class_310 class_3102) {
        if (!(class_3102.field_1755 instanceof KrispyCase)) return;
        class_3102.method_1507(null);
    }

    static {
        lastSlot = -1;
    }
}
