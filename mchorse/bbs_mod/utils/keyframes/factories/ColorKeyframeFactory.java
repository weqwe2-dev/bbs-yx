package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.IntType;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.interps.IInterp;

public class ColorKeyframeFactory implements IKeyframeFactory<Color> {
   private Color i = new Color();

   public Color fromData(BaseType data) {
      return !data.isNumeric() ? new Color() : Color.rgba(data.asNumeric().intValue());
   }

   public BaseType toData(Color value) {
      return new IntType(value.getARGBColor());
   }

   public Color createEmpty() {
      return new Color().set(-1);
   }

   public Color copy(Color value) {
      return value.copy();
   }

   public Color interpolate(Color preA, Color a, Color b, Color postB, IInterp interpolation, float x) {
      this.i.r = MathUtils.clamp(
         (float)interpolation.interpolate(IInterp.context.set((double)preA.r, (double)a.r, (double)b.r, (double)postB.r, (double)x)), 0.0F, 1.0F
      );
      this.i.g = MathUtils.clamp(
         (float)interpolation.interpolate(IInterp.context.set((double)preA.g, (double)a.g, (double)b.g, (double)postB.g, (double)x)), 0.0F, 1.0F
      );
      this.i.b = MathUtils.clamp(
         (float)interpolation.interpolate(IInterp.context.set((double)preA.b, (double)a.b, (double)b.b, (double)postB.b, (double)x)), 0.0F, 1.0F
      );
      this.i.a = MathUtils.clamp(
         (float)interpolation.interpolate(IInterp.context.set((double)preA.a, (double)a.a, (double)b.a, (double)postB.a, (double)x)), 0.0F, 1.0F
      );
      return this.i;
   }
}
