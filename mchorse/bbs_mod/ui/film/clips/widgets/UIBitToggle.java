package mchorse.bbs_mod.ui.film.clips.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBitToggle extends UIElement {
   public static final IKey PLUS = IKey.constant(" + ");
   private int value;
   public List<UIBitToggle.Bit> bits = new ArrayList<>();
   public Consumer<Integer> callback;

   public UIBitToggle(Consumer<Integer> callback) {
      this.callback = callback;
      this.h(16);
   }

   public UIBitToggle all() {
      return this.point().angles();
   }

   public UIBitToggle point() {
      this.bits.add(new UIBitToggle.Bit(UIKeys.GENERAL_X, 16728153));
      this.bits.add(new UIBitToggle.Bit(UIKeys.GENERAL_Y, 5888320));
      this.bits.add(new UIBitToggle.Bit(UIKeys.GENERAL_Z, 4223999));
      return this;
   }

   public UIBitToggle angles() {
      this.bits.add(new UIBitToggle.Bit(UIKeys.CAMERA_PANELS_YAW, 16777011));
      this.bits.add(new UIBitToggle.Bit(UIKeys.CAMERA_PANELS_PITCH, 3407871));
      this.bits.add(new UIBitToggle.Bit(UIKeys.CAMERA_PANELS_ROLL, 16738047));
      this.bits.add(new UIBitToggle.Bit(UIKeys.CAMERA_PANELS_FOV, -2013265920));
      return this;
   }

   public int getValue() {
      return this.value;
   }

   public void setValue(int value) {
      this.value = value;
      this.updateTooltip();
   }

   private void updateTooltip() {
      List<IKey> keys = new ArrayList<>();

      for (int i = 0; i < this.bits.size(); i++) {
         UIBitToggle.Bit bit = this.bits.get(i);
         if ((this.value >> i & 1) == 1) {
            keys.add(bit.label);
            keys.add(PLUS);
         }
      }

      if (keys.isEmpty()) {
         this.removeTooltip();
      } else {
         keys.remove(keys.size() - 1);
         this.tooltip(IKey.comp(keys));
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context.mouseX, context.mouseY) && context.mouseButton == 0) {
         int index = (context.mouseX - this.area.x) / (this.area.w / this.bits.size());
         this.value ^= 1 << index;
         if (this.callback != null) {
            this.callback.accept(this.value);
         }

         this.updateTooltip();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      this.area.render(context.batcher, -2013265920);
      int size = this.bits.size();
      int w = this.area.w / size;
      int hovered = -1;

      for (int i = 0; i < size; i++) {
         int x = this.area.x + w * i;
         boolean isSelected = (this.value >> i & 1) == 1;
         boolean isHover = this.area.isInside(context.mouseX, context.mouseY) && (context.mouseX - this.area.x) / w == i;
         int right = i == size - 1 ? this.area.ex() : x + w;
         if (isHover) {
            hovered = i;
         }

         UIBitToggle.Bit bit = this.bits.get(i);
         if (isSelected) {
            context.batcher
               .box((float)x, (float)this.area.y, (float)right, (float)(this.area.y + this.area.h), Colors.mulRGB(bit.color, isHover ? 0.8F : 1.0F));
         } else if (isHover) {
            context.batcher.box((float)x, (float)this.area.y, (float)right, (float)(this.area.y + this.area.h), Colors.mulRGB(bit.color, 0.2F));
         }

         if (!isSelected && i != 6) {
            context.batcher.box((float)(right - 1), (float)this.area.y, (float)right, (float)(this.area.y + this.area.h), -2013265920);
         }
      }

      context.batcher.outline((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -2013265920);
      if (hovered >= 0) {
         FontRenderer font = context.batcher.getFont();
         UIBitToggle.Bit bitx = this.bits.get(hovered);
         String label = bitx.label.get();
         context.batcher.textCard(label, (float)this.area.mx(font.getWidth(label)), (float)this.area.my(font.getHeight()));
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Bit {
      public IKey label;
      public int color;

      public Bit(IKey label, int color) {
         this.label = label;
         this.color = 0xFF000000 | color;
      }
   }
}
