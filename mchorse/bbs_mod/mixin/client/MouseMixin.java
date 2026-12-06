package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.coop.ui.UIInviteToastOverlay;
import mchorse.bbs_mod.forms.structure.StructureWand;
import mchorse.bbs_mod.graphics.window.Window;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_312;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_312.class})
public class MouseMixin {
   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")}
   )
   public void mouseScroll(long var1, double var3, double var5, CallbackInfo var7) {
      if (var1 == Window.getWindow()) {
         Window.setVerticalScroll((int)var5);
      }
   }

   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void wandScroll(long var1, double var3, double var5, CallbackInfo var7) {
      if (var1 == Window.getWindow() && StructureWand.onScroll(var5)) {
         var7.cancel();
      }
   }

   @Inject(
      method = {"method_1611"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsCoOp$interceptInviteToastClick(boolean[] var0, class_437 var1, double var2, double var4, int var6, CallbackInfo var7) {
      if (var6 == 0 && UIInviteToastOverlay.checkClick((int)var2, (int)var4)) {
         var0[0] = true;
         var7.cancel();
      }
   }
}
