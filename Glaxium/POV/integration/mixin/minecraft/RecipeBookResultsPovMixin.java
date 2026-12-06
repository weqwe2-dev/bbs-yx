package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import Glaxium.POV.integration.access.minecraft.RecipeBookResultsPovAccess;
import net.minecraft.class_332;
import net.minecraft.class_513;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_513.class})
public abstract class RecipeBookResultsPovMixin implements RecipeBookResultsPovAccess {
   @Shadow
   private int field_3135;

   @Override
   public int bbsPov$getCurrentPage() {
      return this.field_3135;
   }

   @Inject(
      method = {"method_2634"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureRecipePage(class_332 var1, int var2, int var3, int var4, int var5, float var6, CallbackInfo var7) {
      GuiSnapshotCapture.updateRecipePage(this.field_3135);
   }
}
