package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.BBSModClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1076;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_1076.class})
public class LanguageManagerMixin {
   @Inject(
      method = {"method_14491"},
      at = {@At("TAIL")}
   )
   public void onReload(CallbackInfo info) {
      BBSModClient.reloadLanguage(BBSModClient.getLanguageKey());
   }
}
