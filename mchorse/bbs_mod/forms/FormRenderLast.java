package mchorse.bbs_mod.forms;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class FormRenderLast {
   private static final List<FormRenderLast.Postponed> postponed = new ArrayList<>();
   private static boolean active;

   public static boolean isActive() {
      return active && !BBSRendering.isIrisShadowPass();
   }

   public static boolean open() {
      if (active) {
         return false;
      } else {
         active = true;
         return true;
      }
   }

   public static void close(boolean opened) {
      if (opened) {
         active = false;
         flush();
      }
   }

   public static boolean suspend() {
      boolean wasActive = active;
      active = false;
      return wasActive;
   }

   public static void restore(boolean wasActive) {
      active = wasActive;
   }

   public static boolean postpone(Form form, FormRenderingContext context) {
      if (form != null && form.renderLast.get() && isActive() && !context.isPicking()) {
         postponed.add(new FormRenderLast.Postponed(form, context));
         return true;
      } else {
         return false;
      }
   }

   private static void flush() {
      if (!postponed.isEmpty()) {
         List<FormRenderLast.Postponed> forms = new ArrayList<>(postponed);
         postponed.clear();
         RenderSystem.enableDepthTest();
         RenderSystem.enableBlend();

         for (FormRenderLast.Postponed form : forms) {
            form.render();
         }

         RenderSystem.disableBlend();
         RenderSystem.disableDepthTest();
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Postponed {
      private final Form form;
      private final FormRenderType type;
      private final IEntity entity;
      private final Matrix4f position;
      private final Matrix3f normal;
      private final Matrix4f worldPosition;
      private final Matrix3f worldNormal;
      private final int light;
      private final int overlay;
      private final int color;
      private final float transition;
      private final Camera camera = new Camera();

      private Postponed(Form form, FormRenderingContext context) {
         class_4665 entry = context.stack.method_23760();
         class_4665 world = context.world == null ? null : context.world.method_23760();
         this.form = form;
         this.type = context.type;
         this.entity = context.entity;
         this.position = new Matrix4f(entry.method_23761());
         this.normal = new Matrix3f(entry.method_23762());
         this.worldPosition = world == null ? null : new Matrix4f(world.method_23761());
         this.worldNormal = world == null ? null : new Matrix3f(world.method_23762());
         this.light = context.light;
         this.overlay = context.overlay;
         this.color = context.color;
         this.transition = context.transition;
         this.camera.copy(context.camera);
      }

      private void render() {
         class_4587 stack = new class_4587();
         stack.method_23760().method_23761().set(this.position);
         stack.method_23760().method_23762().set(this.normal);
         FormRenderingContext context = new FormRenderingContext()
            .set(this.type, this.entity, stack, this.light, this.overlay, this.transition)
            .camera(this.camera)
            .color(this.color);
         if (this.worldPosition != null) {
            context.world.method_23760().method_23761().set(this.worldPosition);
            context.world.method_23760().method_23762().set(this.worldNormal);
         }

         FormUtilsClient.render(this.form, context);
      }
   }
}
