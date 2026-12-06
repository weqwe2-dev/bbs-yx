package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.screeneffect.render.PovEntityFireRenderer;
import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.film.FilmEntityRenderer;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.joml.Vectors;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {FilmEntityRenderer.class},
   remap = false
)
public class FilmEntityRendererFirePovMixin {
   @Inject(
      method = {"renderEntity"},
      at = {@At("TAIL")}
   )
   private static void bbsPov$renderEntityFire(FilmControllerContext var0, CallbackInfo var1) {
      if (var0 != null && var0.map == null && var0.consumers != null && var0.camera != null && var0.stack != null) {
         float var2 = PovEntityFireRenderer.resolveFireIntensity(var0);
         if (!(var2 <= 0.001F)) {
            IEntity var3 = var0.entity;
            if (var3 != null) {
               Vector3d var4 = Vectors.TEMP_3D
                  .set(
                     Lerps.lerp(var3.getPrevX(), var3.getX(), (double)var0.transition),
                     Lerps.lerp(var3.getPrevY(), var3.getY(), (double)var0.transition),
                     Lerps.lerp(var3.getPrevZ(), var3.getZ(), (double)var0.transition)
                  );
               boolean var5 = var0.replay != null && var0.relative;
               Vector3d var6 = var5
                  ? var0.replay.getRelativeOrigin()
                  : new Vector3d(var0.camera.method_19326().field_1352, var0.camera.method_19326().field_1351, var0.camera.method_19326().field_1350);
               double var7 = var4.x - var6.x;
               double var9 = var4.y - var6.y;
               double var11 = var4.z - var6.z;
               float var13 = 0.6F;
               float var14 = 1.8F;
               var0.stack.method_22903();
               var0.stack.method_22904(var7, var9, var11);
               PovEntityFireRenderer.render(var0.stack, var0.consumers, var0.camera, var13, var14, var2);
               var0.stack.method_22909();
            }
         }
      }
   }
}
