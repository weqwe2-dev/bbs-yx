package mchorse.bbs_mod.api.client.events;

import java.util.function.Consumer;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFormPanelsEvent {
   public void register(Consumer<UIForm<?>> factory) {
      UIForm.registerPanelExtension(factory);
   }
}
