package mchorse.bbs_mod.utils.keyframes.factories;

import java.util.HashSet;
import java.util.Set;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.obj.shapes.ShapeKeys;
import mchorse.bbs_mod.utils.interps.IInterp;

public class ShapeKeysKeyframeFactory implements IKeyframeFactory<ShapeKeys> {
   private static Set<String> keys = new HashSet<>();
   private ShapeKeys i = new ShapeKeys();

   public ShapeKeys fromData(BaseType data) {
      ShapeKeys keys = new ShapeKeys();
      keys.fromData(data.asMap());
      return keys;
   }

   public BaseType toData(ShapeKeys value) {
      return value.toData();
   }

   public ShapeKeys createEmpty() {
      return new ShapeKeys();
   }

   public ShapeKeys copy(ShapeKeys value) {
      return value.copy();
   }

   public ShapeKeys interpolate(ShapeKeys preA, ShapeKeys a, ShapeKeys b, ShapeKeys postB, IInterp interpolation, float x) {
      this.i.shapeKeys.clear();
      keys.clear();
      if (preA != a && preA != null) {
         keys.addAll(preA.shapeKeys.keySet());
      }

      if (a != null) {
         keys.addAll(a.shapeKeys.keySet());
      }

      if (b != null) {
         keys.addAll(b.shapeKeys.keySet());
      }

      if (postB != b && postB != null) {
         keys.addAll(postB.shapeKeys.keySet());
      }

      for (String key : keys) {
         Float fpreA = preA.shapeKeys.get(key);
         Float fa = a.shapeKeys.get(key);
         Float fb = b.shapeKeys.get(key);
         Float fpostB = postB.shapeKeys.get(key);
         this.i
            .shapeKeys
            .put(
               key,
               (float)interpolation.interpolate(
                  IInterp.context
                     .set(
                        fpreA == null ? 0.0 : (double)fpreA.floatValue(),
                        fa == null ? 0.0 : (double)fa.floatValue(),
                        fb == null ? 0.0 : (double)fb.floatValue(),
                        fpostB == null ? 0.0 : (double)fpostB.floatValue(),
                        (double)x
                     )
               )
            );
      }

      return this.i;
   }
}
