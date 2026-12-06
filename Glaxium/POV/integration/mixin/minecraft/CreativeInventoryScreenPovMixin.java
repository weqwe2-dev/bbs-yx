package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.gui.CreativeInventoryTabs;
import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen;
import net.minecraft.class_1761;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_481.class})
public abstract class CreativeInventoryScreenPovMixin {
   @Shadow
   private static class_1761 field_2896;
   @Shadow
   private float field_2890;
   @Shadow
   private class_342 field_2894;

   @Inject(
      method = {"method_37432"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureCreativeState(CallbackInfo var1) {
      class_342 var2 = this.field_2894;
      int var3 = 0;
      int var4 = 0;
      if (var2 != null) {
         TextFieldWidgetPovAccessor var5 = (TextFieldWidgetPovAccessor)var2;
         var3 = var5.bbsPov$getSelectionStart();
         var4 = var5.bbsPov$getSelectionEnd();
      }

      int var13 = 0;
      if (CreativeInventoryTabs.isForge()) {
         try {
            Field var6 = class_481.class.getDeclaredField("selectedPage");
            var6.setAccessible(true);
            var13 = var6.getInt(this);
         } catch (Throwable var12) {
            try {
               Method var7 = class_481.class.getDeclaredMethod("getSelectedPage");
               var7.setAccessible(true);
               var13 = (Integer)var7.invoke(this);
            } catch (Throwable var11) {
               try {
                  var13 = ((FabricCreativeInventoryScreen)this).getCurrentPage();
               } catch (Throwable var10) {
               }
            }
         }
      } else {
         try {
            var13 = ((FabricCreativeInventoryScreen)this).getCurrentPage();
         } catch (Throwable var9) {
         }
      }

      GuiSnapshotCapture.updateCreative(
         field_2896, this.field_2890, var2 == null ? "" : var2.method_1882(), var13, var2 != null && var2.method_1885() && var2.method_25370(), var3, var4
      );
   }

   @Inject(
      method = {"method_25426"},
      at = {@At("RETURN")}
   )
   private void bbsPov$captureOnInit(CallbackInfo var1) {
      this.bbsPov$captureCreativeState(var1);
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")}
   )
   private void bbsPov$captureOnRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.bbsPov$captureCreativeState(var5);
   }

   @Inject(
      method = {"method_25401"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onMouseScrolled(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      this.bbsPov$captureCreativeState(null);
   }

   @Inject(
      method = {"method_25403"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onMouseDragged(double var1, double var3, int var5, double var6, double var8, CallbackInfoReturnable<Boolean> var10) {
      this.bbsPov$captureCreativeState(null);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onMouseClicked(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      this.bbsPov$captureCreativeState(null);
   }

   @Inject(
      method = {"method_25404"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onKeyPressed(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      this.bbsPov$captureCreativeState(null);
   }

   @Inject(
      method = {"method_25400"},
      at = {@At("RETURN")}
   )
   private void bbsPov$onCharTyped(char var1, int var2, CallbackInfoReturnable<Boolean> var3) {
      this.bbsPov$captureCreativeState(null);
   }

   @Inject(
      method = {"method_25432"},
      at = {@At("HEAD")}
   )
   private void bbsPov$resetOnClose(CallbackInfo var1) {
      GuiSnapshotCapture.resetCreative();
   }
}
