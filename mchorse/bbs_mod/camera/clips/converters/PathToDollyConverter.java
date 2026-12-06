package mchorse.bbs_mod.camera.clips.converters;

import mchorse.bbs_mod.camera.clips.overwrite.DollyClip;
import mchorse.bbs_mod.camera.clips.overwrite.PathClip;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Position;

public class PathToDollyConverter implements IClipConverter<PathClip, DollyClip> {
   public DollyClip convert(PathClip path) {
      if (path.size() != 2) {
         return null;
      } else {
         DollyClip dolly = new DollyClip();
         Position a = path.getPoint(0);
         Position b = path.getPoint(1);
         Angle angle = Angle.angle(a.point, b.point);
         dolly.copy(path);
         dolly.distance.set(Float.valueOf((float)a.point.length(b.point)));
         dolly.position.get().copy(a);
         dolly.yaw.set(Float.valueOf(angle.yaw));
         dolly.pitch.set(Float.valueOf(angle.pitch));
         dolly.interp.copy(path.interpolationPoint);
         return dolly;
      }
   }
}
