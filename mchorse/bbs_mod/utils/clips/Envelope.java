package mchorse.bbs_mod.utils.clips;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class Envelope extends ValueGroup {
   public final ValueBoolean enabled = new ValueBoolean("enabled");
   public final ValueInt mode = new ValueInt("mode", 0, 0, 2);
   public final ValueFloat fadeIn = new ValueFloat("fadeIn", 10.0F);
   public final ValueFloat fadeOut = new ValueFloat("fadeOut", 10.0F);
   public final Interpolation pre = new Interpolation("pre", Interpolations.MAP);
   public final Interpolation post = new Interpolation("post", Interpolations.MAP);
   public final ValueBoolean keyframes = new ValueBoolean("keyframes");
   public final KeyframeChannel<Double> channel = new KeyframeChannel<>("channel", KeyframeFactories.DOUBLE);

   public Envelope(String id) {
      super(id);
      this.add(this.enabled);
      this.add(this.mode);
      this.add(this.fadeIn);
      this.add(this.fadeOut);
      this.add(this.pre);
      this.add(this.post);
      this.add(this.keyframes);
      this.add(this.channel);
      this.channel.insert(0.0F, 0.0);
      this.channel.insert((float)BBSSettings.getDefaultDuration(), 1.0);
   }

   public float getStartX(int duration) {
      return 0.0F;
   }

   public float getStartDuration(int duration) {
      if (this.mode.get() == 1) {
         return this.fadeIn.get() <= 0.0F ? (float)duration : this.fadeIn.get();
      } else {
         return this.mode.get() == 2 ? 0.0F : this.fadeIn.get();
      }
   }

   public float getEndX(int duration) {
      return (float)duration;
   }

   public float getEndDuration(int duration) {
      if (this.mode.get() == 1) {
         return (float)duration;
      } else {
         return this.mode.get() == 2
            ? (float)duration - (this.fadeOut.get() <= 0.0F ? (float)duration : this.fadeOut.get())
            : (float)duration - this.fadeOut.get();
      }
   }

   public float factorEnabled(int duration, float tick) {
      return !this.enabled.get() ? 1.0F : this.factor(duration, tick);
   }

   public float factor(int duration, float tick) {
      float envelope = 0.0F;
      if (this.keyframes.get()) {
         if (!this.channel.isEmpty()) {
            envelope = this.channel.interpolate(tick).floatValue();
         }
      } else {
         float lowOut = this.getStartDuration(duration);
         envelope = Lerps.envelope(tick, this.getStartX(duration), lowOut, this.getEndDuration(duration), this.getEndX(duration));
         envelope = (float)(tick <= lowOut ? this.pre : this.post).interpolate(IInterp.context.set(0.0, 1.0, (double)envelope));
      }

      return envelope;
   }

   public void breakDown(Clip original, int offset) {
      this.fadeIn.set(Float.valueOf(0.0F));
      original.envelope.fadeOut.set(Float.valueOf(0.0F));
      this.channel.moveX((float)(-offset));
   }

   @Override
   public void fromData(BaseType data) {
      super.fromData(data);
      if (data.isMap()) {
         MapType map = data.asMap();
         if (map.has("interpolation")) {
            BaseType interpolation = map.get("interpolation");
            this.pre.fromData(interpolation);
            this.post.fromData(interpolation);
         }
      }
   }
}
