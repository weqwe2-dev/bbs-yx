package mchorse.bbs_mod.utils.pose;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.OverlayBlend;
import mchorse.bbs_mod.utils.interps.AutoBezier;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Lerps;

public class PoseTransform extends Transform {
   private static PoseTransform DEFAULT = new PoseTransform();
   public float fix;
   public boolean visible = true;
   public final Color color = new Color().set(-1);
   public final Color overlay = new Color(1.0F, 1.0F, 1.0F, 0.0F);
   public float lighting;

   @Override
   public void identity() {
      super.identity();
      this.fix = 0.0F;
      this.visible = true;
      this.color.set(-1);
      this.overlay.set(1.0F, 1.0F, 1.0F, 0.0F);
      this.lighting = 0.0F;
   }

   @Override
   public void lerp(Transform transform, float a) {
      if (transform instanceof PoseTransform pose) {
         if (a >= 1.0F) {
            this.visible = pose.visible;
         }

         this.fix = Lerps.lerp(this.fix, pose.fix, a);
         this.color.r = Lerps.lerp(this.color.r, pose.color.r, a);
         this.color.g = Lerps.lerp(this.color.g, pose.color.g, a);
         this.color.b = Lerps.lerp(this.color.b, pose.color.b, a);
         this.color.a = Lerps.lerp(this.color.a, pose.color.a, a);
         this.overlay.r = Lerps.lerp(this.overlay.r, pose.overlay.r, a);
         this.overlay.g = Lerps.lerp(this.overlay.g, pose.overlay.g, a);
         this.overlay.b = Lerps.lerp(this.overlay.b, pose.overlay.b, a);
         this.overlay.a = Lerps.lerp(this.overlay.a, pose.overlay.a, a);
         this.lighting = Lerps.lerp(this.lighting, pose.lighting, a);
      }

      super.lerp(transform, a);
   }

   @Override
   public void lerp(Transform preA, Transform a, Transform b, Transform postB, IInterp interp, float x) {
      super.lerp(preA, a, b, postB, interp, x);
      if (preA instanceof PoseTransform preA1) {
         PoseTransform a1 = (PoseTransform)a;
         PoseTransform b1 = (PoseTransform)b;
         PoseTransform postB1 = (PoseTransform)postB;
         this.visible = x < 1.0F ? a1.visible : b1.visible;
         this.fix = (float)interp.interpolate(IInterp.context.set((double)preA1.fix, (double)a1.fix, (double)b1.fix, (double)postB1.fix, (double)x));
         this.color
            .set(
               (float)MathUtils.clamp(
                  interp.interpolate(IInterp.context.set((double)preA1.color.r, (double)a1.color.r, (double)b1.color.r, (double)postB1.color.r, (double)x)),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(IInterp.context.set((double)preA1.color.g, (double)a1.color.g, (double)b1.color.g, (double)postB1.color.g, (double)x)),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(IInterp.context.set((double)preA1.color.b, (double)a1.color.b, (double)b1.color.b, (double)postB1.color.b, (double)x)),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(IInterp.context.set((double)preA1.color.a, (double)a1.color.a, (double)b1.color.a, (double)postB1.color.a, (double)x)),
                  0.0,
                  1.0
               )
            );
         this.overlay
            .set(
               (float)MathUtils.clamp(
                  interp.interpolate(
                     IInterp.context.set((double)preA1.overlay.r, (double)a1.overlay.r, (double)b1.overlay.r, (double)postB1.overlay.r, (double)x)
                  ),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(
                     IInterp.context.set((double)preA1.overlay.g, (double)a1.overlay.g, (double)b1.overlay.g, (double)postB1.overlay.g, (double)x)
                  ),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(
                     IInterp.context.set((double)preA1.overlay.b, (double)a1.overlay.b, (double)b1.overlay.b, (double)postB1.overlay.b, (double)x)
                  ),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  interp.interpolate(
                     IInterp.context.set((double)preA1.overlay.a, (double)a1.overlay.a, (double)b1.overlay.a, (double)postB1.overlay.a, (double)x)
                  ),
                  0.0,
                  1.0
               )
            );
         this.lighting = (float)interp.interpolate(
            IInterp.context.set((double)preA1.lighting, (double)a1.lighting, (double)b1.lighting, (double)postB1.lighting, (double)x)
         );
      }
   }

   @Override
   public void autoLerp(Transform preA, Transform a, Transform b, Transform postB, float pt, float at, float bt, float qt, boolean clamped, float x) {
      super.autoLerp(preA, a, b, postB, pt, at, bt, qt, clamped, x);
      if (preA instanceof PoseTransform preA1) {
         PoseTransform a1 = (PoseTransform)a;
         PoseTransform b1 = (PoseTransform)b;
         PoseTransform postB1 = (PoseTransform)postB;
         this.visible = x < 1.0F ? a1.visible : b1.visible;
         this.fix = (float)AutoBezier.get((double)preA1.fix, (double)a1.fix, (double)b1.fix, (double)postB1.fix, pt, at, bt, qt, clamped, x);
         this.color
            .set(
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.color.r, (double)a1.color.r, (double)b1.color.r, (double)postB1.color.r, pt, at, bt, qt, clamped, x), 0.0, 1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.color.g, (double)a1.color.g, (double)b1.color.g, (double)postB1.color.g, pt, at, bt, qt, clamped, x), 0.0, 1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.color.b, (double)a1.color.b, (double)b1.color.b, (double)postB1.color.b, pt, at, bt, qt, clamped, x), 0.0, 1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.color.a, (double)a1.color.a, (double)b1.color.a, (double)postB1.color.a, pt, at, bt, qt, clamped, x), 0.0, 1.0
               )
            );
         this.overlay
            .set(
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.overlay.r, (double)a1.overlay.r, (double)b1.overlay.r, (double)postB1.overlay.r, pt, at, bt, qt, clamped, x),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.overlay.g, (double)a1.overlay.g, (double)b1.overlay.g, (double)postB1.overlay.g, pt, at, bt, qt, clamped, x),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.overlay.b, (double)a1.overlay.b, (double)b1.overlay.b, (double)postB1.overlay.b, pt, at, bt, qt, clamped, x),
                  0.0,
                  1.0
               ),
               (float)MathUtils.clamp(
                  AutoBezier.get((double)preA1.overlay.a, (double)a1.overlay.a, (double)b1.overlay.a, (double)postB1.overlay.a, pt, at, bt, qt, clamped, x),
                  0.0,
                  1.0
               )
            );
         this.lighting = (float)AutoBezier.get(
            (double)preA1.lighting, (double)a1.lighting, (double)b1.lighting, (double)postB1.lighting, pt, at, bt, qt, clamped, x
         );
      }
   }

   @Override
   public boolean equals(Object obj) {
      boolean result = super.equals(obj);
      if (obj instanceof PoseTransform poseTransform) {
         result = result && this.fix == poseTransform.fix;
         result = result && this.visible == poseTransform.visible;
         result = result && this.color.equals(poseTransform.color);
         result = result && this.overlay.equals(poseTransform.overlay);
         result = result && this.lighting == poseTransform.lighting;
      }

      return result;
   }

   @Override
   public int contentHash() {
      int hash = super.contentHash();
      hash = 31 * hash + Float.floatToIntBits(this.fix);
      hash = 31 * hash + Boolean.hashCode(this.visible);
      hash = 31 * hash + this.color.getARGBColor();
      hash = 31 * hash + this.overlay.getARGBColor();
      return 31 * hash + Float.floatToIntBits(this.lighting);
   }

   @Override
   public Transform copy() {
      PoseTransform transform = new PoseTransform();
      transform.copy(this);
      return transform;
   }

   @Override
   public void copy(Transform transform) {
      if (transform instanceof PoseTransform poseTransform) {
         this.fix = poseTransform.fix;
         this.visible = poseTransform.visible;
         this.color.copy(poseTransform.color);
         this.overlay.copy(poseTransform.overlay);
         this.lighting = poseTransform.lighting;
      }

      super.copy(transform);
   }

   @Override
   public void add(Transform transform) {
      super.add(transform);
      if (transform instanceof PoseTransform pose) {
         this.fix = this.fix + pose.fix;
         this.visible = this.visible & pose.visible;
         this.color.mul(pose.color);
         OverlayBlend.stack(this.overlay, pose.overlay);
         this.lighting = this.lighting + pose.lighting;
      }
   }

   @Override
   public void toData(MapType data) {
      super.toData(data);
      data.putFloat("fix", this.fix);
      data.putBool("visible", this.visible);
      data.putInt("color", this.color.getARGBColor());
      data.putInt("overlay", this.overlay.getARGBColor());
      data.putFloat("lighting", this.lighting);
   }

   @Override
   public void fromData(MapType data) {
      super.fromData(data);
      this.fix = data.getFloat("fix");
      this.visible = data.getBool("visible", true);
      this.color.set(data.getInt("color", -1));
      this.overlay.set(data.getInt("overlay", 16777215));
      this.lighting = data.getFloat("lighting");
   }

   @Override
   public boolean isDefault() {
      return this.equals(DEFAULT);
   }
}
