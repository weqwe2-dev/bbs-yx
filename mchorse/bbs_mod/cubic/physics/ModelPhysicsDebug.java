package mchorse.bbs_mod.cubic.physics;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.render.CubicRenderer;
import mchorse.bbs_mod.cubic.render.DebugOverlay;
import mchorse.bbs_mod.cubic.render.ModelPivotFrames;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.settings.values.ui.ValueDebugElement;
import mchorse.bbs_mod.settings.values.ui.ValuePhysicsDebug;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ModelPhysicsDebug {
   private static final float EPS = 1.0E-6F;

   private ModelPhysicsDebug() {
   }

   public static void render(class_4587 stack, IModel model, ModelForm form, int age, String selectedRoot) {
      ValuePhysicsDebug config = BBSSettings.physicsDebug;
      if (config.enabled.get() && model != null && form != null) {
         ModelPhysicsCache.Compiled compiled = ModelPhysicsCache.compile(model, form);
         if (compiled != null && compiled.chains() != null && !compiled.chains().isEmpty()) {
            Map<String, CubicRenderer.PivotFrame> frames = collectFrames(model, compiled);
            if (config.xray.get()) {
               RenderSystem.disableDepthTest();
            }

            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.setShader(class_757::method_34540);
            stack.method_22903();
            if (model.isFacingFlipped()) {
               stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            }

            WindControl liveWind = form.wind.get();
            ModelPhysicsConfig.Wind wind = new ModelPhysicsConfig.Wind(
               liveWind.strength, liveWind.x, liveWind.y, liveWind.z, liveWind.turbulence, liveWind.turbulenceSpeed, liveWind.turbulenceScale, liveWind.local
            );
            Vector3f windDir = new Vector3f();
            float windMagnitude = config.wind.visible.get() ? PhysicsForces.prepareWind(wind, 1.0F, windDir) : 0.0F;
            Matrix4f matrix = new Matrix4f(stack.method_23760().method_23761());
            Matrix4f inverse = windMagnitude > 0.0F ? new Matrix4f(matrix).invert() : null;
            float unit = DebugOverlay.modelUnit(model);

            for (ModelPhysicsCache.CompiledChain chain : compiled.chains()) {
               FormBone bone = form.bones.getBone(chain.attach());
               if (bone != null && bone.physics.get().enabled) {
                  drawChain(stack, model, frames, chain, selectedRoot, config, unit);
                  if (inverse != null) {
                     drawWind(stack, model, frames, chain, selectedRoot, wind, windDir, windMagnitude, age, matrix, inverse, config, unit);
                  }
               }
            }

            stack.method_22909();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static Map<String, CubicRenderer.PivotFrame> collectFrames(IModel model, ModelPhysicsCache.Compiled compiled) {
      Set<String> wanted = new HashSet<>();

      for (ModelPhysicsCache.CompiledChain chain : compiled.chains()) {
         wanted.addAll(chain.chainRootToEnd());
         if (chain.targetBone() != null && !chain.targetBone().isEmpty()) {
            wanted.add(chain.targetBone());
         }
      }

      Map<String, CubicRenderer.PivotFrame> frames = new HashMap<>(wanted.size() * 2);
      ModelPivotFrames.collect(model, wanted, frames);
      return frames;
   }

   public static void renderStencil(class_4587 stack, IModel model, ModelForm modelForm, StencilMap stencilMap, Form form) {
      ValuePhysicsDebug config = BBSSettings.physicsDebug;
      if (config.enabled.get() && config.attach.visible.get() && model != null && modelForm != null && stencilMap != null) {
         ModelPhysicsCache.Compiled compiled = ModelPhysicsCache.compile(model, modelForm);
         if (compiled != null && compiled.chains() != null && !compiled.chains().isEmpty()) {
            Map<String, CubicRenderer.PivotFrame> frames = collectFrames(model, compiled);
            if (config.xray.get()) {
               RenderSystem.disableDepthTest();
            }

            RenderSystem.disableCull();
            RenderSystem.setShader(class_757::method_34540);
            stack.method_22903();
            if (model.isFacingFlipped()) {
               stack.method_22907(class_7833.field_40716.rotation((float) Math.PI));
            }

            class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
            float unit = DebugOverlay.modelUnit(model);

            for (ModelPhysicsCache.CompiledChain chain : compiled.chains()) {
               FormBone bone = modelForm.bones.getBone(chain.attach());
               if (bone != null && bone.physics.get().enabled && chain.targetBone() != null && !chain.targetBone().isEmpty()) {
                  Vector3f target = position(frames, chain.targetBone());
                  if (target != null) {
                     pickMarker(builder, stack, stencilMap, form, config.attach, target, unit, chain.targetBone());
                  }
               }
            }

            class_9801 built = builder.method_60794();
            if (built != null) {
               class_286.method_43433(built);
            }

            stack.method_22909();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static void pickMarker(
      class_287 builder, class_4587 stack, StencilMap stencilMap, Form form, ValueDebugElement element, Vector3f p, float unit, String bone
   ) {
      int id = stencilMap.objectIndex;
      float[] col = new float[]{(float)(id & 0xFF) / 255.0F, (float)(id >> 8 & 0xFF) / 255.0F, (float)(id >> 16 & 0xFF) / 255.0F};
      DebugOverlay.marker(builder, stack, element.shape.get(), p, unit * element.size.get(), col, 1.0F);
      stencilMap.addPicking(form, bone);
   }

   private static List<Vector3f> chainPoints(IModel model, Map<String, CubicRenderer.PivotFrame> frames, ModelPhysicsCache.CompiledChain chain) {
      List<String> ids = chain.chainRootToEnd();
      int n = ids.size();
      if (n < 1) {
         return null;
      } else {
         List<Vector3f> pts = new ArrayList<>(n + 1);

         for (int i = 0; i < n; i++) {
            Vector3f p = position(frames, ids.get(i));
            if (p == null) {
               return null;
            }

            pts.add(p);
         }

         Vector3f tip = tipPosition(model, ids, frames, chain.restLengths());
         if (tip == null) {
            return null;
         } else {
            pts.add(tip);
            return pts;
         }
      }
   }

   private static void drawChain(
      class_4587 stack,
      IModel model,
      Map<String, CubicRenderer.PivotFrame> frames,
      ModelPhysicsCache.CompiledChain chain,
      String selectedRoot,
      ValuePhysicsDebug config,
      float unit
   ) {
      List<Vector3f> pts = chainPoints(model, frames, chain);
      if (pts != null) {
         Vector3f tip = pts.get(pts.size() - 1);
         Vector3f target = chain.targetBone() != null && !chain.targetBone().isEmpty() ? position(frames, chain.targetBone()) : null;
         boolean sel = selectedRoot == null || selectedRoot.isEmpty() || chain.attach().equals(selectedRoot);
         float a = (sel ? 1.0F : 0.4F) * config.opacity.get();
         boolean rootDot = config.root.visible.get();
         boolean joints = config.joints.visible.get() && pts.size() > 2;
         boolean tipDot = config.tip.visible.get();
         boolean attachDot = target != null && config.attach.visible.get();
         boolean anyLine = config.lines.visible.get() || attachDot;
         float thickness = unit * config.lines.size.get();
         boolean boxes = anyLine && thickness > 0.0F;
         boolean anyDot = rootDot || joints || tipDot || attachDot;
         Matrix4f matrix = stack.method_23760().method_23761();
         float dash = unit * 0.12F;
         if (anyLine && !boxes) {
            class_287 lines = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
            emitLines(lines, matrix, 0.0F, dash, pts, target, a, config);
            class_9801 __bbsBuilt = lines.method_60794();
            if (__bbsBuilt != null) {
               class_286.method_43433(__bbsBuilt);
            }
         }

         if (anyDot || boxes) {
            class_287 dots = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
            if (boxes) {
               emitLines(dots, matrix, thickness, dash, pts, target, a, config);
            }

            if (rootDot) {
               DebugOverlay.marker(
                  dots, stack, config.root.shape.get(), pts.get(0), unit * config.root.size.get(), DebugOverlay.rgb(config.root.color.get()), a
               );
            }

            if (joints) {
               float[] color = DebugOverlay.rgb(config.joints.color.get());
               float radius = unit * config.joints.size.get();
               int shape = config.joints.shape.get();

               for (int i = 1; i < pts.size() - 1; i++) {
                  DebugOverlay.marker(dots, stack, shape, pts.get(i), radius, color, a);
               }
            }

            if (tipDot) {
               DebugOverlay.marker(dots, stack, config.tip.shape.get(), tip, unit * config.tip.size.get(), DebugOverlay.rgb(config.tip.color.get()), a);
            }

            if (attachDot) {
               DebugOverlay.marker(
                  dots, stack, config.attach.shape.get(), target, unit * config.attach.size.get(), DebugOverlay.rgb(config.attach.color.get()), a
               );
            }

            class_9801 __bbsBuilt = dots.method_60794();
            if (__bbsBuilt != null) {
               class_286.method_43433(__bbsBuilt);
            }
         }
      }
   }

   private static void emitLines(
      class_287 builder, Matrix4f matrix, float thickness, float dash, List<Vector3f> pts, Vector3f target, float a, ValuePhysicsDebug config
   ) {
      if (config.lines.visible.get()) {
         float[] wire = DebugOverlay.rgb(config.lines.color.get());
         boolean dashed = config.dashed.get();

         for (int i = 0; i < pts.size() - 1; i++) {
            DebugOverlay.segment(builder, matrix, thickness, dashed, dash, pts.get(i), pts.get(i + 1), wire, 0.9F * a);
         }
      }

      if (target != null && config.attach.visible.get()) {
         DebugOverlay.segment(builder, matrix, thickness, true, dash, pts.get(pts.size() - 1), target, DebugOverlay.rgb(config.attach.color.get()), 0.4F * a);
      }
   }

   private static void drawWind(
      class_4587 stack,
      IModel model,
      Map<String, CubicRenderer.PivotFrame> frames,
      ModelPhysicsCache.CompiledChain chain,
      String selectedRoot,
      ModelPhysicsConfig.Wind wind,
      Vector3f windDir,
      float windMagnitude,
      int age,
      Matrix4f matrix,
      Matrix4f inverse,
      ValuePhysicsDebug config,
      float unit
   ) {
      List<Vector3f> pts = chainPoints(model, frames, chain);
      if (pts != null && pts.size() >= 2) {
         boolean sel = selectedRoot == null || selectedRoot.isEmpty() || chain.attach().equals(selectedRoot);
         float a = (sel ? 1.0F : 0.4F) * config.opacity.get();
         float[] color = DebugOverlay.rgb(config.wind.color.get());
         Vector3f world = new Vector3f();
         Vector3f force = new Vector3f();
         List<Vector3f> tips = new ArrayList<>(pts.size());
         class_287 lines = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);

         for (int i = 1; i < pts.size(); i++) {
            Vector3f p = pts.get(i);
            matrix.transformPosition(world.set(p));
            PhysicsForces.windForceAt(windDir, windMagnitude, wind, (float)age, world, force);
            if (!wind.local()) {
               inverse.transformDirection(force);
            }

            force.mul(unit * config.wind.size.get());
            Vector3f end = new Vector3f(p).add(force);
            DebugOverlay.line(lines, matrix, p, end, color, 0.85F * a);
            tips.add(end);
         }

         class_9801 builtLines = lines.method_60794();
         if (builtLines != null) {
            class_286.method_43433(builtLines);
         }

         class_287 dots = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

         for (Vector3f end : tips) {
            DebugOverlay.marker(dots, stack, 0, end, unit * 0.05F, color, a);
         }

         class_9801 builtDots = dots.method_60794();
         if (builtDots != null) {
            class_286.method_43433(builtDots);
         }
      }
   }

   private static Vector3f tipPosition(IModel model, List<String> ids, Map<String, CubicRenderer.PivotFrame> frames, float[] lengths) {
      int n = ids.size();
      CubicRenderer.PivotFrame frame = frames.get(ids.get(n - 1));
      if (frame != null && lengths != null && lengths.length >= n) {
         Vector3f dir = tipRestDirection(model, ids);
         if (dir != null && !(dir.lengthSquared() < 1.0E-12F)) {
            Quaternionf rotation = new Quaternionf(frame.worldRotation());
            rotation.transform(dir.normalize()).mul(lengths[n - 1]);
            return new Vector3f(frame.position()).add(dir);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static Vector3f position(Map<String, CubicRenderer.PivotFrame> frames, String bone) {
      CubicRenderer.PivotFrame frame = frames.get(bone);
      return frame == null ? null : new Vector3f(frame.position());
   }

   private static Vector3f tipRestDirection(IModel model, List<String> ids) {
      PhysicsRig rig = PhysicsRig.of(model);
      return rig == null ? null : rig.tipRestDirectionLocal(ids);
   }
}
