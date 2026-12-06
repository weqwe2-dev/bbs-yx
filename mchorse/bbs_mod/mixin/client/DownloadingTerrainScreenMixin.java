package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.ui.dashboard.DashboardWarmup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_434;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_434.class})
public class DownloadingTerrainScreenMixin {
   @Inject(
      method = {"method_25419"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void waitForDashboard(CallbackInfo ci) {
      if (DashboardWarmup.shouldKeepLoading(class_310.method_1551())) {
         ci.cancel();
      }
   }
}
