package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.PovAddon;
import java.io.File;
import java.io.InputStream;
import mchorse.bbs_mod.cubic.model.ModelManager;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.resources.AssetProvider;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.IOUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {ModelManager.class},
   remap = false
)
public abstract class ModelManagerPovMixin {
   @Shadow
   public AssetProvider provider;

   @Inject(
      method = {"loadConfig"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$overrideConfig(Link var1, CallbackInfoReturnable<MapType> var2) {
      if (var1 != null) {
         Link var4 = var1.combine("config.json");
         File var3;
         if (this.provider == null || (var3 = this.provider.getFile(var4)) == null || !var3.exists()) {
            String var5 = "assets/bbs_pov/assets/" + var4.path;

            try {
               InputStream var6 = PovAddon.class.getClassLoader().getResourceAsStream(var5);
               if (var6 != null) {
                  InputStream var7 = var6;

                  try {
                     String var8 = IOUtils.readText(var7);
                     if (DataToString.fromString(var8) instanceof MapType var10) {
                        var2.setReturnValue(var10);
                     }
                  } catch (Throwable var12) {
                     if (var6 != null) {
                        try {
                           var7.close();
                        } catch (Throwable var11) {
                           var12.addSuppressed(var11);
                        }
                     }

                     throw var12;
                  }

                  if (var6 != null) {
                     var6.close();
                  }
               }
            } catch (Exception var13) {
               PovAddon.LOGGER.error("Failed to load POV override config for " + var1, var13);
            }
         }
      }
   }
}
