package mchorse.bbs_mod.camera.clips.misc;

import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.iris.ShaderCurves;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CurveClientClip extends CurveClip {
   @Override
   protected void breakDownClip(Clip original, int offset) {
      super.breakDownClip(original, offset);

      for (KeyframeChannel<?> channel : this.channels.getAllKeyframeChannels()) {
         breakDownTrimAfterSplit(channel, offset);
      }

      CurveClip curveClip = (CurveClip)original;

      for (KeyframeChannel<?> channel : curveClip.channels.getAllKeyframeChannels()) {
         breakDownTrimOriginalTail(channel, offset);
      }
   }

   private static void breakDownTrimAfterSplit(KeyframeChannel<?> channel, int offset) {
      channel.moveX((float)(-offset));
      KeyframeSegment<?> segment = channel.find(0.0F);
      if (segment != null) {
         while (segment.a != channel.get(0)) {
            channel.remove(0);
         }
      }
   }

   private static void breakDownTrimOriginalTail(KeyframeChannel<?> channel, int offset) {
      KeyframeSegment<?> segment = channel.find((float)offset);
      if (segment != null) {
         while (segment.b != channel.get(channel.getKeyframes().size() - 1)) {
            channel.remove(channel.getKeyframes().size() - 1);
         }
      }
   }

   @Override
   protected void applyClip(ClipContext context, Position position) {
      super.applyClip(context, position);

      for (KeyframeChannel<Double> channel : this.channels.getChannels()) {
         if (!channel.isEmpty()) {
            String id = channel.getId();
            if (id.startsWith("curve.")) {
               ShaderCurves.ShaderVariable variable = ShaderCurves.variableMap.get(id.substring("curve.".length()));
               if (variable != null) {
                  variable.value = channel.interpolate((float)context.relativeTick + context.transition).floatValue();
               }
            }
         }
      }
   }

   @Override
   protected Clip create() {
      return new CurveClientClip();
   }
}
