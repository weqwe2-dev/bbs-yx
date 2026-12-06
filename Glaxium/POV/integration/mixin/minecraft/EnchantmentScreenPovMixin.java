package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_1718;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_486;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_486.class})
public abstract class EnchantmentScreenPovMixin {
   @Shadow
   private float field_2904;
   @Shadow
   private float field_2905;

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureEnchantment(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.bbsPov$updateState();
   }

   @Inject(
      method = {"method_37432"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureEnchantmentTick(CallbackInfo var1) {
      this.bbsPov$updateState();
   }

   @Unique
   private void bbsPov$updateState() {
      class_486 var1 = (class_486)this;
      class_1718 var2 = (class_1718)var1.method_17577();
      class_310 var3 = class_310.method_1551();
      class_746 var4 = var3.field_1724;
      float var5 = var3.method_60646() != null ? var3.method_60646().method_60637(false) : 0.0F;
      float var6 = class_3532.method_16439(var5, this.field_2904, this.field_2905);
      GuiSnapshotCapture.updateEnchantment(
         var2.field_7808,
         var2.field_7812,
         var2.field_7810,
         var2.method_17413(),
         var4 == null ? 0 : var4.field_7520,
         var4 != null && var4.method_31549().field_7477,
         var6
      );
   }
}
