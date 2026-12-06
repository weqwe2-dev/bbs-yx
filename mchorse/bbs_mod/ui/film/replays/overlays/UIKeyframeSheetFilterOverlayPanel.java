package mchorse.bbs_mod.ui.film.replays.overlays;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeyframeSheetFilterOverlayPanel extends UIOverlayPanel {
   private final List<UIToggle> toggles = new ArrayList<>();

   public UIKeyframeSheetFilterOverlayPanel(Set<String> disabled, Set<String> keys) {
      this(disabled, keys, null);
   }

   public UIKeyframeSheetFilterOverlayPanel(Set<String> disabled, Set<String> keys, Map<String, Integer> keyToColor) {
      super(UIKeys.FILM_REPLAY_FILTER_SHEETS_TITLE);
      if (!keys.isEmpty() && disabled.remove("*")) {
         disabled.addAll(keys);
      }

      UIButton toggleAll = new UIButton(this.toggleAllLabel(disabled, keys), b -> {
         boolean enableAll = disabled.containsAll(keys);

         for (String keyx : keys) {
            if (enableAll) {
               disabled.remove(keyx);
            } else {
               disabled.add(keyx);
            }
         }

         for (UIToggle togglex : this.toggles) {
            togglex.setValue(enableAll);
         }

         b.label = this.toggleAllLabel(disabled, keys);
      });
      UIScrollView scrollView = UI.scrollView(4, 6);
      int top = 26;
      toggleAll.relative(this.content).x(6).y(6).w(1.0F, -12).h(16);
      scrollView.relative(this.content).x(0).y(top).w(1.0F).hTo(this.content.area, 1.0F);
      this.content.add(toggleAll, scrollView);

      for (String key : keys) {
         int color = keyToColor != null && keyToColor.containsKey(key)
            ? keyToColor.get(key)
            : BBSSettings.trackStyles.color(key, UIReplaysEditor.getColor(key));
         String label = BBSSettings.trackStyles.name(key, key);
         UIToggle toggle = new UIKeyframeSheetFilterOverlayPanel.UICoolToggle(key, IKey.constant(label), color, b -> {
            if (disabled.contains(key)) {
               disabled.remove(key);
            } else {
               disabled.add(key);
            }

            toggleAll.label = this.toggleAllLabel(disabled, keys);
         });
         toggle.h(16);
         toggle.setValue(!disabled.contains(key));
         this.toggles.add(toggle);
         scrollView.add(toggle);
      }
   }

   private IKey toggleAllLabel(Set<String> disabled, Set<String> keys) {
      boolean allDisabled = !keys.isEmpty() && disabled.containsAll(keys);
      return allDisabled ? UIKeys.FILM_REPLAY_FILTER_SHEETS_ENABLE_ALL : UIKeys.FILM_REPLAY_FILTER_SHEETS_DISABLE_ALL;
   }

   @Environment(EnvType.CLIENT)
   public static class UICoolToggle extends UIToggle {
      private String key;
      private int color;

      public UICoolToggle(String key, IKey label, int color, Consumer<UIToggle> callback) {
         super(label, callback);
         this.key = key;
         this.color = color;
      }

      @Override
      protected void renderSkin(UIContext context) {
         int x = this.area.x;
         int y = this.area.y;
         int w = this.area.w;
         int h = this.area.h;
         Icon icon = UIReplaysEditor.getIcon(this.key);
         RowStyle.swatch(context.batcher, x, y, h, this.color);
         context.batcher.icon(icon, (float)(x + 2), (float)(y + h / 2), 0.0F, 0.5F);
         this.area.x += 20;
         this.area.w -= 20;
         super.renderSkin(context);
         this.area.x = x;
         this.area.w = w;
      }
   }
}
