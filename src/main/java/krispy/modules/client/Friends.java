package krispy.modules.client;

import krispy.client.KrispyClient;
import krispy.gui.FriendsScreen;
import krispy.gui.NameCache;
import krispy.module.Category;
import krispy.module.Module;
import krispy.module.settings.ActionSetting;
import krispy.module.settings.Setting;
import krispy.module.settings.SettingGroup;
import krispy.module.settings.StringSetting;
import net.minecraft.class_437;

public final class Friends
extends Module {
    private static String[] a;
    private static Friends instance;
    private final StringSetting playerNames = new StringSetting("Player Names", "");
    private final NameCache friends = new NameCache(this.playerNames::getValue, this::lmbd$new$0);

    public Friends() {
        super("Friends", "Manage the players protected by Ignore Friends.", -1, Category.CLIENT);
        this.addSetting((Setting)((Object)this.playerNames));
        SettingGroup.set((Setting)((Object)this.playerNames), Friends::lmbd$new$1);
        this.addSetting(new ActionSetting("Manage Friends", this::lmbd$new$2));
        this.setEnabled(true);
        instance = this;
    }

    public static Friends A() {
        return instance;
    }

    public NameCache Q() {
        return this.friends;
    }

    public boolean p(String string) {
        if (!this.isEnabled()) return false;
        if (!this.friends.contains(string)) return false;
        return true;
    }

    private void lmbd$new$2() {
        this.mc.method_1507((class_437)new FriendsScreen(this.mc.field_1755, this.friends));
    }

    private static boolean lmbd$new$1() {
        return false;
    }

    private void lmbd$new$0(String string) {
        this.playerNames.setValue(string);
        if (KrispyClient.INSTANCE == null || KrispyClient.INSTANCE.getSettingsManager() == null) return;
        KrispyClient.INSTANCE.getSettingsManager().saveNow();
    }

    static {
        a = new String[]{"Player Names", "Friends", "Manage the players protected by Ignore Friends.", "Manage Friends"};
    }
}
