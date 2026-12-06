package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;

public abstract class PovActionClip extends Clip {
   private final List<KeyframeChannel<?>> channels = new ArrayList<>();

   public PovActionClip() {
      this.layer.set(Integer.valueOf(this.getActionType().seedLayer()));
   }

   public abstract PovActionType getActionType();

   public float getLocalTick(float var1) {
      return Math.max(0.0F, var1 - (float)this.tick.get().intValue());
   }

   public boolean isActive(float var1) {
      if (!this.enabled.get()) {
         return false;
      } else {
         int var2 = this.tick.get();
         int var3 = var2 + Math.max(0, this.duration.get());
         return var1 >= (float)var2 && var1 <= (float)var3;
      }
   }

   protected final <T> KeyframeChannel<T> channel(String var1, IKeyframeFactory<T> var2) {
      KeyframeChannel var3 = new KeyframeChannel(var1, var2);
      this.channels.add(var3);
      this.add(var3);
      return var3;
   }

   public final List<KeyframeChannel<?>> getChannels() {
      return Collections.unmodifiableList(this.channels);
   }

   public static void constant(KeyframeChannel<?> var0) {
      if (var0 != null) {
         for (Keyframe var2 : var0.getKeyframes()) {
            var2.getInterpolation().setInterp(Interpolations.CONST);
         }
      }
   }

   public static void linear(KeyframeChannel<?> var0) {
      if (var0 != null) {
         for (Keyframe var2 : var0.getKeyframes()) {
            var2.getInterpolation().setInterp(Interpolations.LINEAR);
         }
      }
   }

   public static void clamp(KeyframeChannel<Float> var0, float var1, float var2) {
      for (Keyframe var4 : var0.getKeyframes()) {
         var4.setValue(Math.max(var1, Math.min(var2, (Float)var4.getValue())));
      }
   }

   public static void clamp(KeyframeChannel<Double> var0, double var1, double var3) {
      for (Keyframe var6 : var0.getKeyframes()) {
         var6.setValue(Math.max(var1, Math.min(var3, (Double)var6.getValue())));
      }
   }

   public static void clamp(KeyframeChannel<Integer> var0, int var1, int var2) {
      for (Keyframe var4 : var0.getKeyframes()) {
         var4.setValue(Math.max(var1, Math.min(var2, (Integer)var4.getValue())));
      }
   }

   public void normalize() {
      if (this.title.get().equals(this.getActionType().title)) {
         this.title.set("");
      }

      if (this.duration.get() < 1) {
         this.duration.set(Integer.valueOf(1));
      }
   }
}
