package mchorse.bbs_mod.ui.framework.elements.input;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.numeric.ValueDouble;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Timer;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class UITrackpad extends UINumericInput<UITrackpad> {
   private boolean wasInside;
   private boolean dragging;
   private int shiftX;
   private int initialX;
   private int initialY;
   private double lastValue;
   private Timer changed = new Timer(30L);
   private Area plusOne = new Area();
   private Area minusOne = new Area();

   public UITrackpad() {
      this(null);
   }

   public UITrackpad(Consumer<Double> callback) {
      super(callback);
   }

   public UITrackpad max(double max) {
      return (UITrackpad)super.max(max);
   }

   public UITrackpad limit(double min) {
      return (UITrackpad)super.limit(min);
   }

   public UITrackpad limit(double min, double max) {
      return (UITrackpad)super.limit(min, max);
   }

   public UITrackpad limit(ValueInt value) {
      return (UITrackpad)super.limit(value);
   }

   public UITrackpad limit(ValueFloat value) {
      return (UITrackpad)super.limit(value);
   }

   public UITrackpad limit(ValueDouble value) {
      return (UITrackpad)super.limit(value);
   }

   public UITrackpad limit(double min, double max, boolean integer) {
      return (UITrackpad)super.limit(min, max, integer);
   }

   public UITrackpad integer() {
      return (UITrackpad)super.integer();
   }

   public UITrackpad increment(double increment) {
      return (UITrackpad)super.increment(increment);
   }

   public UITrackpad values(double normal) {
      return (UITrackpad)super.values(normal);
   }

   public UITrackpad values(double normal, double weak, double strong) {
      return (UITrackpad)super.values(normal, weak, strong);
   }

   public UITrackpad delayedInput() {
      return (UITrackpad)super.delayedInput();
   }

   public UITrackpad onlyNumbers() {
      return (UITrackpad)super.onlyNumbers();
   }

   public UITrackpad relative(boolean relative) {
      return (UITrackpad)super.relative(relative);
   }

   public UITrackpad forcedLabel(IKey label) {
      return (UITrackpad)super.forcedLabel(label);
   }

   public UITrackpad disableCanceling() {
      return (UITrackpad)super.disableCanceling();
   }

   public UITrackpad degrees() {
      return (UITrackpad)super.degrees();
   }

   public UITrackpad block() {
      return (UITrackpad)super.block();
   }

   public UITrackpad factor() {
      return (UITrackpad)super.factor();
   }

   public UITrackpad metric() {
      return (UITrackpad)super.metric();
   }

   @Override
   public boolean isDragging() {
      return this.dragging;
   }

   @Override
   public void resize() {
      super.resize();
      int w = this.area.w < 60 ? 12 : 20;
      this.plusOne.copy(this.area);
      this.minusOne.copy(this.area);
      this.plusOne.w = this.minusOne.w = w;
      this.plusOne.x = this.area.ex() - w;
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.allowCanceling && context.mouseButton == 1 && this.isDragging()) {
         this.setValueAndNotify(this.lastValue);
         this.wasInside = false;
         this.dragging = false;
         this.shiftX = 0;
         return true;
      } else if (context.mouseButton == 2 && this.area.isInside(context)) {
         this.setValueFromGesture(-this.value);
         return true;
      } else {
         this.wasInside = this.area.isInside(context);
         if (context.mouseButton == 0) {
            if (this.textbox.isFocused()) {
               this.textbox.mouseClicked(context.mouseX, context.mouseY, context.mouseButton);
               if (!this.textbox.isFocused()) {
                  context.focus(null);
               }
            }

            if (this.wasInside && !this.textbox.isFocused()) {
               if (Window.isCtrlPressed()) {
                  this.setValueAndNotify((double)Math.round(this.value));
                  this.wasInside = false;
                  return true;
               }

               this.dragging = true;
               this.initialX = context.mouseX;
               this.initialY = context.mouseY;
               this.lastValue = this.value;
               this.emitDragStart();
            }
         }

         return context.mouseButton == 0 && this.wasInside;
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (context.mouseButton == 1 && this.isDragging()) {
         this.setValueAndNotify(this.lastValue);
         this.wasInside = false;
         this.dragging = false;
         this.shiftX = 0;
         return true;
      } else {
         this.textbox.mouseReleased(context.mouseX, context.mouseY, context.mouseButton);
         if (context.mouseButton == 0 && !this.isDraggingTime() && !this.textbox.isFocused() && this.wasInside) {
            if (this.plusOne.isInside(context)) {
               this.setValueAndNotify(this.value + this.increment);
            } else if (this.minusOne.isInside(context)) {
               this.setValueAndNotify(this.value - this.increment);
            } else {
               context.focus(this);
            }
         }

         if (this.delayedInput && this.isDraggingTime()) {
            this.setValueAndNotify(this.value);
         }

         if (this.dragging) {
            this.emitDragEnd();
         }

         this.wasInside = false;
         this.dragging = false;
         this.shiftX = 0;
         return super.subMouseReleased(context);
      }
   }

   @Override
   protected boolean subMouseScrolled(UIContext context) {
      Area area = new Area();
      int w = this.area.w / 2;
      area.copy(this.area);
      area.x = area.mx() - w / 2;
      area.w = w;
      if (this.dragging) {
         updateAmplifier(context);
         return true;
      } else if (area.isInside(context) && context.hasNotScrolledForMore(500L) && BBSSettings.enableTrackpadScrolling.get()) {
         if (context.mouseWheel > 0.0) {
            this.setValueFromGesture(this.value + this.getValueModifier());
         } else {
            this.setValueFromGesture(this.value - this.getValueModifier());
         }

         return true;
      } else {
         return super.subMouseScrolled(context);
      }
   }

   @Override
   public void render(UIContext context) {
      int x = this.area.x;
      int y = this.area.y;
      int w = this.area.w;
      int h = this.area.h;
      int padding = 0;
      boolean dragging = this.isDraggingTime();
      boolean plus = !dragging && this.plusOne.isInside(context);
      boolean minus = !dragging && this.minusOne.isInside(context);
      if (this.isEnabled() && (this.textbox.isFocused() || !dragging && this.area.isInside(context))) {
         context.requestCursor(221186);
      }

      if (this.textbox.isFocused()) {
         this.textbox.render(context);
         context.batcher
            .box((float)this.area.x, (float)(this.area.ey() - 1), (float)this.area.ex(), (float)this.area.ey(), Colors.opaque(BBSSettings.primaryColor.get()));
      } else {
         this.area.render(context.batcher, BBSSettings.inputSurface());
         if (dragging) {
            int color = BBSSettings.primaryColor.get();
            int fx = MathUtils.clamp(context.mouseX, this.area.x + padding, this.area.ex() - padding);
            context.batcher
               .box(
                  (float)Math.min(fx, this.initialX),
                  (float)(this.area.y + padding),
                  (float)Math.max(fx, this.initialX),
                  (float)(this.area.ey() - padding),
                  0xFF000000 | color
               );
         }

         FontRenderer font = context.batcher.getFont();
         String label = this.forcedLabel == null ? format(this.value) : this.forcedLabel.get();
         int lx = this.area.mx(font.getWidth(label));
         int ly = this.area.my() - font.getHeight() / 2;
         context.batcher.text(label, (float)lx, (float)ly, this.textbox.getColor());
         if (BBSSettings.enableTrackpadIncrements.get() || this.area.isInside(context)) {
            this.plusOne.render(context.batcher, plus ? 587202559 : 184549375, padding);
            this.minusOne.render(context.batcher, minus ? 587202559 : 184549375, padding);
            context.batcher
               .icon(Icons.MOVE_LEFT, minus ? -1 : Colors.setA(-1, 0.5F), (float)(x + (this.plusOne.w - Icons.MOVE_LEFT.w) / 2), (float)(y + (h - 16) / 2));
            context.batcher
               .icon(
                  Icons.MOVE_RIGHT,
                  plus ? -1 : Colors.setA(-1, 0.5F),
                  (float)(x + w - this.minusOne.w + (this.minusOne.w - Icons.MOVE_RIGHT.w) / 2),
                  (float)(y + (h - 16) / 2)
               );
         }
      }

      if (dragging) {
         class_310 mc = class_310.method_1551();
         int ww = mc.method_22683().method_4480();
         double factor = Math.ceil((double)ww / (double)context.menu.width);
         int mouseX = context.globalX(context.mouseX);
         if (this.changed.isTime()) {
            int border = 5;
            int borderPadding = 6;
            boolean stop = false;
            if (mouseX <= 5) {
               Window.moveCursor(ww - (int)(factor * 6.0), (int)mc.field_1729.method_1604());
               this.shiftX = this.shiftX - (context.menu.width - 12);
               this.changed.mark();
               stop = true;
            } else if (mouseX >= context.menu.width - 5) {
               Window.moveCursor((int)(factor * 6.0), (int)mc.field_1729.method_1604());
               this.shiftX = this.shiftX + (context.menu.width - 12);
               this.changed.mark();
               stop = true;
            }

            if (!stop) {
               if (this.isFocused()) {
                  context.unfocus();
               }

               int dx = this.shiftX + context.mouseX - this.initialX;
               if (dx != 0) {
                  double value = this.getValueModifier();
                  double diff = (double)(Math.abs(dx) - 3) * value;
                  double newValue = this.lastValue + (dx < 0 ? -diff : diff);
                  newValue = diff < 0.0 ? this.lastValue : newValue;
                  if (this.value != this.normalize(newValue)) {
                     if (this.delayedInput) {
                        this.setValue(newValue);
                     } else {
                        this.setValueAndNotify(newValue);
                     }
                  }
               }
            }
         }

         context.batcher.outlineCenter((float)this.initialX, (float)this.initialY, 4.0F, -1);
      }

      this.renderLockedArea(context);
      super.render(context);
   }
}
