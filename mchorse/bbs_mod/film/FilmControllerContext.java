package mchorse.bbs_mod.film;

import java.util.Map;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FilmControllerContext {
   public static final FilmControllerContext instance = new FilmControllerContext();
   public Map<String, IEntity> entities;
   public IEntity entity;
   public Replay replay;
   public class_4184 camera;
   public class_4587 stack;
   public class_4597 consumers;
   public StencilMap map;
   public float transition;
   public int color;
   public float shadowRadius;
   public FilmTarget gizmoTarget = FilmTarget.NONE;
   public Matrix4f gizmoView;
   public float gizmoViewportHeight;
   public String bone2;
   public TransformSpace space2 = TransformSpace.LOCAL;
   public String nameTag = "";
   public boolean relative;

   private FilmControllerContext() {
   }

   private void reset() {
      this.map = null;
      this.shadowRadius = 0.0F;
      this.color = -1;
      this.gizmoTarget = FilmTarget.NONE;
      this.gizmoView = null;
      this.gizmoViewportHeight = 0.0F;
      this.bone2 = null;
      this.space2 = TransformSpace.LOCAL;
      this.nameTag = "";
      this.relative = false;
   }

   public FilmControllerContext setup(Map<String, IEntity> entities, IEntity entity, Replay replay, WorldRenderContext context) {
      this.reset();
      this.entities = entities;
      this.entity = entity;
      this.replay = replay;
      this.camera = context.camera();
      this.stack = context.matrixStack();
      this.consumers = context.consumers();
      this.transition = context.tickCounter().method_60637(false);
      return this;
   }

   public FilmControllerContext setup(
      Map<String, IEntity> entities, IEntity entity, Replay replay, class_4184 camera, class_4587 stack, class_4597 consumers, float transition
   ) {
      this.reset();
      this.entities = entities;
      this.entity = entity;
      this.replay = replay;
      this.camera = camera;
      this.stack = stack;
      this.consumers = consumers;
      this.transition = transition;
      return this;
   }

   public FilmControllerContext transition(float transition) {
      this.transition = transition;
      return this;
   }

   public FilmControllerContext stencil(StencilMap map) {
      this.map = map;
      return this;
   }

   public FilmControllerContext shadow(boolean shadow, float shadowRadius) {
      this.shadowRadius = shadow ? shadowRadius : 0.0F;
      return this;
   }

   public FilmControllerContext shadow(float shadowRadius) {
      this.shadowRadius = shadowRadius;
      return this;
   }

   public FilmControllerContext color(int overlayColor) {
      this.color = overlayColor;
      return this;
   }

   public FilmControllerContext gizmoTarget(FilmTarget target) {
      this.gizmoTarget = target == null ? FilmTarget.NONE : target;
      return this;
   }

   public FilmControllerContext gizmoView(Matrix4f view) {
      this.gizmoView = view;
      return this;
   }

   public FilmControllerContext gizmoViewportHeight(float height) {
      this.gizmoViewportHeight = height;
      return this;
   }

   public FilmControllerContext bone2(String bone, TransformSpace space) {
      this.bone2 = bone;
      this.space2 = space == null ? TransformSpace.LOCAL : space;
      return this;
   }

   public FilmControllerContext nameTag(String nameTag) {
      this.nameTag = nameTag;
      return this;
   }

   public FilmControllerContext relative(boolean relative) {
      this.relative = relative;
      return this;
   }
}
