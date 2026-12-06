package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_332;
import net.minecraft.class_3979;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3979.class})
public abstract class StonecutterScreenPovMixin {
   @Shadow
   private int field_17671;

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureStonecutterState(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      GuiSnapshotCapture.updateStonecutter(this.field_17671);
   }

   @Inject(
      method = {"method_25401"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureStonecutterWheel(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      GuiSnapshotCapture.updateStonecutter(this.field_17671);
   }

   @Inject(
      method = {"method_25403"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureStonecutterScrollbar(double var1, double var3, int var5, double var6, double var8, CallbackInfoReturnable<Boolean> var10) {
      GuiSnapshotCapture.updateStonecutter(this.field_17671);
   }
}
