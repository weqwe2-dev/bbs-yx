package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.film.FilmPlayerPose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_1657.class})
public class PlayerEntityFilmPoseMixin {
   @Inject(
      method = {"method_7318"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsFilmUpdatePose(CallbackInfo info) {
      if (this instanceof class_746 player) {
         FilmPlayerPose pose = FilmPlayerPose.get(player.method_5628());
         if (pose != null) {
            player.method_18380(pose.pose());
            info.cancel();
         }
      }
   }
}
