package mchorse.bbs_mod.ui.utils;

import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.framework.UIContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface GizmoViewport {
   StencilFormFramebuffer getGizmoStencil();

   Matrix4f getGizmoProjection();

   Area getGizmoArea();

   boolean startGizmo(UIContext var1, int var2);

   void pickGizmoForm(UIContext var1, Form var2, String var3);
}
