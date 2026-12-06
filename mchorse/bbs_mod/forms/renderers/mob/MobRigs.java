package mchorse.bbs_mod.forms.renderers.mob;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_583;

@Environment(EnvType.CLIENT)
public class MobRigs {
   private static final Map<class_583, MobRig> CACHE = new WeakHashMap<>();

   public static MobRig of(class_583 model) {
      return model == null ? null : CACHE.computeIfAbsent(model, MobRig::new);
   }

   public static void clear() {
      CACHE.clear();
   }
}
