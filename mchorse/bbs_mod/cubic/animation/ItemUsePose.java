package mchorse.bbs_mod.cubic.animation;

import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1839;

public class ItemUsePose {
   private static ItemUsePose.Source source;
   private static boolean suppressed;

   public static class_1309 livingOf(IEntity entity) {
      if (entity instanceof MCEntity mc && mc.getMcEntity() instanceof class_1309 living) {
         return living;
      }

      return null;
   }

   public static int maxUseTime(class_1799 stack, class_1309 user) {
      if (user != null) {
         return stack.method_7935(user);
      } else {
         return stack.method_7909() instanceof class_1764 ? pullTime(stack, null) + 3 : stack.method_7935(null);
      }
   }

   public static int pullTime(class_1799 stack, class_1309 user) {
      return user == null ? 25 : class_1764.method_7775(stack, user);
   }

   public static void setSource(ItemUsePose.Source source) {
      ItemUsePose.source = source;
   }

   public static void setSuppressed(boolean suppressed) {
      ItemUsePose.suppressed = suppressed;
   }

   public static ItemUsePose.Use get(IEntity entity, boolean mainHand) {
      if (!suppressed && entity != null) {
         ItemUsePose.Use use = source == null ? null : source.get(entity, mainHand);
         return use == null ? live(entity, mainHand) : use;
      } else {
         return null;
      }
   }

   private static ItemUsePose.Use live(IEntity entity, boolean mainHand) {
      class_1309 living = livingOf(entity);
      if (living != null && living.method_6115()) {
         if (living.method_6058() == class_1268.field_5808 != mainHand) {
            return null;
         } else {
            class_1799 stack = living.method_6030();
            class_1839 action = stack.method_7976();
            return action == class_1839.field_8952
               ? null
               : new ItemUsePose.Use(action, (float)living.method_6048(), stack, (float)maxUseTime(stack, living), living);
         }
      } else {
         return null;
      }
   }

   public interface Source {
      ItemUsePose.Use get(IEntity var1, boolean var2);
   }

   public static record Use(class_1839 action, float elapsed, class_1799 stack, float window, class_1309 user) {
   }
}
