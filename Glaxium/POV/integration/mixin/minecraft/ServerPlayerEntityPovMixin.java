package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import Glaxium.POV.playback.PovPlayerProtection;
import net.minecraft.class_1282;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3222.class})
public abstract class ServerPlayerEntityPovMixin {
   @Inject(
      method = {"method_5643"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$cancelPlaybackDamage(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (PovPlayerProtection.contains((class_3222)this)) {
         var3.setReturnValue(false);
      }
   }

   @Inject(
      method = {"method_14206"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$getMorphedPlayerListName(CallbackInfoReturnable<class_2561> var1) {
      String var2 = ChatMorphHelper.getActiveReplayName();
      if (var2 != null && !var2.isEmpty()) {
         var1.setReturnValue(class_2561.method_43470(var2));
      } else {
         class_3222 var3 = (class_3222)this;
         String var4 = ChatMorphHelper.getPlayerMorphName(var3);
         if (var4 != null && !var4.isEmpty()) {
            var1.setReturnValue(class_2561.method_43470(var4));
         }
      }
   }
}
