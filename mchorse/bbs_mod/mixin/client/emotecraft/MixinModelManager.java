package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.List;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.model.ModelAutoImporter;
import mchorse.bbs_mod.cubic.model.ModelManager;
import mchorse.bbs_mod.emotecraft.EmoteLibrary;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ModelManager.class})
public class MixinModelManager {
   @Inject(
      method = {"getAvailableKeys"},
      at = {@At("HEAD")}
   )
   private void onGetAvailableKeys(CallbackInfoReturnable<List<String>> var1) {
      try {
         ModelAutoImporter.scanAndImport();
      } catch (Throwable var3) {
      }
   }

   @Inject(
      method = {"loadModel(Ljava/lang/String;)Lmchorse/bbs_mod/cubic/ModelInstance;"},
      at = {@At("HEAD")}
   )
   private void onPreLoadModel(String var1, CallbackInfoReturnable<ModelInstance> var2) {
      try {
         ModelAutoImporter.scanAndImport();
      } catch (Throwable var4) {
      }
   }

   @Inject(
      method = {"loadModel(Ljava/lang/String;)Lmchorse/bbs_mod/cubic/ModelInstance;"},
      at = {@At("RETURN")}
   )
   private void onLoadModel(String var1, CallbackInfoReturnable<ModelInstance> var2) {
      ModelInstance var3 = (ModelInstance)var2.getReturnValue();
      if (var3 != null) {
         try {
            EmoteLibrary.injectAll(var3);
            class_310 var4 = class_310.method_1551();
            if (var4 != null) {
               var4.execute(() -> EmoteLibrary.notifyModelLoaded(var3));
            } else {
               EmoteLibrary.notifyModelLoaded(var3);
            }
         } catch (Throwable var5) {
         }
      }
   }
}
