package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.bodypart.PovBodyPartFolderSheet;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.utils.Area;
import net.minecraft.class_287;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIKeyframeDopeSheet.class},
   remap = false
)
public class UIKeyframeDopeSheetBodyPartFolderMixin {
   @Inject(
      method = {"renderSheet"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideFolderTrack(UIContext var1, class_287 var2, Matrix4f var3, Area var4, UIKeyframeSheet var5, int var6, CallbackInfo var7) {
      if (var5 instanceof PovBodyPartFolderSheet) {
         var7.cancel();
      }
   }

   @Inject(
      method = {"renderSheetKeyframeShapes"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideFolderKeyShapes(UIContext var1, class_287 var2, Matrix4f var3, Area var4, UIKeyframeSheet var5, int var6, CallbackInfo var7) {
      if (var5 instanceof PovBodyPartFolderSheet) {
         var7.cancel();
      }
   }

   @Inject(
      method = {"getSheetIndent"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$alignBodyPartChildren(UIKeyframeSheet var1, CallbackInfoReturnable<Integer> var2) {
      if (var1.id.startsWith("pose_overlay")
         || var1.id.matches("[^/]+/(visible|lighting|transform|transform_overlay.*|texture|pose|pose_overlay.*|color|color_overlay.*|actions)")) {
         var2.setReturnValue(0);
      } else if (var1.id.matches("[^/]+/(bone:.*|pose\\.bones\\..*)")) {
         int var3 = Math.max(0, var1.getDepth() - 1);
         var2.setReturnValue(4 + var3 * 4);
      }
   }

   @Inject(
      method = {"renderSectionKeyframes"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$hideSectionKeyframes(UIContext var1, class_287 var2, Matrix4f var3, Area var4, CallbackInfo var5) {
      var5.cancel();
   }
}
