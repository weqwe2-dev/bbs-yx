package Glaxium.POV.integration.mixin.bbs;

import java.util.List;
import mchorse.bbs_mod.camera.clips.misc.Subtitle;
import mchorse.bbs_mod.ui.film.UISubtitleRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_4587;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UISubtitleRenderer.class},
   remap = false
)
public abstract class UISubtitleRendererPovMixin {
   @Inject(
      method = {"renderSubtitles"},
      at = {@At("RETURN")}
   )
   private static void bbsPov$renderHotbar(class_4587 var0, Batcher2D var1, List<Subtitle> var2, CallbackInfo var3) {
   }
}
