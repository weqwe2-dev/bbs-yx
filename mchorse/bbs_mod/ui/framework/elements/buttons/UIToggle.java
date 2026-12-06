package mchorse.bbs_mod.ui.framework.elements.buttons;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.ITextColoring;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIToggle extends UIClickable<UIToggle> implements ITextColoring {
   public IKey label;
   public int color = -1;
   public boolean textShadow = true;
   private boolean value;
   private static final int TRACK_W = 20;
   private static final int TRACK_H = 8;
   private static final int KNOB = 10;
   private static final int KNOB_COLOR = -3881788;

   public UIToggle(IKey label, Consumer<UIToggle> callback) {
      this(label, false, callback);
   }

   public UIToggle(IKey label, boolean value, Consumer<UIToggle> callback) {
      super(callback);
      this.label = label;
      this.value = value;
      this.h(14);
   }

   @Override
   public void setColor(int color, boolean shadow) {
      this.color(color, shadow);
   }

   public UIToggle label(IKey label) {
      this.label = label;
      return this;
   }

   public UIToggle setValue(boolean value) {
      this.value = value;
      return this;
   }

   public UIToggle color(int color) {
      return this.color(color, true);
   }

   public UIToggle color(int color, boolean textShadow) {
      this.color = color;
      this.textShadow = textShadow;
      return this;
   }

   public boolean getValue() {
      return this.value;
   }

   @Override
   protected void click(int mouseWheel) {
      this.value = !this.value;
      super.click(mouseWheel);
   }

   protected UIToggle get() {
      return this;
   }

   @Override
   protected void renderSkin(UIContext context) {
      FontRenderer font = context.batcher.getFont();
      String label = font.limitToWidth(this.label.get(), this.area.w - 20 - 6);
      context.batcher.text(label, (float)this.area.x, (float)this.area.my(font.getHeight()), this.color, this.textShadow);
      int my = this.area.my();
      int trackRight = this.area.ex() - 2;
      int trackLeft = trackRight - 20;
      int knobLeft = trackLeft + (this.value ? 10 : 0);
      int knobTop = my - 5;
      int trackBottom = knobTop + 10;
      int trackTop = trackBottom - 8;
      int trackFill = this.value ? 0xFF000000 | BBSSettings.primaryColor.get() : BBSSettings.deepSurface();
      context.batcher.box((float)trackLeft, (float)trackTop, (float)trackRight, (float)trackBottom, trackFill);
      int knobColor = this.hover ? Colors.lerp(-3881788, -1, 0.2F) : -3881788;
      context.batcher.surfaceBox(knobLeft, knobTop, knobLeft + 10, knobTop + 10, knobColor, true, false);
      if (!this.isEnabled()) {
         context.batcher.box((float)knobLeft, (float)knobTop, (float)(knobLeft + 10), (float)(knobTop + 10), -2013265920);
         context.batcher.outlinedIcon(Icons.LOCKED, (float)(trackLeft + 10), (float)my, 0.5F, 0.5F);
      }
   }
}
