package krispy.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import krispy.module.Module;
import krispy.module.settings.MacroEnchantSetting;
import krispy.module.settings.MacroSetting;
import krispy.module.settings.Setting;
import krispy.modules.misc.MacroModule;

public final class SettingSnapshot {
    private SettingSnapshot() {
    }

    public static boolean included(Module module) {
        if (!(module instanceof MacroModule)) return true;
        MacroModule macroModule = (MacroModule)module;
        if (!macroModule.inConfigs()) return false;
        return true;
    }

    public static boolean restoreEnabled(Module module) {
        if (!(module instanceof MacroModule)) return true;
        MacroModule macroModule = (MacroModule)module;
        if (!macroModule.inConfigs()) return false;
        if (!macroModule.persistEnabled()) return false;
        return true;
    }

    public static boolean persistent(Module module, Setting setting) {
        if (!(module instanceof MacroModule)) return true;
        MacroModule macroModule = (MacroModule)module;
        for (MacroSetting macroSetting : macroModule.extSettings()) {
            MacroEnchantSetting macroEnchantSetting;
            if (macroSetting.krispy() != setting || !(macroSetting instanceof MacroEnchantSetting) || !(macroEnchantSetting = (MacroEnchantSetting)macroSetting).isSessionOnly()) continue;
            return false;
        }
        return true;
    }

    public static String key(Module module, Setting setting) {
        if (!(module instanceof MacroModule)) return setting.getName().toString();
        MacroModule macroModule = (MacroModule)module;
        for (MacroSetting macroSetting : macroModule.extSettings()) {
            if (macroSetting.krispy() != setting) continue;
            return "$setting:" + macroSetting.id();
        }
        return setting.getName().toString();
    }

    public static JsonElement value(JsonObject jsonObject, Module module, Setting setting) {
        JsonElement jsonElement = jsonObject.get(SettingSnapshot.key(module, setting));
        return jsonElement != null ? jsonElement : jsonObject.get(setting.getName().toString());
    }
}
