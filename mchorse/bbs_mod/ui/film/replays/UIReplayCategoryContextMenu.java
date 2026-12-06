package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.context.UIContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.categories.CategoryPath;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIReplayCategoryContextMenu extends UIContextMenu {
   private static final int WIDTH = 140;
   public final UITextbox name;
   public final UIColor color;
   private final UIElement column;
   private final UIReplayList list;
   private String path;
   private int picked;

   public UIReplayCategoryContextMenu(UIReplayList list, String path, int color) {
      this.list = list;
      this.path = path;
      this.picked = color;
      this.name = new UITextbox(1000, text -> this.apply());
      this.name.delayedInput();
      this.name.setText(CategoryPath.name(path));
      this.name.placeholder(UIKeys.SCENE_REPLAYS_ADD_CATEGORY_PLACEHOLDER);
      this.color = new UIColor(value -> {
         this.picked = value & 16777215;
         this.apply();
      });
      this.color.setColor(color);
      this.column = UI.column(3, 6, 16, UI.label(UIKeys.SCENE_REPLAYS_EDIT_CATEGORY_TITLE), this.name, this.color);
      this.column.tooltip(UIKeys.SCENE_REPLAYS_EDIT_CATEGORY_DESCRIPTION);
      this.column.relative(this).w(140);
      this.add(this.column);
      this.column.resize();
   }

   private void apply() {
      this.path = this.list.applyCategoryEdit(this.path, this.name.getText(), this.picked);
   }

   @Override
   public void removeFromParent() {
      if (!CategoryPath.name(this.path).equals(this.name.getText())) {
         this.apply();
      }

      super.removeFromParent();
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public void setMouse(UIContext context) {
      this.xy(context.mouseX(), context.mouseY()).wh(this.column.area.w, this.column.area.h).bounds(context.menu.overlay, 5);
   }
}
