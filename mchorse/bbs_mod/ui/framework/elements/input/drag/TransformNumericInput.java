package mchorse.bbs_mod.ui.framework.elements.input.drag;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TransformNumericInput {
   private final StringBuilder input = new StringBuilder();
   private final StringBuilder divisor = new StringBuilder();
   private boolean negative;
   private boolean active;
   private boolean dividing;

   public boolean isActive() {
      return this.active;
   }

   public TransformNumericInput.Result feedKey(int key) {
      int digit = digit(key);
      if (digit >= 0) {
         this.activeBuffer().append((char)(48 + digit));
         this.active = true;
         return TransformNumericInput.Result.CHANGED;
      } else if (key == 46 || key == 330) {
         StringBuilder buffer = this.activeBuffer();
         if (buffer.indexOf(".") < 0) {
            if (buffer.length() == 0) {
               buffer.append('0');
            }

            buffer.append('.');
            this.active = true;
            return TransformNumericInput.Result.CHANGED;
         } else {
            return TransformNumericInput.Result.CONSUMED;
         }
      } else if (key == 45 || key == 333) {
         this.negative = !this.negative;
         this.active = true;
         return TransformNumericInput.Result.CHANGED;
      } else if (key != 47 && key != 331) {
         if (key != 259) {
            return TransformNumericInput.Result.IGNORED;
         } else if (!this.active) {
            return TransformNumericInput.Result.IGNORED;
         } else if (this.dividing) {
            if (this.divisor.length() > 0) {
               this.divisor.deleteCharAt(this.divisor.length() - 1);
            } else {
               this.dividing = false;
            }

            return TransformNumericInput.Result.CHANGED;
         } else {
            if (this.input.length() > 0) {
               this.input.deleteCharAt(this.input.length() - 1);
            } else {
               this.negative = false;
            }

            return this.input.length() == 0 && !this.negative ? TransformNumericInput.Result.EMPTIED : TransformNumericInput.Result.CHANGED;
         }
      } else {
         if (this.dividing) {
            this.divisor.setLength(0);
            this.dividing = false;
         } else {
            this.dividing = true;
         }

         this.active = true;
         return TransformNumericInput.Result.CHANGED;
      }
   }

   public double value() {
      double value = parse(this.input);
      if (this.negative) {
         value = -value;
      }

      if (this.dividing) {
         double divisor = parse(this.divisor);
         if (divisor != 0.0) {
            value /= divisor;
         }
      }

      return value;
   }

   public String display() {
      String display = (this.negative ? "-" : "") + (this.input.length() > 0 ? this.input.toString() : "0");
      if (this.dividing) {
         display = display + " / " + this.divisor;
      }

      return display;
   }

   public void clear() {
      this.input.setLength(0);
      this.divisor.setLength(0);
      this.negative = false;
      this.dividing = false;
      this.active = false;
   }

   private StringBuilder activeBuffer() {
      return this.dividing ? this.divisor : this.input;
   }

   private static int digit(int key) {
      if (key >= 48 && key <= 57) {
         return key - 48;
      } else {
         return key >= 320 && key <= 329 ? key - 320 : -1;
      }
   }

   private static double parse(CharSequence buffer) {
      if (buffer.length() == 0) {
         return 0.0;
      } else {
         try {
            return Double.parseDouble(buffer.toString());
         } catch (NumberFormatException var2) {
            return 0.0;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Result {
      IGNORED,
      CONSUMED,
      CHANGED,
      EMPTIED;
   }
}
