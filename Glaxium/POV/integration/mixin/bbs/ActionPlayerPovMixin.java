package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.playback.PovPlayerProtection;
import mchorse.bbs_mod.actions.ActionPlayer;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ActionPlayer.class},
   remap = false
)
public abstract class ActionPlayerPovMixin {
   @Shadow
   private class_3222 serverPlayer;
   @Shadow
   private boolean borrowedEquipment;
   @Unique
   private boolean bbsPov$protectedPlayer;

   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/actions/ActionPlayer;applyFilmPlayerSettingsTo(Lnet/minecraft/class_3222;FFIF)V"
      )}
   )
   private void bbsPov$preserveRealHealth(class_3222 var1, float var2, float var3, int var4, float var5) {
      float var6 = Math.max(1.0F, var1.method_6032());
      ActionPlayer.applyFilmPlayerSettingsTo(var1, var6, var3, var4, var5);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$protectBorrowedPlayer(CallbackInfo var1) {
      if (this.borrowedEquipment && this.serverPlayer != null) {
         this.serverPlayer.field_6235 = 0;
         this.serverPlayer.field_6254 = 0;
         PovPlayerProtection.acquire(this.serverPlayer);
         this.bbsPov$protectedPlayer = true;
      }
   }

   @Inject(
      method = {"stop"},
      at = {@At("RETURN")}
   )
   private void bbsPov$releaseBorrowedPlayer(CallbackInfo var1) {
      if (this.bbsPov$protectedPlayer) {
         PovPlayerProtection.release(this.serverPlayer);
         this.bbsPov$protectedPlayer = false;
      }
   }
}
