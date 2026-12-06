package mchorse.bbs_mod.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.StringReader;
import mchorse.bbs_mod.forms.ITickable;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.VanillaParticleForm;
import mchorse.bbs_mod.forms.forms.utils.ParticleSettings;
import mchorse.bbs_mod.graphics.InverseView;
import mchorse.bbs_mod.particles.vanilla.VanillaParticlePreview;
import mchorse.bbs_mod.particles.vanilla.VanillaParticleScene;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.joml.Vectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2223;
import net.minecraft.class_2248;
import net.minecraft.class_2388;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_7923;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class VanillaParticleFormRenderer extends FormRenderer<VanillaParticleForm> implements ITickable {
   private static final int RENDER_GRACE_TICKS = 4;
   private static final int MAX_CATCHUP = 10;
   private Vector3d pos = new Vector3d();
   private Vector3f vel = new Vector3f();
   private Matrix3f rot = new Matrix3f();
   private int tick;
   private VanillaParticleScene scene;
   private int previewTicks;
   private int worldRenderTicks;
   private long lastPreviewTick = Long.MIN_VALUE;

   public VanillaParticleFormRenderer(VanillaParticleForm form) {
      super(form);
   }

   @Override
   protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      int size = Math.min(x2 - x1, y2 - y1) - 4;
      float x = (float)(x1 + x2 - size) / 2.0F;
      float y = (float)(y1 + y2 - size) / 2.0F;
      VanillaParticlePreview.render(context, this.form.settings.get().particle, x, y, (float)size, -1);
   }

   @Override
   protected void render3D(FormRenderingContext context) {
      super.render3D(context);
      Matrix4f matrix = new Matrix4f(InverseView.get());
      matrix.mul(RenderSystem.getModelViewMatrix());
      matrix.mul(context.stack.method_23760().method_23761());
      Vector3d translation = new Vector3d(matrix.getTranslation(Vectors.TEMP_3F));
      if (context.modelRenderer) {
         translation.add(context.camera.position);
      } else {
         class_4184 camera = class_310.method_1551().field_1773.method_19418();
         translation.add(camera.method_19326().field_1352, camera.method_19326().field_1351, camera.method_19326().field_1350);
         this.worldRenderTicks = 4;
      }

      this.pos.set(translation);
      this.vel.set(0.0F, 0.0F, 1.0F);
      this.rot.set(matrix).transform(this.vel);
      if (context.modelRenderer && !context.isPicking()) {
         this.previewTicks = 4;
         this.updatePreview(context.modelRendererTick);
         this.getScene().render(context.camera, context.getTransition());
      }
   }

   private VanillaParticleScene getScene() {
      if (this.scene == null) {
         this.scene = new VanillaParticleScene();
      }

      return this.scene;
   }

   private void updatePreview(long tick) {
      VanillaParticleScene scene = this.getScene();
      if (this.lastPreviewTick == Long.MIN_VALUE) {
         this.lastPreviewTick = tick;
      }

      long elapsed = tick - this.lastPreviewTick;
      this.lastPreviewTick = tick;
      if (elapsed > 10L) {
         scene.clear();
         elapsed = 1L;
      }

      for (long i = 0L; i < elapsed; i++) {
         scene.tick();
         this.emitTick(scene::spawn);
      }
   }

   @Override
   public void tick(IEntity entity) {
      if (this.previewTicks > 0) {
         this.previewTicks--;
      } else {
         if (this.scene != null) {
            this.scene = null;
            this.lastPreviewTick = Long.MIN_VALUE;
         }

         class_1937 world = entity.getWorld();
         if (world != null) {
            if (this.worldRenderTicks > 0) {
               this.worldRenderTicks--;
            } else {
               this.updateFromEntity(entity);
            }

            this.emitTick((effect, x, y, z, velocityX, velocityY, velocityZ) -> world.method_8466(effect, true, x, y, z, velocityX, velocityY, velocityZ));
         }
      }
   }

   private void updateFromEntity(IEntity entity) {
      Matrix4f matrix = new Matrix4f().rotateY(MathUtils.toRad(-entity.getBodyYaw()));
      matrix.mul(this.createTransform().createMatrix());
      Vector3f translation = matrix.getTranslation(new Vector3f());
      this.pos.set(entity.getX() + (double)translation.x, entity.getY() + (double)translation.y, entity.getZ() + (double)translation.z);
      this.rot.set(matrix);
      this.vel.set(0.0F, 0.0F, 1.0F);
      this.rot.transform(this.vel);
   }

   private void emitTick(VanillaParticleFormRenderer.ParticleSink sink) {
      if (!this.form.paused.get()) {
         if (this.tick <= 0) {
            this.emit(sink);
            this.tick = this.form.frequency.get();
         }

         this.tick--;
      }
   }

   private void emit(VanillaParticleFormRenderer.ParticleSink sink) {
      Matrix3f m = Matrices.TEMP_3F;
      Vector3f v = Vectors.TEMP_3F;
      Vector3f temp3f = new Vector3f();
      class_2394 effect = this.getEffect();
      float velocity = this.form.velocity.get();
      int count = this.form.count.get();

      for (int i = 0; i < count; i++) {
         float velocityX = this.vel.x * velocity;
         float velocityY = this.vel.y * velocity;
         float velocityZ = this.vel.z * velocity;
         float sh = MathUtils.toRad(this.form.scatteringYaw.get()) * (float)(Math.random() - 0.5);
         float sv = MathUtils.toRad(this.form.scatteringPitch.get()) * (float)(Math.random() - 0.5);
         m.identity().rotateY(sh).rotateX(sv).transform(v.set(velocityX, velocityY, velocityZ));
         temp3f.set(
            (Math.random() * 2.0 - 1.0) * (double)this.form.offsetX.get().floatValue(),
            (Math.random() * 2.0 - 1.0) * (double)this.form.offsetY.get().floatValue(),
            (Math.random() * 2.0 - 1.0) * (double)this.form.offsetZ.get().floatValue()
         );
         if (this.form.local.get()) {
            this.rot.transform(temp3f);
         }

         double x = this.pos.x + (double)temp3f.x;
         double y = this.pos.y + (double)temp3f.y;
         double z = this.pos.z + (double)temp3f.z;
         sink.spawn(effect, x, y, z, (double)v.x, (double)v.y, (double)v.z);
      }
   }

   private class_2394 getEffect() {
      return createEffect(this.form.settings.get(), class_310.method_1551().field_1687);
   }

   private static class_2394 createEffect(ParticleSettings settings, class_1937 world) {
      String args = settings.arguments == null ? "" : settings.arguments.trim();

      try {
         class_2396<?> type = (class_2396<?>)class_7923.field_41180.method_10223(settings.particle);
         boolean bareId = !args.isEmpty() && args.charAt(0) != '{';
         if (bareId && type == class_2398.field_11217) {
            return new class_2388(class_2398.field_11217, ((class_2248)class_7923.field_41175.method_10223(class_2960.method_60654(args))).method_9564());
         } else if (bareId && type == class_2398.field_11218) {
            return new class_2392(class_2398.field_11218, new class_1799((class_1935)class_7923.field_41178.method_10223(class_2960.method_60654(args))));
         } else {
            StringReader reader = new StringReader(settings.particle.toString() + args);
            return class_2223.method_9418(reader, world.method_30349());
         }
      } catch (Exception var6) {
         return class_2398.field_11240;
      }
   }

   @Environment(EnvType.CLIENT)
   private interface ParticleSink {
      void spawn(class_2394 var1, double var2, double var4, double var6, double var8, double var10, double var12);
   }
}
