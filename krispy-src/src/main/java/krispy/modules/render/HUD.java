package krispy.modules.render;

import java.util.HashMap;
import java.util.Map;
import krispy.event.HudRenderEvent;
import krispy.event.MouseButtonEvent;
import krispy.event.Subscribe;
import krispy.gui.ClickGuiScreen;
import krispy.gui.Clock;
import krispy.gui.GuiRenderer;
import krispy.gui.HudConfig;
import krispy.gui.Logo;
import krispy.gui.NetherCoords;
import krispy.gui.Original;
import krispy.gui.Pixel;
import krispy.gui.SortMode;
import krispy.module.Category;
import krispy.module.Module;
import krispy.module.settings.BoolSetting;
import krispy.module.settings.CycleSetting;
import krispy.module.settings.NumberSetting;
import krispy.module.settings.Setting;
import krispy.module.settings.SettingGroup;
import krispy.module.settings.StringSetting;
import krispy.modules.client.KrispyPlus;
import krispy.modules.render.Singleplayer;
import krispy.util.SecureString;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_408;

public final class HUD
extends Module {
    public static final BoolSetting HIDE_POTION_HUD = new BoolSetting(SecureString.of("Hide Potion HUD"), true).setDescription(SecureString.of("Hides the full vanilla status-effect overlay"));
    private final BoolSetting showWatermark = new BoolSetting(SecureString.of("Watermark"), true).setDescription(SecureString.of("Krispy logo in the corner"));
    private final BoolSetting showTime = new BoolSetting(SecureString.of("Time"), true).setDescription(SecureString.of("Clock next to the logo"));
    private final BoolSetting showInfo = new BoolSetting(SecureString.of("Info"), true).setDescription(SecureString.of("FPS, ping and server"));
    private final BoolSetting showPlayer = new BoolSetting(SecureString.of("Player"), false).setDescription(SecureString.of("Your head, name and health"));
    private final BoolSetting showCoordinates = new BoolSetting(SecureString.of("Show Coordinates"), true).setDescription(SecureString.of("Position with a mini compass"));
    private final BoolSetting showDirection = new BoolSetting(SecureString.of("Direction"), true).setDescription(SecureString.of("Facing direction next to the coordinates"));
    private final BoolSetting showNether = new BoolSetting(SecureString.of("Nether Coords"), false).setDescription(SecureString.of("Matching overworld / nether position"));
    private final BoolSetting showModules = new BoolSetting(SecureString.of("Modules"), true).setDescription(SecureString.of("Enabled modules, longest name first"));
    private final BoolSetting showRadar = new BoolSetting(SecureString.of("Radar"), true).setDescription(SecureString.of("Players and mobs around you, turning with your view (Dropdown HUD)"));
    private final NumberSetting radarRange = new NumberSetting(SecureString.of("Radar Range"), 16.0, 128.0, 48.0, 4.0).getValue(SecureString.of("How many blocks the radar reaches"));
    private final BoolSetting radarMobs = new BoolSetting(SecureString.of("Radar Mobs"), true).setDescription(SecureString.of("Show mobs on the radar too, not only players"));
    private final CycleSetting<Pixel> hudFont = new CycleSetting<Pixel>(SecureString.of("HUD Font"), Pixel.Minecraft, Pixel.class).setDescription(SecureString.of("Font of the HUD: Minecraft Ten, the vanilla pixel font or Krispy's font"));
    private final CycleSetting<SortMode> moduleSort = new CycleSetting<SortMode>(SecureString.of("Module Sort"), SortMode.Longest, SortMode.class).setDescription(SecureString.of("Order of the module list: longest or shortest name first, by category, or A-Z"));
    private final BoolSetting rainbow = new BoolSetting(SecureString.of("Rainbow HUD"), false).setDescription(SecureString.of("Soft flowing rainbow on the module list and accents"));
    private final NumberSetting rainbowSpeed = new NumberSetting(SecureString.of("Rainbow Speed"), 0.1, 5.0, 1.0, 0.1).getValue(SecureString.of("How fast the rainbow flows"));
    private final NumberSetting hudScale = new NumberSetting(SecureString.of("HUD Scale"), 60.0, 160.0, 100.0, 5.0).getValue(SecureString.of("Size of the HUD in percent"));
    private final NumberSetting opacity = new NumberSetting(SecureString.of("Opacity"), 0.0, 1.0, 0.62, 0.05).getValue(SecureString.of("Strength of the glass behind HUD elements"));
    public final StringSetting customIp = new StringSetting(SecureString.of("Custom IP"), "").setDescription(SecureString.of("Server name shown in the HUD; blank uses the connected server"));
    public final BoolSetting spoofPing = new BoolSetting(SecureString.of("Ping Spoof"), false).setDescription(SecureString.of("Display a custom ping value in this HUD only"));
    public final NumberSetting spoofedPing = new NumberSetting(SecureString.of("Spoofed Ping"), 0.0, 9999.0, 50.0, 1.0).getValue(SecureString.of("Ping value shown in the HUD while Ping Spoof is enabled"));
    private final Logo hud = new Logo();
    private final Clock glassHud = new Clock();
    private final NetherCoords options = new NetherCoords();
    private final HudConfig glass = new HudConfig();
    private final Singleplayer data = new Singleplayer(this);
    private float shown;
    private long last;
    public float tickDelta = 1.0f;
    public final Map<String, Integer> categories = new HashMap<String, Integer>();

    public HUD() {
        super(SecureString.of("HUD"), SecureString.of("Clean glass HUD; open chat to drag elements"), -1, Category.CLIENT);
        this.addSettings(new Setting[]{this.showWatermark, this.showTime, this.showInfo, this.showPlayer, this.showCoordinates, this.showDirection, this.showNether, this.showModules, this.showRadar, this.radarRange, this.radarMobs, this.hudFont, this.moduleSort, this.rainbow, this.rainbowSpeed, this.hudScale, this.opacity, HIDE_POTION_HUD, this.customIp, this.spoofPing, this.spoofedPing});
        SettingGroup.set((Setting)((Object)this.showRadar), HUD::Q);
        SettingGroup.set(this.radarRange, this::lmbd$new$0);
        SettingGroup.set((Setting)((Object)this.radarMobs), this::lmbd$new$1);
        SettingGroup.set(this.hudFont, HUD::Q);
        SettingGroup.set(this.moduleSort, HUD::Q);
        try {
            this.hud.setFile(FabricLoader.getInstance().getConfigDir().resolve("krispy-hud-layout.txt"));
            this.glassHud.setFile(FabricLoader.getInstance().getConfigDir().resolve("krispy-hud-glass.txt"));
            return;
        }
        catch (Throwable throwable) {

        }
    }

    private static boolean Q() {
        try {
            if (KrispyPlus.guiStyle.getValue() != Original.Dropdown) return false;
            return true;
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    @Subscribe
    public void onHudRender(HudRenderEvent hudRenderEvent) {
        if (this.mc.field_1690.field_1842 || this.mc.method_22683() == null) return;
        long l = System.nanoTime();
        float f = this.last == 0L ? 0.016f : Math.min(0.1f, (float)(l - this.last) / 1.0E9f);
        this.last = l;
        this.tickDelta = hudRenderEvent.tickDelta;
        boolean bl = this.mc.field_1755 instanceof ClickGuiScreen;
        float f2 = bl ? 0.0f : 1.0f;
        this.shown += (f2 - this.shown) * (1.0f - (float)Math.exp(-(bl ? 14.0f : 7.0f) * f));
        if (this.shown < 0.01f) return;
        class_1041 class_10412 = this.mc.method_22683();
        int n = class_10412.method_4489();
        int n2 = class_10412.method_4506();
        float f3 = class_10412.method_4495();
        double d = this.mc.field_1729.method_1603() * (double)n / (double)Math.max(1, class_10412.method_4480());
        double d2 = this.mc.field_1729.method_1604() * (double)n2 / (double)Math.max(1, class_10412.method_4507());
        boolean bl2 = this.mc.field_1755 instanceof class_408;
        hudRenderEvent.context.method_51448().pushMatrix();
        hudRenderEvent.context.method_51448().scale(1.0f / f3, 1.0f / f3);
        try {
            GuiRenderer guiRenderer = new GuiRenderer(hudRenderEvent.context, f3);
            if (HUD.Q()) {
                this.s();
                this.glassHud.render(hudRenderEvent.context, guiRenderer, n, n2, this.data, this.glass, this.data, this.shown, bl2, d, d2);
                return;
            } else {
                this.a();
                this.hud.render(guiRenderer, n, n2, this.data, this.options, this.shown, bl2, d, d2);
            }
            return;
        }
        finally {
            hudRenderEvent.context.method_51448().popMatrix();
        }
    }

    private void a() {
        this.options.watermark = this.showWatermark.getValue();
        this.options.time = this.showTime.getValue();
        this.options.info = this.showInfo.getValue();
        this.options.player = this.showPlayer.getValue();
        this.options.coords = this.showCoordinates.getValue();
        this.options.direction = this.showDirection.getValue();
        this.options.netherCoords = this.showNether.getValue();
        this.options.modules = this.showModules.getValue();
        this.options.scale = (float)(this.hudScale.getValue() / 100.0);
        this.options.opacity = (float)this.opacity.getValue();
        this.options.rainbow = this.rainbow.getValue();
        this.options.rainbowSpeed = (float)this.rainbowSpeed.getValue();
    }

    private void s() {
        this.glass.watermark = this.showWatermark.getValue();
        this.glass.time = this.showTime.getValue();
        this.glass.info = this.showInfo.getValue();
        this.glass.player = this.showPlayer.getValue();
        this.glass.coords = this.showCoordinates.getValue();
        this.glass.direction = this.showDirection.getValue();
        this.glass.netherCoords = this.showNether.getValue();
        this.glass.modules = this.showModules.getValue();
        this.glass.radar = this.showRadar.getValue();
        this.glass.radarRange = (float)this.radarRange.getValue();
        this.glass.radarMobs = this.radarMobs.getValue();
        this.glass.scale = (float)(this.hudScale.getValue() / 100.0);
        this.glass.opacity = (float)this.opacity.getValue();
        this.glass.rainbow = this.rainbow.getValue();
        this.glass.rainbowSpeed = (float)this.rainbowSpeed.getValue();
        this.glass.sort = (SortMode)this.moduleSort.getValue();
        this.glass.category = this.data::d;
        this.glass.font = this.hudFont.getModeIndex();
    }

    @Subscribe
    public void onMouseButton(MouseButtonEvent mouseButtonEvent) {
        if (mouseButtonEvent.button != 0) return;
        boolean bl = HUD.Q();
        if (mouseButtonEvent.actions == 1 && this.mc.field_1755 instanceof class_408) {
            class_1041 class_10412 = this.mc.method_22683();
            double d = this.mc.field_1729.method_1603() * (double)class_10412.method_4489() / (double)Math.max(1, class_10412.method_4480());
            double d2 = this.mc.field_1729.method_1604() * (double)class_10412.method_4506() / (double)Math.max(1, class_10412.method_4507());
            if (bl) {
                this.glassHud.mousePressed(d, d2);
                return;
            } else {
                this.hud.mousePressed(d, d2);
            }
            return;
        } else {
            if (mouseButtonEvent.actions != 0) return;
            this.hud.mouseReleased();
            this.glassHud.mouseReleased();
        }
    }

    static class_310 w(HUD hUD) {
        return hUD.mc;
    }

    static class_310 f(HUD hUD) {
        return hUD.mc;
    }

    static class_310 n(HUD hUD) {
        return hUD.mc;
    }

    static class_310 L(HUD hUD) {
        return hUD.mc;
    }

    static class_310 c(HUD hUD) {
        return hUD.mc;
    }

    static class_310 N(HUD hUD) {
        return hUD.mc;
    }

    static class_310 b(HUD hUD) {
        return hUD.mc;
    }

    static class_310 t(HUD hUD) {
        return hUD.mc;
    }

    static class_310 P(HUD hUD) {
        return hUD.mc;
    }

    static class_310 l(HUD hUD) {
        return hUD.mc;
    }

    static class_310 G(HUD hUD) {
        return hUD.mc;
    }

    static class_310 E(HUD hUD) {
        return hUD.mc;
    }

    static class_310 r(HUD hUD) {
        return hUD.mc;
    }

    static class_310 B(HUD hUD) {
        return hUD.mc;
    }

    static class_310 e(HUD hUD) {
        return hUD.mc;
    }

    static class_310 V(HUD hUD) {
        return hUD.mc;
    }

    static class_310 W(HUD hUD) {
        return hUD.mc;
    }

    static class_310 X(HUD hUD) {
        return hUD.mc;
    }

    static class_310 C(HUD hUD) {
        return hUD.mc;
    }

    static class_310 j(HUD hUD) {
        return hUD.mc;
    }

    static class_310 K(HUD hUD) {
        return hUD.mc;
    }

    static class_310 i(HUD hUD) {
        return hUD.mc;
    }

    static class_310 k(HUD hUD) {
        return hUD.mc;
    }

    static class_310 q(HUD hUD) {
        return hUD.mc;
    }

    static class_310 o(HUD hUD) {
        return hUD.mc;
    }

    static class_310 H(HUD hUD) {
        return hUD.mc;
    }

    private boolean lmbd$new$1() {
        if (!HUD.Q()) return false;
        if (!this.showRadar.getValue()) return false;
        return true;
    }

    private boolean lmbd$new$0() {
        if (!HUD.Q()) return false;
        if (!this.showRadar.getValue()) return false;
        return true;
    }
}
