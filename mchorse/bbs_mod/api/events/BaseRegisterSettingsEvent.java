package mchorse.bbs_mod.api.events;

import java.io.File;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.settings.SettingsBuilder;
import mchorse.bbs_mod.ui.utils.icons.Icon;

public abstract class BaseRegisterSettingsEvent {
   public void register(Icon icon, String id, Consumer<SettingsBuilder> consumer) {
      BBSMod.setupConfig(icon, id, new File(BBSMod.getSettingsFolder(), id + ".json"), consumer);
   }
}
