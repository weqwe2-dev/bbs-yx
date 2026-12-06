package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.AnchorForm;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_765;
import net.minecraft.class_7833;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class AnchorFormRenderer extends FormRenderer<AnchorForm> {
   public static final Link ANCHOR_PREVIEW = Link.assets("textures/anchor.png");
   private IEntity entity = new StubEntity();

   public AnchorFormRenderer(AnchorForm form) {
      super(form);
   }

   @Override
   protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      if (this.form.parts.getAll().isEmpty()) {
         Texture texture = context.render.getTextures().getTexture(ANCHOR_PREVIEW);
         int w = texture.width;
         int h = texture.height;
         int x = (x1 + x2) / 2;
         int y = (y1 + y2) / 2;
         context.batcher.fullTexturedBox(texture, (float)(x - w / 2), (float)(y - h / 2), (float)w, (float)h);
      } else {
         class_4587 stack = context.batcher.getContext().method_51448();
         Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);
         RenderSystem.depthFunc(515);
         stack.method_22903();
         this.applyTransforms(uiMatrix, context.getTransition());
         MatrixStackUtils.multiply(stack, uiMatrix);
         stack.method_22907(class_7833.field_40715.rotationDegrees(180.0F));
         stack.method_23760().method_23762().getScale(Vectors.EMPTY_3F);
         stack.method_23760().method_23762().scale(1.0F / Vectors.EMPTY_3F.x, -1.0F / Vectors.EMPTY_3F.y, 1.0F / Vectors.EMPTY_3F.z);
         this.renderBodyParts(
            new FormRenderingContext()
               .set(FormRenderType.ENTITY, this.entity, stack, class_765.method_23687(15, 15), class_4608.field_21444, context.getTransition())
               .inUI()
         );
         stack.method_22909();
         RenderSystem.depthFunc(519);
      }
   }
}
