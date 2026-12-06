package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.function.Consumer;
import mchorse.bbs_mod.cubic.model.ModelAutoImporter;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIModelPicker;
import mchorse.bbs_mod.ui.framework.UIContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIModelPicker.class},
   remap = false
)
public class MixinUIModelPicker {
   @Inject(
      method = {"open"},
      at = {@At("HEAD")}
   )
   private static void onOpenModelPicker(UIContext var0, String var1, Consumer<String> var2, CallbackInfo var3) {
      try {
         ModelAutoImporter.scanAndImport();
      } catch (Throwable var5) {
      }
   }
}
