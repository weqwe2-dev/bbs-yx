package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1657.class})
public abstract class PlayerEntityPovMixin {
   @Inject(
      method = {"method_5477"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$getMorphedName(CallbackInfoReturnable<class_2561> var1) {
      String var2 = ChatMorphHelper.getActiveReplayName();
      if (var2 != null && !var2.isEmpty()) {
         var1.setReturnValue(class_2561.method_43470(var2));
      } else {
         class_1657 var3 = (class_1657)this;
         String var4 = ChatMorphHelper.getPlayerMorphName(var3);
         if (var4 != null && !var4.isEmpty()) {
            var1.setReturnValue(class_2561.method_43470(var4));
         }
      }
   }

   @Inject(
      method = {"method_5476"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$getMorphedDisplayName(CallbackInfoReturnable<class_2561> var1) {
      String var2 = ChatMorphHelper.getActiveReplayName();
      if (var2 != null && !var2.isEmpty()) {
         var1.setReturnValue(class_2561.method_43470(var2));
      } else {
         class_1657 var3 = (class_1657)this;
         String var4 = ChatMorphHelper.getPlayerMorphName(var3);
         if (var4 != null && !var4.isEmpty()) {
            var1.setReturnValue(class_2561.method_43470(var4));
         }
      }
   }
}
