package mchorse.bbs_mod.ui.forms.editors.utils;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.FormTranslucentQueue;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoInteraction;
import mchorse.bbs_mod.ui.utils.GizmoViewport;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_765;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class UIPickableFormRenderer extends UIFormRenderer implements GizmoViewport {
   public UIFormEditor formEditor;
   private boolean update;
   private StencilFormFramebuffer stencil = new StencilFormFramebuffer();
   private StencilMap stencilMap = new StencilMap();
   private final GizmoInteraction gizmo = new GizmoInteraction(this);
   private IEntity target;
   private Supplier<Boolean> renderForm;

   public UIPickableFormRenderer(UIFormEditor formEditor) {
      this.formEditor = formEditor;
   }

   public void updatable() {
      this.update = true;
   }

   public StencilFormFramebuffer getStencil() {
      return this.stencil;
   }

   public void setRenderForm(Supplier<Boolean> renderForm) {
      this.renderForm = renderForm;
   }

   public IEntity getTargetEntity() {
      return this.target == null ? this.entity : this.target;
   }

   public void setTarget(IEntity target) {
      this.target = target;
   }

   private void ensureFramebuffer() {
      this.stencil.setup(Link.bbs("stencil_form"));
      this.stencil.resizeGUI(this.area.w, this.area.h);
   }

   @Override
   public void resize() {
      super.resize();
      this.ensureFramebuffer();
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      return this.formEditor.clickViewport(context, this.stencil) ? true : super.subMouseClicked(context);
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      return this.gizmo.mouseReleased(context) ? true : super.subMouseReleased(context);
   }

   public GizmoInteraction getGizmoInteraction() {
      return this.gizmo;
   }

   @Override
   public StencilFormFramebuffer getGizmoStencil() {
      return this.stencil;
   }

   @Override
   public Matrix4f getGizmoProjection() {
      return this.camera.projection;
   }

   @Override
   public Area getGizmoArea() {
      return this.area;
   }

   @Override
   public boolean startGizmo(UIContext context, int stencilIndex) {
      return this.formEditor.startGizmo(context, stencilIndex);
   }

   @Override
   public void pickGizmoForm(UIContext context, Form form, String bone) {
      this.formEditor.pickFormFromRenderer(new Pair<>(form, bone));
   }

   @Override
   protected void renderUserModel(UIContext context) {
      if (this.form != null) {
         this.formEditor.preFormRender(context, this.form);
         FormRenderingContext formContext = new FormRenderingContext()
            .set(
               FormRenderType.PREVIEW,
               this.target == null ? this.entity : this.target,
               context.batcher.getContext().method_51448(),
               class_765.method_23687(15, 15),
               class_4608.field_21444,
               context.getTransition()
            )
            .camera(this.camera)
            .modelRenderer(context.getTick());
         if (this.renderForm == null || this.renderForm.get()) {
            FormTranslucentQueue.begin();
            FormUtilsClient.render(this.form, formContext);
            FormTranslucentQueue.flush();
            if (this.form.hitbox.get()) {
               this.renderFormHitbox(context);
            }
         }

         Gizmo.INSTANCE.setViewportHeight((float)this.area.h);
         this.renderAxes(context);
         if (this.area.isInside(context)) {
            GlStateManager._disableScissorTest();
            int[] previousViewport = UIUtils.currentViewport();
            this.stencilMap.setup();
            this.stencil.apply();
            FormUtilsClient.render(this.form, formContext.stencilMap(this.stencilMap));
            Matrix4f matrix = this.formEditor.getOrigin(context.getTransition());
            class_4587 stack = context.render.batcher.getContext().method_51448();
            stack.method_22903();
            if (matrix != null) {
               MatrixStackUtils.multiply(stack, MatrixStackUtils.stripScale(matrix));
            }

            Gizmo.INSTANCE.reorientForSpace(stack, this.formEditor.getGizmoSpace(), this.camera.view, this.getSceneAxes());
            if (!UIBaseMenu.isHideGizmoHeld()) {
               Gizmo.INSTANCE.renderStencil(context.batcher.getContext().method_51448());
            }

            stack.method_22909();
            this.stencil.pickGUI(context, this.area, BBSSettings.gizmoHoverTolerance.get(), 19);
            this.stencil.unbind(this.stencilMap);
            class_310.method_1551().method_1522().method_1235(false);
            UIUtils.restoreViewport(previousViewport);
            GlStateManager._enableScissorTest();
         } else {
            this.stencil.clearPicking();
         }

         this.gizmo.update(context);
      }
   }

   private void renderAxes(UIContext context) {
      Matrix4f matrix = this.formEditor.getOrigin(context.getTransition());
      class_4587 stack = context.render.batcher.getContext().method_51448();
      stack.method_22903();
      if (matrix != null) {
         MatrixStackUtils.multiply(stack, MatrixStackUtils.stripScale(matrix));
      }

      Gizmo.INSTANCE.reorientForSpace(stack, this.formEditor.getGizmoSpace(), this.camera.view, this.getSceneAxes());
      if (UIBaseMenu.shouldRenderAxes()) {
         RenderSystem.disableDepthTest();
         Gizmo.INSTANCE.render(stack);
         RenderSystem.enableDepthTest();
      }

      stack.method_22909();
   }

   private void renderFormHitbox(UIContext context) {
      float hitboxW = this.form.hitboxWidth.get();
      float hitboxH = this.form.hitboxHeight.get();
      float eyeHeight = hitboxH * this.form.hitboxEyeHeight.get();
      float thickness = 0.01F;
      Draw.renderBox(context.batcher.getContext().method_51448(), -0.01F, (double)(-0.01F + eyeHeight), -0.01F, 0.01F, 0.01F, 2.0, 1.0F, 0.0F, 0.0F);
      Draw.renderBox(
         context.batcher.getContext().method_51448(),
         (double)(-hitboxW / 2.0F),
         0.0,
         (double)(-hitboxW / 2.0F),
         (double)hitboxW,
         (double)hitboxH,
         (double)hitboxW
      );
   }

   @Override
   protected void update() {
      super.update();
      if (this.update && this.form != null) {
         this.form.update(this.entity);
      }
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      this.gizmo.renderSphereHighlight(context);
      this.gizmo.renderReadout(context);
      if (!this.stencil.hasPicked()) {
         if (this.formEditor.isBonePicking() && this.area.isInside(context)) {
            context.batcher.textCard(UIKeys.BONE_PICKER_CLICK_BONE.get(), (float)(context.mouseX + 12), (float)(context.mouseY + 8));
         }
      } else {
         Pair<Form, String> pair = this.stencil.getPicked();
         this.stencil.renderPreview(context, this.area);
         if (pair != null && pair.a != null) {
            String label = pair.a.getFormIdOrName();
            if (!pair.b.isEmpty()) {
               label = label + " - " + pair.b;
            }

            context.batcher.textCard(label, (float)(context.mouseX + 12), (float)(context.mouseY + 8));
         }
      }
   }

   @Override
   protected void renderGrid(UIContext context) {
      if (this.renderForm == null || this.renderForm.get()) {
         super.renderGrid(context);
      }
   }
}
