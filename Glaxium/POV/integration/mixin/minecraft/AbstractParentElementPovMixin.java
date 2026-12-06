package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import net.minecraft.class_344;
import net.minecraft.class_362;
import net.minecraft.class_364;
import net.minecraft.class_507;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_362.class})
public abstract class AbstractParentElementPovMixin {
   @Inject(
      method = {"method_25395"},
      at = {@At("RETURN")}
   )
   private void bbsPov$clearRecipeButtonFocus(class_364 var1, CallbackInfo var2) {
      class_344 var3;
      if (!(var1 instanceof class_344) || ((TexturedButtonWidgetPovAccessor)(var3 = (class_344)var1)).bbsPov$getTextures() != class_507.field_45550) {
         GuiSnapshotCapture.updateRecipeButton(false);
      }
   }
}
