package krispy.modules.render.j;

import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import krispy.event.MacroTickEvent;
import krispy.module.MacroCategories;
import krispy.module.StaticModules;
import krispy.module.Phase;
import krispy.module.settings.MacroActionSetting;
import krispy.module.settings.MacroBoolSetting;
import krispy.module.settings.MacroModeSetting;
import krispy.modules.misc.Freecam;
import krispy.modules.misc.MacroModule;
import krispy.modules.render.j.Designs;
import krispy.modules.render.j.FirstPersonArms;
import krispy.modules.render.j.Listening;
import krispy.modules.render.j.Medium;
import krispy.modules.render.j.Model;
import krispy.modules.render.j.Name;
import krispy.modules.render.j.PrunedAt;
import krispy.modules.render.j.CharacterLoader;
import krispy.modules.render.j.CharacterHolder;
import krispy.util.KrispyClient;
import krispy.util.Root;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_3887;
import net.minecraft.class_4507;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_970;
import net.minecraft.class_972;
import net.minecraft.class_976;
import net.minecraft.class_978;
import net.minecraft.class_979;
import net.minecraft.class_983;
import net.minecraft.class_989;

@Environment(value=EnvType.CLIENT)
public final class Character3D
extends MacroModule {
    private static final long FRIEND_REFRESH_NANOS = 1000000000L;
    private static final float MODEL_PIXEL = 0.05859375f;
    private static volatile Character3D active;
    private final MacroModeSetting character = this.addSetting("character", Character3D.S());
    private final MacroModeSetting detail;
    private final MacroBoolSetting heldItems;
    private final Int2BooleanOpenHashMap friendCache;
    private long friendsCheckedAt;
    private int scanTicks;
    private WeakReference<class_638> level;
    private static String[] a;

    public Character3D() {
        super("character-3d", "3D Character", "Replaces your player model with a 3D character.", MacroCategories.VISUALS);
        this.detail = this.addSetting("detail", new MacroModeSetting("Detail", Medium.MEDIUM.label, Medium.LOW.label, Medium.MEDIUM.label, Medium.HIGH.label));
        this.heldItems = this.addSetting("held-items", new MacroBoolSetting("Held Items", false));
        this.friendCache = new Int2BooleanOpenHashMap();
        this.level = new WeakReference<class_638>(null);
        this.addSetting("characters-folder", new MacroActionSetting("Open Characters Folder", this::X));
        this.character.onChange(this::h);
        this.detail.onChange(this::h);
    }

    private static MacroModeSetting S() {
        Designs.S();
        List<String> list = Designs.W();
        return new MacroModeSetting("Character", list.get(0), list.toArray(new String[0]));
    }

    private void l() {
        if (!Designs.S()) return;
        this.character.setModes(Designs.W());
    }

    private void X() {
        Path path = CharacterLoader.e();
        try {
            Files.createDirectories(path, new FileAttribute[0]);
        }
        catch (IOException iOException) {
            KrispyClient.send((MacroModule)this, KrispyClient.body().danger("Couldn't create ").text(path.toString()));
            return;
        }
        this.l();
        class_156.method_668().method_60932(path);
    }

    private void h() {
        if (!this.isEnabled()) return;
        Listening.h(Designs.Q(this.character.get()), Medium.byLabel(this.detail.get()));
    }

    @Override
    public void onEnable() {
        Listening.Z();
        this.W();
        this.l();
        this.h();
        active = this;
        this.on(MacroTickEvent.TYPE, Phase.POST, this::lmbd$onEnable$0);
    }

    @Override
    public void onDisable() {
        if (active == this) {
            active = null;
        }
        this.W();
        Listening.C();
    }

    private void W() {
        this.friendCache.clear();
        PrunedAt.e();
        this.level = new WeakReference<class_638>(class_310.method_1551().field_1687);
    }

    private void H() {
        class_638 class_6382 = class_310.method_1551().field_1687;
        if (this.level.get() == class_6382) return;
        this.W();
        Listening.M();
    }

    public static void Y(class_1297 class_12972, class_10055 class_100552) {
        Character3D character = active;
        Model model = character == null ? null : character.c(class_100552);
        CharacterHolder mC2 = (CharacterHolder)class_100552;
        mC2.krispy$setCharacter(model);
        if (model == null) return;
        class_1297 class_12973 = class_12972.method_5854();
        mC2.krispy$setSeat(class_12973 == null ? 0.0f : (class_12973 instanceof class_1309 ? 1.35f : 0.3f));
        if (class_100552.field_53338 == null) return;
        FirstPersonArms firstPersonArms = model.model;
        float f = firstPersonArms.maxY * firstPersonArms.scale - 32.0f;
        if (!(f > 0.0f)) return;
        class_100552.field_53338 = class_100552.field_53338.method_1031(0.0, (double)(f * 0.05859375f * class_100552.field_53453), 0.0);
    }

    static void s(String string) {
        Character3D character = active;
        if (character == null) return;
        KrispyClient.send((MacroModule)character, KrispyClient.body().text("Preparing ").name(string).text(", big models take a few seconds the first time"));
    }

    static void Q(String string, List<String> list) {
        Character3D character = active;
        if (character == null) return;
        Root root = KrispyClient.body().name(string);
        if (list.isEmpty()) {
            String[] stringArray = a;
            root.text(" has no skeleton the client recognises, so it moves as one piece");
        } else {
            root.text(" only moves its ").value(String.join((CharSequence)" and ", list)).text(", the rest of its skeleton wasn't recognised");
        }
        KrispyClient.send((MacroModule)character, root);
    }

    static void E(Name name, Throwable throwable) {
        String string;
        Throwable throwable2;
        Character3D character = active;
        if (character == null) return;
        Throwable throwable3 = throwable2 = throwable instanceof UncheckedIOException && throwable.getCause() != null ? throwable.getCause() : throwable;
        if (!(throwable2 instanceof IOException) && !(throwable2 instanceof IllegalStateException)) {
            String[] stringArray = a;
            string = "the file couldn't be read, see the log";
        } else {
            string = throwable2.getMessage();
        }
        String string2 = string;
        KrispyClient.send((MacroModule)character, KrispyClient.body().text("Couldn't load ").name(name.B()).text(": ").danger(string2));
    }

    static Model q(class_10017 class_100172) {
        if (!(class_100172 instanceof CharacterHolder)) return null;
        CharacterHolder mC2 = (CharacterHolder)class_100172;
        Model model = mC2.krispy$character();
        return model;
    }

    static float u(class_10017 class_100172) {
        if (!(class_100172 instanceof CharacterHolder)) return 0.0f;
        CharacterHolder mC2 = (CharacterHolder)class_100172;
        float f = mC2.krispy$seat();
        return f;
    }

    public static boolean M(class_10017 class_100172) {
        if (Character3D.q(class_100172) == null) return false;
        return true;
    }

    public static boolean a(class_3887<?, ?> class_38872, class_10017 class_100172) {
        if (Character3D.q(class_100172) == null) {
            return false;
        }
        if (class_38872 instanceof class_970) return true;
        if (class_38872 instanceof class_972) return true;
        if (class_38872 instanceof class_979) return true;
        if (class_38872 instanceof class_4507) return true;
        if (class_38872 instanceof class_976) return true;
        if (class_38872 instanceof class_983) return true;
        if (class_38872 instanceof class_978) return true;
        if (!(class_38872 instanceof class_989)) return false;
        if (Character3D.p()) return false;
        return true;
    }

    private static boolean p() {
        Character3D character = active;
        if (character == null) return false;
        if (!character.heldItems.get()) return false;
        return true;
    }

    static Model o() {
        Character3D character = active;
        if (character == null) {
            return null;
        }
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (class_7462 == null) return null;
        if (class_7462.method_7325()) return null;
        Model model = Listening.I(Designs.Q(character.character.get()), Medium.byLabel(character.detail.get()));
        if (model == null) return null;
        if (!model.model.firstPersonArms) return null;
        Model model2 = model;
        return model2;
    }

    private Model c(class_10055 class_100552) {
        if (class_100552.field_53542) {
            return null;
        }
        class_310 class_3102 = class_310.method_1551();
        if (!this.t(class_3102, class_100552)) {
            return null;
        }
        Model model = Listening.I(Designs.Q(this.character.get()), Medium.byLabel(this.detail.get()));
        return model;
    }

    private boolean t(class_310 class_3102, class_10055 class_100552) {
        class_746 class_7462 = class_3102.field_1724;
        if (class_7462 == null) return false;
        if (class_3102.field_1687 == null) return false;
        if (class_100552.field_53528 != class_7462.method_5628()) {
            return false;
        }
        Freecam freecam = StaticModules.get(Freecam.class);
        if (freecam != null) {
            if (freecam.isEnabled()) return true;
        }
        if (!class_3102.field_1690.method_31044().method_31034()) return true;
        if (class_3102.field_1755 == null) return false;
        if (class_7462.method_6113()) return false;
        return true;
    }

    private boolean F(class_310 class_3102, int n) {
        long l = System.nanoTime();
        if (l - this.friendsCheckedAt > 1000000000L) {
            this.friendCache.clear();
            this.friendsCheckedAt = l;
        }
        if (this.friendCache.containsKey(n)) {
            return this.friendCache.get(n);
        }
        boolean bl = false;
        this.friendCache.put(n, bl);
        return bl;
    }

    private void lmbd$onEnable$0(MacroTickEvent macroTickEvent) {
        this.H();
        if (++this.scanTicks % 40 != 0) return;
        this.l();
    }

    static {
        a = new String[]{"Character", "Detail", "Couldn't load ", ", the rest of its skeleton wasn't recognised", " has no skeleton the client recognises, so it moves as one piece", ": ", "character-3d", "Couldn't create ", " only moves its ", "Held Items", "Open Characters Folder", " and ", "characters-folder", "character", "detail", "3D Character", "the file couldn't be read, see the log", ", big models take a few seconds the first time", "Replaces your player model with a 3D character.", "Preparing ", "held-items"};
    }
}
