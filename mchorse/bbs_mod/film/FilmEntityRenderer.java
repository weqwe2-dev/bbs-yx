package mchorse.bbs_mod.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import mchorse.bbs_mod.api.client.events.FilmGizmoEvents;
import mchorse.bbs_mod.api.client.events.FormPoseEvents;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.client.renderer.DeathPose;
import mchorse.bbs_mod.client.renderer.ModelBlockEntityRenderer;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.utils.FormFrameCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.ui.film.replays.UIReplayPropTransform;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoSize;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_765;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class FilmEntityRenderer {
   public static void renderEntity(FilmControllerContext context) {
      ((FormPoseEvents.ActorPrepare)FormPoseEvents.ACTOR_BEFORE.invoker()).prepare(context);
      Map<String, IEntity> entities = context.entities;
      IEntity entity = context.entity;
      class_4184 camera = context.camera;
      class_4587 stack = context.stack;
      float transition = context.transition;
      Form form = entity.getForm();
      if (form != null) {
         Vector3d position = Vectors.TEMP_3D
            .set(
               Lerps.lerp(entity.getPrevX(), entity.getX(), (double)transition),
               Lerps.lerp(entity.getPrevY(), entity.getY(), (double)transition),
               Lerps.lerp(entity.getPrevZ(), entity.getZ(), (double)transition)
            );
         boolean relative = context.replay != null && context.relative;
         Vector3d origin = relative
            ? context.replay.getRelativeOrigin()
            : new Vector3d(camera.method_19326().field_1352, camera.method_19326().field_1351, camera.method_19326().field_1350);
         double cx = origin.x;
         double cy = origin.y;
         double cz = origin.z;
         Matrix4f target = null;
         Matrix4f defaultMatrix = FilmMatrices.getMatrixForRenderWithRotation(entity, cx, cy, cz, transition);
         float opacity = 1.0F;
         FormFrameCache anchorFrame = relative ? null : new FormFrameCache();
         if (!relative) {
            Pair<Matrix4f, Float> pair = FilmMatrices.getTotalMatrix(entities, form.anchor.get(), defaultMatrix, cx, cy, cz, transition, 0, false, anchorFrame);
            target = pair.a;
            opacity = pair.b;
         }

         if (target != null) {
            Vector3f v = target.getTranslation(new Vector3f());
            Vector3f v2 = defaultMatrix.getTranslation(new Vector3f());
            position.x = position.x + (double)(v.x - v2.x);
            position.y = position.y + (double)(v.y - v2.y);
            position.z = position.z + (double)(v.z - v2.z);
         } else {
            target = defaultMatrix;
         }

         Matrix4f targetWorld;
         if (relative) {
            targetWorld = new Matrix4f(target);
         } else {
            Matrix4f defaultWorldMatrix = FilmMatrices.getMatrixForRenderWithRotation(entity, 0.0, 0.0, 0.0, transition);
            Pair<Matrix4f, Float> pairWorld = FilmMatrices.getTotalMatrix(
               entities, form.anchor.get(), defaultWorldMatrix, 0.0, 0.0, 0.0, transition, 0, false, anchorFrame
            );
            targetWorld = pairWorld.a != null ? pairWorld.a : defaultWorldMatrix;
         }

         class_2338 pos = class_2338.method_49637(position.x, position.y + 0.5, position.z);
         int sky = entity.getWorld().method_8314(class_1944.field_9284, pos);
         int torch = entity.getWorld().method_8314(class_1944.field_9282, pos);
         int light = class_765.method_23687(torch, sky);
         int overlay = class_4608.method_23625(class_4608.method_23210(0.0F), class_4608.method_23212(entity.getHurtTimer() > 0));
         FormRenderingContext formContext = new FormRenderingContext()
            .set(FormRenderType.ENTITY, entity, stack, light, overlay, transition)
            .camera(camera)
            .stencilMap(context.map)
            .color(context.color);
         stack.method_22903();
         if (relative) {
            stack.method_23760().method_23761().identity();
            stack.method_23760().method_23762().identity();
         }

         formContext.world.method_23760().method_23761().identity();
         formContext.world.method_23760().method_23762().identity();
         MatrixStackUtils.multiply(formContext.world, targetWorld);
         MatrixStackUtils.multiply(stack, target);
         DeathPose.apply(stack, entity.getDeathTime(), transition);
         FormUtilsClient.render(form, formContext);
         FormFrameCache gizmoFrame = UIBaseMenu.shouldRenderAxes() ? new FormFrameCache() : null;
         FilmTarget gizmoTarget = context.gizmoTarget;
         if (UIBaseMenu.shouldRenderAxes()) {
            if (gizmoTarget.boneOrNull() != null) {
               renderAxes(gizmoTarget.bone(), gizmoTarget.space(), context.gizmoView, context.map, form, entity, transition, stack, gizmoFrame);
            }

            if (context.bone2 != null && context.map == null) {
               renderPreviewAxes(context.bone2, context.space2, form, entity, transition, stack, gizmoFrame, context.gizmoViewportHeight);
            }
         }

         stack.method_22909();
         if (UIBaseMenu.shouldRenderAxes()) {
            if (gizmoTarget.is(FilmTarget.Kind.ANCHOR)) {
               renderAnchorGizmo(
                  entities, entity, target, defaultMatrix, cx, cy, cz, transition, gizmoTarget.space(), context.gizmoView, context.map, stack, gizmoFrame
               );
            } else if (gizmoTarget.is(FilmTarget.Kind.ROOT)) {
               renderReplayGizmo(entity, cx, cy, cz, transition, gizmoTarget.space(), context.gizmoView, context.map, stack);
            }
         }

         if (!relative && context.map == null && opacity > 0.0F && context.shadowRadius > 0.0F && form.visible.get()) {
            double shadowX = position.x;
            double shadowY = position.y;
            double shadowZ = position.z;
            FormRenderer renderer = FormUtilsClient.getRenderer(FormUtils.getRoot(form));
            if (renderer != null && !BBSRendering.isIrisShadowPass() && context.replay != null && context.replay.shadowFollow.get()) {
               Vector3f displacement = renderer.getShadowDisplacement(entity, transition);
               if (displacement != null) {
                  target.transformDirection(displacement);
                  shadowX += (double)displacement.x;
                  shadowY += (double)displacement.y;
                  shadowZ += (double)displacement.z;
               }

               Point offset = context.replay.shadowOffset.get();
               shadowX += offset.x;
               shadowY += offset.y;
               shadowZ += offset.z;
            }

            stack.method_22903();
            stack.method_22904(shadowX - cx, shadowY - cy, shadowZ - cz);
            ModelBlockEntityRenderer.renderShadow(
               context.consumers, stack, transition, shadowX, shadowY, shadowZ, 0.0F, 0.0F, 0.0F, context.shadowRadius, opacity
            );
            stack.method_22909();
         }

         if (!relative && !context.nameTag.isEmpty() && context.map == null && form.visible.get()) {
            stack.method_22903();
            stack.method_22904(position.x - cx, position.y - cy, position.z - cz);
            renderNameTag(entity, class_2561.method_43470(StringUtils.processColoredText(context.nameTag)), stack, context.consumers, light);
            stack.method_22909();
         }

         RenderSystem.enableDepthTest();
      }
   }

   private static void renderAxes(
      String bone,
      TransformSpace space,
      Matrix4f gizmoView,
      StencilMap stencilMap,
      Form form,
      IEntity entity,
      float transition,
      class_4587 stack,
      FormFrameCache frame
   ) {
      String mapKey = FilmMatrices.boneMapKey(bone);
      Form root = FormUtils.getRoot(form);
      MatrixCache map = FormFrameCache.collect(frame, root, entity, transition);
      Matrix4f matrix = space.placesOnOwnFrame() ? map.get(mapKey).matrix() : map.get(mapKey).origin();
      if (matrix != null) {
         stack.method_22903();
         MatrixStackUtils.multiply(stack, matrix);
         Gizmo.INSTANCE.reorientForSpace(stack, space, gizmoView, FilmMatrices.getReplayWorldAxes(entity, transition));
         if (stencilMap == null) {
            Gizmo.INSTANCE.captureVisual(stack);
         } else {
            Gizmo.INSTANCE.renderStencil(stack);
         }

         RenderSystem.enableDepthTest();
         stack.method_22909();
      }
   }

   private static void renderPreviewAxes(
      String bone, TransformSpace space, Form form, IEntity entity, float transition, class_4587 stack, FormFrameCache frame, float viewportHeight
   ) {
      String mapKey = FilmMatrices.boneMapKey(bone);
      Form root = FormUtils.getRoot(form);
      MatrixCache map = FormFrameCache.collect(frame, root, entity, transition);
      MatrixCacheEntry entry = map.get(mapKey);
      if (entry != null) {
         boolean ownFrame = space.placesOnOwnFrame();
         Matrix4f matrix = ownFrame ? entry.matrix() : entry.origin();
         if (matrix != null) {
            if (ownFrame) {
               matrix = MatrixStackUtils.stripScale(matrix);
            }

            stack.method_22903();
            MatrixStackUtils.multiply(stack, matrix);
            float distanceScale = GizmoSize.getScale(
               new Matrix4f(RenderSystem.getModelViewMatrix()).mul(stack.method_23760().method_23761()), RenderSystem.getProjectionMatrix(), viewportHeight
            );
            stack.method_22905(distanceScale, distanceScale, distanceScale);
            Draw.coolerAxes(stack, 0.25F, 0.008F);
            RenderSystem.enableDepthTest();
            stack.method_22909();
         }
      }
   }

   private static void renderAnchorGizmo(
      Map<String, IEntity> entities,
      IEntity entity,
      Matrix4f full,
      Matrix4f defaultMatrix,
      double cx,
      double cy,
      double cz,
      float transition,
      TransformSpace space,
      Matrix4f gizmoView,
      StencilMap stencilMap,
      class_4587 stack,
      FormFrameCache frame
   ) {
      Form form = entity.getForm();
      if (form != null && full != null) {
         Matrix4f matrix;
         if (space.placesOnOwnFrame()) {
            matrix = MatrixStackUtils.stripScale(full);
         } else {
            Matrix4f parent = FilmMatrices.getEntityMatrix(entities, cx, cy, cz, form.anchor.get(), defaultMatrix, transition, 0, true, frame);
            matrix = MatrixStackUtils.stripScale(parent);
            matrix.setTranslation(full.getTranslation(new Vector3f()));
         }

         stack.method_22903();
         MatrixStackUtils.multiply(stack, matrix);
         Gizmo.INSTANCE.reorientForSpace(stack, space, gizmoView, FilmMatrices.getReplayWorldAxes(entity, transition));
         if (stencilMap == null) {
            Gizmo.INSTANCE.captureVisual(stack);
         } else {
            Gizmo.INSTANCE.renderStencil(stack);
         }

         RenderSystem.enableDepthTest();
         stack.method_22909();
      }
   }

   private static void renderReplayGizmo(
      IEntity entity, double cx, double cy, double cz, float transition, TransformSpace space, Matrix4f gizmoView, StencilMap stencilMap, class_4587 stack
   ) {
      if (!((FilmGizmoEvents.Draw)FilmGizmoEvents.DRAW.invoker()).draw(FilmControllerContext.instance, stencilMap, stack)) {
         stack.method_22903();
         MatrixStackUtils.multiply(stack, FilmMatrices.getMatrixForRenderWithRotation(entity, cx, cy, cz, transition));
         Gizmo.INSTANCE.reorientForSpace(stack, space, gizmoView, FilmMatrices.getReplayWorldAxes(entity, transition));
         if (stencilMap == null) {
            Gizmo.INSTANCE.captureVisual(stack, UIReplayPropTransform.MASK);
         } else {
            Gizmo.INSTANCE.renderStencil(stack, UIReplayPropTransform.MASK);
         }

         RenderSystem.enableDepthTest();
         stack.method_22909();
      }
   }

   static void renderNameTag(IEntity entity, class_2561 text, class_4587 matrices, class_4597 vertexConsumers, int light) {
      boolean sneaking = !entity.isSneaking();
      float hitboxH = (float)entity.getPickingHitbox().h + 0.5F;
      matrices.method_22903();
      matrices.method_46416(0.0F, hitboxH, 0.0F);
      matrices.method_22907(class_310.method_1551().method_1561().method_24197());
      matrices.method_22905(-0.025F, -0.025F, 0.025F);
      Matrix4f matrix4f = matrices.method_23760().method_23761();
      class_327 textRenderer = class_310.method_1551().field_1772;
      float opacity = class_310.method_1551().field_1690.method_19343(0.25F);
      int background = (int)(opacity * 255.0F) << 24;
      float h = (float)(-textRenderer.method_27525(text) / 2);
      textRenderer.method_30882(
         text, h, 0.0F, 553648127, false, matrix4f, vertexConsumers, sneaking ? class_6415.field_33994 : class_6415.field_33993, background, light
      );
      if (sneaking) {
         textRenderer.method_30882(text, h, 0.0F, -1, false, matrix4f, vertexConsumers, class_6415.field_33993, 0, light);
      }

      matrices.method_22909();
   }
}
