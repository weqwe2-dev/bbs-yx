package mchorse.bbs_mod.camera.clips;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.camera.clips.converters.IClipConverter;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.utils.clips.Clip;

public class ClipFactoryData {
   public final Icon icon;
   public final int color;
   public final Map<Link, IClipConverter<? extends Clip, ? extends Clip>> converters = new HashMap<>();

   public ClipFactoryData(Icon icon, int color) {
      this.icon = icon;
      this.color = color & 16777215;
   }

   public ClipFactoryData withConverter(Link to, IClipConverter<? extends Clip, ? extends Clip> converter) {
      this.converters.put(to, converter);
      return this;
   }
}
