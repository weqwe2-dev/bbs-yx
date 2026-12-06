package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.film.FilmPlayerPose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4050;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_746.class})
public class ClientPlayerEntityFilmSneakMixin {
   @Inject(
      method = {"method_5715"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmIsSneaking(CallbackInfoReturnable<Boolean> info) {
      FilmPlayerPose pose = FilmPlayerPose.get(((class_746)this).method_5628());
      if (pose != null) {
         info.setReturnValue(pose.sneaking());
      }
   }

   @Inject(
      method = {"method_18276"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmIsInSneakingPose(CallbackInfoReturnable<Boolean> info) {
      FilmPlayerPose pose = FilmPlayerPose.get(((class_746)this).method_5628());
      if (pose != null) {
         info.setReturnValue(pose.pose() == class_4050.field_18081);
      }
   }
}
