package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFormRenderersEvent {
   public <T extends Form> void register(Class<T> clazz, FormUtilsClient.IFormRendererFactory<T> factory) {
      FormUtilsClient.register(clazz, factory);
   }
}
