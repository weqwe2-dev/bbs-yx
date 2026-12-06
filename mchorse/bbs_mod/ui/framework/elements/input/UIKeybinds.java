package mchorse.bbs_mod.ui.framework.elements.input;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.keys.Keybind;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeybinds extends UIScrollView {
   public Map<String, UIKeybinds.KeybindCategory> keybinds = new HashMap<>();

   public UIKeybinds() {
      this.markContainer();
      this.scroll.opposite = true;
      this.scroll.cancelScrolling();
   }

   public void addKeybind(Keybind keybind) {
      IKey categoryKey = keybind.getCategory();
      UIKeybinds.KeybindCategory category = this.keybinds.get(categoryKey.get());
      if (category == null) {
         category = new UIKeybinds.KeybindCategory(categoryKey);
         this.keybinds.put(categoryKey.get(), category);
      }

      category.add(keybind);
   }

   @Override
   public void render(UIContext context) {
      int cx = 40;
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)cx, (float)this.area.ey(), -1157627904);
      context.batcher.gradientHBox((float)cx, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -1157627904, 0);
      super.render(context);
   }

   @Override
   protected void preRender(UIContext context) {
      super.preRender(context);
      int x = this.area.x + 10;
      int y = this.area.y + 10;
      int i = 0;
      UIKeybinds.KeybindCategory general = this.keybinds.get("");
      i = general == null ? i : general.render(context, x, y, i) + 10;

      for (UIKeybinds.KeybindCategory category : this.keybinds.values()) {
         if (category != general) {
            i = category.render(context, x, y, i) + 10;
         }
      }

      this.keybinds.clear();
      this.scroll.scrollSize = i + 3;
      this.scroll.clamp();
   }

   @Environment(EnvType.CLIENT)
   public static class KeybindCategory {
      public IKey title;
      public List<Keybind> keybinds = new ArrayList<>();
      public boolean shouldClean;

      public KeybindCategory(IKey title) {
         this.title = title;
      }

      public void add(Keybind keybind) {
         if (this.shouldClean) {
            this.keybinds.clear();
            this.shouldClean = false;
         }

         this.keybinds.add(keybind);
      }

      public int render(UIContext context, int x, int y, int i) {
         int color = 0xFF000000 | BBSSettings.primaryColor.get();
         String title = this.title.get();
         FontRenderer font = context.batcher.getFont();
         if (!title.isEmpty()) {
            context.batcher.box((float)(x - 10), (float)(y + i - 2), (float)(x + font.getWidth(title) + 2), (float)(y + i + font.getHeight() + 2), color);
            context.batcher.text(title, (float)x, (float)(y + i));
            i += 14;
         }

         for (Keybind keybind : this.keybinds) {
            String combo = keybind.getKeyCombo();
            int w = font.getWidth(combo);
            context.batcher.box((float)(x - 2), (float)(y + i - 2), (float)(x + w + 2), (float)(y + i + font.getHeight() + 2), color);
            context.batcher.text(combo, (float)x, (float)(y + i));
            context.batcher.textShadow(keybind.getLabel().get(), (float)(x + w + 5), (float)(y + i));
            i += 14;
         }

         return i;
      }
   }
}
