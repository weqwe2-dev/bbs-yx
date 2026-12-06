package mchorse.bbs_mod.ui.framework.elements.buttons;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.framework.tooltips.ITooltip;
import mchorse.bbs_mod.ui.framework.tooltips.LabelTooltip;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIIconStrip<T> extends UIClickable<T> {
   public static final int CELL = 20;
   protected static final int INACTIVE = Colors.setA(-1, 0.35F);
   protected final List<UIIconStrip.Item> items = new ArrayList<>();
   protected float align = 1.0F;
   protected boolean stretch;

   public UIIconStrip(Consumer<T> callback) {
      super(callback);
      this.h(16);
   }

   public int getCount() {
      return this.items.size();
   }

   public int getPreferredWidth() {
      return this.items.size() * 20;
   }

   protected void addItem(Icon icon, IKey tooltip) {
      this.items.add(new UIIconStrip.Item(icon, tooltip));
   }

   protected abstract boolean isActive(int var1);

   protected abstract boolean pick(int var1);

   protected int getCellWidth() {
      return this.items.isEmpty() ? 20 : Math.max(1, Math.min(20, this.area.w / this.items.size()));
   }

   public UIElement labelRow(IKey label) {
      return UI.labelRow(label, this.getPreferredWidth(), this);
   }

   public T align(float align) {
      this.align = align;
      return this.get();
   }

   public T stretch() {
      this.stretch = true;
      return this.get();
   }

   protected int getContentX() {
      int spare = Math.max(0, this.area.w - this.getCellWidth() * this.items.size());
      return this.area.x + (int)((float)spare * this.align);
   }

   protected int cellX(int index) {
      return this.stretch ? this.area.x + this.area.w * index / Math.max(1, this.items.size()) : this.getContentX() + index * this.getCellWidth();
   }

   protected int indexAt(int mouseX) {
      if (this.stretch) {
         return !this.items.isEmpty() && mouseX >= this.area.x && mouseX < this.area.ex()
            ? Math.min(this.items.size() - 1, (mouseX - this.area.x) * this.items.size() / Math.max(1, this.area.w))
            : -1;
      } else {
         int offset = mouseX - this.getContentX();
         if (offset < 0) {
            return -1;
         } else {
            int index = offset / this.getCellWidth();
            return index < this.items.size() ? index : -1;
         }
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.isEnabled() && context.mouseButton == 0 && this.area.isInside(context)) {
         int index = this.indexAt(context.mouseX);
         if (index >= 0) {
            if (this.pick(index)) {
               UIUtils.playClick();
               if (this.callback != null) {
                  this.callback.accept(this.get());
               }
            }

            return true;
         }
      }

      return false;
   }

   @Override
   protected void renderSkin(UIContext context) {
      this.tooltip = null;
      int count = this.items.size();
      if (count == 0) {
         this.renderLockedArea(context);
      } else {
         int x = this.cellX(0);
         int hovered = this.hover ? this.indexAt(context.mouseX) : -1;
         Area.SHARED.set(x, this.area.y, this.cellX(count) - x, this.area.h);
         Area.SHARED.render(context.batcher, BBSSettings.deepSurface());

         for (int i = 0; i < count; i++) {
            int x1 = this.cellX(i);
            int x2 = this.cellX(i + 1);
            boolean active = this.isActive(i);
            boolean cellHover = i == hovered;
            if (active) {
               Area.SHARED.set(x1, this.area.y, x2 - x1, this.area.h);
               context.batcher.highlight(Area.SHARED, Direction.BOTTOM);
            } else if (cellHover) {
               RowStyle.hover(context.batcher, x1, this.area.y, x2 - x1, this.area.h, 0);
            }

            int color = active ? -1 : (cellHover ? -3355444 : INACTIVE);
            context.batcher.icon(this.items.get(i).icon, color, (float)((x1 + x2) / 2), (float)this.area.my(), 0.5F, 0.5F);
         }

         if (hovered >= 0) {
            this.tooltip = this.items.get(hovered).tooltip;
         }

         this.renderLockedArea(context);
      }
   }

   @Environment(EnvType.CLIENT)
   protected static class Item {
      public final Icon icon;
      public final ITooltip tooltip;

      public Item(Icon icon, IKey tooltip) {
         this.icon = icon;
         this.tooltip = tooltip == null ? null : new LabelTooltip(tooltip, Direction.TOP);
      }
   }
}
