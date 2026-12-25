package krispy.modules.render.j;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import krispy.modules.render.j.Character3D;
import krispy.modules.render.j.FirstPersonArms;
import krispy.modules.render.j.Medium;
import krispy.modules.render.j.Model;
import krispy.modules.render.j.Name;
import krispy.modules.render.j.MipTexture;
import krispy.modules.render.j.CharacterAssets;
import krispy.modules.render.j.CharacterMesh;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1044;
import net.minecraft.class_310;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public final class Listening {
    private static String[] a;
    private static Logger LOGGER;
    private static final int KEEP = 4;
    private static ForkJoinPool POOL;
    private static final Map<String,CharacterAssets> ENTRIES;
    private static boolean listening;
    private static CharacterAssets shown;

    private Listening() {
    }

    static void Z() {
        listening = true;
    }

    public static void U() {
        if (!listening) return;
        Listening.M();
    }

    static void h(Name name, Medium medium) {
        String string = name.C() + "/" + medium.name();
        if (ENTRIES.containsKey(string)) return;
        CharacterAssets r87f4560b4c09f4 = new CharacterAssets(name, medium);
        ENTRIES.put(string, r87f4560b4c09f4);
        Listening.B();
        CompletableFuture.runAsync(() -> Listening.lmbd$prepare$0(r87f4560b4c09f4), POOL);
    }

    static Model I(Name name, Medium medium) {
        String string = name.C() + "/" + medium.name();
        CharacterAssets r87f4560b4c09f4 = ENTRIES.get(string);
        if (r87f4560b4c09f4 == null) {
            CharacterAssets r87f4560b4c09f42 = new CharacterAssets(name, medium);
            ENTRIES.put(string, r87f4560b4c09f42);
            Listening.B();
            CompletableFuture.runAsync(() -> Listening.lmbd$ready$0(r87f4560b4c09f42), POOL);
            return Listening.e();
        }
        if (r87f4560b4c09f4.worn != null) {
            shown = r87f4560b4c09f4;
            return r87f4560b4c09f4.worn;
        }
        FirstPersonArms firstPersonArms = r87f4560b4c09f4.model;
        if (r87f4560b4c09f4.failed) {
            return null;
        }
        if (firstPersonArms == null) {
            return Listening.e();
        }
        class_310.method_1551().method_1531().method_4616(r87f4560b4c09f4.texture, (class_1044)new MipTexture(r87f4560b4c09f4.texture.toString(), firstPersonArms.atlasWidth, firstPersonArms.atlasHeight, firstPersonArms.atlasMips));
        r87f4560b4c09f4.worn = new Model(firstPersonArms, r87f4560b4c09f4.texture);
        shown = r87f4560b4c09f4;
        return r87f4560b4c09f4.worn;
    }

    private static Model e() {
        CharacterAssets r87f4560b4c09f4 = shown;
        if (r87f4560b4c09f4 == null) return null;
        if (!ENTRIES.containsValue(r87f4560b4c09f4)) return null;
        Model model = r87f4560b4c09f4.worn;
        return model;
    }

    private static void f(CharacterAssets r87f4560b4c09f4) {
        try {
            FirstPersonArms firstPersonArms = CharacterMesh.H(r87f4560b4c09f4.design, r87f4560b4c09f4.detail);
            LOGGER.info("[Krispy] 3D Character '{}' ({}) built: {} triangles in {} ms", r87f4560b4c09f4.design.B(), r87f4560b4c09f4.detail.label, firstPersonArms.c(), firstPersonArms.buildMillis);
            r87f4560b4c09f4.model = firstPersonArms;
            return;
        }
        catch (Throwable throwable) {
            r87f4560b4c09f4.failed = true;
            LOGGER.error("[Krispy] 3D Character '{}' ({}) failed to build", r87f4560b4c09f4.design.B(), r87f4560b4c09f4.detail.label, throwable);
            Character3D.E(r87f4560b4c09f4.design, throwable);
        }
    }

    private static void B() {
        Iterator<CharacterAssets> iterator = ENTRIES.values().iterator();
        while (ENTRIES.size() > 4 && iterator.hasNext()) {
            CharacterAssets r87f4560b4c09f4 = iterator.next();
            Listening.m(r87f4560b4c09f4);
            iterator.remove();
        }
    }

    static void M() {
        for (CharacterAssets r87f4560b4c09f4 : ENTRIES.values()) {
            Listening.m(r87f4560b4c09f4);
        }
    }

    static void C() {
        Listening.M();
        ENTRIES.clear();
        shown = null;
    }

    private static void m(CharacterAssets r87f4560b4c09f4) {
        if (r87f4560b4c09f4.worn == null) return;
        r87f4560b4c09f4.worn = null;
        class_310.method_1551().method_1531().method_4615(r87f4560b4c09f4.texture);
    }

    private static void lmbd$ready$0(CharacterAssets r87f4560b4c09f4) {
        Listening.f(r87f4560b4c09f4);
    }

    private static void lmbd$prepare$0(CharacterAssets r87f4560b4c09f4) {
        Listening.f(r87f4560b4c09f4);
    }

    private static ForkJoinWorkerThread lmbd$static$0(ForkJoinPool forkJoinPool) {
        ForkJoinWorkerThread forkJoinWorkerThread = ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(forkJoinPool);
        forkJoinWorkerThread.setName("Krispy Character Builder " + forkJoinWorkerThread.getPoolIndex());
        forkJoinWorkerThread.setDaemon(true);
        forkJoinWorkerThread.setPriority(4);
        return forkJoinWorkerThread;
    }

    static {
        a = new String[]{"[Krispy] 3D Character '{}' ({}) failed to build", "Krispy Character Builder ", "[Krispy] 3D Character '{}' ({}) built: {} triangles in {} ms", "Krispy"};
        LOGGER = LoggerFactory.getLogger("Krispy");
        POOL = new ForkJoinPool(Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 2)), Listening::lmbd$static$0, null, false);
        ENTRIES = new LinkedHashMap<String,CharacterAssets>(8, 0.75f, true);
    }
}
