package krispy.gui;

import com.mojang.blaze3d.textures.GpuTextureView;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import krispy.gui.BaseRenderer;
import krispy.gui.ContentVisible;
import krispy.gui.CopyDialog;
import krispy.gui.GuiAudio;
import krispy.gui.GuiPanel;
import krispy.gui.GuiRenderer;
import krispy.gui.GuiSoundType;
import krispy.gui.HudActions;
import krispy.gui.Insampler;
import krispy.gui.Items;
import krispy.gui.Tween;
import krispy.gui.LastSource;
import krispy.gui.ListeningModule;
import krispy.gui.ModuleLists;
import krispy.gui.ModulePanel;
import krispy.gui.Modules;
import krispy.gui.Original;
import krispy.gui.PaletteEntry;
import krispy.gui.PixelUnit;
import krispy.gui.DropdownFont;
import krispy.gui.Search;
import krispy.gui.SelectItem;
import krispy.gui.SpeakerOff;
import krispy.gui.SquareCorners;
import krispy.gui.SwitchMapKrispyModuleCategory;
import krispy.gui.Theme;
import krispy.gui.TotalHeight;
import krispy.gui.GuiHost;
import krispy.gui.ModuleToggle;
import krispy.module.Category;
import krispy.module.Module;
import krispy.module.settings.KeybindSetting;
import krispy.module.settings.ListSetting;
import krispy.module.settings.Setting;
import krispy.modules.client.KrispyPlus;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_332;

final class Combat
implements GuiPanel,
GuiHost {
    private static final float OPEN_DURATION = 0.32f;
    private static final float OPEN_STAGGER = 0.03f;
    private static final float CLOSE_DURATION = 0.16f;
    private static final float SCALE_STIFFNESS = 210.0f;
    private static final float SCALE_DAMPING = 17.0f;
    private static final float RIPPLE_STAGGER = 0.04f;
    private static final Insampler BACKDROP = new Insampler();
    private static DropdownFont atlas;
    private static float atlasScale;
    private static Field ctxField;
    private final HudActions host;
    private final ListeningModule ui = new ListeningModule(this);
    private final List<ContentVisible> panels = new ArrayList<ContentVisible>();
    private final CopyDialog configs = new CopyDialog();
    private final ModulePanel selector = new ModulePanel(Combat::lmbd$new$0);
    private Search search;
    private int moduleCount = -1;
    private float openTime;
    private float closeProgress = -1.0f;
    private boolean closeSent;
    private long lastFrame;
    private boolean settled;
    private float guiScale = Float.NaN;
    private float guiScaleTarget;
    private float guiScaleVelocity;
    private float scaleKickTime = -1.0f;
    private float scaleKickDirection;
    private float scale = 1.0f;
    private double rawX;
    private double rawY;
    private boolean loaded;
    private final Map<String, float[]> savedPanels = new LinkedHashMap<String, float[]>();
    private final Set<String> savedExpanded = new HashSet<String>();

    Combat(HudActions hudActions) {
        this.host = hudActions;
    }

    private static String iconFor(Category category) {
        switch (SwitchMapKrispyModuleCategory.$SwitchMap$krispy$module$Category[category.ordinal()]) {
            case 1: {
                return "combat";
            }
            case 2: {
                return "misc";
            }
            case 3: {
                return "macros";
            }
            case 4: {
                return "donut";
            }
            case 5: {
                return "render";
            }
            case 6: {
                return "client";
            }
            default: {
                throw new MatchException(null, null);
            }
        }
    }

    private static Map<String, int[]> iconPixels(int n) {
        LinkedHashMap<String, int[]> linkedHashMap = new LinkedHashMap<String, int[]>();
        linkedHashMap.put("combat", SpeakerOff.SWORD.tex((int)n).argb);
        linkedHashMap.put("misc", SpeakerOff.GRID.tex((int)n).argb);
        linkedHashMap.put("macros", SpeakerOff.BOLT.tex((int)n).argb);
        linkedHashMap.put("donut", SpeakerOff.DONUT.tex((int)n).argb);
        linkedHashMap.put("render", SpeakerOff.EYE.tex((int)n).argb);
        linkedHashMap.put("client", SpeakerOff.MONITOR.tex((int)n).argb);
        linkedHashMap.put("search", SpeakerOff.SEARCH.tex((int)n).argb);
        return linkedHashMap;
    }

    private List<Module> modules(Category category) {
        try {
            return ModuleLists.category(this, category);
        }
        catch (Throwable throwable) {
            return List.of();
        }
    }

    private int countModules() {
        int n = 0;
        for (Category category : Category.values()) {
            n += this.modules(category).size();
        }
        return n;
    }

    private void build() {
        int n = this.countModules();
        if (n == this.moduleCount && !this.panels.isEmpty()) return;
        this.capture();
        this.moduleCount = n;
        this.panels.clear();
        int n2 = 0;
        for (Category category : Category.values()) {
            String string = ListeningModule.name(category.name);
            this.panels.add(new Modules(this.ui, category, string, Combat.iconFor(category), n2++, this.modules(category)));
        }
        this.search = new Search(n2);
        this.panels.add(this.search);
        for (ContentVisible contentVisible : this.panels) {
            Object object;
            float[] fArray = this.savedPanels.get(contentVisible.title);
            if (fArray != null) {
                contentVisible.dragX = fArray[0];
                contentVisible.dragY = fArray[1];
                boolean bl = contentVisible.collapsed = fArray[2] != 0.0f;
            }
            if (!(contentVisible instanceof Modules)) continue;
            object = (Modules)contentVisible;
            for (TotalHeight totalHeight : ((Modules)object).rows) {
                totalHeight.expanded = this.savedExpanded.contains(totalHeight.name);
            }
        }
        this.settled = false;
    }

    private Path stateFile() {
        try {
            return FabricLoader.getInstance().getConfigDir().resolve("krispy-dropdown.txt");
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private void load() {
        if (this.loaded) return;
        this.loaded = true;
        Path path = this.stateFile();
        try {
            if (path == null || !Files.isRegularFile(path, new LinkOption[0])) return;
            for (String string : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] stringArray = string.split("\t");
                if (stringArray.length == 5 && stringArray[0].equals("panel")) {
                    this.savedPanels.put(stringArray[1], new float[]{Float.parseFloat(stringArray[2]), Float.parseFloat(stringArray[3]), Float.parseFloat(stringArray[4])});
                    continue;
                }
                if (stringArray.length != 2 || !stringArray[0].equals("open")) continue;
                this.savedExpanded.add(stringArray[1]);
            }
            return;
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: could not read dropdown layout: " + String.valueOf(throwable));
        }
    }

    private void capture() {
        for (ContentVisible contentVisible : this.panels) {
            this.savedPanels.put(contentVisible.title, new float[]{contentVisible.dragX, contentVisible.dragY, contentVisible.collapsed ? 1.0f : 0.0f});
            if (!(contentVisible instanceof Modules)) continue;
            Modules modules = (Modules)contentVisible;
            for (TotalHeight totalHeight : modules.rows) {
                if (totalHeight.expanded) {
                    this.savedExpanded.add(totalHeight.name);
                    continue;
                }
                this.savedExpanded.remove(totalHeight.name);
            }
        }
    }

    private void save() {
        this.capture();
        Path path = this.stateFile();
        if (path == null) return;
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, float[]> object : this.savedPanels.entrySet()) {
            float[] fArray = object.getValue();
            stringBuilder.append("panel\t").append(object.getKey()).append('\t').append(fArray[0]).append('\t').append(fArray[1]).append('\t').append(fArray[2]).append('\n');
        }
        for (String string : this.savedExpanded) {
            stringBuilder.append("open\t").append(string).append('\n');
        }
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Files.writeString(path, (CharSequence)stringBuilder.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
            return;
        }
        catch (Throwable throwable) {
            System.err.println("Krispy: could not save dropdown layout: " + String.valueOf(throwable));
        }
    }

    @Override
    public void onOpen(boolean bl) {
        this.load();
        this.build();
        this.closeProgress = -1.0f;
        this.closeSent = false;
        this.lastFrame = 0L;
        if (bl) {
            this.openTime = 0.0f;
            this.settled = false;
            this.ui.captured = null;
            this.ui.mouseDown = false;
            this.selector.reset();
            if (this.configs.isOpen()) {
                this.configs.close();
            }
            GuiAudio.play(GuiSoundType.GUI_OPEN);
            return;
        } else {
            this.openTime = Math.max(this.openTime, 0.192f);
        }
    }

    @Override
    public void requestClose() {
        if (!(this.closeProgress < 0.0f)) return;
        this.closeProgress = 0.0f;
        this.cancelInteractions();
        GuiAudio.stopScroll();
        GuiAudio.play(GuiSoundType.GUI_CLOSE);
        this.save();
    }

    @Override
    public boolean isClosing() {
        if (!(this.closeProgress >= 0.0f)) return false;
        return true;
    }

    @Override
    public float visibility() {
        return 0.0f;
    }

    @Override
    public boolean isTyping() {
        if (this.ui.typing()) return true;
        if (this.selector.active()) return true;
        if (!this.configs.active()) return false;
        return true;
    }

    private static class_332 context(BaseRenderer baseRenderer) {
        if (!(baseRenderer instanceof GuiRenderer)) {
            return null;
        }
        try {
            if (ctxField == null) {
                for (Field field : GuiRenderer.class.getDeclaredFields()) {
                    if (field.getType() != class_332.class) continue;
                    field.setAccessible(true);
                    ctxField = field;
                    break;
                }
            }
            if (ctxField == null) {
                return null;
            }
            class_332 class_3322 = (class_332)ctxField.get(baseRenderer);
            return class_3322;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static int fontMode() {
        try {
            return KrispyPlus.dropdownFont.getModeIndex();
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static float baseScale(int n, int n2) {
        return 0.88f * Math.min((float)n / 1600.0f, (float)n2 / 840.0f);
    }

    private static PixelUnit spec(float f) {
        int n = Math.max(8, Math.round(29.166666f * f));
        int n2 = Math.max(1, Math.round(11.9f * f / 7.0f));
        int n3 = Math.max(8, Math.round(13.0f * f));
        return new PixelUnit(n, n2, n3, Combat.fontMode());
    }

    private static void ensureAtlas(float f) {
        PixelUnit pixelUnit = Combat.spec(f);
        if (atlas != null && Combat.atlas.spec.equals(pixelUnit)) {
            atlasScale = f;
            return;
        } else {
            if (atlas != null) {
                atlas.close();
            }
            atlas = DropdownFont.create(pixelUnit, Combat.iconPixels(pixelUnit.iconSize()));
            atlasScale = f;
        }
    }

    @Override
    public void render(BaseRenderer baseRenderer, int n, int n2, double d, double d2, float f) {
        float f2;
        float f3;
        float f4;
        class_332 class_3322 = Combat.context(baseRenderer);
        if (class_3322 == null || n <= 0 || n2 <= 0) return;
        long l = System.nanoTime();
        this.ui.dt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        this.ui.time += this.ui.dt;
        this.ui.caretTime += this.ui.dt;
        this.build();
        LastSource.accent(Theme.accent(1.0f) | 0xFF000000);
        float f5 = Combat.baseScale(n, n2);
        boolean bl = this.updateGuiScale(f5, f);
        this.scale = f5 * this.guiScale;
        this.ui.width = (float)n / this.scale;
        this.ui.height = (float)n2 / this.scale;
        if (atlas == null || bl || Combat.atlas.spec.font() != Combat.fontMode()) {
            Combat.ensureAtlas(f5 * this.guiScaleTarget);
        }
        this.rawX = d;
        this.rawY = d2;
        this.ui.mouseX = (float)(d / (double)this.scale);
        this.ui.mouseY = (float)(d2 / (double)this.scale);
        boolean bl2 = this.selector.active();
        boolean bl3 = this.configs.active();
        boolean bl4 = this.ui.hoverEnabled = !bl2 && !bl3 && !this.ui.picker.contains(this.ui.mouseX, this.ui.mouseY);
        if (!this.settled) {
            this.ui.painter.begin(atlas, atlasScale, 1.0f);
            for (ContentVisible object2 : this.panels) {
                object2.settle();
                if (!(object2 instanceof Modules)) continue;
                Modules i = (Modules)object2;
                i.settleRows(this.ui);
            }
            this.settled = true;
        }
        this.openTime += this.ui.dt;
        if (this.closeProgress >= 0.0f) {
            this.closeProgress += this.ui.dt / 0.16f;
            if (this.closeProgress >= 1.0f) {
                this.closeProgress = 1.0f;
                if (this.closeSent) return;
                this.closeSent = true;
                this.host.closeNow();
                return;
            }
        }
        GpuTextureView gpuTextureView = BACKDROP.capture();
        SquareCorners squareCorners = this.ui.painter;
        squareCorners.begin(atlas, atlasScale, baseRenderer.alpha);
        for (int f10 = 0; f10 < this.panels.size(); ++f10) {
            ContentVisible f11 = this.panels.get(f10);
            f4 = this.appear(f10);
            if (f4 <= 0.001f) continue;
            f3 = this.ripple(f10);
            f2 = (0.94f + 0.06f * Tween.easeOutBack(f4)) * (1.0f + f3);
            float f6 = this.scale * f2;
            float f7 = f11.centerX();
            float f8 = f11.centerY();
            float f9 = (1.0f - Tween.easeOutCubic(f4)) * 10.0f - f3 * 120.0f;
            squareCorners.transform(f7 * this.scale - f7 * f6, f8 * this.scale - f8 * f6 + f9 * this.scale, f6);
            squareCorners.alpha(Tween.easeOutCubic(f4));
            f11.render(this.ui);
        }
        squareCorners.transform(0.0f, 0.0f, this.scale);
        float f10 = this.closeProgress >= 0.0f ? 1.0f - this.closeProgress : Tween.clamp01(this.openTime / 0.32f);
        squareCorners.alpha(f10);
        this.ui.picker.render(this.ui);
        if (!bl2 && !bl3) {
            this.ui.tooltip.render(this.ui);
        }
        squareCorners.alpha(1.0f);
        squareCorners.submit(class_3322, gpuTextureView, BACKDROP.sampler());
        if (bl2) {
            float f11 = this.selector.visibility();
            baseRenderer.rect(0.0f, 0.0f, n, n2, BaseRenderer.argb(0.45f * f11, 6, 6, 10));
            f4 = Math.max(0.45f, Math.min((float)n2 / 1080.0f, (float)n / 1500.0f));
            f3 = 780.0f * f4;
            f2 = Math.min((float)n2 - 40.0f, 640.0f * f4);
            this.selector.render(baseRenderer, ((float)n - f3) / 2.0f, ((float)n2 - f2) / 2.0f, f3, f2, f4, this.ui.dt, d, d2);
        }
        if (!bl3) return;
        this.renderConfigs(baseRenderer, n, n2, d, d2);
    }

    private void renderConfigs(BaseRenderer baseRenderer, int n, int n2, double d, double d2) {
        float f = Math.max(0.45f, Math.min((float)n2 / 1080.0f, (float)n / 1500.0f));
        float f2 = Math.min((float)n - 24.0f, 820.0f * f);
        float f3 = Math.min((float)n2 - 40.0f, 640.0f * f);
        float f4 = ((float)n - f2) / 2.0f;
        float f5 = ((float)n2 - f3) / 2.0f;
        float f6 = this.configs.visibility();
        baseRenderer.rect(0.0f, 0.0f, n, n2, BaseRenderer.argb(0.4f * f6, 6, 6, 10));
        baseRenderer.pushAlpha(f6);
        baseRenderer.round(f4, f5, f2, f3, 22.0f * f, Theme.glass(0.95f));
        baseRenderer.roundGradient(f4, f5, f2, f3, 22.0f * f, BaseRenderer.white(0.055f), BaseRenderer.white(0.005f));
        baseRenderer.outline(f4, f5, f2, f3, 22.0f * f, Math.max(1.0f, f), BaseRenderer.white(0.15f));
        baseRenderer.popAlpha();
        this.configs.render(baseRenderer, f4, f5, f2, f3, f, this.ui.dt, d, d2, this.closeProgress < 0.0f);
    }

    private float appear(int n) {
        float f = Tween.clamp01((this.openTime - (float)n * 0.03f) / 0.32f);
        if (!(this.closeProgress >= 0.0f)) return f;
        return Math.min(f, 1.0f - Tween.easeInOut(this.closeProgress));
    }

    private boolean updateGuiScale(float f, float f2) {
        float f3;
        float f4 = Math.max(0.5f, Math.min(1.6f, f2));
        if (Float.isNaN(this.guiScale)) {
            this.guiScale = this.guiScaleTarget = f4;
        } else if (f4 != this.guiScaleTarget && this.ui.captured == null) {
            this.scaleKickDirection = Math.signum(f4 - this.guiScaleTarget);
            this.scaleKickTime = 0.0f;
            this.guiScaleTarget = f4;
            DropdownFont.prepare(Combat.spec(f * f4), Combat.iconPixels(Combat.spec(f * f4).iconSize()));
        }
        if (this.scaleKickTime >= 0.0f) {
            this.scaleKickTime += this.ui.dt;
        }
        for (float f5 = this.ui.dt; f5 > 0.0f; f5 -= f3) {
            f3 = Math.min(f5, 0.004166667f);
            float f6 = 210.0f * (this.guiScaleTarget - this.guiScale) - 17.0f * this.guiScaleVelocity;
            this.guiScaleVelocity += f6 * f3;
            this.guiScale += this.guiScaleVelocity * f3;
        }
        if (!(Math.abs(this.guiScaleTarget - this.guiScale) < 0.0015f) || !(Math.abs(this.guiScaleVelocity) < 0.02f)) return false;
        this.guiScale = this.guiScaleTarget;
        this.guiScaleVelocity = 0.0f;
        return true;
    }

    private float ripple(int n) {
        if (this.scaleKickTime < 0.0f) {
            return 0.0f;
        }
        float f = this.scaleKickTime - (float)n * 0.04f;
        if (f <= 0.0f) return 0.0f;
        if (f > 1.2f) return 0.0f;
        float f2 = this.scaleKickDirection * 0.035f * (float)(Math.sin(f * 17.0f) * Math.exp(-f * 5.5f));
        return f2;
    }

    private void mouse(double d, double d2) {
        this.rawX = d;
        this.rawY = d2;
        this.ui.mouseX = (float)(d / (double)this.scale);
        this.ui.mouseY = (float)(d2 / (double)this.scale);
    }

    @Override
    public boolean mouseClicked(double d, double d2, int n) {
        if (!(n < 2 || n > 7 || this.closeProgress >= 0.0f || this.configs.active() || this.selector.active() || this.ui.listening == null)) {
            return this.keyPressed(n, 0);
        }
        if (this.closeProgress >= 0.0f) {
            return true;
        }
        if (this.configs.active()) {
            this.configs.mouseClicked(d, d2, n);
            return true;
        }
        if (this.selector.active()) {
            return this.selector.mouseClicked(d, d2, n);
        }
        this.mouse(d, d2);
        float f = this.ui.mouseX;
        float f2 = this.ui.mouseY;
        if (n == 0) {
            this.ui.mouseDown = true;
        }
        if (this.ui.listening != null) {
            KeybindSetting keybindSetting = this.ui.listening;
            this.ui.listening = null;
            this.ui.listeningModule = null;
            this.clickPanels(f, f2, n);
            if (this.ui.listening != keybindSetting) return true;
            this.ui.listening = null;
            return true;
        }
        if (this.ui.picker.mouseClicked(this.ui, f, f2)) {
            return true;
        }
        this.ui.searchFocused = false;
        this.ui.editing = null;
        return this.clickPanels(f, f2, n);
    }

    private boolean clickPanels(float f, float f2, int n) {
        for (int i = this.panels.size() - 1; i >= 0; --i) {
            if (!this.panels.get(i).mouseClicked(this.ui, f, f2, n)) continue;
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(double d, double d2, int n) {
        if (this.configs.active()) {
            this.ui.mouseDown = false;
            this.ui.captured = null;
            return;
        }
        if (n != 0) return;
        this.ui.mouseDown = false;
        if (this.ui.captured instanceof ContentVisible) {
            this.save();
        }
        this.ui.captured = null;
    }

    @Override
    public void mouseDragged(double d, double d2) {
        if (this.configs.active()) {
            return;
        }
        this.mouse(d, d2);
    }

    @Override
    public void mouseScrolled(double d, double d2, double d3) {
        if (this.configs.active()) {
            return;
        }
        if (this.selector.active()) {
            this.selector.scroll(d, d2, d3);
            return;
        } else {
            this.mouse(d, d2);
            for (int i = this.panels.size() - 1; i >= 0; --i) {
                if (!this.panels.get(i).mouseScrolled(this.ui.mouseX, this.ui.mouseY, d3)) continue;
                return;
            }
        }
    }

    @Override
    public boolean keyPressed(int n, int n2) {
        boolean bl;
        if (this.closeProgress >= 0.0f) {
            return true;
        }
        if (this.configs.active()) {
            this.configs.keyPressed(n, n2);
            return true;
        }
        if (this.selector.active()) {
            return this.selector.keyPressed(n, n2);
        }
        boolean bl2 = bl = (n2 & 2) != 0;
        if (this.ui.listening != null) {
            int n3 = n != 256 && n != 259 && n != 261 ? n : -1;
            this.ui.listening.setValue(n3);
            if (this.ui.listening.isModuleKey() && this.ui.listeningModule != null) {
                this.ui.listeningModule.setKeybind(n3);
            }
            this.ui.listening.setListening(false);
            this.ui.listening = null;
            this.ui.listeningModule = null;
            GuiAudio.play(GuiSoundType.CONFIRM);
            return true;
        }
        if (this.ui.editing != null) {
            String string;
            String string2 = string = this.ui.editing.getValue() == null ? "" : this.ui.editing.getValue();
            if (n == 256 || n == 257 || n == 335) {
                this.ui.editing = null;
                return true;
            } else {
                if (n != 259 || string.isEmpty()) return true;
                this.ui.editing.setValue(bl ? "" : string.substring(0, string.length() - 1));
                this.ui.caretTime = 0.0f;
            }
            return true;
        }
        if (n == 256) {
            if (this.ui.picker.isOpen()) {
                this.ui.picker.close();
                return true;
            } else if (!this.ui.query.isEmpty()) {
                this.ui.query = "";
                return true;
            } else if (this.ui.searchFocused) {
                this.ui.searchFocused = false;
                return true;
            } else {
                this.requestClose();
            }
            return true;
        }
        if (n == 259) {
            this.search.backspace(this.ui, bl);
            return true;
        }
        if (bl && n == 65) {
            this.ui.query = "";
            return true;
        }
        if (!(bl && n == 70 || n == 47)) {
            if (n != 257 && n != 335) return false;
            this.ui.searchFocused = false;
            return false;
        }
        this.ui.searchFocused = true;
        this.ui.caretTime = 0.0f;
        return true;
    }

    @Override
    public boolean charTyped(char c) {
        if (this.configs.active()) {
            this.configs.charTyped(c);
            return true;
        }
        if (this.selector.active()) {
            return this.selector.charTyped(c);
        }
        if (this.ui.listening != null || this.closeProgress >= 0.0f || c < ' ') {
            return true;
        }
        if (this.ui.editing != null) {
            String string;
            String string2 = string = this.ui.editing.getValue() == null ? "" : this.ui.editing.getValue();
            if (string.length() < 64) {
                this.ui.editing.setValue(string + c);
            }
            this.ui.caretTime = 0.0f;
            return true;
        }
        if (c == '/' && !this.ui.searchFocused) {
            return true;
        }
        this.ui.searchFocused = true;
        this.search.type(this.ui, String.valueOf(c));
        return true;
    }

    @Override
    public void openStorage(ListSetting listSetting) {
        if (this.configs.active()) {
            return;
        }
        SelectItem selectItem = Items.forSetting(null, listSetting);
        if (selectItem == null) return;
        this.selector.open(selectItem);
    }

    private TotalHeight clientRow() {
        for (ContentVisible contentVisible : this.panels) {
            if (!(contentVisible instanceof Modules)) continue;
            Modules modules = (Modules)contentVisible;
            for (TotalHeight totalHeight : modules.rows) {
                if (!(totalHeight.module instanceof KrispyPlus)) continue;
                return totalHeight;
            }
        }
        return null;
    }

    @Override
    public void openStyleSettings() {
        this.build();
        TotalHeight totalHeight = this.clientRow();
        if (totalHeight == null) return;
        totalHeight.expanded = true;
    }

    @Override
    public void cancelInteractions() {
        if (this.configs.isOpen()) {
            this.configs.close();
        }
        this.ui.captured = null;
        this.ui.mouseDown = false;
        if (this.ui.listening != null) {
            this.ui.listening.setListening(false);
        }
        this.ui.listening = null;
        this.ui.listeningModule = null;
        this.ui.editing = null;
        this.ui.searchFocused = false;
        this.ui.picker.close();
        if (!this.selector.active()) return;
        this.selector.reset();
    }

    @Override
    public boolean styleSettingsOpen() {
        TotalHeight totalHeight = this.clientRow();
        if (totalHeight == null) return false;
        if (!totalHeight.expanded) return false;
        return true;
    }

    @Override
    public String keyName(int n) {
        String string = this.host.keyName(n);
        if (string == null) {
            return "None";
        }
        String string2 = string;
        return string2;
    }

    @Override
    public boolean openPicker(Module module, Setting setting) {
        if (this.configs.active()) {
            return false;
        }
        SelectItem selectItem = Items.forSetting(module, setting);
        if (selectItem == null) {
            return false;
        }
        this.ui.mouseDown = false;
        this.ui.captured = null;
        this.selector.open(selectItem);
        return true;
    }

    @Override
    public String pickerSummary(Module module, Setting setting) {
        try {
            SelectItem selectItem = Items.forSetting(module, setting);
            if (selectItem == null) {
                return null;
            }
            String string = selectItem.summary();
            return string;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    @Override
    public void sound(String string) {
        try {
            GuiAudio.play(GuiSoundType.valueOf(string));
            return;
        }
        catch (Throwable throwable) {

        }
    }

    @Override
    public void toggle(Module module) {
        ModuleToggle.toggle(module);
    }

    @Override
    public void openHudEditor() {
        this.save();
        this.host.openHudEditor();
    }

    @Override
    public void openConfigs() {
        this.cancelInteractions();
        this.configs.open();
    }

    @Override
    public void switchToOriginal() {
        KrispyPlus.guiStyle.setModeIndex(Original.Original.ordinal());
    }

    private static void lmbd$new$0(PaletteEntry paletteEntry) {
    }

    static {
        atlasScale = 1.0f;
    }
}
