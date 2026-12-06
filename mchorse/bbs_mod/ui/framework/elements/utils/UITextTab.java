package mchorse.bbs_mod.ui.framework.elements.utils;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITextTab extends UIElement {
   public IKey label;
   public int color = -3355444;
   public int hoverColor = -1;

   public UITextTab(IKey label) {
      this.label = label;
   }

   @Override
   public void render(UIContext context) {
      FontRenderer font = context.batcher.getFont();
      String text = this.label.get();
      int color = this.area.isInside(context) ? this.hoverColor : this.color;
      context.batcher.text(text, (float)this.area.mx(font.getWidth(text)), (float)this.area.my(font.getHeight() - 1), color);
      super.render(context);
   }
}
