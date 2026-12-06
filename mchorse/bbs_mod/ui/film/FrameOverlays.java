package mchorse.bbs_mod.ui.film;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.camera.clips.misc.ImageClip;
import mchorse.bbs_mod.camera.clips.misc.SubtitleClip;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.clips.ClipContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;

@Environment(EnvType.CLIENT)
public class FrameOverlays {
   private static final List<FrameOverlays.IFrameOverlayRenderer> RENDERERS = new ArrayList<>();

   public static void setup() {
      register((stack, batcher, context) -> UIImageRenderer.renderImages(stack, batcher, ImageClip.getImages(context)));
      register((stack, batcher, context) -> UISubtitleRenderer.renderSubtitles(stack, batcher, SubtitleClip.getSubtitles(context)));
   }

   public static void register(FrameOverlays.IFrameOverlayRenderer renderer) {
      RENDERERS.add(renderer);
   }

   public static void render(class_4587 stack, Batcher2D batcher, ClipContext context) {
      for (FrameOverlays.IFrameOverlayRenderer renderer : RENDERERS) {
         renderer.render(stack, batcher, context);
      }
   }

   @Environment(EnvType.CLIENT)
   public interface IFrameOverlayRenderer {
      void render(class_4587 var1, Batcher2D var2, ClipContext var3);
   }
}
