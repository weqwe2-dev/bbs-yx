package mchorse.bbs_mod.camera.clips.converters;

import mchorse.bbs_mod.camera.clips.overwrite.DollyClip;
import mchorse.bbs_mod.camera.clips.overwrite.IdleClip;
import mchorse.bbs_mod.camera.data.Position;

public class IdleToDollyConverter implements IClipConverter<IdleClip, DollyClip> {
   public DollyClip convert(IdleClip clip) {
      DollyClip dollyClip = new DollyClip();
      Position position = clip.position.get();
      dollyClip.copy(clip);
      dollyClip.position.get().copy(position);
      dollyClip.yaw.set(Float.valueOf(position.angle.yaw));
      dollyClip.pitch.set(Float.valueOf(position.angle.pitch));
      return dollyClip;
   }
}
