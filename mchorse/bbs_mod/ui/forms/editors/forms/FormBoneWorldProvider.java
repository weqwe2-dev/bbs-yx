package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.utils.IWorldTransformProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FormBoneWorldProvider implements IWorldTransformProvider {
   private final UIForm<?> form;

   public FormBoneWorldProvider(UIForm<?> form) {
      this.form = form;
   }

   @Override
   public boolean getWorldMatrix(Matrix4f out) {
      UIFormEditor editor = this.form.editor;
      String bone = this.form.getPoseEditor() == null ? null : this.form.getPoseEditor().getGroup();
      if (editor != null && bone != null && !bone.isEmpty()) {
         Matrix4f matrix = this.form.getOriginMatrix(editor.getSamplingTick());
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
