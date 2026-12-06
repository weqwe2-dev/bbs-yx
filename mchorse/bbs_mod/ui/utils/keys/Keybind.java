package mchorse.bbs_mod.ui.utils.keys;

import java.util.Objects;
import java.util.function.Supplier;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Keybind {
   private IKey label;
   private IKey category;
   private KeyCombo combo;
   public Runnable callback;
   public boolean inside;
   public boolean strict;
   public Supplier<Boolean> active;

   public Keybind(KeyCombo combo, Runnable callback) {
      this.combo = combo;
      this.callback = callback;
   }

   public Keybind inside() {
      this.inside = true;
      return this;
   }

   public Keybind strict() {
      this.strict = true;
      return this;
   }

   public Keybind active(Supplier<Boolean> active) {
      this.active = active;
      return this;
   }

   public Keybind label(IKey label) {
      this.label = label;
      return this;
   }

   public Keybind category(IKey category) {
      this.category = category;
      return this;
   }

   public int getScore() {
      return this.combo.keys.size();
   }

   public IKey getLabel() {
      return this.label == null ? this.combo.label : this.label;
   }

   public IKey getCategory() {
      return this.category == null ? this.combo.category : this.category;
   }

   public String getKeyCombo() {
      return this.combo.getKeyCombo();
   }

   public boolean check(int keyCode, KeyAction keyAction, boolean inside) {
      if (keyAction == KeyAction.REPEAT && !this.combo.repeatable) {
         return false;
      } else if (keyCode != this.combo.getMainKey()) {
         return false;
      } else {
         for (int i = 1; i < this.combo.keys.size(); i++) {
            if (!this.isKeyDown(this.combo.keys.get(i))) {
               return false;
            }
         }

         if (this.strict && this.hasExtraModifier()) {
            return false;
         } else {
            return this.inside ? inside : true;
         }
      }
   }

   private boolean hasExtraModifier() {
      if (Window.isShiftPressed() && !this.comboHas(340, 344)) {
         return true;
      } else {
         return Window.isCtrlPressed() && !this.comboHas(341, 345) ? true : Window.isAltPressed() && !this.comboHas(342, 346);
      }
   }

   private boolean comboHas(int left, int right) {
      return this.combo.keys.contains(left) || this.combo.keys.contains(right);
   }

   public boolean checkMouse(int mouseButton, boolean inside) {
      mouseButton = -mouseButton;
      if (mouseButton != this.combo.getMainKey()) {
         return false;
      } else {
         for (int i = 1; i < this.combo.keys.size(); i++) {
            if (!this.isKeyDown(this.combo.keys.get(i))) {
               return false;
            }
         }

         return this.inside ? inside : true;
      }
   }

   protected boolean isKeyDown(int key) {
      return KeyCombo.isKeyDown(key);
   }

   public boolean isActive() {
      return this.active == null || this.active.get();
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof Keybind keybind) ? super.equals(obj) : Objects.equals(this.combo.keys, keybind.combo.keys) && this.inside == keybind.inside;
   }
}
