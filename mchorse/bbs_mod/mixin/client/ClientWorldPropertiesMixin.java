package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.client.BBSRendering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_638.class_5271;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_5271.class})
public class ClientWorldPropertiesMixin {
   @Inject(
      method = {"method_217"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetTimeOfDay(CallbackInfoReturnable<Long> info) {
      Long timeOfDay = BBSRendering.getTimeOfDay();
      if (timeOfDay != null) {
         info.setReturnValue(timeOfDay);
      }
   }
}
