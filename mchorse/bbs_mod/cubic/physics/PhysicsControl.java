package mchorse.bbs_mod.cubic.physics;

import mchorse.bbs_mod.cubic.chains.ChainControl;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;

public class PhysicsControl extends ChainControl<PhysicsControl> {
   public static final float DEFAULT_WEIGHT = 1.0F;
   public static final float DEFAULT_GRAVITY = 1.0F;
   public static final float DEFAULT_DAMPING = 0.15F;
   public static final float DEFAULT_STIFFNESS = 0.0F;
   public static final PhysicsControl DEFAULT = new PhysicsControl();
   public float weight = 1.0F;
   public float gravity = 1.0F;
   public float damping = 0.15F;
   public float stiffness = 0.0F;
   public boolean enabled = true;

   @Override
   public void identity() {
      this.weight = 1.0F;
      this.gravity = 1.0F;
      this.damping = 0.15F;
      this.stiffness = 0.0F;
      this.enabled = true;
   }

   public void lerp(PhysicsControl preA, PhysicsControl a, PhysicsControl b, PhysicsControl postB, IInterp interp, float x) {
      this.weight = (float)interp.interpolate(IInterp.context.set((double)preA.weight, (double)a.weight, (double)b.weight, (double)postB.weight, (double)x));
      this.gravity = (float)interp.interpolate(
         IInterp.context.set((double)preA.gravity, (double)a.gravity, (double)b.gravity, (double)postB.gravity, (double)x)
      );
      this.damping = (float)interp.interpolate(
         IInterp.context.set((double)preA.damping, (double)a.damping, (double)b.damping, (double)postB.damping, (double)x)
      );
      this.stiffness = (float)interp.interpolate(
         IInterp.context.set((double)preA.stiffness, (double)a.stiffness, (double)b.stiffness, (double)postB.stiffness, (double)x)
      );
      this.enabled = a.enabled;
   }

   public void autoLerp(
      PhysicsControl preA, PhysicsControl a, PhysicsControl b, PhysicsControl postB, float pt, float at, float bt, float qt, boolean clamped, float x
   ) {
      this.weight = (float)AutoBezier.get((double)preA.weight, (double)a.weight, (double)b.weight, (double)postB.weight, pt, at, bt, qt, clamped, x);
      this.gravity = (float)AutoBezier.get((double)preA.gravity, (double)a.gravity, (double)b.gravity, (double)postB.gravity, pt, at, bt, qt, clamped, x);
      this.damping = (float)AutoBezier.get((double)preA.damping, (double)a.damping, (double)b.damping, (double)postB.damping, pt, at, bt, qt, clamped, x);
      this.stiffness = (float)AutoBezier.get(
         (double)preA.stiffness, (double)a.stiffness, (double)b.stiffness, (double)postB.stiffness, pt, at, bt, qt, clamped, x
      );
      this.enabled = a.enabled;
   }

   public PhysicsControl copy() {
      PhysicsControl control = new PhysicsControl();
      control.copy(this);
      return control;
   }

   public void copy(PhysicsControl other) {
      this.weight = other.weight;
      this.gravity = other.gravity;
      this.damping = other.damping;
      this.stiffness = other.stiffness;
      this.enabled = other.enabled;
   }

   @Override
   public boolean isDefault() {
      return this.weight == DEFAULT.weight
         && this.gravity == DEFAULT.gravity
         && this.damping == DEFAULT.damping
         && this.stiffness == DEFAULT.stiffness
         && this.enabled == DEFAULT.enabled;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof PhysicsControl control)
            ? false
            : this.weight == control.weight
               && this.gravity == control.gravity
               && this.damping == control.damping
               && this.stiffness == control.stiffness
               && this.enabled == control.enabled;
      }
   }

   @Override
   public void toData(MapType data) {
      data.putDouble("weight", (double)this.weight);
      data.putDouble("gravity", (double)this.gravity);
      data.putDouble("damping", (double)this.damping);
      data.putDouble("stiffness", (double)this.stiffness);
      data.putBool("enabled", this.enabled);
   }

   public void fromData(MapType data) {
      this.weight = (float)data.getDouble("weight", (double)DEFAULT.weight);
      this.gravity = (float)data.getDouble("gravity", (double)DEFAULT.gravity);
      this.damping = (float)data.getDouble("damping", (double)DEFAULT.damping);
      this.stiffness = (float)data.getDouble("stiffness", (double)DEFAULT.stiffness);
      this.enabled = data.getBool("enabled", DEFAULT.enabled);
   }
}
