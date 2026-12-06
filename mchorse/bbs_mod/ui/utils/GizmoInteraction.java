package mchorse.bbs_mod.ui.utils;

import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformGesture;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector2f;

@Environment(EnvType.CLIENT)
public class GizmoInteraction {
   private static final int SPHERE_PICK_MIN_RADIUS_PX = 12;
   private static final int BONE_VS_SPHERE_DRAG_THRESHOLD_PX = 4;
   private final GizmoViewport viewport;
   private final Vector2f sphereScreenCenter = new Vector2f();
   private boolean sphereHovered;
   private boolean gizmoActive;
   private int pendingDownX;
   private int pendingDownY;
   private Form pendingPickForm;
   private String pendingPickBone;

   public GizmoInteraction(GizmoViewport viewport) {
      this.viewport = viewport;
   }

   public boolean isSphereHovered() {
      return this.sphereHovered;
   }

   public boolean mouseClicked(UIContext context) {
      return this.mouseClickedHandle(context) || this.mouseClickedSphere(context);
   }

   public boolean mouseClickedHandle(UIContext context) {
      if (context.mouseButton != 0) {
         return false;
      } else {
         StencilFormFramebuffer stencil = this.viewport.getGizmoStencil();
         if (stencil.hasPicked()) {
            int index = stencil.getIndex();
            if (index >= 1 && index <= 19) {
               return this.startGizmo(context, index);
            }
         }

         return false;
      }
   }

   public boolean mouseClickedSphere(UIContext context) {
      if (context.mouseButton != 0) {
         return false;
      } else if (this.sphereHovered && Gizmo.INSTANCE.isSphereInteractive()) {
         StencilFormFramebuffer stencil = this.viewport.getGizmoStencil();
         if (stencil.hasPicked()) {
            Pair<Form, String> pair = stencil.getPicked();
            if (pair != null && pair.a != null) {
               this.pendingDownX = context.mouseX;
               this.pendingDownY = context.mouseY;
               this.pendingPickForm = pair.a;
               this.pendingPickBone = pair.b == null ? "" : pair.b;
               return true;
            } else {
               return false;
            }
         } else {
            return this.startGizmo(context, 16);
         }
      } else {
         return false;
      }
   }

   public boolean mouseReleased(UIContext context) {
      if (this.pendingPickForm != null && context.mouseButton == 0) {
         Form form = this.pendingPickForm;
         String bone = this.pendingPickBone;
         this.clearPending();
         this.viewport.pickGizmoForm(context, form, bone);
         return true;
      } else {
         return false;
      }
   }

   public void update(UIContext context) {
      this.pumpDrag(context);
      this.promotePendingPick(context);
      this.updateSphereHover(context);
   }

   private void pumpDrag(UIContext context) {
      TransformGesture gesture = Gizmo.INSTANCE.getTrackedGesture();
      if (gesture != null) {
         gesture.pumpIfHidden(context);
      }
   }

   public void renderGizmo(UIContext context) {
      Gizmo.INSTANCE.renderInterface(context, this.viewport.getGizmoProjection(), this.viewport.getGizmoArea());
   }

   public void renderSphereHighlight(UIContext context) {
      Gizmo.INSTANCE.renderSphereHighlight(context, this.viewport.getGizmoProjection(), this.viewport.getGizmoArea());
   }

   public void renderReadout(UIContext context) {
      String readout = Gizmo.INSTANCE.getDragReadout();
      Area area = this.viewport.getGizmoArea();
      Matrix4f projection = this.viewport.getGizmoProjection();
      if (readout != null && area != null && projection != null) {
         Vector2f center = new Vector2f();
         if (Gizmo.INSTANCE.computeScreenCenter(projection, (float)area.x, (float)area.y, (float)area.w, (float)area.h, center)) {
            FontRenderer font = context.batcher.getFont();
            int x = (int)(center.x - (float)font.getWidth(readout) / 2.0F);
            int y = (int)(center.y - 28.0F);
            context.batcher.textCard(readout, (float)x, (float)y, -1, -1157627904);
         }
      }
   }

   public void stop() {
      if (this.gizmoActive) {
         Gizmo.INSTANCE.stop();
         this.gizmoActive = false;
      }

      this.clearPending();
   }

   private boolean startGizmo(UIContext context, int index) {
      if (this.viewport.startGizmo(context, index)) {
         this.gizmoActive = true;
         return true;
      } else {
         return false;
      }
   }

   private void promotePendingPick(UIContext context) {
      if (this.pendingPickForm != null) {
         int dx = context.mouseX - this.pendingDownX;
         int dy = context.mouseY - this.pendingDownY;
         if (dx * dx + dy * dy > 16) {
            this.clearPending();
            this.startGizmo(context, 16);
         }
      }
   }

   private void updateSphereHover(UIContext context) {
      boolean hover = false;
      if (Gizmo.INSTANCE.isSphereInteractive()) {
         if (Gizmo.INSTANCE.isSphereDragging()) {
            hover = true;
         } else if (!this.stencilWouldWinSpherePick()) {
            Matrix4f projection = this.viewport.getGizmoProjection();
            Area area = this.viewport.getGizmoArea();
            if (projection != null
               && area != null
               && area.isInside(context)
               && Gizmo.INSTANCE.computeScreenCenter(projection, (float)area.x, (float)area.y, (float)area.w, (float)area.h, this.sphereScreenCenter)) {
               float radius = Math.max(12.0F, Gizmo.INSTANCE.computeScreenRadius(projection, (float)area.x, (float)area.y, (float)area.w, (float)area.h));
               float dx = (float)context.mouseX - this.sphereScreenCenter.x;
               float dy = (float)context.mouseY - this.sphereScreenCenter.y;
               hover = dx * dx + dy * dy <= radius * radius;
            }
         }
      }

      this.sphereHovered = hover;
      Gizmo.INSTANCE.setSphereHovered(hover);
   }

   private boolean stencilWouldWinSpherePick() {
      StencilFormFramebuffer stencil = this.viewport.getGizmoStencil();
      if (!stencil.hasPicked()) {
         return false;
      } else {
         int index = stencil.getIndex();
         return index >= 1 && index <= 19;
      }
   }

   private void clearPending() {
      this.pendingPickForm = null;
      this.pendingPickBone = null;
   }
}
