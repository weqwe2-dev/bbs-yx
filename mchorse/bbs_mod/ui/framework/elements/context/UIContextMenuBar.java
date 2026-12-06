package mchorse.bbs_mod.ui.framework.elements.context;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.utils.context.MenuIcon;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIContextMenuBar extends UIElement {
   public static final int HEIGHT = 20;
   public static final int BUTTON = 20;
   private final List<MenuIcon> icons = new ArrayList<>();
   private final List<UIIcon> buttons = new ArrayList<>();
   private final Runnable close;
   private int contentWidth;
   private boolean dividing;

   public UIContextMenuBar(Runnable close) {
      this.close = close;
      this.setVisible(false);
   }

   public void register(MenuIcon icon) {
      this.icons.add(icon);
   }

   public boolean isEmpty() {
      return this.icons.isEmpty();
   }

   public int getContentWidth() {
      return this.contentWidth;
   }

   public int getTotalHeight() {
      return 20 + (this.dividing ? 1 : 0);
   }

   public void sync(boolean dividing) {
      this.dividing = dividing;
      this.removeAll();
      this.icons.sort(Comparator.comparingInt(icon -> icon.slot.ordinal()));
      this.buttons.clear();

      for (int i = 0; i < this.icons.size(); i++) {
         UIIcon button = this.createButton(this.icons.get(i));
         button.relative(this).wh(20, 20).xy(i * 20, 0);
         this.buttons.add(button);
         this.add(button);
      }

      this.contentWidth = this.icons.size() * 20;
      this.setVisible(!this.icons.isEmpty());
   }

   private UIIcon createButton(MenuIcon icon) {
      UIIcon button = new UIIcon(icon.icon, b -> {
         icon.runnable.run();
         if (!icon.keepOpen) {
            this.close.run();
         }
      });
      button.tooltip(icon.label);
      button.setEnabled(icon.enabled);
      return button;
   }

   @Override
   public void render(UIContext context) {
      this.renderDestructive(context);
      super.render(context);
      if (this.dividing) {
         context.batcher
            .box((float)(this.area.x + 2), (float)this.area.ey(), (float)(this.area.ex() - 2), (float)(this.area.ey() + 1), Colors.mulRGB(-1, 0.1F));
      }
   }

   private void renderDestructive(UIContext context) {
      for (int i = 0; i < this.buttons.size(); i++) {
         UIIcon button = this.buttons.get(i);
         if (this.icons.get(i).slot.isDestructive() && button.isEnabled()) {
            context.batcher.highlight(button.area, Direction.BOTTOM, 16728153);
         }
      }
   }
}
