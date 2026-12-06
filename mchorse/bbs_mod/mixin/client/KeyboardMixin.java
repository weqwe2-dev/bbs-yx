package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_309.class})
public class KeyboardMixin {
   @Inject(
      method = {"method_1466"},
      at = {@At("HEAD")}
   )
   public void onOnKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo info) {
      BBSRendering.lastAction = action;
   }

   @Inject(
      method = {"method_1466"},
      at = {@At("TAIL")}
   )
   public void onOnEndKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo info) {
      BBSModClient.onEndKey(window, key, scancode, action, modifiers, info);
   }
}
