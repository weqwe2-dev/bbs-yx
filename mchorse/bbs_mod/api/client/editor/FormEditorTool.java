package mchorse.bbs_mod.api.client.editor;

import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface FormEditorTool {
   UIPropTransform getGizmoTransform();

   Matrix4f getGizmoOrigin(float var1, TransformSpace var2);
}
