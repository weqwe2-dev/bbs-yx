package Glaxium.POV.actions.gui.render.common;

import Glaxium.POV.actions.gui.GuiTypeEntry;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;

public final class GuiBackgroundRenderer {
   private GuiBackgroundRenderer() {
   }

   public static void drawDefault(GuiRenderContext var0) {
      Batcher2D var1 = var0.batcher;
      GuiTypeEntry var2 = var0.entry;
      if ("chest".equals(var2.id) || "barrel".equals(var2.id) || "ender_chest".equals(var2.id)) {
         var1.getContext().method_25290(var2.texture, 0, 0, 0.0F, 0.0F, 176, 71, 256, 256);
         var1.getContext().method_25290(var2.texture, 0, 71, 0.0F, 126.0F, 176, 96, 256, 256);
      } else if ("book".equals(var2.id)) {
         var1.getContext().method_25290(var2.texture, 0, 0, 0.0F, 0.0F, 192, 192, 256, 256);
      } else {
         var1.getContext()
            .method_25290(var2.texture, 0, 0, (float)var2.u, (float)var2.v, var2.regionWidth, var2.regionHeight, var2.textureWidth, var2.textureHeight);
      }
   }
}
