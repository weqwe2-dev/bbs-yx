package mchorse.bbs_mod.items;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolation;

public class GunZoom {
   public float targetFOV;
   public Interpolation interp;
   public int duration;
   public float factor;
   public boolean lastPressed;

   public GunZoom(float targetFOV, Interpolation interp, int duration) {
      this.targetFOV = targetFOV;
      this.interp = interp;
      this.duration = duration;
      this.factor = (float)(duration + 1);
   }

   public float getFOV(float initialFOV) {
      return (float)this.interp
         .interpolate(IInterp.context.set((double)this.targetFOV, (double)initialFOV, (double)MathUtils.clamp(this.factor / (float)this.duration, 0.0F, 1.0F)));
   }

   public void update(boolean pressed, float delta) {
      this.lastPressed = pressed;
      this.factor += pressed ? -delta : delta;
      this.factor = MathUtils.clamp(this.factor, 0.0F, (float)(this.duration + 1));
   }

   public boolean canBeRemoved() {
      return this.factor >= (float)(this.duration + 1);
   }
}
