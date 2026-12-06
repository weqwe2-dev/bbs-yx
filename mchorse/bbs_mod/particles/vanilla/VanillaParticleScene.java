package mchorse.bbs_mod.particles.vanilla;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.mixin.client.CameraInvoker;
import mchorse.bbs_mod.mixin.client.ParticleManagerInvoker;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1059;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3999;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_757;
import net.minecraft.class_765;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3d;

@Environment(EnvType.CLIENT)
public class VanillaParticleScene {
   private static final class_3999[] SHEETS = new class_3999[]{class_3999.field_17827, class_3999.field_17828, class_3999.field_17830, class_3999.field_17829};
   private static final int ORIGIN_HEIGHT = 32;
   private static final int MAX_PARTICLES = 4096;
   private static boolean rendering;
   private final List<class_703> particles = new ArrayList<>();
   private final class_4184 camera = new class_4184();
   private final Vector3d origin = new Vector3d();

   public static boolean isRendering() {
      return rendering;
   }

   public void clear() {
      this.particles.clear();
   }

   public void spawn(class_2394 effect, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
      class_310 mc = class_310.method_1551();
      class_638 world = mc.field_1687;
      if (world != null && this.particles.size() < 4096) {
         if (this.particles.isEmpty()) {
            this.updateOrigin(mc, world);
         }

         class_703 particle = ((ParticleManagerInvoker)mc.field_1713)
            .bbs$createParticle(effect, this.origin.x + x, this.origin.y + y, this.origin.z + z, velocityX, velocityY, velocityZ);
         if (particle != null) {
            this.particles.add(particle);
         }
      }
   }

   private void updateOrigin(class_310 mc, class_638 world) {
      class_1297 anchor = mc.method_1560();
      double x = anchor == null ? 0.0 : anchor.method_23317();
      double z = anchor == null ? 0.0 : anchor.method_23321();
      this.origin.set(x, (double)(world.method_31600() + 32), z);
   }

   public void tick() {
      Iterator<class_703> it = this.particles.iterator();

      while (it.hasNext()) {
         class_703 particle = it.next();

         try {
            particle.method_3070();
         } catch (Exception var4) {
            particle.method_3085();
         }

         if (!particle.method_3086()) {
            it.remove();
         }
      }
   }

   public void render(Camera previewCamera, float transition) {
      if (!this.particles.isEmpty()) {
         class_310 mc = class_310.method_1551();
         CameraInvoker standIn = (CameraInvoker)this.camera;
         standIn.bbs$setPos(this.origin.x + previewCamera.position.x, this.origin.y + previewCamera.position.y, this.origin.z + previewCamera.position.z);
         standIn.bbs$setRotation(MathUtils.toDeg(previewCamera.rotation.y), -MathUtils.toDeg(previewCamera.rotation.x));
         Matrix4f previousModelView = new Matrix4f(RenderSystem.getModelViewMatrix());
         applyModelView(previewCamera.view);
         class_765 lightmap = mc.field_1773.method_22974();
         lightmap.method_3316();
         float[] color = RenderSystem.getShaderColor();
         float previousR = color[0];
         float previousG = color[1];
         float previousB = color[2];
         float previousA = color[3];
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         rendering = true;

         try {
            this.renderSheets(transition);
         } finally {
            rendering = false;
            RenderSystem.setShaderColor(previousR, previousG, previousB, previousA);
            lightmap.method_3315();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            applyModelView(previousModelView);
         }
      }
   }

   private static void applyModelView(Matrix4f matrix) {
      Matrix4fStack modelView = RenderSystem.getModelViewStack();
      modelView.pushMatrix();
      modelView.identity();
      modelView.mul(matrix);
      RenderSystem.applyModelViewMatrix();
      modelView.popMatrix();
   }

   private void renderSheets(float transition) {
      class_289 tessellator = class_289.method_1348();
      boolean culling = GlStateManager.CULL.field_5072.field_5051;
      RenderSystem.disableCull();

      for (class_3999 sheet : SHEETS) {
         if (this.hasSheet(sheet)) {
            RenderSystem.setShader(class_757::method_34546);
            RenderSystem.setShaderTexture(0, sheet == class_3999.field_17827 ? class_1059.field_5275 : class_1059.field_17898);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            class_287 builder = tessellator.method_60827(class_5596.field_27382, class_290.field_1584);

            for (class_703 particle : this.particles) {
               if (particle.method_18122() == sheet) {
                  try {
                     particle.method_3074(builder, this.camera, transition);
                  } catch (Exception var12) {
                     particle.method_3085();
                  }
               }
            }

            class_9801 built = builder.method_60794();
            if (built != null) {
               class_286.method_43433(built);
            }
         }
      }

      if (culling) {
         RenderSystem.enableCull();
      }
   }

   private boolean hasSheet(class_3999 sheet) {
      for (class_703 particle : this.particles) {
         if (particle.method_18122() == sheet) {
            return true;
         }
      }

      return false;
   }
}
