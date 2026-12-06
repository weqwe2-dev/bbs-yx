package mchorse.bbs_mod.forms.sections;

import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.forms.FormCategories;
import mchorse.bbs_mod.forms.categories.FormCategory;
import mchorse.bbs_mod.forms.categories.RecentFormCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RecentFormSection extends FormSection {
   private RecentFormCategory recent;

   public RecentFormSection(FormCategories parent) {
      super(parent);
   }

   @Override
   public void initiate() {
      this.recent = new RecentFormCategory(this.parent.preferences.visible("recent"));
   }

   @Override
   public List<FormCategory> getCategories() {
      return Collections.singletonList(this.recent);
   }
}
