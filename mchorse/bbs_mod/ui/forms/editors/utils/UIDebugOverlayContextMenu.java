package mchorse.bbs_mod.ui.forms.editors.utils;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.settings.values.ui.ValueDebugElement;
import mchorse.bbs_mod.settings.values.ui.ValueModelDebug;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.context.UIContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIDebugOverlayContextMenu extends UIContextMenu {
   public UIIcon enable;
   public UIIcon xray;
   public UIIcon dashed;
   public UISliderTrackpad opacity;
   private ValueModelDebug config;
   private UIElement column;

   public UIDebugOverlayContextMenu(ValueModelDebug config) {
      this.config = config;
      this.enable = new UIIcon(() -> this.config.enabled.get() ? Icons.VISIBLE : Icons.INVISIBLE, b -> this.config.enabled.toggle());
      this.enable.tooltip(UIKeys.MODEL_DEBUG_ENABLED);
      this.xray = new UIIcon(Icons.FADING, b -> this.config.xray.toggle());
      this.xray.highlight(this.config.xray::get, Direction.BOTTOM);
      this.xray.tooltip(UIKeys.MODEL_DEBUG_XRAY);
      this.dashed = new UIIcon(Icons.LINE, b -> this.config.dashed.toggle());
      this.dashed.highlight(this.config.dashed::get, Direction.BOTTOM);
      this.dashed.tooltip(UIKeys.MODEL_DEBUG_DASHED);
      this.opacity = new UISliderTrackpad(v -> this.config.opacity.set(Float.valueOf(v.floatValue())));
      this.opacity.limit(this.config.opacity).setValue((double)this.config.opacity.get().floatValue());
      List<UIElement> rows = new ArrayList<>();
      rows.add(UI.row(this.enable, this.xray, this.dashed));

      for (ValueDebugElement element : config.getElements()) {
         rows.add(UI.label(L10n.lang("bbs.ui.model_debug." + element.getId())));
         rows.add(this.row(element));
      }

      rows.add(UI.label(UIKeys.MODEL_DEBUG_OPACITY));
      rows.add(this.opacity);
      this.column = UI.column(4, 8, rows.toArray(new UIElement[0]));
      this.column.relative(this).w(210);
      this.add(this.column);
      this.column.resize();
   }

   private UIElement row(ValueDebugElement element) {
      UIIcon visible = new UIIcon(() -> element.visible.get() ? Icons.VISIBLE : Icons.INVISIBLE, b -> element.visible.toggle());
      UIColor color = new UIColor(c -> element.color.set(c));
      UISliderTrackpad size = new UISliderTrackpad(v -> element.size.set(Float.valueOf(v.floatValue())));
      color.setColor(element.color.get());
      size.limit(element.size).setValue((double)element.size.get().floatValue());
      if (element.shape == null) {
         return UI.row(visible, color, size);
      } else {
         UIIcon shape = new UIIcon(() -> shapeIcon(element.shape.get()), b -> element.shape.set(Integer.valueOf((element.shape.get() + 1) % 5)));
         shape.tooltip(UIKeys.MODEL_DEBUG_SHAPE);
         return UI.row(shape, visible, color, size);
      }
   }

   private static Icon shapeIcon(int shape) {
      if (shape == 1) {
         return Icons.BLOCK;
      } else if (shape == 2) {
         return Icons.DIAMOND;
      } else if (shape == 3) {
         return Icons.CIRCLE;
      } else {
         return shape == 4 ? Icons.ADD : Icons.SPHERE;
      }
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
