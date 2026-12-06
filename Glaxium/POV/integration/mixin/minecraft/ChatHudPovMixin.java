package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.recording.ChatRecorder;
import mchorse.bbs_mod.coop.net.CoOpChatBridge;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_338;
import net.minecraft.class_7469;
import net.minecraft.class_7591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_338.class})
public class ChatHudPovMixin {
   @Inject(
      method = {"method_44811"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsMs$handleCoOpChatPacket(class_2561 var1, class_7469 var2, class_7591 var3, CallbackInfo var4) {
      if (var1 != null && CoOpChatBridge.handleIncomingChat(var1.getString())) {
         var4.cancel();
      }
   }

   @Inject(
      method = {"method_45027"},
      at = {@At("HEAD")}
   )
   private void bbsPov$recordChatHudMessage(class_303 var1, CallbackInfo var2) {
      if (var1 != null) {
         ChatRecorder.onChatMessageReceived(var1.comp_893());
      }
   }
}
