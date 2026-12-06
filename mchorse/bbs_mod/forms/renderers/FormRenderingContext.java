package mchorse.bbs_mod.forms.renderers;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

@Environment(EnvType.CLIENT)
public class FormRenderingContext {
   public FormRenderType type;
   public IEntity entity;
   public class_4587 stack;
   public class_4587 world;
   public int light;
   public int overlay;
   public float transition;
   public final Camera camera = new Camera();
   public StencilMap stencilMap;
   public boolean ui;
   public int color;
   public boolean modelRenderer;
   public long modelRendererTick;

   public FormRenderingContext set(FormRenderType type, IEntity entity, class_4587 stack, int light, int overlay, float transition) {
      this.type = type == null ? FormRenderType.ENTITY : type;
      this.entity = entity;
      this.stack = stack;
      if (this.world == null) {
         this.world = new class_4587();
      } else {
         while (!this.world.method_22911()) {
            this.world.method_22909();
         }

         this.world.method_34426();
      }

      this.light = light;
      this.overlay = overlay;
      this.transition = transition;
      this.stencilMap = null;
      this.ui = false;
      this.color = -1;
      if (entity != null && (this.type == FormRenderType.ENTITY || this.type == FormRenderType.MODEL_BLOCK)) {
         double x = Lerps.lerp(entity.getPrevX(), entity.getX(), (double)transition);
         double y = Lerps.lerp(entity.getPrevY(), entity.getY(), (double)transition);
         double z = Lerps.lerp(entity.getPrevZ(), entity.getZ(), (double)transition);
         float bodyYaw = Lerps.lerp(entity.getPrevBodyYaw(), entity.getBodyYaw(), transition);
         this.world.method_22904(x, y, z);
         this.world.method_22907(class_7833.field_40716.rotationDegrees(-bodyYaw));
      }

      return this;
   }

   public FormRenderingContext camera(Camera camera) {
      this.camera.copy(camera);
      this.camera.updateView();
      return this;
   }

   public FormRenderingContext camera(class_4184 camera) {
      this.camera.position.set(camera.method_19326().field_1352, camera.method_19326().field_1351, camera.method_19326().field_1350);
      this.camera.rotation.set(MathUtils.toRad(-camera.method_19329()), MathUtils.toRad(camera.method_19330()), 0.0F);
      this.camera.fov = MathUtils.toRad((float)((Integer)class_310.method_1551().field_1690.method_41808().method_41753()).intValue());
      this.camera.view.identity().rotate(camera.method_23767());
      return this;
   }

   public FormRenderingContext stencilMap(StencilMap stencilMap) {
      this.stencilMap = stencilMap;
      return this;
   }

   public FormRenderingContext inUI() {
      this.ui = true;
      return this;
   }

   public FormRenderingContext color(int color) {
      this.color = color;
      return this;
   }

   public FormRenderingContext modelRenderer(long tick) {
      this.modelRenderer = true;
      this.modelRendererTick = tick;
      return this;
   }

   public float getTransition() {
      return this.transition;
   }

   public boolean isPicking() {
      return this.stencilMap != null;
   }

   public int getPickingIndex() {
      return this.stencilMap == null ? -1 : this.stencilMap.objectIndex;
   }
}
