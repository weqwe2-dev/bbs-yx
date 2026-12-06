package mchorse.bbs_mod.camera.clips.converters;

import mchorse.bbs_mod.camera.clips.overwrite.IdleClip;
import mchorse.bbs_mod.camera.clips.overwrite.KeyframeClip;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public class IdleToKeyframeConverter implements IClipConverter<IdleClip, KeyframeClip> {
   public KeyframeClip convert(IdleClip clip) {
      KeyframeClip keyframeClip = new KeyframeClip();
      keyframeClip.copy(clip);
      this.insert(keyframeClip.x, clip.position.get().point.x);
      this.insert(keyframeClip.y, clip.position.get().point.y);
      this.insert(keyframeClip.z, clip.position.get().point.z);
      this.insert(keyframeClip.yaw, (double)clip.position.get().angle.yaw);
      this.insert(keyframeClip.pitch, (double)clip.position.get().angle.pitch);
      this.insert(keyframeClip.roll, (double)clip.position.get().angle.roll);
      this.insert(keyframeClip.fov, (double)clip.position.get().angle.fov);
      return keyframeClip;
   }

   private void insert(KeyframeChannel<Double> channel, double value) {
      channel.removeAll();
      channel.insert(0.0F, value);
   }
}
