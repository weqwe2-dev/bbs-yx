package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.settings.ui.UIValueMap;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterValueWidgetsEvent {
   public <T extends BaseValue> void register(Class<T> clazz, UIValueMap.IUIValueFactory<T> factory) {
      UIValueMap.register(clazz, factory);
   }
}
