package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import Glaxium.POV.integration.access.minecraft.RecipeBookResultsPovAccess;
import java.util.List;
import net.minecraft.class_1729;
import net.minecraft.class_299;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_505;
import net.minecraft.class_507;
import net.minecraft.class_512;
import net.minecraft.class_513;
import net.minecraft.class_8786;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_507.class})
public abstract class RecipeBookWidgetPovMixin {
   @Shadow
   @Final
   private class_513 field_3086;
   @Shadow
   private boolean field_33679;
   @Shadow
   private class_342 field_3089;
   @Shadow
   private class_512 field_3098;
   @Shadow
   @Final
   private List<class_512> field_3094;
   @Shadow
   @Final
   protected class_505 field_3092;
   @Shadow
   private class_299 field_3096;
   @Shadow
   protected class_1729<?, ?> field_3095;

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureRecipeBook(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.bbsPov$captureRecipeBookState();
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureRecipePageAfterRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.bbsPov$captureRecipePage();
   }

   @Inject(
      method = {"method_2590"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureRecipeBookOnUpdate(CallbackInfo var1) {
      this.bbsPov$captureRecipeBookState();
      this.bbsPov$captureRecipePage();
   }

   @Inject(
      method = {"method_25404"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureRecipeBookOnKey(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      this.bbsPov$captureRecipeBookState();
      this.bbsPov$captureRecipePage();
   }

   @Inject(
      method = {"method_25400"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureRecipeBookOnChar(char var1, int var2, CallbackInfoReturnable<Boolean> var3) {
      this.bbsPov$captureRecipeBookState();
      this.bbsPov$captureRecipePage();
   }

   @Unique
   private void bbsPov$captureRecipeBookState() {
      int var1 = 0;
      int var2 = 0;
      if (this.field_3094 != null) {
         for (class_512 var4 : this.field_3094) {
            if (var4.field_22764) {
               if (var4 == this.field_3098) {
                  var1 = var2;
                  break;
               }

               var2++;
            }
         }
      }

      class_8786 var8 = this.field_3092 == null ? null : this.field_3092.method_2566();
      boolean var9 = this.field_3096 != null && this.field_3095 != null && this.field_3096.method_14880(this.field_3095);
      int var5 = 0;
      int var6 = 0;
      if (this.field_3089 != null) {
         TextFieldWidgetPovAccessor var7 = (TextFieldWidgetPovAccessor)this.field_3089;
         var5 = var7.bbsPov$getSelectionStart();
         var6 = var7.bbsPov$getSelectionEnd();
      }

      GuiSnapshotCapture.updateRecipeBook(
         this.field_33679,
         this.field_3089 == null ? "" : this.field_3089.method_1882(),
         var9,
         var1,
         var8 == null ? "" : var8.comp_1932().toString(),
         this.field_3089 != null && this.field_3089.method_25370(),
         var5,
         var6
      );
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("RETURN")}
   )
   private void bbsPov$unfocusRecipeButton(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      this.bbsPov$captureRecipePage();
      if (Boolean.TRUE.equals(var6.getReturnValue())) {
         GuiSnapshotCapture.updateRecipeButton(false);
      }
   }

   @Unique
   private void bbsPov$captureRecipePage() {
      if (this.field_3086 instanceof RecipeBookResultsPovAccess var2) {
         GuiSnapshotCapture.updateRecipePage(var2.bbsPov$getCurrentPage());
      }
   }
}
