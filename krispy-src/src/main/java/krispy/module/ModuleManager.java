package krispy.module;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import krispy.client.KrispyClient;
import krispy.event.KeyEvent;
import krispy.event.MouseButtonEvent;
import krispy.event.Subscribe;
import krispy.gui.ClickGuiScreen;
import krispy.gui.FriendsScreen;
import krispy.gui.ModuleToggle;
import krispy.module.Category;
import krispy.module.Module;
import krispy.module.settings.KeybindSetting;
import krispy.module.settings.Setting;
import krispy.modules.client.Friends;
import krispy.modules.client.KrispyPlus;
import krispy.modules.combat.AnchorMacro;
import krispy.modules.combat.AutoCrystal;
import krispy.modules.combat.AutoInvTotem;
import krispy.modules.combat.AutoTotem;
import krispy.modules.combat.CrystalOptimizer;
import krispy.modules.combat.DoubleAnchor;
import krispy.modules.combat.ElytraSwap;
import krispy.modules.combat.HitBox;
import krispy.modules.combat.HoverTotem;
import krispy.modules.combat.MaceBomber;
import krispy.modules.combat.MaceSwap;
import krispy.modules.combat.KillAura;
import krispy.modules.combat.NoHitDelay;
import krispy.modules.combat.ShieldBreaker;
import krispy.modules.combat.SpearSwap;
import krispy.modules.combat.StaticHitBoxes;
import krispy.modules.combat.TotemOffhand;
import krispy.modules.combat.TriggerBot;
import krispy.modules.donut.NoGeodeFinder;
import krispy.modules.donut.ChunkFinder;
import krispy.modules.donut.SusChunkV2;
import krispy.modules.donut.AntiTrap;
import krispy.modules.donut.AuctionSniper;
import krispy.modules.donut.AutoRTP;
import krispy.modules.donut.AutoSpawnerSell;
import krispy.modules.donut.ChunkFinderBetter;
import krispy.modules.donut.FakeScoreboard;
import krispy.modules.donut.AutoSell;
import krispy.modules.donut.OGScoreboard;
import krispy.modules.donut.PlayerBypass;
import krispy.modules.donut.PrimeChunkFinder;
import krispy.modules.donut.RegionMap;
import krispy.modules.donut.ShulkerDropper;
import krispy.modules.donut.SpawnerDropper;
import krispy.modules.donut.SpawnerOrder;
import krispy.modules.donut.StaffList;
import krispy.modules.donut.SusChunkFinder;
import krispy.modules.donut.BlockEntityDebug;
import krispy.modules.macros.SpawnerProtect;
import krispy.modules.macros.h.AHSell;
import krispy.modules.macros.h.MarketFlipper;
import krispy.modules.macros.h.OrderDropper;
import krispy.modules.macros.h.PanicPay;
import krispy.modules.macros.h.TPMacro;
import krispy.modules.misc.SwingSpeed;
import krispy.modules.misc.AutoEat;
import krispy.modules.misc.AutoFirework;
import krispy.modules.misc.AutoMine;
import krispy.modules.misc.AutoTool;
import krispy.modules.misc.AutoTpa;
import krispy.modules.misc.CordSnapper;
import krispy.modules.misc.ElytraGlide;
import krispy.modules.misc.FakePay;
import krispy.modules.misc.FastPlace;
import krispy.modules.misc.Freecam;
import krispy.modules.misc.Freelook;
import krispy.modules.misc.NameProtect;
import krispy.modules.misc.PlayerDetection;
import krispy.modules.misc.SkinProtect;
import krispy.modules.render.AntiLag;
import krispy.modules.render.SkyShaders;
import krispy.modules.render.BedrockESP;
import krispy.modules.render.BlockESP;
import krispy.modules.render.BlockNotifier;
import krispy.modules.render.CustomTools;
import krispy.modules.render.CustomTotem;
import krispy.modules.render.StorageESP;
import krispy.modules.render.HUD;
import krispy.modules.render.Halloween;
import krispy.modules.render.HoleESP;
import krispy.modules.render.HandAura;
import krispy.modules.render.BlockOverlay;
import krispy.modules.render.PlayerESP;
import krispy.modules.render.SpawnerNotify;
import krispy.modules.render.CSGOKnifes;
import krispy.modules.render.SwingAnimations;
import krispy.modules.render.TargetHUD;
import krispy.modules.render.j.Character3D;
import krispy.util.SecureString;
import net.minecraft.class_408;
import net.minecraft.class_437;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<Module>();
    private final Map<Class<?>, Module> modulesByClass = new HashMap();
    private final Map<Category, List<Module>> modulesByCategory = new EnumMap<Category, List<Module>>(Category.class);

    public ModuleManager() {
        this.a();
        this.initKeybinds();
    }

    public void a() {
        this.register(new SwingAnimations());
        this.register(new Friends());
        this.register(new AntiLag());
        this.register(new ElytraSwap());
        this.register(new MaceSwap());
        this.register(new HitBox());
        this.register(new StaticHitBoxes());
        this.register(new AutoTotem());
        this.register(new HoverTotem());
        this.register(new AutoInvTotem());
        this.register(new AnchorMacro());
        this.register(new AutoCrystal());
        this.register(new DoubleAnchor());
        this.register(new KillAura());
        this.register(new MaceBomber());
        this.register(new SpearSwap());
        this.register(new ShieldBreaker());
        this.register(new NoHitDelay());
        this.register(new TotemOffhand());
        this.register(new TriggerBot());
        this.register(new CrystalOptimizer());
        this.register(new FastPlace());
        this.register(new Freecam());
        this.register(new Freelook());
        this.register(new AutoFirework());
        this.register(new ElytraGlide());
        this.register(new AutoTool());
        this.register(new SwingSpeed());
        this.register(new AutoEat());
        this.register(new AutoMine());
        this.register(new CordSnapper());
        this.register(new NameProtect());
        this.register(new SkinProtect());
        this.register(new PlayerDetection());
        this.register(new FakePay());
        this.macro(new AutoTpa());
        this.macro(new AutoRTP());
        this.macro(new SpawnerProtect());
        this.register(new ChunkFinder());
        this.macro(new SpawnerOrder());
        this.macro(new SpawnerDropper());
        this.macro(new AutoSell());
        this.macro(new ShulkerDropper());
        this.register(new AntiTrap());
        try {
            this.macro(new AuctionSniper());
        }
        catch (RuntimeException runtimeException) {
            System.err.println("Krispy: Auction Sniper unavailable: " + runtimeException.getMessage());
        }
        this.macro(new AutoSpawnerSell());
        this.register(new FakeScoreboard());
        this.register(new OGScoreboard());
        this.register(new RegionMap());
        this.register(new PlayerBypass());
        this.register(new SusChunkFinder());
        this.register(new SusChunkV2());
        this.register(new ChunkFinderBetter());
        this.safe("Prime Chunk Finder", PrimeChunkFinder::new);
        this.register(new BlockEntityDebug());
        this.register(new HoleESP());
        this.safe("Halloween", Halloween::new);
        this.safe("Custom Totem", CustomTotem::new);
        this.safe("Custom Tools", CustomTools::new);
        this.safe("CSGO Knifes", CSGOKnifes::new);
        this.register(new PlayerESP());
        this.register(new StorageESP());
        this.register(new BlockESP());
        this.register(new BlockNotifier());
        this.register(new BedrockESP());
        this.register(new SpawnerNotify());
        this.register(new TargetHUD());
        this.safe("3D Character", Character3D::new);
        this.safe("Block Overlay", BlockOverlay::new);
        this.safe("Hand Aura", HandAura::new);
        this.register(new KrispyPlus());
        this.register(new HUD());
        this.register(new SkyShaders());
        this.register(new StaffList());
        this.register(new NoGeodeFinder());
        this.macro(new MarketFlipper());
        this.macro(new AHSell());
        this.macro(new PanicPay());
        this.macro(new TPMacro());
        this.macro(new OrderDropper());
    }

    public List<Module> getEnabledModules() {
        return this.modules.stream().filter(Module::isEnabled).toList();
    }

    public List<Module> getAllModules() {
        return this.modules;
    }

    public void initKeybinds() {
        KrispyClient.INSTANCE.getEventBus().register(this);
        for (Module module : this.modules) {
            module.addSetting((Setting)((Object)new KeybindSetting(SecureString.of("Keybind"), module.getKeybind(), true).setDescription(SecureString.of("Key to enabled the module"))));
        }
    }

    public List<Module> getByCategory(Category category) {
        return this.modulesByCategory.getOrDefault((Object)category, List.of());
    }

    public Module getModuleByClass(Class<? extends Module> clazz) {
        Module module = this.modulesByClass.get(clazz);
        if (module != null) {
            return module;
        }
        for (Module module2 : this.modules) {
            if (!clazz.isInstance(module2)) continue;
            return module2;
        }
        return null;
    }

    private void safe(String string, Supplier<? extends Module> supplier) {
        try {
            this.register(supplier.get());
            return;
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: " + string + " unavailable: " + String.valueOf(throwable));
        }
    }

    private void macro(Module module) {
        module.setCategory(Category.MACROS);
        this.register(module);
    }

    public void register(Module module) {
        KrispyClient.INSTANCE.getEventBus().register(module);
        this.modules.add(module);
        this.modulesByClass.put(module.getClass(), module);
        this.modulesByCategory.computeIfAbsent(module.getCategory(), ModuleManager::lmbd$a$0).add(module);
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        ClickGuiScreen clickGuiScreen;
        class_437 class_4372;
        if (KrispyClient.mc.field_1755 instanceof FriendsScreen || keyEvent.mode != 1 || KrispyClient.mc != null && (class_4372 = KrispyClient.mc.field_1755) instanceof ClickGuiScreen && (clickGuiScreen = (ClickGuiScreen)class_4372).isTyping()) return;
        this.modules.forEach(arg_0 -> ModuleManager.lmbd$a$1(keyEvent, arg_0));
    }

    @Subscribe
    public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
        if (mouseButtonEvent.actions != 1 || mouseButtonEvent.button < 0 || mouseButtonEvent.button > 7 || KrispyClient.mc.field_1755 instanceof FriendsScreen || KrispyClient.mc.field_1755 instanceof ClickGuiScreen || KrispyClient.mc.field_1755 instanceof class_408) return;
        this.modules.forEach(arg_0 -> ModuleManager.lmbd$onMouseButton$0(mouseButtonEvent, arg_0));
    }

    private static void lmbd$onMouseButton$0(MouseButtonEvent mouseButtonEvent, Module module) {
        boolean bl;
        if (module.getKeybind() != mouseButtonEvent.button || !(bl = module instanceof KrispyPlus) && (KrispyClient.mc.field_1724 == null || KrispyClient.mc.field_1690 == null)) return;
        ModuleToggle.toggle(module);
    }

    private static void lmbd$a$1(KeyEvent keyEvent, Module module) {
        boolean bl;
        if (module.getKeybind() != keyEvent.key || !(bl = module instanceof KrispyPlus) && (KrispyClient.mc.field_1724 == null || KrispyClient.mc.field_1690 == null || KrispyClient.mc.field_1755 instanceof class_408)) return;
        ModuleToggle.toggle(module);
    }

    private static List lmbd$a$0(Category category) {
        return new ArrayList();
    }
}
