package mchorse.bbs_mod.utils.resources;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.colors.Color;

public class LinkUtils {
   public static Link create(String path) {
      return path.isEmpty() ? null : Link.create(path);
   }

   public static Link color(float r, float g, float b) {
      int argb = new Color().set(r, g, b, 1.0F).getARGBColor();
      return new Link("color", Integer.toHexString(argb));
   }

   public static Link create(String domain, String path) {
      return new Link(domain, path);
   }

   public static Link create(BaseType data) {
      Link location = MultiLink.from(data);
      if (location != null) {
         return location;
      } else {
         return BaseType.isString(data) ? create(data.asString()) : null;
      }
   }

   public static BaseType toData(Link link) {
      if (link instanceof IWritableLink) {
         return ((IWritableLink)link).toData();
      } else {
         return link != null ? new StringType(link.toString()) : null;
      }
   }

   public static Link copy(Link link) {
      if (link instanceof IWritableLink) {
         return ((IWritableLink)link).copy();
      } else {
         return link != null ? create(link.toString()) : null;
      }
   }
}
