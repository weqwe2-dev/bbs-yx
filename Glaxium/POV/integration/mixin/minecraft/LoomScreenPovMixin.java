package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_332;
import net.minecraft.class_494;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_494.class})
public abstract class LoomScreenPovMixin {
   @Shadow
   private int field_39190;

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureLoomState(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      GuiSnapshotCapture.updateLoom(this.field_39190);
   }

   @Inject(
      method = {"method_25401"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureLoomWheel(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      GuiSnapshotCapture.updateLoom(this.field_39190);
   }

   @Inject(
      method = {"method_25403"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureLoomScrollbar(double var1, double var3, int var5, double var6, double var8, CallbackInfoReturnable<Boolean> var10) {
      GuiSnapshotCapture.updateLoom(this.field_39190);
   }
}
