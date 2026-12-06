package mchorse.bbs_mod.ui.framework.elements.input.drag;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.utils.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UniformScaleDrag extends DragStrategy {
   private final Vector2f center = new Vector2f();
   private final Vector2f direction = new Vector2f();
   private final Vector3f baseScale = new Vector3f();
   private float lever;
   private float offset;
   private float factor = 1.0F;

   public UniformScaleDrag(DragContext ctx) {
      super(ctx, TransformOp.SCALE, Axis.X, null);
   }

   @Override
   public boolean isScaleAll() {
      return true;
   }

   @Override
   public void begin(int mouseX, int mouseY) {
      if (this.ctx.drag() != null && this.ctx.transform() != null) {
         if (!this.hasStart) {
            if (!this.ctx.drag().projectToScreen(this.ctx.drag().gizmoOrigin, this.center)) {
               return;
            }

            this.baseScale.set(this.ctx.cache().scale);
            this.direction.set((float)mouseX - this.center.x, (float)mouseY - this.center.y);
            this.lever = this.direction.length();
            if (this.lever < 8.0F) {
               this.direction.set(1.0F, 0.0F);
               this.lever = 64.0F;
            } else {
               this.direction.div(this.lever);
            }

            this.hasStart = true;
         }

         this.offset = this.factor - this.projection(mouseX, mouseY) / this.lever;
      }
   }

   private float projection(int mouseX, int mouseY) {
      return ((float)mouseX - this.center.x) * this.direction.x + ((float)mouseY - this.center.y) * this.direction.y;
   }

   @Override
   public void update(int mouseX, int mouseY) {
      if (this.hasStart && this.ctx.transform() != null) {
         this.factor = this.offset + this.projection(mouseX, mouseY) / this.lever;
         float value = this.factor;
         if (this.ctx.shouldSnap(TransformOp.SCALE)) {
            value = (float)snap((double)value, BBSSettings.snapScale.get());
         }

         this.ctx.writeScale(this.baseScale.x * value, this.baseScale.y * value, this.baseScale.z * value);
      }
   }

   @Override
   public void applyNumeric(double value) {
      this.numericScale(value, true);
      this.factor = 1.0F;
   }

   @Override
   public String readout() {
      return this.axisDeltaReadout(new Vector3f(this.ctx.transform().scale).sub(this.ctx.cache().scale), true);
   }
}
