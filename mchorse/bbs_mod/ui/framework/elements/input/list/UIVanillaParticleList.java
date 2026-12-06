package mchorse.bbs_mod.ui.framework.elements.input.list;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.particles.vanilla.VanillaParticlePreview;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
public class UIVanillaParticleList extends UIStringList {
   private static final int PREVIEW_SIZE = 16;

   public UIVanillaParticleList(Consumer<List<String>> callback) {
      super(callback);
      this.scroll.scrollItemSize = 20;
   }

   protected void renderElementPart(UIContext context, String element, int i, int x, int y, boolean hover, boolean selected) {
      int h = this.scroll.scrollItemSize;
      int left = x + this.rowContentX(element);
      int top = y + (h - 16) / 2;
      VanillaParticlePreview.render(context, class_2960.method_60654(element), (float)left, (float)top, 16.0F, RowStyle.iconColor(hover || selected));
      context.batcher
         .textShadow(element, (float)(left + 16 + 4), (float)(y + (h - context.batcher.getFont().getHeight()) / 2), RowStyle.textColor(hover || selected));
   }
}
