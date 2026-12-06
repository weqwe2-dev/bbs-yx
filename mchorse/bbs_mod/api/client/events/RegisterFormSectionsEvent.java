package mchorse.bbs_mod.api.client.events;

import java.util.function.Function;
import mchorse.bbs_mod.forms.FormCategories;
import mchorse.bbs_mod.forms.sections.FormSection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterFormSectionsEvent {
   public void register(Function<FormCategories, FormSection> factory) {
      FormCategories.registerSection(factory);
   }
}
