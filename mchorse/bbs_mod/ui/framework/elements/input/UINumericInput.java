package mchorse.bbs_mod.ui.framework.elements.input;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.math.MathBuilder;
import mchorse.bbs_mod.settings.values.numeric.ValueDouble;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.events.UITrackpadDragEndEvent;
import mchorse.bbs_mod.ui.framework.elements.events.UITrackpadDragStartEvent;
import mchorse.bbs_mod.ui.framework.elements.input.text.UIBaseTextbox;
import mchorse.bbs_mod.utils.Factor;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UINumericInput<T extends UINumericInput<T>> extends UIBaseTextbox {
   protected static final long DRAG_DELAY = 150L;
   private static final Set<Character> allowedNumberCharacters = ".-+/*^%() ".chars().mapToObj(o -> (char)o).collect(Collectors.toSet());
   private static final Factor globalFactor = new Factor(20, 1, 40, x -> {
      if (x <= 10) {
         return (double)x.intValue() / 100.0;
      } else if (x <= 20) {
         return (double)(x - 10) / 10.0;
      } else {
         return x <= 30 ? (double)(x - 20) / 1.0 : (double)(x - 30) * 10.0;
      }
   });
   private static final DecimalFormat FORMAT = new DecimalFormat("#.###");
   public Consumer<Double> callback;
   protected double value;
   public double strong = 1.0;
   public double normal = 0.25;
   public double weak = 0.05;
   public double increment = 1.0;
   public double min = Double.NEGATIVE_INFINITY;
   public double max = Double.POSITIVE_INFINITY;
   public boolean integer;
   public boolean delayedInput;
   public boolean onlyNumbers;
   public boolean relative;
   public boolean allowCanceling = true;
   public IKey forcedLabel;
   protected long dragTime;

   public static void updateAmplifier(UIContext context) {
      globalFactor.addX((int)context.mouseWheel);
      context.notifyOrUpdate(UIKeys.TRACKPAD_GLOBAL_AMPLIFIER.format(globalFactor.getValue()), 4223999);
   }

   public static String format(double number) {
      return FORMAT.format(number).replace(',', '.');
   }

   public UINumericInput() {
      this(null);
   }

   public UINumericInput(Consumer<Double> callback) {
      this.callback = callback;
      this.setValue(0.0);
      this.h(16);
   }

   protected T self() {
      return (T)this;
   }

   public T max(double max) {
      this.max = max;
      return this.self();
   }

   public T limit(double min) {
      this.min = min;
      return this.self();
   }

   public T limit(double min, double max) {
      this.min = min;
      this.max = max;
      return this.self();
   }

   public T limit(ValueInt value) {
      return this.limit((double)value.getMin().intValue(), (double)value.getMax().intValue(), true);
   }

   public T limit(ValueFloat value) {
      return this.limit((double)value.getMin().floatValue(), (double)value.getMax().floatValue(), false);
   }

   public T limit(ValueDouble value) {
      return this.limit(value.getMin(), value.getMax(), false);
   }

   public T limit(double min, double max, boolean integer) {
      this.integer = integer;
      return this.limit(min, max);
   }

   public T integer() {
      this.integer = true;
      return this.self();
   }

   public T increment(double increment) {
      this.increment = increment;
      return this.self();
   }

   public T values(double normal) {
      this.normal = normal;
      this.weak = normal / 5.0;
      this.strong = normal * 5.0;
      return this.self();
   }

   public T values(double normal, double weak, double strong) {
      this.normal = normal;
      this.weak = weak;
      this.strong = strong;
      return this.self();
   }

   public T delayedInput() {
      this.delayedInput = true;
      return this.self();
   }

   public T onlyNumbers() {
      this.onlyNumbers = true;
      return this.self();
   }

   public T relative(boolean relative) {
      this.relative = relative;
      return this.self();
   }

   public T forcedLabel(IKey label) {
      this.forcedLabel = label;
      return this.self();
   }

   public T disableCanceling() {
      this.allowCanceling = false;
      return this.self();
   }

   public T degrees() {
      return this.increment(15.0).values(1.0, 0.1, 5.0);
   }

   public T block() {
      return this.increment(0.0625).values(0.03125, 0.0078125, 0.5);
   }

   public T factor() {
      return this.increment(0.25).values(0.05, 0.01, 0.25);
   }

   public T metric() {
      return this.values(0.1, 0.01, 1.0);
   }

   public T angle180() {
      return this.degrees().onlyNumbers().limit(-180.0, 180.0);
   }

   public T normalized() {
      return this.onlyNumbers().values(0.05, 0.01, 0.2).increment(0.01).limit(0.0, 1.0);
   }

   public abstract boolean isDragging();

   public boolean isDraggingTime() {
      return this.isDragging() && System.currentTimeMillis() - this.dragTime > 150L;
   }

   @Override
   public boolean isUserEditing() {
      return super.isUserEditing() || this.isDragging();
   }

   public double getValue() {
      return this.value;
   }

   public void setValue(double value) {
      this.setValueInternal(value);
      if (!this.textbox.isFocused()) {
         this.updateTextField();
      }
   }

   public void setValueAndNotify(double value) {
      double oldValue = this.value;
      this.setValue(value);
      this.accept(value, oldValue);
   }

   protected void setValueInternal(double value) {
      this.value = this.normalize(value);
   }

   protected double normalize(double value) {
      value = MathUtils.clamp(value, this.min, this.max);
      return this.integer ? (double)((int)value) : value;
   }

   protected void accept(double value, double oldValue) {
      if (this.callback != null) {
         this.callback.accept(this.relative ? value - oldValue : this.value);
      }
   }

   public double getValueModifier() {
      double value = this.normal;
      if (Window.isShiftPressed()) {
         value = this.strong;
      } else if (Window.isAltPressed()) {
         value = this.weak;
      } else if (Window.isCtrlPressed()) {
         value = this.increment;
      }

      return value * globalFactor.getValue();
   }

   protected void emitDragStart() {
      this.dragTime = System.currentTimeMillis();
      this.getEvents().emit(new UITrackpadDragStartEvent(this));
   }

   protected void emitDragEnd() {
      this.getEvents().emit(new UITrackpadDragEndEvent(this));
   }

   @Override
   public void focus(UIContext context) {
      super.focus(context);
      this.updateTextField();
      this.textbox.setFocused(true);
      this.textbox.moveCursorToEnd();
   }

   @Override
   public void unfocus(UIContext context) {
      this.evaluate();
      super.unfocus(context);
      this.textbox.setFocused(false);
      if (this.delayedInput) {
         this.setValueAndNotify(this.value);
      } else {
         this.setValue(this.value);
      }
   }

   protected void setValueFromGesture(double value) {
      this.setValueAndNotify(value);
      if (this.textbox.isFocused()) {
         this.updateTextField();
         this.textbox.moveCursorToEnd();
      }
   }

   protected void updateTextField() {
      if (Window.isAltPressed()) {
         this.textbox.setText(this.integer ? String.valueOf((int)this.value) : String.valueOf(this.value));
      } else {
         this.textbox.setText(this.integer ? format((double)((int)this.value)) : format(this.value));
      }
   }

   protected void evaluate() {
      String text = this.textbox.getText().trim();

      try {
         Float.parseFloat(text);
      } catch (Exception var4) {
         try {
            MathBuilder builder = new MathBuilder();
            this.setValueAndNotify(builder.parse(text).get().doubleValue());
            this.textbox.moveCursorToEnd();
         } catch (Exception var3) {
         }
      }
   }

   protected boolean editText(BooleanSupplier input) {
      String old = this.textbox.getText();
      boolean result = input.getAsBoolean();
      String text = this.textbox.getText();
      if (this.textbox.isFocused() && !text.equals(old)) {
         try {
            double oldValue = this.value;
            this.setValueInternal(text.isEmpty() ? 0.0 : Double.parseDouble(text));
            if (!this.delayedInput) {
               this.accept(this.value, oldValue);
            }
         } catch (Exception var7) {
         }
      }

      return result;
   }

   private boolean numberCharacterAllowed(char character) {
      return Character.isDigit(character) || allowedNumberCharacters.contains(character);
   }

   @Override
   public void resize() {
      super.resize();
      this.textbox.area.copy(this.area);
   }

   @Override
   public boolean subKeyPressed(UIContext context) {
      if (this.isFocused()) {
         if (context.isHeld(265)) {
            this.setValueFromGesture(this.value + this.getValueModifier());
            return true;
         }

         if (context.isHeld(264)) {
            this.setValueFromGesture(this.value - this.getValueModifier());
            return true;
         }

         if (context.isPressed(258)) {
            context.focus(this, Window.isShiftPressed() ? -1 : 1);
            return true;
         }

         if (context.isPressed(256)) {
            context.unfocus();
            return true;
         }

         if (context.isPressed(257)) {
            context.focus(null);
         }
      } else if (this.area.isInside(context) && !context.isFocused() && !Window.isCtrlPressed() && (context.isPressed(45) || context.isPressed(333))) {
         this.setValueAndNotify(-this.value);
         return true;
      }

      return this.editText(() -> this.textbox.keyPressed(context));
   }

   @Override
   public boolean subTextInput(UIContext context) {
      char inputCharacter = context.getInputCharacter();
      if (this.onlyNumbers && this.isFocused() && !this.numberCharacterAllowed(inputCharacter)) {
         context.unfocus();
         return false;
      } else {
         return this.editText(() -> this.textbox.textInput(inputCharacter));
      }
   }

   static {
      FORMAT.setRoundingMode(RoundingMode.HALF_EVEN);
      FORMAT.setGroupingUsed(false);
      FORMAT.setDecimalFormatSymbols(new DecimalFormatSymbols(Locale.ENGLISH));
   }
}
