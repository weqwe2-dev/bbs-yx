package mchorse.bbs_mod.client.renderer;

import java.util.Map;
import java.util.WeakHashMap;
import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThirdPersonItemUse {
   private static final Map<Object, ItemUsePose.Use[]> STATES = new WeakHashMap<>();

   public static Object keyOf(IEntity entity) {
      return entity instanceof MCEntity mc ? mc.getMcEntity() : entity;
   }

   public static void set(Object holder, ItemUsePose.Use use, ItemUsePose.Use offUse) {
      if (holder != null) {
         if (use == null && offUse == null) {
            STATES.remove(holder);
         } else {
            STATES.put(holder, new ItemUsePose.Use[]{use, offUse});
         }
      }
   }

   public static ItemUsePose.Use get(IEntity entity, boolean mainHand) {
      ItemUsePose.Use[] states = entity == null ? null : STATES.get(keyOf(entity));
      return states == null ? null : states[mainHand ? 0 : 1];
   }

   public static void clear() {
      STATES.clear();
   }
}
