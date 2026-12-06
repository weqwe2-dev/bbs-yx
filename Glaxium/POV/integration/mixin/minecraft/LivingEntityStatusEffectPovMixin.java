package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.screeneffect.render.PovBlindnessHelper;
import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import Glaxium.POV.actions.screeneffect.render.PovNightVisionHelper;
import Glaxium.POV.utils.PovEffectSuppression;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1309.class})
public abstract class LivingEntityStatusEffectPovMixin {
   @Inject(
      method = {"method_6059"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressVisualStatusEffects(class_6880<class_1291> var1, CallbackInfoReturnable<Boolean> var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && this == var3.field_1724) {
         if (PovEffectSuppression.isBbsActive()) {
            float var4 = class_310.method_1551().method_60646() != null ? class_310.method_1551().method_60646().method_60637(false) : 0.0F;
            if (var1 == class_1294.field_5919 || var1 != null && var1.method_55838(class_1294.field_5919)) {
               float var6 = PovBlindnessHelper.resolveBlindnessFactor(var4);
               var2.setReturnValue(var6 > 0.001F);
            } else if (var1 == class_1294.field_38092 || var1 != null && var1.method_55838(class_1294.field_38092)) {
               float var7 = PovDarknessHelper.resolveDarknessFactor(var4);
               var2.setReturnValue(var7 > 0.001F);
            } else if (var1 == class_1294.field_5925 || var1 != null && var1.method_55838(class_1294.field_5925)) {
               float var8 = PovNightVisionHelper.resolveNightVisionStrength(var4);
               var2.setReturnValue(var8 > 0.001F);
            } else if (var1 == class_1294.field_5916 || var1 != null && var1.method_55838(class_1294.field_5916)) {
               var2.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      method = {"method_6112"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$suppressVisualStatusEffectInstance(class_6880<class_1291> var1, CallbackInfoReturnable<class_1293> var2) {
      class_310 var3 = class_310.method_1551();
      if (var3 != null && this == var3.field_1724) {
         if (PovEffectSuppression.isBbsActive()) {
            float var4 = class_310.method_1551().method_60646() != null ? class_310.method_1551().method_60646().method_60637(false) : 0.0F;
            if (var1 == class_1294.field_5919 || var1 != null && var1.method_55838(class_1294.field_5919)) {
               float var6 = PovBlindnessHelper.resolveBlindnessFactor(var4);
               var2.setReturnValue(var6 > 0.001F ? new class_1293(class_1294.field_5919, 200, 0, false, false, false) : null);
            } else if (var1 == class_1294.field_38092 || var1 != null && var1.method_55838(class_1294.field_38092)) {
               float var7 = PovDarknessHelper.resolveDarknessFactor(var4);
               var2.setReturnValue(var7 > 0.001F ? new class_1293(class_1294.field_38092, 200, 0, false, false, false) : null);
            } else if (var1 == class_1294.field_5925 || var1 != null && var1.method_55838(class_1294.field_5925)) {
               float var8 = PovNightVisionHelper.resolveNightVisionStrength(var4);
               var2.setReturnValue(var8 > 0.001F ? new class_1293(class_1294.field_5925, 200, 0, false, false, false) : null);
            } else if (var1 == class_1294.field_5916 || var1 != null && var1.method_55838(class_1294.field_5916)) {
               var2.setReturnValue(null);
            }
         }
      }
   }
}
