package mchorse.bbs_mod.utils.clips;

import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.factory.MapFactory;

public class ClipFactory extends MapFactory<Clip, ClipFactoryData> {
   private static final ClipFactoryData UNKNOWN = new ClipFactoryData(Icons.NONE, -7829368);

   public Clip createUnknown(Link type, MapType data) {
      return new UnknownClip(type);
   }

   public ClipFactoryData getData(Clip object) {
      ClipFactoryData data = (ClipFactoryData)super.getData(object);
      return data == null ? UNKNOWN : data;
   }
}
