package mchorse.bbs_mod.ui.framework.elements.utils;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITimelineCategoryBar extends UIElement {
   public static final int BUTTON_SIZE = 20;
   private static final int SEPARATOR_HEIGHT = 7;
   private final int bottomSpace;

   public UITimelineCategoryBar(int bottomSpace) {
      this.bottomSpace = bottomSpace;
      this.w(20).h(1.0F);
   }

   public int getWidthForHeight(int height) {
      int required = this.getChildren(UIIcon.class).size() * 20 + 7 + this.bottomSpace;
      if (height >= required) {
         return 20;
      } else {
         int rows = Math.max(1, (height - this.bottomSpace) / 20);
         int columns = Math.max(2, (this.getChildren(UIIcon.class).size() + rows - 1) / rows);
         return 20 * columns;
      }
   }

   @Override
   protected void afterResizeApplied() {
      List<UIIcon> buttons = this.getChildren(UIIcon.class);
      int columns = this.area.w / 20;

      for (int i = 0; i < buttons.size(); i++) {
         int y = i / columns * 20;
         if (columns == 1 && i > 0) {
            y += 7;
         }

         buttons.get(i).relative(this).x(i % columns * 20).y(y).wh(20, 20);
      }
   }

   @Override
   public void render(UIContext context) {
      this.area.render(context.batcher, BBSSettings.chromeSurface());
      if (this.area.w == 20) {
         int y = this.area.y + 20 + 3;
         context.batcher.box((float)(this.area.x + 4), (float)y, (float)(this.area.ex() - 4), (float)(y + 1), BBSSettings.dividerColor());
      }

      super.render(context);
   }
}
