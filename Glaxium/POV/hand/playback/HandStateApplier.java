package Glaxium.POV.hand.playback;

import Glaxium.POV.bodypart.PovBodyPartPlayback;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.RecordedHandData;
import java.util.Objects;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;

public final class HandStateApplier {
   private HandStateApplier() {
   }

   public static void inheritReplayModel(RecordedHandData var0, HandState var1, Replay var2, UIFilmPanel var3) {
      ModelForm var5 = null;
      Form var4;
      if (var0 != null && var0.baseForm.get() != null && (var4 = FormUtils.getRoot(var0.baseForm.get())) instanceof ModelForm) {
         ModelForm var6 = (ModelForm)var4;
         if (var6.model.get() != null && !var6.model.get().isBlank()) {
            var5 = var6;
         }
      }

      if (var5 == null) {
         IEntity var9 = null;
         int var8;
         if (var3 != null && (var8 = PovCameraClips.indexOfReplay(var3.getData(), var2)) >= 0) {
            var9 = var3.getController().getEntities().get(var8);
         }

         Form var10 = var9 == null ? (var2 != null ? var2.form.get() : null) : var9.getForm();
         if ((var10 == null ? null : FormUtils.getRoot(var10)) instanceof ModelForm var12 && var12.model.get() != null && !var12.model.get().isBlank()) {
            var5 = var12;
         }
      }

      if (var5 == null) {
         if (var1.model == null || var1.model.isBlank()) {
            var1.model = "player/steve";
         }
      } else {
         if (var1.model == null || var1.model.isBlank()) {
            String var14 = var5.model.get();
            var1.model = var14 != null && !var14.isBlank() ? var14 : "player/steve";
         }

         if (var1.texture == null) {
            Link var15 = var1.texture = var1.model.equals(var5.model.get()) ? var5.texture.get() : null;
         }

         if (var1.color == null && var5.color.get() != null) {
            var1.color = var5.color.get().copy();
         }

         if (var1.colorOverlay == null && var5.overlayColor.get() != null) {
            var1.colorOverlay = var5.overlayColor.get().copy();
         }

         if (var5.pose.get() != null && var1.pose.transforms.isEmpty()) {
            var1.pose.copy(var5.pose.get());
         }
      }
   }

   public static void applyForm(ModelForm var0, HandState var1, RecordedHandData var2, float var3) {
      RecordedHandData.ensureOverlays(var0);
      var0.visible.set(Boolean.valueOf(true));
      var0.model.set(var1.model != null && !var1.model.isBlank() ? var1.model : "player/steve");
      var0.texture.set(var1.texture);
      var0.color.set(var1.color != null ? var1.color.copy() : Color.white());
      var0.overlayColor.set(var1.colorOverlay != null ? var1.colorOverlay.copy() : new Color(1.0F, 1.0F, 1.0F, 0.0F));
      String var6 = "right_arm";
      String var7 = "left_arm";
      FormRenderer var8 = FormUtilsClient.getRenderer(var0);
      ModelFormRenderer var4;
      ModelInstance var5;
      if (var8 instanceof ModelFormRenderer && (var5 = (var4 = (ModelFormRenderer)var8).getModel()) != null) {
         var6 = getBone(var5.getFpMain(), var6);
         var7 = getBone(var5.getFpOffhand(), var7);
      }

      Pose var9 = var1.pose.copy();
      if (var2 != null && !var2.rightPose.isEmpty()) {
         var9.transforms.put(var6, copyPose(var1.rightPose));
      }

      if (var2 != null && !var2.leftPose.isEmpty()) {
         var9.transforms.put(var7, copyPose(var1.leftPose));
      }

      var0.pose.set(var9);
      if (!UIPovHandEditor.isActive()) {
         var2.applyPoseTracks(var0, var3);
         Form var10;
         if (var2 != null && var2.baseForm.get() != null && (var10 = FormUtils.getRoot(var2.baseForm.get())) instanceof ModelForm) {
            ModelForm var11 = (ModelForm)var10;
            syncActions(var0, var11);
            PovBodyPartPlayback.sync(var0, var11);
         }

         var2.applyBodyPartTracks(var0, var3);
         PovBodyPartPlayback.syncHoverFrame(var0);
      } else {
         Form var16 = UIPovHandEditor.getActive() != null ? UIPovHandEditor.getActive().getPreviewForm() : null;
         Form var14;
         if (var16 != null && (var14 = FormUtils.getRoot(var16)) instanceof ModelForm) {
            ModelForm var13 = (ModelForm)var14;
            syncActions(var0, var13);
            PovBodyPartPlayback.sync(var0, var13);
         } else if (var2 != null && var2.baseForm.get() != null && (var14 = FormUtils.getRoot(var2.baseForm.get())) instanceof ModelForm) {
            syncActions(var0, (ModelForm)var14);
         } else {
            syncActions(var0, null);
         }
      }
   }

   public static void syncActions(ModelForm var0, ModelForm var1) {
      if (var0 != null) {
         ActionsConfig var2 = var0.actions.get();
         if (var2 != null) {
            ActionsConfig var3 = var1 != null ? var1.actions.get() : null;
            if (var3 != null && !var3.actions.isEmpty()) {
               if (!Objects.equals(var2, var3)) {
                  var2.copy(var3);
               }
            } else {
               if (!var2.actions.isEmpty()) {
                  var2.actions.clear();
               }
            }
         }
      }
   }

   private static String getBone(ArmorSlot var0, String var1) {
      return var0 != null && var0.group != null && !var0.group.isBlank() ? var0.group : var1;
   }

   public static HandState createDefaultHandEditorState(RecordedHandData var0, Replay var1) {
      HandState var5 = new HandState();
      var5.visible = true;
      var5.rightHandVisible = true;
      var5.leftHandVisible = true;
      String var6 = null;
      Link var7 = null;
      Form var4 = UIPovHandEditor.getActive() != null ? UIPovHandEditor.getActive().getPreviewForm() : null;
      if (var4 == null && var0 != null) {
         var4 = var0.baseForm.get();
      }

      Form var3;
      if (var4 != null && (var3 = FormUtils.getRoot(var4)) instanceof ModelForm) {
         ModelForm var2 = (ModelForm)var3;
         if (var2.model.get() != null && !var2.model.get().isBlank()) {
            var6 = var2.model.get();
            var7 = var2.texture.get();
            if (var2.color.get() != null) {
               var5.color = var2.color.get().copy();
            }

            if (var2.overlayColor.get() != null) {
               var5.colorOverlay = var2.overlayColor.get().copy();
            }

            if (var2.pose.get() != null) {
               var5.pose.copy(var2.pose.get());
            }
         }
      }

      if ((var6 == null || var6.isBlank()) && var1 != null && var1.form.get() != null && (var3 = FormUtils.getRoot(var1.form.get())) instanceof ModelForm) {
         ModelForm var9 = (ModelForm)var3;
         if (var9.model.get() != null && !var9.model.get().isBlank()) {
            var6 = var9.model.get();
            var7 = var9.texture.get();
            if (var5.color == null && var9.color.get() != null) {
               var5.color = var9.color.get().copy();
            }

            if (var5.colorOverlay == null && var9.overlayColor.get() != null) {
               var5.colorOverlay = var9.overlayColor.get().copy();
            }
         }
      }

      if (var6 == null || var6.isBlank()) {
         var6 = "player/steve";
         var7 = RecordedHandData.DEFAULT_TEXTURE;
      }

      var5.model = var6;
      var5.texture = var7;
      return var5;
   }

   private static PoseTransform copyPose(PoseTransform var0) {
      PoseTransform var1 = new PoseTransform();
      var1.copy(var0);
      return var1;
   }
}
