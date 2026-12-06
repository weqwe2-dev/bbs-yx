package mchorse.bbs_mod.forms.categories;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.ui.forms.UIFormList;
import mchorse.bbs_mod.ui.forms.categories.UIFormCategory;
import mchorse.bbs_mod.ui.forms.categories.UIModelFormCategory;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelFormCategory extends FormCategory {
   public ModelFormCategory(IKey title, ValueBoolean visibility) {
      super(title, visibility);
      this.icon(Icons.POSE);
   }

   @Override
   public UIFormCategory createUI(UIFormList list) {
      return new UIModelFormCategory(this, list);
   }
}
