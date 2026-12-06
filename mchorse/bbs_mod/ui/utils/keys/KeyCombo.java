package mchorse.bbs_mod.ui.utils.keys;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class KeyCombo {
   private static Set<String> categoryKeys = new HashSet<>();
   public String id = "";
   public IKey label;
   public IKey category = IKey.EMPTY;
   public String categoryKey;
   public boolean repeatable;
   public List<Integer> keys = new ArrayList<>();

   public static Set<String> getCategoryKeys() {
      return categoryKeys;
   }

   public KeyCombo(String id, IKey label, int... keys) {
      this(label, keys);
      this.id = id;
      this.categoryKey("all");
   }

   public KeyCombo(IKey label, int... keys) {
      this.label = label;
      this.set(keys);
   }

   private void set(int... keys) {
      this.keys.clear();

      for (int key : keys) {
         this.keys.add(key);
      }
   }

   public KeyCombo repeatable() {
      this.repeatable = true;
      return this;
   }

   public KeyCombo category(IKey category) {
      this.category = category;
      return this;
   }

   public KeyCombo categoryKey(String categoryKey) {
      this.categoryKey = categoryKey;
      categoryKeys.add(categoryKey);
      return this;
   }

   public int getMainKey() {
      return this.keys.isEmpty() ? -1 : this.keys.get(0);
   }

   public boolean isHeld() {
      if (this.keys.isEmpty()) {
         return false;
      } else {
         for (int key : this.keys) {
            if (!isKeyDown(key)) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean isKeyDown(int key) {
      if (key < 0) {
         return Window.isMouseButtonPressed(-key);
      } else if (key == 340 || key == 344) {
         return Window.isShiftPressed();
      } else if (key == 341 || key == 345) {
         return Window.isCtrlPressed();
      } else {
         return key != 342 && key != 346 ? Window.isKeyPressed(key) : Window.isAltPressed();
      }
   }

   public String getKeyCombo() {
      StringBuilder label = new StringBuilder(KeyCodes.getName(this.getMainKey()));

      for (int i = 1; i < this.keys.size(); i++) {
         label.insert(0, KeyCodes.getName(this.keys.get(i)) + " + ");
      }

      return label.toString();
   }

   public void copy(KeyCombo combo) {
      this.keys.clear();
      this.keys.addAll(combo.keys);
   }
}
