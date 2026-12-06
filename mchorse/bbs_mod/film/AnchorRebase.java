package mchorse.bbs_mod.film;

import java.util.Map;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class AnchorRebase {
   public static boolean keepWorldTransform(Map<String, IEntity> entities, IEntity entity, Replay replay, float transition, Anchor from, Anchor to) {
      if (replay != null && replay.relative.get()) {
         return false;
      } else {
         Anchor parent = to.copy();
         parent.transform.identity();
         Matrix4f world = FilmMatrices.getAnchorMatrix(entities, entity, replay, 0.0, 0.0, 0.0, transition, from.copy());
         Matrix4f target = FilmMatrices.getAnchorMatrix(entities, entity, replay, 0.0, 0.0, 0.0, transition, parent);
         if (world != null && target != null && !(Math.abs(target.determinant()) < 1.0E-9F)) {
            to.transform.fromMatrix(target.invert().mul(world));
            return true;
         } else {
            return false;
         }
      }
   }
}
