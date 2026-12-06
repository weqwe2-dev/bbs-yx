package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.schema.GuiTypeResolver;
import Glaxium.POV.playback.PovPlaybackContext;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.ui.UIInviteToastOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_437.class})
public abstract class ScreenPovMixin {
   @Inject(
      method = {"method_47413"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressVanillaScreenWithTooltip(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.bbsPov$shouldSuppress()) {
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressVanillaScreenRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.bbsPov$shouldSuppress()) {
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("RETURN")}
   )
   private void bbsCoOp$renderInviteToastOverScreen(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!InviteManager.getInstance().getActiveInvites().isEmpty()) {
         UIInviteToastOverlay.renderHud(new Batcher2D(var1));
      }
   }

   @Unique
   private boolean bbsPov$shouldSuppress() {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null) {
         boolean var3 = BBSModClient.getVideoRecorder() != null && BBSModClient.getVideoRecorder().isRecording();
         boolean var1 = PovPlaybackContext.getActive() != null;
         if (!var3 && !var1) {
            return false;
         } else {
            class_437 var5 = (class_437)this;
            return GuiTypeResolver.resolve(var5) != null;
         }
      } else {
         return false;
      }
   }
}
