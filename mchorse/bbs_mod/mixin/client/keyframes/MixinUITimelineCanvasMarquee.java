package mchorse.bbs_mod.mixin.client.keyframes;

import mchorse.bbs_mod.keyframes.batch.IKeyframeMarqueeAccess;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCanvas;
import mchorse.bbs_mod.ui.utils.Marquee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {UITimelineCanvas.class},
   remap = false
)
public abstract class MixinUITimelineCanvasMarquee implements IKeyframeMarqueeAccess {
   @Shadow
   protected Marquee marquee;

   @Override
   public Marquee bbs$getMarquee() {
      return this.marquee;
   }
}
