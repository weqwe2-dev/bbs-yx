package mchorse.bbs_mod.ui.particles;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.InverseView;
import mchorse.bbs_mod.particles.ParticleScheme;
import mchorse.bbs_mod.particles.components.expiration.ParticleComponentKillPlane;
import mchorse.bbs_mod.particles.emitter.ParticleEmitter;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.UIModelRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIParticleSchemeRenderer extends UIModelRenderer {
   public ParticleEmitter emitter;
   private static class_1043 whiteLightmapTexture;
   private Vector3f vector = new Vector3f(0.0F, 0.0F, 0.0F);

   private static int getWhiteLightmapTextureId() {
      if (whiteLightmapTexture == null) {
         whiteLightmapTexture = new class_1043(16, 16, false);
         class_1011 image = whiteLightmapTexture.method_4525();

         for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
               image.method_4305(x, y, -1);
            }
         }

         whiteLightmapTexture.method_4524();
      }

      return whiteLightmapTexture.method_4624();
   }

   public UIParticleSchemeRenderer() {
      this.emitter = new ParticleEmitter();
   }

   public void setScheme(ParticleScheme scheme) {
      this.emitter = new ParticleEmitter();
      this.emitter.setScheme(scheme);
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      if (this.emitter != null && this.emitter.scheme != null) {
         String label = this.emitter.particles.size() + "P - " + this.emitter.age + "A";
         context.batcher.textShadow(label, (float)(this.area.ex() - 4 - context.batcher.getFont().getWidth(label)), (float)(this.area.ey() - 12));
      }
   }

   @Override
   protected void update() {
      super.update();
      if (this.emitter != null) {
         this.emitter.rotation.identity();
         this.emitter.update();
      }
   }

   @Override
   protected void renderUserModel(UIContext context) {
      if (this.emitter != null && this.emitter.scheme != null) {
         this.emitter.setupCameraProperties(this.camera);
         this.emitter.rotation.identity();
         class_4587 stack = context.batcher.getContext().method_51448();
         stack.method_22903();
         stack.method_34426();
         stack.method_34425(new Matrix4f(InverseView.get()).invert());
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderTexture(2, getWhiteLightmapTextureId());
         this.emitter.render(class_290.field_1584, class_757::method_34546, stack, class_4608.field_21444, context.getTransition(), true);
         RenderSystem.disableDepthTest();
         RenderSystem.disableBlend();
         stack.method_22909();
         ParticleComponentKillPlane plane = this.emitter.scheme.get(ParticleComponentKillPlane.class);
         if (plane.a != 0.0F || plane.b != 0.0F || plane.c != 0.0F) {
            this.renderPlane(context, plane.a, plane.b, plane.c, plane.d);
         }
      }
   }

   private void renderPlane(UIContext context, float a, float b, float c, float d) {
      Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
      float alpha = 0.5F;
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      this.calculate(0.0F, 0.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      this.calculate(0.0F, 1.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      this.calculate(1.0F, 0.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      this.calculate(1.0F, 0.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      this.calculate(0.0F, 1.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      this.calculate(1.0F, 1.0F, a, b, c, d);
      builder.method_22918(matrix, this.vector.x, this.vector.y, this.vector.z).method_22915(0.0F, 1.0F, 0.0F, 0.5F);
      RenderSystem.setShader(class_757::method_34540);
      RenderSystem.disableCull();
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      RenderSystem.enableCull();
   }

   private void calculate(float i, float j, float a, float b, float c, float d) {
      float radius = 5.0F;
      if (b != 0.0F) {
         this.vector.x = -5.0F + 10.0F * i;
         this.vector.z = -5.0F + 10.0F * j;
         this.vector.y = (a * this.vector.x + c * this.vector.z + d) / -b;
      } else if (a != 0.0F) {
         this.vector.y = -5.0F + 10.0F * i;
         this.vector.z = -5.0F + 10.0F * j;
         this.vector.x = (b * this.vector.y + c * this.vector.z + d) / -a;
      } else if (c != 0.0F) {
         this.vector.x = -5.0F + 10.0F * i;
         this.vector.y = -5.0F + 10.0F * j;
         this.vector.z = (b * this.vector.y + a * this.vector.x + d) / -c;
      }
   }

   @Override
   protected void renderGrid(UIContext context) {
      super.renderGrid(context);
      if (UIBaseMenu.shouldRenderAxes()) {
         Draw.coolerAxes(context.batcher.getContext().method_51448(), 1.0F, 0.005F);
      }
   }
}
