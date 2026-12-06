package mchorse.bbs_mod.forms.renderers.mob;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_630;

@Environment(EnvType.CLIENT)
public interface IBBSModelPart {
   static IBBSModelPart of(class_630 part) {
      return (IBBSModelPart)part;
   }

   String bbs$getName();

   void bbs$setName(String var1);

   class_630 bbs$getParent();

   void bbs$setParent(class_630 var1);

   Map<String, class_630> bbs$children();
}
