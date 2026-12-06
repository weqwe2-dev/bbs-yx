package mchorse.bbs_mod.ui.framework.elements.buttons;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UICirculate extends UIClickable<UICirculate> {
   public IKey label;
   public boolean custom;
   public int customColor;
   protected List<IKey> labels = new ArrayList<>();
   protected Set<Integer> disabled = new HashSet<>();
   protected int value = 0;

   public UICirculate(Consumer<UICirculate> callback) {
      super(callback);
      this.h(16);
   }

   public UICirculate color(int color) {
      this.custom = true;
      this.customColor = color & 16777215;
      return this;
   }

   public List<IKey> getLabels() {
      return this.labels;
   }

   public void addLabel(IKey label) {
      if (this.labels.isEmpty()) {
         this.label = label;
      }

      this.labels.add(label);
   }

   public void disable(int value) {
      if (this.disabled.size() < this.labels.size()) {
         this.disabled.add(value);
      }
   }

   public int getValue() {
      return this.value;
   }

   public String getLabel() {
      return this.labels.get(this.value).get();
   }

   public void setValue(int value) {
      this.setValue(value, 1);
   }

   public void setValue(int value, int direction) {
      this.value = value;
      if (this.disabled.contains(value)) {
         this.setValue(value + direction, direction);
      } else {
         if (this.value > this.labels.size() - 1) {
            this.value = 0;
         }

         if (this.value < 0) {
            this.value = this.labels.size() - 1;
         }

         this.label = this.labels.get(this.value);
      }
   }

   @Override
   protected boolean isAllowed(int mouseButton) {
      return mouseButton == 0 || mouseButton == 1;
   }

   @Override
   protected void click(int mouseButton) {
      int direction = mouseButton == 0 ? 1 : -1;
      this.setValue(this.value + direction, direction);
      super.click(mouseButton);
   }

   protected UICirculate get() {
      return this;
   }

   @Override
   protected void renderSkin(UIContext context) {
      int color = 0xFF000000 | (this.custom ? this.customColor : BBSSettings.primaryColor.get());
      if (this.hover) {
         color = Colors.mulRGB(color, 0.85F);
      }

      context.batcher.surfaceBox(this.area.x, this.area.y, this.area.ex(), this.area.ey(), color, true, false);
      FontRenderer font = context.batcher.getFont();
      String label = font.limitToWidth(this.label.get(), this.area.w - 4);
      int x = this.area.mx(font.getWidth(label));
      int y = this.area.my(font.getHeight());
      context.batcher.textShadow(label, (float)x, (float)y, Colors.mulRGB(-1, this.hover ? 0.9F : 1.0F));
      this.renderLockedArea(context);
   }
}
