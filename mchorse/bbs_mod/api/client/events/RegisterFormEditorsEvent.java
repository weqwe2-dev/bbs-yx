package mchorse.bbs_mod.api.client.events;

import java.util.function.Supplier;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFormEditorsEvent {
   public void register(Class clazz, Supplier<UIForm> supplier) {
      UIFormEditor.register(clazz, supplier);
   }
}
