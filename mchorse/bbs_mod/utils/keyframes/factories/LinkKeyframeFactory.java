package mchorse.bbs_mod.utils.keyframes.factories;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.resources.LinkUtils;
import mchorse.bbs_mod.utils.resources.MultiLink;

public class LinkKeyframeFactory implements IKeyframeFactory<Link> {
   public Link fromData(BaseType data) {
      return LinkUtils.create(data);
   }

   public BaseType toData(Link value) {
      return LinkUtils.toData(value);
   }

   public Link createEmpty() {
      return Link.create("bbs:textures/error.png");
   }

   public Link copy(Link value) {
      return LinkUtils.copy(value);
   }

   public Link interpolate(Link preA, Link a, Link b, Link postB, IInterp interpolation, float x) {
      if (!this.canAnimate(a, b)) {
         return a;
      } else {
         Integer lastFrame = this.extractFrame(a.path);
         Integer currentFrame = this.extractFrame(b.path);
         if (lastFrame != null && currentFrame != null) {
            int frame = Math.round(interpolation.interpolate((float)lastFrame.intValue(), (float)currentFrame.intValue(), x));
            return new Link(b.source, this.replaceFrame(b.path, frame));
         } else {
            return a;
         }
      }
   }

   private boolean canAnimate(Link a, Link b) {
      if (b == null || a == null) {
         return false;
      } else {
         return !(b instanceof MultiLink) && !(a instanceof MultiLink) ? b.source.equals(a.source) : false;
      }
   }

   private Integer extractFrame(String path) {
      int lastUnderscore = path.lastIndexOf(95);
      int lastDot = path.lastIndexOf(46);
      if (lastUnderscore >= 0 && lastDot >= 0) {
         try {
            return Integer.parseInt(path.substring(lastUnderscore + 1, lastDot));
         } catch (Exception var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   private String replaceFrame(String path, int frame) {
      int lastUnderscore = path.lastIndexOf(95);
      int lastDot = path.lastIndexOf(46);
      return lastUnderscore >= 0 && lastDot >= 0 ? path.substring(0, lastUnderscore + 1) + frame + path.substring(lastDot) : null;
   }
}
