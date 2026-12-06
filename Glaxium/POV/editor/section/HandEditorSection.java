package Glaxium.POV.editor.section;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hand.editor.HandBoneUtils;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hand.render.PovHandMatrices;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseKeyframeFactory;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Matrix4f;

public final class HandEditorSection implements PovEditorSection {
   public static final HandEditorSection INSTANCE = new HandEditorSection();

   private HandEditorSection() {
   }

   @Override
   public void fillSheets(UIPovEditor var1, boolean var2) {
      Replay var5 = var1.getReplay();
      if (var5 != null) {
         ModelForm var6 = var1.getHandEditorForm();
         ReplayKeyframes var7 = var5.keyframes;
         ReplayKeyframesPovAccess var3;
         RecordedHandData var4;
         if (var7 instanceof ReplayKeyframesPovAccess && (var4 = (var3 = (ReplayKeyframesPovAccess)var7).bbsPov$getHand()) != null) {
            RecordedHandData.ensureOverlays(var6);
            var6.model.set(this.currentModel(var1, var4));
            var6.texture.set(this.currentTexture(var1, var4));
            var6.boneTracks.set(Boolean.valueOf(true));
            ModelForm var8 = this.baseModelForm(var1, var4);
            if (!var4.color.isEmpty()) {
               var6.color.set(var4.color.interpolate((float)var1.getReplayTick(), Color.white()).copy());
            } else if (var8 != null && var8.color.get() != null) {
               var6.color.set(var8.color.get().copy());
            } else {
               var6.color.set(Color.white());
            }

            if (!var4.colorOverlay.isEmpty()) {
               var6.overlayColor.set(var4.colorOverlay.interpolate((float)var1.getReplayTick(), new Color(1.0F, 1.0F, 1.0F, 0.0F)).copy());
            } else if (var8 != null && var8.overlayColor.get() != null) {
               var6.overlayColor.set(var8.overlayColor.get().copy());
            } else {
               var6.overlayColor.set(new Color(1.0F, 1.0F, 1.0F, 0.0F));
            }

            if (var8 != null && var8.pose.get() != null) {
               var6.pose.set(var8.pose.get().copy());
            } else {
               var6.pose.set(new Pose());
            }

            UIKeyframeSheet var9 = var1.addSheetWithColor(
               "Visible",
               var4.visible,
               Icons.VISIBLE,
               UIReplaysEditor.getColor("visible"),
               var6.visible,
               () -> var4.visible.interpolate((float)var1.getReplayTick(), true)
            );
            var9.form(var6);
            UIKeyframeSheet var10 = var1.addSheetWithColor(
               "Model", var4.model, Icons.MORPH, UIReplaysEditor.getColor("model"), var6.model, () -> this.currentModel(var1, var4)
            );
            var10.form(var6);
            UIKeyframeSheet var11 = var1.addSheetWithColor(
               "Texture", var4.texture, Icons.IMAGE, UIReplaysEditor.getColor("texture"), var6.texture, () -> this.currentTexture(var1, var4)
            );
            var11.form(var6);
            UIKeyframeSheet var12 = var1.addSheetWithColor(
               "Color", var4.color, Icons.COLOR, UIReplaysEditor.getColor("color"), var6.color, () -> this.currentColor(var1, var4)
            );
            var12.form(var6);
            UIKeyframeSheet var13 = var1.createSheetWithColor(
               "Color Overlay",
               var4.colorOverlay,
               Icons.COLOR,
               UIReplaysEditor.getColor("color_overlay"),
               var6.overlayColor,
               () -> TrackCatalog.opaqueOverlaySeed(this.currentColorOverlay(var1, var4))
            );
            var13.form(var6);
            UIKeyframeSheet var14 = var1.addSheetWithColor(
               "Camera Offset",
               var4.cameraOffset,
               Icons.LAYOUT,
               UIReplaysEditor.getColor("transform"),
               () -> var4.cameraOffset.interpolate((float)var1.getReplayTick(), new Transform()).copy()
            );
            var14.form(var6);
            Pose var15 = var6.pose.get() != null ? var6.pose.get() : new Pose();
            UIKeyframeSheet var16 = var1.createSheetWithColor(
               "Pose",
               var4.pose,
               Icons.POSE,
               UIReplaysEditor.getColor("pose"),
               var6.pose,
               () -> var4.pose.interpolate((float)var1.getReplayTick(), var15).copy()
            );
            var16.form(var6);
            if (BBSSettings.recordingOverlays.get()) {
               String var17 = "pose_overlay";
               KeyframeChannel var18 = var4.getOrCreatePoseOverlay(var6, var17);
               if (var18 != null) {
                  UIKeyframeSheet var19 = new UIKeyframeSheet(var17, IKey.constant(var17), UIReplaysEditor.getColor(var17), var18, var6.poseOverlay);
                  var19.icon(Icons.POSE).form(var6);
                  var19.seed(() -> var18.interpolate((float)var1.getReplayTick(), new Pose()).copy());
                  var19.setParent(var16);
                  var1.addPendingSheet(var19);
               }

               int var45 = BBSSettings.recordingPoseOverlays.get();

               for (int var20 = 0; var20 < var45; var20++) {
                  String var21 = "pose_overlay" + var20;
                  KeyframeChannel var22 = var4.getOrCreatePoseOverlay(var6, var21);
                  BaseValueBasic var23 = FormUtils.getProperty(var6, var21);
                  if (var22 != null && var23 != null) {
                     UIKeyframeSheet var24 = new UIKeyframeSheet(var21, IKey.constant(var21), UIReplaysEditor.getColor(var21), var22, var23);
                     var24.icon(Icons.POSE).form(var6);
                     var24.seed(() -> var22.interpolate((float)var1.getReplayTick(), new Pose()).copy());
                     var24.setParent(var16);
                     var1.addPendingSheet(var24);
                  }
               }
            }

            int var30 = 0;
            String var44 = this.currentModel(var1, var4);
            var6.model.set(var44);
            ModelInstance var46 = ModelFormRenderer.getModel(var6);
            if ((var46 == null || var46.getModel() == null) && var8 != null) {
               var46 = ModelFormRenderer.getModel(var8);
            }

            if ((var46 == null || var46.getModel() == null)
               && BBSModClient.getModels() != null
               && ((var46 = BBSModClient.getModels().getModel(var44)) == null || var46.getModel() == null)) {
               var46 = BBSModClient.getModels().getModel("player/steve");
            }

            HandBoneUtils.HandBones var47 = HandBoneUtils.collect(var46);
            LinkedHashMap var48 = new LinkedHashMap();

            for (Entry var51 : var47.depths().entrySet()) {
               String var52 = (String)var51.getKey();
               KeyframeChannel var25 = var4.getOrCreatePoseTrack(var52, var47);
               String var26 = TrackId.bone("", var52).toKey();
               UIKeyframeSheet var27 = this.createBoneSheet(var1, var26, var52, var25, var30++);
               if (var46 != null && var46.getModel() != null) {
                  String var28 = var46.getModel().getParentGroupKey(var52);
                  UIKeyframeSheet var29 = (UIKeyframeSheet)var48.get(var28);
                  var27.setParent(var29 != null ? var29 : var16);
               } else {
                  var27.setParent(var16);
               }

               var48.put(var52, var27);
            }

            UIKeyframeSheet var50 = var1.createSheetWithColor(
               "Item Pose",
               var4.itemPose,
               Icons.BLOCK,
               UIReplaysEditor.getColor("pose"),
               var6.pose,
               () -> var4.itemPose.interpolate((float)var1.getReplayTick(), var15).copy()
            );
            var50.form(var6);
            var1.addSheetWithColor(
               "World Interaction",
               var4.worldInteraction,
               Icons.BLOCK,
               UIReplaysEditor.getColor("world_interaction"),
               () -> var4.worldInteraction.interpolate((float)var1.getReplayTick(), false)
            );
            var1.addSheetWithColor(
               "Replay Interaction",
               var4.replayInteraction,
               Icons.FILM,
               UIReplaysEditor.getColor("replay_interaction"),
               () -> var4.replayInteraction.interpolate((float)var1.getReplayTick(), false)
            );
            var1.addSheetWithColor(
               "Right Hand Visible",
               var4.rightHandVisible,
               Icons.VISIBLE,
               UIReplaysEditor.getColor("visible"),
               () -> var4.rightHandVisible.interpolate((float)var1.getReplayTick(), true)
            );
            var1.addSheetWithColor(
               "Left Hand Visible",
               var4.leftHandVisible,
               Icons.VISIBLE,
               UIReplaysEditor.getColor("visible"),
               () -> var4.leftHandVisible.interpolate((float)var1.getReplayTick(), false)
            );
            var30 = var1.addSheet("Off Hand Item", var5.keyframes.offHand, Icons.BLOCK, var30);
            var30 = var1.addSheet("Right Swing", var4.rightSwingProgress, Icons.MAIN_HANDLE, var30);
            var30 = var1.addSheet("Left Swing", var4.leftSwingProgress, Icons.LEFT_HANDLE, var30);
            var30 = var1.addSheet("Main Equip", var4.mainEquipProgress, Icons.MAIN_HANDLE, var30);
            var30 = var1.addSheet("Offhand Equip", var4.offEquipProgress, Icons.LEFT_HANDLE, var30);
            var30 = var1.addSheet("Active Use Hand", var4.activeHand, Icons.POINTER, var30);
            var30 = var1.addSheet("Active Use Item", var4.activeItem, Icons.BLOCK, var30);
            var30 = var1.addSheet("Show Particles", var4.showUseParticles, Icons.BUBBLE, var30);
            var30 = var1.addSheet("Use Time", var4.useTime, Icons.TIME, var30);
            var30 = var1.addSheet("Bob Phase", var4.bobPhase, Icons.CURVES, var30);
            var30 = var1.addSheet("Bob Strength", var4.bobStrength, Icons.CURVES, var30);
            var30 = var1.addSheet("Render Yaw", var4.renderYaw, Icons.SPHERE, var30);
            var30 = var1.addSheet("Render Pitch", var4.renderPitch, Icons.SPHERE, var30);
            var1.addSheet("Left-handed Main Arm", var4.mainArm, Icons.LIMB, var30);
         }
      }
   }

   public boolean pick(UIPovEditor var1, UIContext var2, Area var3) {
      if (var1.isVisible() && var1.isHandSection() && var1.getReplay() != null) {
         if (!(var1.getReplay().keyframes instanceof ReplayKeyframesPovAccess var8)) {
            return false;
         } else {
            RecordedHandData var9 = var8.bbsPov$getHand();
            if (var9 == null) {
               return false;
            } else {
               String var6 = var2.mouseButton == 0 && !var9.itemPose.isEmpty() ? PovHandPicking.pickItem(var2, var3) : null;
               if (var6 != null) {
                  var1.selectClosestKeyframe(var9.itemPose);
                  if (var1.keyframeEditor.editor instanceof UIPoseKeyframeFactory var17) {
                     var17.poseEditor.selectBone(var6);
                  }

                  return true;
               } else {
                  String var5 = var2.mouseButton == 0 ? PovHandPicking.getPickedBone() : null;
                  if (var5 == null) {
                     return false;
                  } else {
                     KeyframeChannel var12 = null;
                     int var13 = BBSSettings.recordingPoseOverlays.get();

                     for (int var14 = var13 - 1; var14 >= 0; var14--) {
                        KeyframeChannel var15 = var9.poseTracks.get(TrackId.property("", "pose_overlay" + var14));
                        if (var15 != null && !var15.isEmpty()) {
                           var12 = var15;
                           break;
                        }
                     }

                     KeyframeChannel var4;
                     if (var12 == null && (var4 = var9.poseTracks.get(TrackId.property("", "pose_overlay"))) != null && !var4.isEmpty()) {
                        var12 = var4;
                     }

                     KeyframeChannel var18 = var12 != null ? var12 : var9.pose;
                     var1.selectClosestKeyframe(var18);
                     if (var1.keyframeEditor.editor instanceof UIPoseKeyframeFactory var16) {
                        var16.poseEditor.selectBone(var5);
                     }

                     return true;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   public void reloadModel(UIPovEditor var1) {
      ReplayKeyframesPovAccess var2;
      RecordedHandData var3;
      ReplayKeyframes var4;
      if (var1.getReplay() != null
         && (var4 = var1.getReplay().keyframes) instanceof ReplayKeyframesPovAccess
         && (var3 = (var2 = (ReplayKeyframesPovAccess)var4).bbsPov$getHand()) != null) {
         var1.getHandEditorForm().model.set(this.currentModel(var1, var3));
         var1.getHandEditorForm().texture.set(this.currentTexture(var1, var3));
         ModelForm var5 = this.baseModelForm(var1, var3);
         if (var5 != null && var5.pose.get() != null) {
            var1.getHandEditorForm().pose.set(var5.pose.get().copy());
         }
      }

      if (var1.isHandSection()) {
         var1.refreshSheets(false);
      }
   }

   public String currentModel(UIPovEditor var1, RecordedHandData var2) {
      String var4 = var2.model.interpolate((float)var1.getReplayTick(), null);
      ModelForm var3;
      if ((var4 == null || var4.isBlank()) && (var3 = this.baseModelForm(var1, var2)) != null) {
         var4 = var3.model.get();
      }

      return var4 != null && !var4.isBlank() ? var4 : "player/steve";
   }

   public Link currentTexture(UIPovEditor var1, RecordedHandData var2) {
      Link var4 = var2.texture.interpolate((float)var1.getReplayTick(), null);
      if (var4 != null) {
         return var4;
      } else {
         ModelForm var5 = this.baseModelForm(var1, var2);
         String var6 = this.currentModel(var1, var2);
         Link var3;
         if (var5 != null && var6.equals(var5.model.get()) && (var3 = var5.texture.get()) != null) {
            return var3;
         } else {
            var1.getHandEditorForm().model.set(this.currentModel(var1, var2));
            ModelInstance var7 = ModelFormRenderer.getModel(var1.getHandEditorForm());
            Link var8 = var7 == null ? null : var7.getTexture();
            return var8 == null ? RecordedHandData.DEFAULT_TEXTURE : var8;
         }
      }
   }

   public Color currentColor(UIPovEditor var1, RecordedHandData var2) {
      Color var3;
      if (var2 != null && !var2.color.isEmpty() && (var3 = var2.color.interpolate((float)var1.getReplayTick(), null)) != null) {
         return var3.copy();
      } else {
         ModelForm var4 = this.baseModelForm(var1, var2);
         return var4 != null && var4.color.get() != null ? var4.color.get().copy() : Color.white();
      }
   }

   public Color currentColorOverlay(UIPovEditor var1, RecordedHandData var2) {
      Color var3;
      if (var2 != null && !var2.colorOverlay.isEmpty() && (var3 = var2.colorOverlay.interpolate((float)var1.getReplayTick(), null)) != null) {
         return var3.copy();
      } else {
         ModelForm var4 = this.baseModelForm(var1, var2);
         return var4 != null && var4.overlayColor.get() != null ? var4.overlayColor.get().copy() : new Color(1.0F, 1.0F, 1.0F, 0.0F);
      }
   }

   public ModelForm baseModelForm(UIPovEditor var1, RecordedHandData var2) {
      Form var3;
      if (var2 != null && var2.baseForm.get() != null && (var3 = FormUtils.getRoot(var2.baseForm.get())) instanceof ModelForm) {
         ModelForm var4 = (ModelForm)var3;
         if (var4.model.get() != null && !var4.model.get().isBlank()) {
            return var4;
         }
      }

      return this.replayModelForm(var1);
   }

   private ModelForm replayModelForm(UIPovEditor var1) {
      IEntity var4 = var1.getFilmPanel().getController().getCurrentEntity();
      Form var3 = var4 == null ? null : var4.getForm();
      if ((var3 == null || var3 instanceof ModelForm var6 && (var6.model.get() == null || var6.model.get().isBlank())) && var1.getReplay() != null) {
         var3 = var1.getReplay().form.get();
      }

      if ((var3 == null ? null : FormUtils.getRoot(var3)) instanceof ModelForm var5 && var5.model.get() != null && !var5.model.get().isBlank()) {
         return var5;
      }

      return null;
   }

   public UIKeyframeSheet createBoneSheet(UIPovEditor var1, String var2, String var3, KeyframeChannel<PoseTransform> var4, int var5) {
      ModelForm var6 = var1.getHandEditorForm();
      int var7 = UIKeyframeEditor.COLORS[var5 % UIKeyframeEditor.COLORS.length];
      PoseTransform var8 = var6.pose.get() != null && var6.pose.get().get(var3) != null ? copyPose(var6.pose.get().get(var3)) : new PoseTransform();
      ValueTransform var9 = new ValueTransform(var2, copyPose(var8));
      UIKeyframeSheet var10 = new UIKeyframeSheet(var2, IKey.constant(var3), var7, var4, var9, true);
      var10.icon(Icons.LIMB);
      var10.form(var6);
      var10.seed(() -> copyPose(var4.interpolate((float)var1.getReplayTick(), var8)));
      var1.addPendingSheet(var10);
      return var10;
   }

   public boolean getWorldMatrix(UIPovEditor var1, Matrix4f var2) {
      String var4 = var1.getGizmoBone();
      Matrix4f var3 = var4 == null ? null : PovHandMatrices.getFull(var4);
      if (var3 == null) {
         return false;
      } else {
         var2.set(var3);
         return true;
      }
   }

   private boolean hasPoseKeys(UIPovEditor var1, RecordedHandData var2, String var3) {
      KeyframeChannel var4 = this.boneTrack(var1, var2, var3);
      if (var2.pose.isEmpty() && (var4 == null || var4.isEmpty())) {
         for (KeyframeChannel var6 : var2.poseTracks.tracks.values()) {
            if (var6.getId().startsWith("pose_overlay") && !var6.isEmpty()) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private KeyframeChannel<?> boneTrack(UIPovEditor var1, RecordedHandData var2, String var3) {
      HandBoneUtils.HandBones var4 = HandBoneUtils.collect(ModelFormRenderer.getModel(var1.getHandEditorForm()));
      if (var3.equals(var4.mainRoot())) {
         return var2.rightPose;
      } else {
         return var3.equals(var4.offRoot()) ? var2.leftPose : var2.poseTracks.get(TrackId.bone("", var3));
      }
   }

   private static PoseTransform copyPose(PoseTransform var0) {
      PoseTransform var1 = new PoseTransform();
      var1.copy(var0);
      return var1;
   }
}
