package mchorse.bbs_mod.ui.forms;

import mchorse.bbs_mod.forms.forms.Form;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIFormList {
   void exit();

   void toggleEditor();

   void accept(Form var1);

   default void confirm() {
      this.exit();
   }
}
