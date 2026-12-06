package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.playback.PovPlaybackInput;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.Films;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3872;
import net.minecraft.class_423;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_473;
import net.minecraft.class_5289;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_310.class})
public abstract class MinecraftClientPovInputMixin {
   @Inject(
      method = {"method_1574"},
      at = {@At("HEAD")}
   )
   private void bbsPov$detachLiveUseState(CallbackInfo var1) {
      class_310 var2 = (class_310)this;
      if (PovPlaybackContext.getActive() != null || PovPlaybackInput.isLocked()) {
         if (var2.field_1755 instanceof class_465
            || var2.field_1755 instanceof class_3872
            || var2.field_1755 instanceof class_473
            || var2.field_1755 instanceof class_5289) {
            var2.method_1507(null);
         }

         class_746 var3 = var2.field_1724;
         var2.field_1690.field_1904.method_23481(false);
         var2.field_1690.field_1886.method_23481(false);
         if (var3 != null) {
            ((ClientPlayerEntityPovAccessor)var3).bbsPov$setUsingItem(false);
            ((ClientPlayerEntityPovAccessor)var3).bbsPov$setClientActiveHand(class_1268.field_5808);
            ((LivingEntityPovAccessor)var3).bbsPov$setActiveItemStack(class_1799.field_8037);
            ((LivingEntityPovAccessor)var3).bbsPov$setItemUseTimeLeft(0);
         }
      }
   }

   @Inject(
      method = {"method_1574"},
      at = {@At("TAIL")}
   )
   private void bbsPov$keepRecordingOpenGuis(CallbackInfo var1) {
      class_310 var2 = (class_310)this;
      if (var2.method_1493()) {
         class_437 var3 = var2.field_1755;
         if (var3 instanceof class_3872
            || var3 instanceof class_473
            || var3 instanceof class_465
            || var3 instanceof class_5289
            || var3 instanceof class_433
            || var3 instanceof class_423) {
            Films var4 = BBSModClient.getFilms();
            if (var4 != null && var4.getRecorder() != null) {
               var4.update();
            }
         }
      }
   }

   @Inject(
      method = {"method_1536"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$blockAttack(CallbackInfoReturnable<Boolean> var1) {
      if (PovPlaybackInput.isLocked() || PovPlaybackContext.getActive() != null) {
         var1.setReturnValue(false);
      }
   }

   @Inject(
      method = {"method_1583"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$blockUse(CallbackInfo var1) {
      if (PovPlaybackInput.isLocked() || PovPlaybackContext.getActive() != null) {
         var1.cancel();
      }
   }
}
