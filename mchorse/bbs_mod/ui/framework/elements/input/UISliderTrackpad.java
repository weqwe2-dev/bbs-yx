package mchorse.bbs_mod.ui.framework.elements.input;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISliderTrackpad extends UINumericInput<UISliderTrackpad> {
   private static final float VALUE_ALPHA = 0.75F;
   private static final float DRAG_VALUE_ALPHA = 0.92F;
   private static final float MARKER_ALPHA = 0.55F;
   private static final double SLOW_DRAG = 0.25;
   private static final double PRECISE_DRAG = 0.05;
   private static final double SLOW_STEPS = 5.0;
   private static final double PRECISE_STEPS = 25.0;
   private static final double AUTO_STEPS = 100.0;
   private static final double CLEAN_LIMIT = 1.0E-6;
   private static final int DRAG_THRESHOLD = 3;
   public double snap;
   protected final Area handleArea = new Area();
   protected boolean wasInside;
   protected boolean dragging;
   protected int initialX;
   protected double startValue;
   protected double anchorValue;

   public UISliderTrackpad() {
      this(null);
   }

   public UISliderTrackpad(Consumer<Double> callback) {
      super(callback);
   }

   public UISliderTrackpad snap(double snap) {
      this.snap = snap;
      return this;
   }

   @Override
   public boolean isDragging() {
      return this.dragging;
   }

   protected boolean hasSliderRange() {
      return Double.isFinite(this.min) && Double.isFinite(this.max) && this.max > this.min;
   }

   protected int getHandleWidth() {
      return Math.min(Math.max(this.area.h / 3, 6), 10);
   }

   protected int getHandlePadding() {
      return this.getHandleWidth() / 2;
   }

   protected int getTrackWidth() {
      return Math.max(this.area.w - this.getHandlePadding() * 2, 1);
   }

   protected float getProgress() {
      return !this.hasSliderRange() ? 0.0F : (float)MathUtils.clamp((this.value - this.min) / (this.max - this.min), 0.0, 1.0);
   }

   protected int getHandleCenter() {
      int handleMinX = this.area.x + this.getHandlePadding();
      return handleMinX + Math.round((float)this.getTrackWidth() * this.getProgress());
   }

   protected void updateHandleArea() {
      if (!this.hasSliderRange()) {
         this.handleArea.set(this.area.x, this.area.y, 0, this.area.h);
      } else {
         int handleWidth = this.getHandleWidth();
         int handleCenter = this.getHandleCenter();
         this.handleArea.set(handleCenter - handleWidth / 2, this.area.y, handleWidth, this.area.h);
      }
   }

   protected static double niceStep(double raw) {
      if (raw > 0.0 && Double.isFinite(raw)) {
         double decade = Math.pow(10.0, Math.floor(Math.log10(raw)));
         double mantissa = raw / decade;
         double nice = mantissa <= 1.000001 ? 1.0 : (mantissa <= 2.000001 ? 2.0 : (mantissa <= 5.000001 ? 5.0 : 10.0));
         return nice * decade;
      } else {
         return 0.0;
      }
   }

   protected static double clean(double value) {
      return Double.isFinite(value) && !(Math.abs(value) >= 1.0E9) ? Math.rint(value * 1000000.0) / 1000000.0 : value;
   }

   protected double getBaseStep() {
      if (this.snap > 0.0) {
         return this.snap;
      } else {
         return this.hasSliderRange() ? niceStep((this.max - this.min) / 100.0) : 0.0;
      }
   }

   protected double getStep() {
      double base = this.getBaseStep();
      if (base <= 0.0) {
         return 0.0;
      } else {
         if (Window.isAltPressed()) {
            base /= 25.0;
         } else if (Window.isShiftPressed()) {
            base /= 5.0;
         }

         return this.integer ? Math.max(1.0, Math.rint(base)) : base;
      }
   }

   protected double snapValue(double value) {
      double step = Window.isCtrlPressed() && this.increment > 0.0 ? this.increment : this.getStep();
      if (step <= 0.0) {
         return value;
      } else {
         double snapped = Math.rint(value / step) * step;
         return step >= 1.0E-6 ? clean(snapped) : snapped;
      }
   }

   protected double getValueFromMouse(int mouseX) {
      int left = this.area.x + this.getHandlePadding();
      double factor = MathUtils.clamp((double)(mouseX - left) / (double)this.getTrackWidth(), 0.0, 1.0);
      return this.snapValue(this.min + factor * (this.max - this.min));
   }

   protected double getDraggedValue(int mouseX) {
      int dx = mouseX - this.initialX;
      if (!this.hasSliderRange()) {
         double diff = (double)(Math.abs(dx) - 3) * this.getValueModifier();
         return diff < 0.0 ? this.anchorValue : this.snapValue(this.anchorValue + (dx < 0 ? -diff : diff));
      } else {
         return this.snapValue(this.anchorValue + (double)dx / (double)this.getTrackWidth() * (this.max - this.min) * this.getDragPrecision());
      }
   }

   protected double getDragPrecision() {
      if (Window.isAltPressed()) {
         return 0.05;
      } else {
         return Window.isShiftPressed() ? 0.25 : 1.0;
      }
   }

   protected void applyValue(double value) {
      if (this.value != this.normalize(value)) {
         if (this.delayedInput) {
            this.setValue(value);
         } else {
            this.setValueAndNotify(value);
         }
      }
   }

   protected void updateDragging(int mouseX) {
      this.applyValue(this.getDraggedValue(mouseX));
   }

   protected void beginDragging(UIContext context) {
      this.dragging = true;
      this.initialX = context.mouseX;
      this.startValue = this.value;
      if (this.hasSliderRange() && !this.handleArea.isInside(context)) {
         this.applyValue(this.getValueFromMouse(context.mouseX));
      }

      this.anchorValue = this.value;
      this.emitDragStart();
   }

   protected void stopDragging() {
      this.dragging = false;
      this.wasInside = false;
   }

   protected void cancelDragging() {
      this.setValueAndNotify(this.startValue);
      this.stopDragging();
   }

   @Override
   public void resize() {
      super.resize();
      this.updateHandleArea();
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.allowCanceling && context.mouseButton == 1 && this.dragging) {
         this.cancelDragging();
         return true;
      } else if (context.mouseButton == 2 && this.area.isInside(context)) {
         context.focus(this);
         this.selectAll(context);
         return true;
      } else {
         this.wasInside = this.area.isInside(context);
         this.updateHandleArea();
         if (context.mouseButton == 0) {
            if (this.textbox.isFocused()) {
               this.textbox.mouseClicked(context.mouseX, context.mouseY, context.mouseButton);
               if (!this.textbox.isFocused()) {
                  context.focus(null);
               }
            }

            if (this.wasInside && !this.textbox.isFocused()) {
               this.beginDragging(context);
            }
         }

         return context.mouseButton == 0 && this.wasInside;
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (context.mouseButton == 1 && this.dragging) {
         this.cancelDragging();
         return true;
      } else {
         this.textbox.mouseReleased(context.mouseX, context.mouseY, context.mouseButton);
         if (this.delayedInput && this.dragging) {
            this.setValueAndNotify(this.value);
         }

         if (this.dragging) {
            this.emitDragEnd();
         }

         this.stopDragging();
         return super.subMouseReleased(context);
      }
   }

   @Override
   protected boolean subMouseScrolled(UIContext context) {
      if (this.dragging) {
         updateAmplifier(context);
         return true;
      } else if (this.area.isInside(context) && context.hasNotScrolledForMore(500L) && BBSSettings.enableTrackpadScrolling.get()) {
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
   public boolean subKeyPressed(UIContext context) {
      if (this.dragging && context.isPressed(256)) {
         this.cancelDragging();
         return true;
      } else {
         return super.subKeyPressed(context);
      }
   }

   @Override
   public void render(UIContext context) {
      if (this.dragging) {
         if (this.isFocused()) {
            context.unfocus();
         }

         this.updateDragging(context.mouseX);
      }

      this.updateHandleArea();
      if (this.textbox.isFocused()) {
         this.textbox.render(context);
         context.batcher
            .box((float)this.area.x, (float)(this.area.ey() - 1), (float)this.area.ex(), (float)this.area.ey(), Colors.opaque(BBSSettings.primaryColor.get()));
      } else {
         int primary = BBSSettings.primaryColor.get();
         int fillX = MathUtils.clamp(this.getHandleCenter(), this.area.x, this.area.ex());
         int fillColor = Colors.setA(primary, this.dragging ? 0.92F : 0.75F);
         this.area.render(context.batcher, BBSSettings.inputSurface());
         if (this.hasSliderRange()) {
            context.batcher.box((float)this.area.x, (float)this.area.y, (float)fillX, (float)this.area.ey(), fillColor);
            context.batcher.box((float)(fillX - 1), (float)this.area.y, (float)(fillX + 1), (float)this.area.ey(), Colors.setA(primary, 0.55F));
            context.batcher.box((float)this.handleArea.x, (float)this.handleArea.y, (float)this.handleArea.ex(), (float)this.handleArea.ey(), -1);
         }

         FontRenderer font = context.batcher.getFont();
         String label = this.forcedLabel == null ? format(this.value) : this.forcedLabel.get();
         int base = this.textbox.getColor();
         int textColor = this.dragging ? Colors.opaque(base) : Colors.setA(base, 0.75F);
         int lx = this.area.ex() - 6 - font.getWidth(label);
         int ly = this.area.my() - font.getHeight() / 2;
         context.batcher.text(label, (float)lx, (float)ly, textColor);
      }

      this.renderLockedArea(context);
      super.render(context);
   }
}
