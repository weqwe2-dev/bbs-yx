package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.film.FilmMatrices;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.utils.IWorldTransformProvider;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FilmBoneWorldProvider implements IWorldTransformProvider {
   private final UIFilmPanel panel;

   public FilmBoneWorldProvider(UIFilmPanel panel) {
      this.panel = panel;
   }

   @Override
   public boolean getWorldMatrix(Matrix4f out) {
      UIKeyframeEditor keyframeEditor = this.panel.replayEditor.keyframeEditor;
      Pair<String, TransformSpace> bone = keyframeEditor == null ? null : keyframeEditor.getBone();
      return bone != null && this.getWorldMatrix(bone.a, out);
   }

   private boolean getWorldMatrix(String bone, Matrix4f out) {
      UIReplaysEditor replayEditor = this.panel.replayEditor;
      Replay replay = replayEditor.getReplay();
      IEntity entity = this.panel.getController().getCurrentEntity();
      if (bone != null && replay != null && entity != null) {
         float transition = this.panel.getRunner().isRunning() && replayEditor.getContext() != null ? replayEditor.getContext().getTransition() : 0.0F;
         float tick = (float)this.panel.getCursor() + transition;
         Form form = entity.getForm();
         if (form != null) {
            replay.properties.applyProperties(form, tick);
         }

         Matrix4f matrix = FilmMatrices.getBoneCompositeMatrix(this.panel.getController().getEntities(), entity, replay, 0.0, 0.0, 0.0, transition, bone, true);
         if (matrix == null) {
            return false;
         } else {
            out.set(matrix);
            return true;
         }
      } else {
         return false;
      }
   }
}
