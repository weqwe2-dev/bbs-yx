package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.utils.interps.IInterp;
import org.joml.Vector4f;

public class Vector4fKeyframeFactory implements IKeyframeFactory<Vector4f> {
   private Vector4f i = new Vector4f();

   public int contentHash(Vector4f value) {
      return value.hashCode();
   }

   public Vector4f fromData(BaseType data) {
      return data.isList() ? DataStorageUtils.vector4fFromData(data.asList()) : new Vector4f();
   }

   public BaseType toData(Vector4f value) {
      return DataStorageUtils.vector4fToData(value);
   }

   public Vector4f createEmpty() {
      return new Vector4f();
   }

   public Vector4f copy(Vector4f value) {
      return new Vector4f(value);
   }

   public Vector4f interpolate(Vector4f preA, Vector4f a, Vector4f b, Vector4f postB, IInterp interpolation, float x) {
      this.i.x = (float)interpolation.interpolate(IInterp.context.set((double)preA.x, (double)a.x, (double)b.x, (double)postB.x, (double)x));
      this.i.y = (float)interpolation.interpolate(IInterp.context.set((double)preA.y, (double)a.y, (double)b.y, (double)postB.y, (double)x));
      this.i.z = (float)interpolation.interpolate(IInterp.context.set((double)preA.z, (double)a.z, (double)b.z, (double)postB.z, (double)x));
      this.i.w = (float)interpolation.interpolate(IInterp.context.set((double)preA.w, (double)a.w, (double)b.w, (double)postB.w, (double)x));
      return this.i;
   }
}
