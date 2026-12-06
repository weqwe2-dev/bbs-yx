package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_824;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_824.class})
public class BlockEntityRenderDispatcherMixin {
   @Inject(
      method = {"method_23079"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onRenderMain(CallbackInfo info) {
      if (BBSSettings.chromaSkyEnabled.get() && !BBSSettings.chromaSkyTerrain.get()) {
         info.cancel();
      }
   }

   @Inject(
      method = {"method_3555"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderToo(CallbackInfo info) {
      if (BBSSettings.chromaSkyEnabled.get() && !BBSSettings.chromaSkyTerrain.get()) {
         info.cancel();
      }
   }

   @Inject(
      method = {"method_23077"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderEntity(CallbackInfoReturnable<Boolean> info) {
      if (BBSSettings.chromaSkyEnabled.get() && !BBSSettings.chromaSkyTerrain.get()) {
         info.setReturnValue(false);
      }
   }
}
