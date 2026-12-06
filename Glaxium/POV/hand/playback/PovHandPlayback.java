package Glaxium.POV.hand.playback;

import Glaxium.POV.PovAddon;
import Glaxium.POV.actions.camera.CameraShakeApplier;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.PovItemPose;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map.Entry;
import mchorse.bbs_mod.client.renderer.LivePlayerItemUse;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_759;
import net.minecraft.class_7833;
import net.minecraft.class_4597.class_4598;
import org.lwjgl.opengl.GL11;

public final class PovHandPlayback {
   private static HandPlaybackSession active;
   private static boolean reportedFailure;
   public static boolean suppressFormTransform = false;

   private PovHandPlayback() {
   }

   public static boolean isSuppressFormTransform() {
      return suppressFormTransform || UIPovHandEditor.isActive() || isActive();
   }

   public static boolean isSuppressFormTransform(Form var0) {
      return var0 != null && FormUtils.getRoot(var0) == var0 ? isSuppressFormTransform() : false;
   }

   public static boolean isHandActive(float var0) {
      class_310 var3 = class_310.method_1551();
      class_746 var4 = var3.field_1724;
      PovPlaybackContext.Frame var5 = PovPlaybackContext.getActive(var0);
      UIFilmPanel var2 = var5 == null ? PovReplaySettings.getFilmPanel() : null;
      if (var5 != null && !var3.field_1690.method_31044().method_31034()) {
         return false;
      } else if (var4 != null && (var5 != null || var2 != null)) {
         Replay var1;
         if (var5 != null) {
            if (!var5.clip().hands.get()) {
               return false;
            }

            var1 = var5.replay();
         } else {
            if (var2.getData() == null) {
               return false;
            }

            boolean var8 = UIPovHandEditor.isActive();
            int var9 = var2.getController().getPovMode();
            if (!var8 && (var9 == 1 || var9 == 2)) {
               return false;
            }

            boolean var7 = var9 == 6 || var8;
            if (var7) {
               var1 = var2.replayEditor != null ? var2.replayEditor.getReplay() : null;
               if (var1 == null && var8 && UIPovHandEditor.getActive() != null) {
                  var1 = UIPovHandEditor.getActive().getReplay();
               }
            } else {
               Film var14 = var2.getData();
               PovCameraClip var15 = PovCameraClips.resolve(
                  var14,
                  (float)var2.getCursor() + (!var8 && var2.getRunner() != null && var2.getRunner().isRunning() ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F)
               );
               if (var15 == null || !var15.hands.get()) {
                  return false;
               }

               var1 = PovCameraClips.resolveReplay(var14, var15);
            }
         }

         return var1 != null && var1.keyframes instanceof ReplayKeyframesPovAccess;
      } else {
         return false;
      }
   }

   public static HandState resolveActiveState(float var0) {
      if (active != null) {
         return active.state;
      } else {
         class_310 var4 = class_310.method_1551();
         PovPlaybackContext.Frame var5 = PovPlaybackContext.getActive(var0);
         UIFilmPanel var3 = var5 == null ? PovReplaySettings.getFilmPanel() : null;
         if (var5 != null && !var4.field_1690.method_31044().method_31034()) {
            return null;
         } else if (var5 == null && var3 == null) {
            return null;
         } else {
            float var1;
            Replay var2;
            if (var5 != null) {
               if (!var5.clip().hands.get()) {
                  return null;
               }

               var2 = var5.replay();
               var1 = var5.replayTick();
            } else {
               if (var3.getData() == null) {
                  return null;
               }

               int var8 = var3.getController().getPovMode();
               boolean var9 = UIPovHandEditor.isActive();
               if (!var9 && (var8 == 1 || var8 == 2)) {
                  return null;
               }

               boolean var10 = var8 == 6 || var9;
               Film var11 = var3.getData();
               int var12 = var3.getCursor();
               boolean var13 = !var9 && var3.getRunner() != null && var3.getRunner().isRunning();
               float var7 = var13 ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
               if (var10) {
                  var2 = var3.replayEditor != null ? var3.replayEditor.getReplay() : null;
                  if (var2 == null && var9 && UIPovHandEditor.getActive() != null) {
                     var2 = UIPovHandEditor.getActive().getReplay();
                  }
               } else {
                  PovCameraClip var15 = PovCameraClips.resolve(var11, (float)var12 + var7);
                  if (var15 == null || !var15.hands.get()) {
                     return null;
                  }

                  var2 = PovCameraClips.resolveReplay(var11, var15);
               }

               if (var2 == null) {
                  return null;
               }

               var1 = (float)var2.getTick(var12) + var7;
            }

            if (!(var2.keyframes instanceof ReplayKeyframesPovAccess var17)) {
               return null;
            }

            RecordedHandData var18 = var17.bbsPov$getHand();
            return var18 == null ? null : HandSampler.sample(var18, var2.keyframes, var1);
         }
      }
   }

   public static boolean begin(float var0) {
      if (active != null) {
         end();
      }

      class_310 var7 = class_310.method_1551();
      class_746 var8 = var7.field_1724;
      PovPlaybackContext.Frame var9 = PovPlaybackContext.getActive(var0);
      UIFilmPanel var6 = var9 == null ? PovReplaySettings.getFilmPanel() : null;
      if (var9 != null && !var7.field_1690.method_31044().method_31034()) {
         return false;
      } else if (var8 != null && (var9 != null || var6 != null)) {
         float var2;
         boolean var3;
         float var4;
         Replay var5;
         if (var9 != null) {
            if (!var9.clip().hands.get()) {
               return false;
            }

            var5 = var9.replay();
            var4 = var9.replayTick();
            var3 = !var9.controller().paused;
            var2 = var3 ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
         } else {
            boolean var11 = UIPovHandEditor.isActive();
            int var12 = var6.getController().getPovMode();
            if (!var11 && (var12 == 1 || var12 == 2)) {
               return false;
            }

            boolean var13 = var12 == 6 || var11;
            Film var14 = var6.getData();
            int var15 = var6.getCursor();
            var3 = !var11 && var6.getRunner() != null && var6.getRunner().isRunning();
            var2 = var3 ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
            if (var13) {
               var5 = var6.replayEditor != null ? var6.replayEditor.getReplay() : null;
               if (var5 == null && var11 && UIPovHandEditor.getActive() != null) {
                  var5 = UIPovHandEditor.getActive().getReplay();
               }
            } else {
               PovCameraClip var17 = PovCameraClips.resolve(var14, (float)var15 + var2);
               if (var17 == null || !var17.hands.get()) {
                  return false;
               }

               var5 = PovCameraClips.resolveReplay(var14, var17);
            }

            if (var5 == null) {
               return false;
            }

            var4 = (float)var5.getTick(var15) + var2;
         }

         if (!(var5.keyframes instanceof ReplayKeyframesPovAccess var20)) {
            return false;
         }

         RecordedHandData var21 = var20.bbsPov$getHand();
         HandState var1;
         if (UIPovHandEditor.isActive()) {
            var1 = HandStateApplier.createDefaultHandEditorState(var21, var5);
         } else {
            var1 = var21 == null ? null : HandSampler.sample(var21, var5.keyframes, var4);
            if (var1 == null) {
               return false;
            }

            HandStateApplier.inheritReplayModel(var21, var1, var5, var6);
         }

         if (var9 != null) {
            LivePlayerItemUse.endFrame();
         }

         HandPlaybackSession var22 = new HandPlaybackSession(var8, var7.field_1773.field_4012, var1, var21, var4, var3, var2);

         try {
            var22.apply(var5);
            active = var22;
            if (!PovHandPicking.isStencilPass()) {
               PovHandMatrices.clear();
               PovHandPicking.clearItemBounds();
            }

            reportedFailure = false;
            return true;
         } catch (Throwable var18) {
            var22.restore();
            if (!reportedFailure) {
               PovAddon.LOGGER.error("Couldn't prepare BBS POV hand playback", var18);
               reportedFailure = true;
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean render(class_759 var0, float var1, class_4587 var2, class_4598 var3, class_746 var4, int var5) {
      HandPlaybackSession var6 = active;
      if (var6 == null || var6.player != var4) {
         return false;
      } else if (!var6.state.visible) {
         var3.method_22993();
         end();
         return true;
      } else {
         var2.method_22903();

         try {
            CameraShakeApplier.apply(var2, var1);
            MatrixStackUtils.applyTransform(var2, var6.state.cameraOffset);
            int var7 = GL11.glGetInteger(36006);
            int var8 = GL11.glGetInteger(36010);
            int[] var9 = new int[4];
            GL11.glGetIntegerv(2978, var9);
            var0.method_22976(var6.getItemRenderTickDelta(), var2, var3, var4, var5);
            var3.method_22993();
            GlStateManager._glBindFramebuffer(36009, var7);
            GlStateManager._glBindFramebuffer(36008, var8);
            RenderSystem.viewport(var9[0], var9[1], var9[2], var9[3]);
            if (PovHandPicking.isStencilPass()) {
               var6.renderBodyParts(var5, PovHandPicking.getStencilMap());
            } else {
               var6.renderBodyParts(var5);
            }
         } finally {
            var2.method_22909();
            end();
         }

         return true;
      }
   }

   public static void applyBob(class_4587 var0, float var1) {
      HandPlaybackSession var2 = active;
      if (var2 != null && var2.state != null && var1 > 0.0F) {
         applyBob(var0, var2.state, var1);
      }
   }

   public static void applyBob(class_4587 var0, HandState var1, float var2) {
      if (var1 != null && !(var2 <= 0.0F)) {
         float var3 = -var1.bobPhase;
         float var4 = var1.bobStrength * var2;
         float var5 = class_3532.method_15374(var3 * (float) Math.PI);
         float var6 = class_3532.method_15362(var3 * (float) Math.PI);
         var0.method_46416(var5 * var4 * 0.5F, -Math.abs(var6 * var4), 0.0F);
         var0.method_22907(class_7833.field_40718.rotationDegrees(var5 * var4 * 3.0F));
         var0.method_22907(class_7833.field_40714.rotationDegrees(Math.abs(class_3532.method_15362(var3 * (float) Math.PI - 0.2F) * var4) * 5.0F));
      }
   }

   public static void applyTransforms(class_4587 var0) {
      HandPlaybackSession var1 = active;
      if (var1 != null) {
         var0.method_22903();
         CameraShakeApplier.apply(var0, class_310.method_1551().method_60646() != null ? class_310.method_1551().method_60646().method_60637(false) : 0.0F);
         MatrixStackUtils.applyTransform(var0, var1.state.cameraOffset);
      }
   }

   public static void popTransforms(class_4587 var0) {
      var0.method_22909();
   }

   public static float getCurrentItemRenderTickDelta(float var0) {
      HandPlaybackSession var1 = active;
      return var1 == null ? var0 : var1.getItemRenderTickDelta();
   }

   public static void end() {
      HandPlaybackSession var0 = active;
      active = null;
      if (var0 != null) {
         var0.restore();
      }
   }

   public static boolean isActive() {
      return active != null;
   }

   public static HandState getActiveState() {
      return active != null ? active.state : null;
   }

   public static boolean shouldRenderModelHand(class_1268 var0) {
      HandPlaybackSession var1 = active;
      return var1 == null || (var0 == class_1268.field_5808 ? var1.state.rightHandVisible : var1.state.leftHandVisible);
   }

   public static boolean shouldRenderArm(class_1306 var0) {
      HandPlaybackSession var1 = active;
      return var1 == null || (var0 == class_1306.field_6183 ? var1.state.rightHandVisible : var1.state.leftHandVisible);
   }

   public static Pose getRenderPose() {
      HandPlaybackSession var0 = active;
      return var0 == null ? null : var0.renderPose;
   }

   public static PoseTransform getItemPose(boolean var0) {
      HandPlaybackSession var1 = active;
      if (var1 == null) {
         return new PoseTransform();
      } else {
         String var2 = PovItemPose.bone(var0, var1.state.mainArm);
         return PovItemPose.transform(var1.state.itemPose, var2);
      }
   }

   public static String getItemBone(boolean var0) {
      HandPlaybackSession var1 = active;
      return var1 == null ? null : PovItemPose.bone(var0, var1.state.mainArm);
   }

   public static void useCapturedPose(Pose var0) {
      HandPlaybackSession var1 = active;
      if (var1 != null && var0 != null) {
         var1.renderPose = var0.copy();
      }
   }

   public static void renderBodyPartsForPicking(int var0, StencilMap var1) {
      HandPlaybackSession var2 = active;
      if (var2 != null) {
         var2.renderBodyParts(var0, var1);
      }
   }

   public static void renderBodyParts(int var0) {
      HandPlaybackSession var1 = active;
      if (var1 != null) {
         var1.renderBodyParts(var0);
      }
   }

   public static float getActiveTransition() {
      HandPlaybackSession var0 = active;
      return var0 != null ? var0.transition : 0.0F;
   }

   public static float getArmFix(class_1306 var0) {
      HandPlaybackSession var1 = active;
      if (var1 == null) {
         return 0.0F;
      } else {
         float var2 = 0.0F;
         String var3 = var0 == class_1306.field_6183 ? "right_arm" : "left_arm";
         PoseTransform var4 = var1.state != null ? (var0 == class_1306.field_6183 ? var1.state.rightPose : var1.state.leftPose) : null;
         if (var4 != null && var4.fix > 0.0F) {
            var2 = Math.max(var2, var4.fix);
         }

         if (var1.state != null && var1.state.pose != null) {
            var2 = Math.max(var2, getPoseFixForArm(var1.state.pose, var3));
         }

         if (var1.povForm != null) {
            if (var1.povForm.pose.get() != null) {
               var2 = Math.max(var2, getPoseFixForArm(var1.povForm.pose.get(), var3));
            }

            if (var1.povForm.poseOverlay.get() != null) {
               var2 = Math.max(var2, getPoseFixForArm(var1.povForm.poseOverlay.get(), var3));
            }

            for (ValuePose var6 : var1.povForm.additionalOverlays) {
               if (var6.get() != null) {
                  var2 = Math.max(var2, getPoseFixForArm(var6.get(), var3));
               }
            }
         }

         return class_3532.method_15363(var2, 0.0F, 1.0F);
      }
   }

   private static float getPoseFixForArm(Pose var0, String var1) {
      if (var0 != null && !var0.transforms.isEmpty()) {
         float var2 = 0.0F;

         for (Entry var4 : var0.transforms.entrySet()) {
            String var5 = (String)var4.getKey();
            PoseTransform var6 = (PoseTransform)var4.getValue();
            if (var6 != null && var6.fix > 0.0F && (var5.equals(var1) || var5.startsWith(var1) || var5.contains(var1))) {
               var2 = Math.max(var2, var6.fix);
            }
         }

         return var2;
      } else {
         return 0.0F;
      }
   }

   public static float getHandFix(class_1268 var0) {
      HandPlaybackSession var1 = active;
      if (var1 != null && var1.player != null) {
         class_1306 var2 = var0 == class_1268.field_5808 ? var1.player.method_6068() : var1.player.method_6068().method_5928();
         return getArmFix(var2);
      } else {
         return 0.0F;
      }
   }

   public static void applyHandAnimations(class_4587 var0, class_1268 var1) {
      HandPlaybackSession var2 = active;
      if (var2 != null && var2.state != null) {
         float var3 = getHandFix(var1);
         float var4 = 1.0F - var3;
         if (!(var4 <= 0.0F)) {
            float var5 = var2.state.viewPitch - var2.state.renderPitch;
            float var6 = var2.state.viewYaw - var2.state.renderYaw;
            var0.method_22907(class_7833.field_40714.rotationDegrees(var5 * 0.1F * var4));
            var0.method_22907(class_7833.field_40716.rotationDegrees(var6 * 0.1F * var4));
            applyBob(var0, var2.state, var4);
         }
      }
   }
}
