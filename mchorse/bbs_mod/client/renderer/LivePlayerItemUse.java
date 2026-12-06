package mchorse.bbs_mod.client.renderer;

import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class LivePlayerItemUse {
   private static ItemUsePose.Use use;
   private static class_1268 hand = class_1268.field_5808;
   private static boolean drawing;

   public static void apply(class_1309 player, ItemUsePose.Use mainUse, ItemUsePose.Use offUse) {
      if (player == class_310.method_1551().field_1724) {
         ItemUsePose.Use active = mainUse == null ? offUse : mainUse;
         class_1268 activeHand = mainUse == null ? class_1268.field_5810 : class_1268.field_5808;
         if (active != null && !player.method_5998(activeHand).method_7960()) {
            use = active;
            hand = activeHand;
            drawing = true;
         } else {
            clear();
         }
      }
   }

   public static void endFrame() {
      drawing = false;
   }

   public static void clear() {
      use = null;
      drawing = false;
   }

   public static boolean answersFor(class_1309 entity) {
      return drawing && use != null && entity == class_310.method_1551().field_1724;
   }

   public static class_1268 getHand() {
      return hand;
   }

   public static class_1799 getStack() {
      class_1309 player = class_310.method_1551().field_1724;
      return player == null ? class_1799.field_8037 : player.method_5998(hand);
   }

   public static int getTimeLeft() {
      return Math.max(0, getStack().method_7935(class_310.method_1551().field_1724) - (int)Math.floor((double)use.elapsed()) - 1);
   }
}
