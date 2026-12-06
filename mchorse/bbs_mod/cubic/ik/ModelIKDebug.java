package mchorse.bbs_mod.cubic.ik;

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
import mchorse.bbs_mod.settings.values.ui.ValueIKDebug;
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
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class ModelIKDebug {
   private ModelIKDebug() {
   }

   public static void render(class_4587 stack, IModel model, ModelForm form, String selectedTip) {
      ValueIKDebug config = BBSSettings.ikDebug;
      if (config.enabled.get() && model != null && form != null) {
         ModelIKCache.Compiled compiled = ModelIKCache.compile(model, form);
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

            float unit = DebugOverlay.modelUnit(model);

            for (ModelIKCache.CompiledChain chain : compiled.chains()) {
               FormBone bone = form.bones.getBone(chain.tip());
               if (bone != null && bone.ik.get().enabled) {
                  drawChain(stack, frames, chain, selectedTip, config, unit);
               }
            }

            stack.method_22909();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static Map<String, CubicRenderer.PivotFrame> collectFrames(IModel model, ModelIKCache.Compiled compiled) {
      Set<String> wanted = new HashSet<>();

      for (ModelIKCache.CompiledChain chain : compiled.chains()) {
         wanted.add(chain.target());
         wanted.addAll(chain.chainRootToEffector());
         if (chain.poleTarget() != null && !chain.poleTarget().isEmpty()) {
            wanted.add(chain.poleTarget());
         }
      }

      Map<String, CubicRenderer.PivotFrame> frames = new HashMap<>(wanted.size() * 2);
      ModelPivotFrames.collect(model, wanted, frames, null, true);
      return frames;
   }

   public static void renderStencil(class_4587 stack, IModel model, ModelForm modelForm, StencilMap stencilMap, Form form) {
      ValueIKDebug config = BBSSettings.ikDebug;
      boolean targets = config.target.visible.get();
      boolean poles = config.pole.visible.get();
      if (config.enabled.get() && (targets || poles) && model != null && modelForm != null && stencilMap != null) {
         ModelIKCache.Compiled compiled = ModelIKCache.compile(model, modelForm);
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

            for (ModelIKCache.CompiledChain chain : compiled.chains()) {
               FormBone bone = modelForm.bones.getBone(chain.tip());
               if (bone != null && bone.ik.get().enabled) {
                  if (targets) {
                     Vector3f goal = position(frames, chain.target());
                     if (goal != null) {
                        pickMarker(builder, stack, stencilMap, form, config.target, goal, unit, chain.target());
                     }
                  }

                  if (poles && chain.poleTarget() != null && !chain.poleTarget().isEmpty()) {
                     Vector3f pole = position(frames, chain.poleTarget());
                     if (pole != null) {
                        pickMarker(builder, stack, stencilMap, form, config.pole, pole, unit, chain.poleTarget());
                     }
                  }
               }
            }

            class_9801 __bbsBuilt = builder.method_60794();
            if (__bbsBuilt != null) {
               class_286.method_43433(__bbsBuilt);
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

   private static void drawChain(
      class_4587 stack, Map<String, CubicRenderer.PivotFrame> frames, ModelIKCache.CompiledChain chain, String selectedTip, ValueIKDebug config, float unit
   ) {
      List<String> ids = chain.chainRootToEffector();
      int n = ids.size();
      if (n >= 2) {
         List<Vector3f> pts = new ArrayList<>(n);

         for (int i = 0; i < n; i++) {
            Vector3f p = position(frames, ids.get(i));
            if (p == null) {
               return;
            }

            pts.add(p);
         }

         Vector3f target = position(frames, chain.target());
         if (target != null) {
            Vector3f pole = chain.poleTarget() != null && !chain.poleTarget().isEmpty() ? position(frames, chain.poleTarget()) : null;
            Vector3f tip = pts.get(n - 1);
            boolean sel = selectedTip == null || selectedTip.isEmpty() || chain.tip().equals(selectedTip);
            float a = (sel ? 1.0F : 0.4F) * config.opacity.get();
            boolean joints = config.joints.visible.get();
            boolean tipDot = config.tip.visible.get();
            boolean targetDot = config.target.visible.get();
            boolean poleDot = pole != null && config.pole.visible.get();
            boolean anyLine = config.lines.visible.get() || targetDot || poleDot;
            float thickness = unit * config.lines.size.get();
            boolean boxes = anyLine && thickness > 0.0F;
            boolean anyDot = joints || tipDot || targetDot || poleDot;
            Matrix4f matrix = stack.method_23760().method_23761();
            float dash = unit * 0.12F;
            if (anyLine && !boxes) {
               class_287 lines = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
               emitLines(lines, matrix, 0.0F, dash, pts, target, pole, a, config);
               class_9801 __bbsBuilt = lines.method_60794();
               if (__bbsBuilt != null) {
                  class_286.method_43433(__bbsBuilt);
               }
            }

            if (anyDot || boxes) {
               class_287 dots = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
               if (boxes) {
                  emitLines(dots, matrix, thickness, dash, pts, target, pole, a, config);
               }

               if (joints) {
                  float[] color = DebugOverlay.rgb(config.joints.color.get());
                  float radius = unit * config.joints.size.get();
                  int shape = config.joints.shape.get();

                  for (int i = 0; i < n - 1; i++) {
                     DebugOverlay.marker(dots, stack, shape, pts.get(i), radius, color, a);
                  }
               }

               if (tipDot) {
                  DebugOverlay.marker(dots, stack, config.tip.shape.get(), tip, unit * config.tip.size.get(), DebugOverlay.rgb(config.tip.color.get()), a);
               }

               if (targetDot) {
                  DebugOverlay.marker(
                     dots, stack, config.target.shape.get(), target, unit * config.target.size.get(), DebugOverlay.rgb(config.target.color.get()), a
                  );
               }

               if (poleDot) {
                  DebugOverlay.marker(dots, stack, config.pole.shape.get(), pole, unit * config.pole.size.get(), DebugOverlay.rgb(config.pole.color.get()), a);
               }

               class_9801 __bbsBuilt = dots.method_60794();
               if (__bbsBuilt != null) {
                  class_286.method_43433(__bbsBuilt);
               }
            }
         }
      }
   }

   private static void emitLines(
      class_287 builder, Matrix4f matrix, float thickness, float dash, List<Vector3f> pts, Vector3f target, Vector3f pole, float a, ValueIKDebug config
   ) {
      if (config.lines.visible.get()) {
         float[] wire = DebugOverlay.rgb(config.lines.color.get());
         boolean dashed = config.dashed.get();

         for (int i = 0; i < pts.size() - 1; i++) {
            DebugOverlay.segment(builder, matrix, thickness, dashed, dash, pts.get(i), pts.get(i + 1), wire, 0.9F * a);
         }
      }

      if (config.target.visible.get()) {
         DebugOverlay.segment(builder, matrix, thickness, true, dash, pts.get(pts.size() - 1), target, DebugOverlay.rgb(config.target.color.get()), 0.4F * a);
      }

      if (pole != null && config.pole.visible.get()) {
         DebugOverlay.segment(builder, matrix, thickness, true, dash, pts.get(1), pole, DebugOverlay.rgb(config.pole.color.get()), 0.4F * a);
      }
   }

   private static Vector3f position(Map<String, CubicRenderer.PivotFrame> frames, String bone) {
      CubicRenderer.PivotFrame frame = frames.get(bone);
      return frame == null ? null : new Vector3f(frame.position());
   }
}
