package mchorse.bbs_mod.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.renderers.utils.FramebufferDebug;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_761;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_761.class})
public class WorldRendererMixin {
   @Shadow
   public class_276 field_4101;

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")}
   )
   public void onRenderWorldStart(CallbackInfo info) {
      FormTranslucentQueue.begin();
      FramebufferDebug.newFrame();
   }

   @Inject(
      method = {"method_22710"},
      at = {@At("RETURN")}
   )
   public void onRenderWorldEnd(CallbackInfo info) {
      FormTranslucentQueue.flush();
   }

   @ModifyConstant(
      method = {"method_3257"},
      constant = {@Constant(
         floatValue = -90.0F
      )}
   )
   private float rotateSunHorizontally(float rotation) {
      return rotation + BBSRendering.getSunHorizontalRotation();
   }

   @Inject(
      method = {"method_3257"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderSky(CallbackInfo info) {
      if (BBSSettings.chromaSkyEnabled.get()) {
         Integer fromCurve = BBSRendering.getChromaSkyColorArgb();
         int argb = fromCurve != null ? fromCurve : BBSSettings.chromaSkyColor.get();
         Color color = Color.rgba(argb);
         GL11.glClearColor(color.r, color.g, color.b, 1.0F);
         GL11.glClear(16384);
         RenderSystem.setShaderFogColor(color.r, color.g, color.b, 1.0F);
         info.cancel();
      }
   }

   @Inject(
      method = {"method_3251"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onRenderLayer(
      class_1921 renderLayer, double cameraX, double cameraY, double cameraZ, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo info
   ) {
      if (renderLayer == class_1921.method_23583() && !BBSRendering.isIrisShadowPass()) {
         FormTranslucentQueue.flush();
      }

      if (BBSSettings.chromaSkyEnabled.get() && !BBSSettings.chromaSkyTerrain.get()) {
         BBSRendering.onRenderChunkLayer(positionMatrix);
         info.cancel();
      }
   }

   @Inject(
      method = {"method_3251"},
      at = {@At("TAIL")}
   )
   public void onRenderChunkLayer(class_1921 layer, double x, double y, double z, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo info) {
      if (layer == class_1921.method_23577()) {
         BBSRendering.onRenderChunkLayer(positionMatrix);
      }
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"method_3296"}
   )
   private void onLoadEntityOutlineShader(CallbackInfo info) {
      BBSRendering.resizeExtraFramebuffers();
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"method_3242"}
   )
   private void onResized(CallbackInfo info) {
      if (this.field_4101 != null) {
         BBSRendering.resizeExtraFramebuffers();
      }
   }

   @Inject(
      method = {"method_32133"},
      at = {@At("HEAD")}
   )
   private void onSetupFrustum(class_243 pos, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo info) {
      BBSRendering.camera.set(positionMatrix);
   }
}
