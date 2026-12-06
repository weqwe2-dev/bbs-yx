package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.client.renderer.LivePlayerItemUse;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_1309.class})
public class LivingEntityFilmUseMixin {
   @Inject(
      method = {"method_6030"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmGetActiveItem(CallbackInfoReturnable<class_1799> info) {
      if (LivePlayerItemUse.answersFor((class_1309)this)) {
         info.setReturnValue(LivePlayerItemUse.getStack());
      }
   }

   @Inject(
      method = {"method_6014"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmGetItemUseTimeLeft(CallbackInfoReturnable<Integer> info) {
      if (LivePlayerItemUse.answersFor((class_1309)this)) {
         info.setReturnValue(LivePlayerItemUse.getTimeLeft());
      }
   }
}
