package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_1041.class})
public class WindowMixin {
   @Shadow
   private int field_5182;
   @Shadow
   private int field_5197;
   @Shadow
   private int field_5181;
   @Shadow
   private int field_5196;
   @Shadow
   private int field_5180;
   @Shadow
   private int field_5194;
   @Shadow
   private double field_5179;

   @ModifyVariable(
      method = {"method_15997"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private double bbs$overrideScaleFactor(double scaleFactor) {
      float custom = BBSModClient.getCustomGUIScale();
      if (custom > 0.0F) {
         double max = Math.max(1.0, Math.min((double)this.field_5181 / 320.0, (double)this.field_5196 / 240.0));
         return Math.min(Math.max((double)custom, 0.5), max);
      } else {
         return scaleFactor;
      }
   }

   @Inject(
      method = {"method_4480"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetWidth(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue(BBSRendering.getVideoWidth());
      }
   }

   @Inject(
      method = {"method_4507"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetHeight(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue(BBSRendering.getVideoHeight());
      }
   }

   @Inject(
      method = {"method_4489"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetFramebufferWidth(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue((int)((float)BBSRendering.getVideoWidth() * BBSModClient.getOriginalFramebufferScale()));
      }
   }

   @Inject(
      method = {"method_4506"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetFramebufferHeight(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue((int)((float)BBSRendering.getVideoHeight() * BBSModClient.getOriginalFramebufferScale()));
      }
   }

   @Inject(
      method = {"method_4486"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetScaledWidth(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue((int)((double)BBSRendering.getVideoWidth() / this.field_5179 * (double)BBSModClient.getOriginalFramebufferScale()));
      }
   }

   @Inject(
      method = {"method_4502"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onGetScaledHeight(CallbackInfoReturnable<Integer> info) {
      if (BBSRendering.canReplaceFramebuffer()) {
         info.setReturnValue((int)((double)BBSRendering.getVideoHeight() / this.field_5179 * (double)BBSModClient.getOriginalFramebufferScale()));
      }
   }
}
