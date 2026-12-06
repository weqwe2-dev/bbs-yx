package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_1703;
import net.minecraft.class_1706;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_471;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_471.class})
public abstract class AnvilScreenPovMixin {
   @Shadow
   private class_342 field_2821;

   @Inject(
      method = {"method_25444"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureAnvil(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.bbsPov$updateAnvilState();
   }

   @Inject(
      method = {"method_2403"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onRenamed(String var1, CallbackInfo var2) {
      this.bbsPov$updateAnvilState();
   }

   @Inject(
      method = {"method_25404"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onKeyPressed(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      this.bbsPov$updateAnvilState();
   }

   @Inject(
      method = {"method_7635"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onSlotUpdate(class_1703 var1, int var2, class_1799 var3, CallbackInfo var4) {
      this.bbsPov$updateAnvilState();
   }

   @Unique
   private void bbsPov$updateAnvilState() {
      class_471 var1 = (class_471)this;
      class_1706 var2 = (class_1706)var1.method_17577();
      class_1735 var3 = var2.method_7611(0);
      class_1735 var4 = var2.method_7611(1);
      class_1735 var5 = var2.method_7611(var2.method_48360());
      boolean var6 = (var3.method_7681() || var4.method_7681()) && !var5.method_7681();
      int var7 = 0;
      int var8 = 0;
      if (this.field_2821 != null) {
         TextFieldWidgetPovAccessor var9 = (TextFieldWidgetPovAccessor)this.field_2821;
         var7 = var9.bbsPov$getSelectionStart();
         var8 = var9.bbsPov$getSelectionEnd();
      }

      GuiSnapshotCapture.updateAnvil(
         this.field_2821 == null ? "" : this.field_2821.method_1882(), this.field_2821 != null && this.field_2821.method_25370(), var7, var8, var6
      );
   }
}
