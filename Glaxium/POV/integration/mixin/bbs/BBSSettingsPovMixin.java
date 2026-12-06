package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.config.PovSettings;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.settings.SettingsBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {BBSSettings.class},
   remap = false
)
public class BBSSettingsPovMixin {
   @Inject(
      method = {"register"},
      at = {@At("RETURN")}
   )
   private static void bbsPov$registerPov(SettingsBuilder var0, CallbackInfo var1) {
      PovSettings.register(var0);
      ((BaseValueNumberAccessor)BBSSettings.editorCameraMode).bbsPov$setMaximum(6);
   }
}
