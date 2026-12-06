package mchorse.bbs_mod.ui.framework.elements.input;

import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISimpleTransform extends UITransform {
   private ValueTransform value;
   private Transform transform;
   private Runnable onChange;

   public UISimpleTransform(Runnable onChange) {
      this.onChange = onChange;
   }

   public void setValue(ValueTransform value) {
      this.value = value;
      this.setTransform(value == null ? null : value.get());
   }

   public void setTransform(Transform transform) {
      this.transform = transform;
      if (transform == null) {
         this.fillT(0.0, 0.0, 0.0);
         this.fillS(1.0, 1.0, 1.0);
         this.fillR(0.0, 0.0, 0.0);
      } else {
         this.fillT((double)transform.translate.x, (double)transform.translate.y, (double)transform.translate.z);
         this.fillS((double)transform.scale.x, (double)transform.scale.y, (double)transform.scale.z);
         this.fillR((double)MathUtils.toDeg(transform.rotate.x), (double)MathUtils.toDeg(transform.rotate.y), (double)MathUtils.toDeg(transform.rotate.z));
      }
   }

   private void changed() {
      if (this.onChange != null) {
         this.onChange.run();
      }
   }

   private void edit(Runnable mutation) {
      if (this.value != null) {
         BaseValue.edit(this.value, v -> mutation.run());
      } else {
         mutation.run();
      }

      this.changed();
   }

   @Override
   public void setT(Axis axis, double x, double y, double z) {
      if (this.transform != null) {
         this.edit(() -> this.transform.translate.set((float)x, (float)y, (float)z));
      }
   }

   @Override
   public void setS(Axis axis, double x, double y, double z) {
      if (this.transform != null) {
         this.edit(() -> this.transform.scale.set((float)x, (float)y, (float)z));
      }
   }

   @Override
   public void setR(Axis axis, double x, double y, double z) {
      if (this.transform != null) {
         this.edit(() -> this.transform.rotate.set(MathUtils.toRad((float)x), MathUtils.toRad((float)y), MathUtils.toRad((float)z)));
      }
   }
}
