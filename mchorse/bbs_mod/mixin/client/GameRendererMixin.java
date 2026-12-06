package mchorse.bbs_mod.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.controller.CameraController;
import mchorse.bbs_mod.camera.controller.ICameraController;
import mchorse.bbs_mod.camera.controller.PlayCameraController;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.PixelArt;
import mchorse.bbs_mod.items.GunZoom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_8251;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_757.class})
public class GameRendererMixin {
   @Inject(
      method = {"method_3186"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onBob(CallbackInfo ci) {
      if (BBSModClient.getCameraController().getCurrent() != null) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_3196"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void onGetFov(CallbackInfoReturnable<Double> info) {
      GunZoom gunZoom = BBSModClient.getGunZoom();
      if (gunZoom != null) {
         info.setReturnValue((double)gunZoom.getFOV(((Double)info.getReturnValue()).floatValue()));
      } else {
         CameraController controller = BBSModClient.getCameraController();
         if (controller.getCurrent() != null && !BBSRendering.isIrisShadowPass()) {
            info.setReturnValue(controller.getFOV());
         }
      }
   }

   @Inject(
      method = {"method_3198"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onTiltViewWhenHurt(class_4587 matrices, float tickDelta, CallbackInfo info) {
      CameraController controller = BBSModClient.getCameraController();
      if (controller.getCurrent() != null && !BBSRendering.isIrisShadowPass()) {
         matrices.method_22907(class_7833.field_40718.rotationDegrees(controller.getRoll()));
         info.cancel();
      }
   }

   @Inject(
      method = {"method_3172"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderHand(CallbackInfo info) {
      ICameraController current = BBSModClient.getCameraController().getCurrent();
      if (current instanceof PlayCameraController) {
         info.cancel();
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"method_3188"}
   )
   private void onWorldRenderBegin(CallbackInfo callbackInfo) {
      BBSRendering.onWorldRenderBegin();
   }

   @Inject(
      method = {"method_34529"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onGetRenderTypeTextProgram(CallbackInfoReturnable<class_5944> info) {
      class_5944 program = PixelArt.getTextProgram(false);
      if (program != null) {
         info.setReturnValue(program);
      }
   }

   @Inject(
      method = {"method_36432"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onGetRenderTypeTextIntensityProgram(CallbackInfoReturnable<class_5944> info) {
      class_5944 program = PixelArt.getTextProgram(true);
      if (program != null) {
         info.setReturnValue(program);
      }
   }

   @ModifyArg(
      method = {"method_3188"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_761;method_32133(Lnet/minecraft/class_243;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"
      ),
      index = 2
   )
   private Matrix4f onSetupFrustumProjection(Matrix4f projection) {
      return BBSRendering.getOrthoProjection((class_757)this, projection, 20.0F);
   }

   @ModifyArg(
      method = {"method_3188"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_761;method_22710(Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lnet/minecraft/class_765;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"
      ),
      index = 6
   )
   private Matrix4f onRenderProjection(Matrix4f projection) {
      Matrix4f ortho = BBSRendering.getOrthoProjection((class_757)this, projection, 0.0F);
      if (ortho != projection) {
         RenderSystem.setProjectionMatrix(ortho, class_8251.field_43361);
      }

      return ortho;
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"method_3188"}
   )
   private void onWorldRenderEnd(CallbackInfo callbackInfo) {
      BBSRendering.onWorldRenderEnd();
   }

   @Inject(
      method = {"method_3192"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/class_315;field_1842:Z",
         opcode = 180,
         ordinal = 0
      )},
      require = 0
   )
   private void onBeforeHudRendering(class_9779 tickCounter, boolean tick, CallbackInfo info) {
      ICameraController current = BBSModClient.getCameraController().getCurrent();
      if (class_310.method_1551().field_1690.field_1842 && current == null) {
         BBSRendering.onRenderBeforeScreen();
      }
   }
}
