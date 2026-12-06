package Glaxium.POV.integration.mixin.minecraft;

import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_514;
import net.minecraft.class_6382;
import net.minecraft.class_8786;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_514.class})
public abstract class AnimatedResultButtonPovMixin {
   @Shadow
   protected abstract List<class_8786<?>> method_2639();

   @Inject(
      method = {"method_48579"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$preventZeroDivideCrash(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      List var6 = this.method_2639();
      if (var6 == null || var6.isEmpty()) {
         ((class_514)this).field_22764 = false;
         var5.cancel();
      }
   }

   @Inject(
      method = {"method_2643"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$safeCurrentRecipe(CallbackInfoReturnable<class_8786<?>> var1) {
      List var2 = this.method_2639();
      if (var2 == null || var2.isEmpty()) {
         var1.setReturnValue(null);
      }
   }

   @Inject(
      method = {"method_2644"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$safeGetTooltip(CallbackInfoReturnable<List<class_2561>> var1) {
      List var2 = this.method_2639();
      if (var2 == null || var2.isEmpty()) {
         var1.setReturnValue(List.of());
      }
   }

   @Inject(
      method = {"method_47399"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$safeAppendClickableNarrations(class_6382 var1, CallbackInfo var2) {
      List var3 = this.method_2639();
      if (var3 == null || var3.isEmpty()) {
         var2.cancel();
      }
   }
}
