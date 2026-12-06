package mchorse.bbs_mod.ui.framework.elements.buttons;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.ITextColoring;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIButton extends UIClickable<UIButton> implements ITextColoring {
   public IKey label;
   public int textColor = -1;
   public boolean textShadow = true;
   public boolean custom;
   public int customColor;
   public int customHighlightColor;
   public boolean background = true;

   public UIButton(IKey label, Consumer<UIButton> callback) {
      super(callback);
      this.label = label;
      this.h(16);
   }

   public UIButton color(int color) {
      this.custom = true;
      this.customColor = color & 16777215;
      this.customHighlightColor = this.customColor;
      return this;
   }

   public UIButton color(int color, int highlightColor) {
      this.custom = true;
      this.customColor = color;
      this.customHighlightColor = highlightColor;
      return this;
   }

   public UIButton textColor(int color, boolean shadow) {
      this.textColor = color;
      this.textShadow = shadow;
      return this;
   }

   public UIButton background(boolean background) {
      this.background = background;
      return this;
   }

   @Override
   public void setColor(int color, boolean shadow) {
      this.textColor = color;
      this.textShadow = shadow;
   }

   protected UIButton get() {
      return this;
   }

   @Override
   protected void renderSkin(UIContext context) {
      int color = this.custom ? this.customColor : BBSSettings.primaryColor.get() | 0xFF000000;
      if (this.hover) {
         color = this.custom ? this.customHighlightColor : Colors.mulRGB(color, 0.85F);
      }

      if (this.background) {
         context.batcher.surfaceBox(this.area.x, this.area.y, this.area.ex(), this.area.ey(), color | 0xFF000000, true, false);
      }

      FontRenderer font = context.batcher.getFont();
      String label = font.limitToWidth(this.label.get(), this.area.w - 4);
      int x = this.area.mx(font.getWidth(label));
      int y = this.area.my(font.getHeight());
      context.batcher.text(label, (float)x, (float)y, Colors.mulRGB(this.textColor, this.hover ? 0.9F : 1.0F), this.textShadow);
      this.renderLockedArea(context);
   }
}
