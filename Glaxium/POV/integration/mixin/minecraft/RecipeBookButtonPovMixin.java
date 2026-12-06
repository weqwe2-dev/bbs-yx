package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_332;
import net.minecraft.class_344;
import net.minecraft.class_507;
import net.minecraft.class_8666;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_344.class})
public abstract class RecipeBookButtonPovMixin {
   @Shadow
   @Final
   protected class_8666 field_45356;

   @Inject(
      method = {"method_48579"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureRecipeButton(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.field_45356 == class_507.field_45550) {
         GuiSnapshotCapture.updateRecipeButton(((class_344)this).method_25367());
      }
   }
}
