package mchorse.bbs_mod.cubic.ik;

import mchorse.bbs_mod.cubic.chains.ChainControl;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;

public class IKControl extends ChainControl<IKControl> {
   public static final float DEFAULT_WEIGHT = 1.0F;
   public static final float DEFAULT_SOFTNESS = 0.05F;
   public static final float DEFAULT_POLE_ANGLE = 0.0F;
   public static final IKControl DEFAULT = new IKControl();
   public float weight = 1.0F;
   public float softness = 0.05F;
   public float poleAngle = 0.0F;
   public boolean enabled = true;
   public boolean pole = true;

   @Override
   public void identity() {
      this.weight = 1.0F;
      this.softness = 0.05F;
      this.poleAngle = 0.0F;
      this.enabled = true;
      this.pole = true;
   }

   public void lerp(IKControl preA, IKControl a, IKControl b, IKControl postB, IInterp interp, float x) {
      this.weight = (float)interp.interpolate(IInterp.context.set((double)preA.weight, (double)a.weight, (double)b.weight, (double)postB.weight, (double)x));
      this.softness = (float)interp.interpolate(
         IInterp.context.set((double)preA.softness, (double)a.softness, (double)b.softness, (double)postB.softness, (double)x)
      );
      this.poleAngle = (float)interp.interpolate(
         IInterp.context.set((double)preA.poleAngle, (double)a.poleAngle, (double)b.poleAngle, (double)postB.poleAngle, (double)x)
      );
      this.enabled = a.enabled;
      this.pole = a.pole;
   }

   public void autoLerp(IKControl preA, IKControl a, IKControl b, IKControl postB, float pt, float at, float bt, float qt, boolean clamped, float x) {
      this.weight = (float)AutoBezier.get((double)preA.weight, (double)a.weight, (double)b.weight, (double)postB.weight, pt, at, bt, qt, clamped, x);
      this.softness = (float)AutoBezier.get((double)preA.softness, (double)a.softness, (double)b.softness, (double)postB.softness, pt, at, bt, qt, clamped, x);
      this.poleAngle = (float)AutoBezier.get(
         (double)preA.poleAngle, (double)a.poleAngle, (double)b.poleAngle, (double)postB.poleAngle, pt, at, bt, qt, clamped, x
      );
      this.enabled = a.enabled;
      this.pole = a.pole;
   }

   public IKControl copy() {
      IKControl control = new IKControl();
      control.copy(this);
      return control;
   }

   public void copy(IKControl other) {
      this.weight = other.weight;
      this.softness = other.softness;
      this.poleAngle = other.poleAngle;
      this.enabled = other.enabled;
      this.pole = other.pole;
   }

   @Override
   public boolean isDefault() {
      return this.weight == DEFAULT.weight
         && this.softness == DEFAULT.softness
         && this.poleAngle == DEFAULT.poleAngle
         && this.enabled == DEFAULT.enabled
         && this.pole == DEFAULT.pole;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof IKControl control)
            ? false
            : this.weight == control.weight
               && this.softness == control.softness
               && this.poleAngle == control.poleAngle
               && this.enabled == control.enabled
               && this.pole == control.pole;
      }
   }

   @Override
   public void toData(MapType data) {
      data.putDouble("weight", (double)this.weight);
      data.putDouble("softness", (double)this.softness);
      data.putDouble("pole_angle", (double)this.poleAngle);
      data.putBool("enabled", this.enabled);
      data.putBool("pole", this.pole);
   }

   public void fromData(MapType data) {
      this.weight = (float)data.getDouble("weight", (double)DEFAULT.weight);
      this.softness = (float)data.getDouble("softness", (double)DEFAULT.softness);
      this.poleAngle = (float)data.getDouble("pole_angle", (double)DEFAULT.poleAngle);
      this.enabled = data.getBool("enabled", DEFAULT.enabled);
      this.pole = data.getBool("pole", DEFAULT.pole);
   }
}
