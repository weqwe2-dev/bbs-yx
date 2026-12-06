package mchorse.bbs_mod.cubic.physics;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;

public class WindControl implements IMapSerializable {
   public static final float DEFAULT_STRENGTH = 0.0F;
   public static final float DEFAULT_X = 1.0F;
   public static final float DEFAULT_Y = 0.0F;
   public static final float DEFAULT_Z = 0.0F;
   public static final float DEFAULT_TURBULENCE = 0.5F;
   public static final float DEFAULT_TURBULENCE_SPEED = 1.0F;
   public static final float DEFAULT_TURBULENCE_SCALE = 1.0F;
   public static final boolean DEFAULT_LOCAL = false;
   public static final WindControl DEFAULT = new WindControl();
   public float strength = 0.0F;
   public float x = 1.0F;
   public float y = 0.0F;
   public float z = 0.0F;
   public float turbulence = 0.5F;
   public float turbulenceSpeed = 1.0F;
   public float turbulenceScale = 1.0F;
   public boolean local = false;

   public void identity() {
      this.strength = 0.0F;
      this.x = 1.0F;
      this.y = 0.0F;
      this.z = 0.0F;
      this.turbulence = 0.5F;
      this.turbulenceSpeed = 1.0F;
      this.turbulenceScale = 1.0F;
      this.local = false;
   }

   public void lerp(WindControl preA, WindControl a, WindControl b, WindControl postB, IInterp interp, float frac) {
      this.strength = (float)interp.interpolate(
         IInterp.context.set((double)preA.strength, (double)a.strength, (double)b.strength, (double)postB.strength, (double)frac)
      );
      this.x = (float)interp.interpolate(IInterp.context.set((double)preA.x, (double)a.x, (double)b.x, (double)postB.x, (double)frac));
      this.y = (float)interp.interpolate(IInterp.context.set((double)preA.y, (double)a.y, (double)b.y, (double)postB.y, (double)frac));
      this.z = (float)interp.interpolate(IInterp.context.set((double)preA.z, (double)a.z, (double)b.z, (double)postB.z, (double)frac));
      this.turbulence = (float)interp.interpolate(
         IInterp.context.set((double)preA.turbulence, (double)a.turbulence, (double)b.turbulence, (double)postB.turbulence, (double)frac)
      );
      this.turbulenceSpeed = (float)interp.interpolate(
         IInterp.context.set((double)preA.turbulenceSpeed, (double)a.turbulenceSpeed, (double)b.turbulenceSpeed, (double)postB.turbulenceSpeed, (double)frac)
      );
      this.turbulenceScale = (float)interp.interpolate(
         IInterp.context.set((double)preA.turbulenceScale, (double)a.turbulenceScale, (double)b.turbulenceScale, (double)postB.turbulenceScale, (double)frac)
      );
      this.local = a.local;
   }

   public void autoLerp(WindControl preA, WindControl a, WindControl b, WindControl postB, float pt, float at, float bt, float qt, boolean clamped, float frac) {
      this.strength = (float)AutoBezier.get(
         (double)preA.strength, (double)a.strength, (double)b.strength, (double)postB.strength, pt, at, bt, qt, clamped, frac
      );
      this.x = (float)AutoBezier.get((double)preA.x, (double)a.x, (double)b.x, (double)postB.x, pt, at, bt, qt, clamped, frac);
      this.y = (float)AutoBezier.get((double)preA.y, (double)a.y, (double)b.y, (double)postB.y, pt, at, bt, qt, clamped, frac);
      this.z = (float)AutoBezier.get((double)preA.z, (double)a.z, (double)b.z, (double)postB.z, pt, at, bt, qt, clamped, frac);
      this.turbulence = (float)AutoBezier.get(
         (double)preA.turbulence, (double)a.turbulence, (double)b.turbulence, (double)postB.turbulence, pt, at, bt, qt, clamped, frac
      );
      this.turbulenceSpeed = (float)AutoBezier.get(
         (double)preA.turbulenceSpeed, (double)a.turbulenceSpeed, (double)b.turbulenceSpeed, (double)postB.turbulenceSpeed, pt, at, bt, qt, clamped, frac
      );
      this.turbulenceScale = (float)AutoBezier.get(
         (double)preA.turbulenceScale, (double)a.turbulenceScale, (double)b.turbulenceScale, (double)postB.turbulenceScale, pt, at, bt, qt, clamped, frac
      );
      this.local = a.local;
   }

   public WindControl copy() {
      WindControl control = new WindControl();
      control.copy(this);
      return control;
   }

   public void copy(WindControl other) {
      this.strength = other.strength;
      this.x = other.x;
      this.y = other.y;
      this.z = other.z;
      this.turbulence = other.turbulence;
      this.turbulenceSpeed = other.turbulenceSpeed;
      this.turbulenceScale = other.turbulenceScale;
      this.local = other.local;
   }

   public boolean isDefault() {
      return this.equals(DEFAULT);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof WindControl control)
            ? false
            : this.strength == control.strength
               && this.x == control.x
               && this.y == control.y
               && this.z == control.z
               && this.turbulence == control.turbulence
               && this.turbulenceSpeed == control.turbulenceSpeed
               && this.turbulenceScale == control.turbulenceScale
               && this.local == control.local;
      }
   }

   @Override
   public void toData(MapType data) {
      data.putDouble("strength", (double)this.strength);
      data.putDouble("x", (double)this.x);
      data.putDouble("y", (double)this.y);
      data.putDouble("z", (double)this.z);
      data.putDouble("turbulence", (double)this.turbulence);
      data.putDouble("turbulence_speed", (double)this.turbulenceSpeed);
      data.putDouble("turbulence_scale", (double)this.turbulenceScale);
      data.putBool("local", this.local);
   }

   public void fromData(MapType data) {
      this.strength = (float)data.getDouble("strength", (double)DEFAULT.strength);
      this.x = (float)data.getDouble("x", (double)DEFAULT.x);
      this.y = (float)data.getDouble("y", (double)DEFAULT.y);
      this.z = (float)data.getDouble("z", (double)DEFAULT.z);
      this.turbulence = (float)data.getDouble("turbulence", (double)DEFAULT.turbulence);
      this.turbulenceSpeed = (float)data.getDouble("turbulence_speed", (double)DEFAULT.turbulenceSpeed);
      this.turbulenceScale = (float)data.getDouble("turbulence_scale", (double)DEFAULT.turbulenceScale);
      this.local = data.getBool("local", DEFAULT.local);
   }
}
