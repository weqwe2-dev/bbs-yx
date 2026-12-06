package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.client.renderer.LivePlayerItemUse;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_746.class})
public class ClientPlayerEntityFilmUseMixin {
   @Inject(
      method = {"method_6115"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmIsUsingItem(CallbackInfoReturnable<Boolean> info) {
      if (LivePlayerItemUse.answersFor((class_1309)this)) {
         info.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_6058"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmGetActiveHand(CallbackInfoReturnable<class_1268> info) {
      if (LivePlayerItemUse.answersFor((class_1309)this)) {
         info.setReturnValue(LivePlayerItemUse.getHand());
      }
   }
}
