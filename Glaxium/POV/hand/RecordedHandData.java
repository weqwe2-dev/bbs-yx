package Glaxium.POV.hand;

import Glaxium.POV.hand.editor.HandBoneUtils;
import Glaxium.POV.hand.recording.HandRecorder;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.replays.FormProperties;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValueForm;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.settings.values.ui.ValueStringKeys;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;

public final class RecordedHandData {
   public static final String DEFAULT_MODEL = "player/steve";
   public static final Link DEFAULT_TEXTURE = Link.assets("models/player/steve/steve.png");
   public final ValueForm baseForm = new ValueForm("pov_base_form");
   public final KeyframeChannel<Boolean> visible = channel("visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> model = channel("model", KeyframeFactories.STRING);
   public final KeyframeChannel<Link> texture = channel("texture", KeyframeFactories.LINK);
   public final KeyframeChannel<Color> color = channel("color", KeyframeFactories.COLOR);
   public final KeyframeChannel<Color> colorOverlay = channel("color_overlay", KeyframeFactories.COLOR);
   public final KeyframeChannel<Transform> cameraOffset = channel("camera_offset", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Pose> pose = channel("pose", KeyframeFactories.POSE);
   public final KeyframeChannel<Pose> itemPose = channel("item_pose", KeyframeFactories.POSE);
   public final KeyframeChannel<Boolean> rightHandVisible = channel("right_hand_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> leftHandVisible = channel("left_hand_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<PoseTransform> rightPose = channel("right_pose", KeyframeFactories.POSE_TRANSFORM);
   public final KeyframeChannel<PoseTransform> leftPose = channel("left_pose", KeyframeFactories.POSE_TRANSFORM);
   public final FormProperties poseTracks = new FormProperties("pov_hand_pose_tracks");
   public final FormProperties bodyPartTracks = new FormProperties("pov_bodypart_tracks");
   public final KeyframeChannel<Float> rightSwingProgress = channel("right_swing_progress", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> leftSwingProgress = channel("left_swing_progress", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> mainEquipProgress = channel("main_equip", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> offEquipProgress = channel("off_equip", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Integer> activeHand = channel("active_hand", KeyframeFactories.INTEGER);
   public final KeyframeChannel<class_1799> activeItem = channel("active_item", KeyframeFactories.ITEM_STACK);
   public final KeyframeChannel<Boolean> showUseParticles = channel("show_use_particles", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> useTime = channel("use_time", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Float> bobPhase = channel("bob_phase", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> bobStrength = channel("bob_strength", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> renderYaw = channel("render_yaw", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> renderPitch = channel("render_pitch", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> mainArm = channel("main_arm", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> worldInteraction = channel("world_interaction", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> replayInteraction = channel("replay_interaction", KeyframeFactories.BOOLEAN);
   public final ValueStringKeys disabledTracks = new ValueStringKeys("pov_disabled_tracks");
   public final HandRecorder recording = new HandRecorder();

   private static <T> KeyframeChannel<T> channel(String var0, IKeyframeFactory<T> var1) {
      return new KeyframeChannel<>("pov_hand_" + var0, var1);
   }

   public void addTo(ValueGroup var1) {
      var1.add(this.baseForm);
      var1.add(this.disabledTracks);

      for (KeyframeChannel var5 : this.getOwnedChannels()) {
         var1.add(var5);
      }

      var1.add(this.poseTracks);
      var1.add(this.bodyPartTracks);
   }

   public void initializeReplayPreset() {
      this.insertPreset();
   }

   private void insertPreset() {
      this.recording.reset();
      reset(this.rightSwingProgress, 0.0F);
      reset(this.leftSwingProgress, 0.0F);
      reset(this.mainEquipProgress, 0.0F);
      reset(this.offEquipProgress, 0.0F);
      reset(this.activeHand, 0);
      reset(this.activeItem, class_1799.field_8037);
      reset(this.showUseParticles, true);
      reset(this.useTime, 0);
      reset(this.bobPhase, 0.0F);
      reset(this.bobStrength, 0.0F);
   }

   public boolean hasRecordedData() {
      return this.recording.hasRecorded();
   }

   public void addRecordingEndKeyframes(ReplayKeyframes var1, int var2) {
      int var3 = Math.max(0, var2);

      for (KeyframeChannel var7 : this.getRecordedChannels()) {
         addEndKeyframeUntyped(var7, var3);
      }
   }

   public KeyframeChannel<PoseTransform> getOrCreatePoseTrack(String var1, HandBoneUtils.HandBones var2) {
      if (var1.equals(var2.mainRoot())) {
         return this.rightPose;
      } else {
         return var1.equals(var2.offRoot()) ? this.leftPose : this.poseTracks.register(TrackId.bone("", var1), KeyframeFactories.POSE_TRANSFORM);
      }
   }

   public KeyframeChannel<Pose> getOrCreatePoseOverlay(ModelForm var1, String var2) {
      return var1 != null && var2 != null && !var2.isBlank() ? this.poseTracks.getOrCreate(var1, var2) : null;
   }

   public void applyPoseTracks(ModelForm var1, float var2) {
      var1.pose.setRuntimeValue(null);
      var1.poseOverlay.setRuntimeValue(null);

      for (ValuePose var4 : var1.additionalOverlays) {
         var4.setRuntimeValue(null);
      }

      this.poseTracks.applyProperties(var1, var2);
   }

   public KeyframeChannel<?> getOrCreateBodyPartTrack(ModelForm var1, String var2, String var3) {
      return var1 != null && var2 != null && !var2.isBlank() && var3 != null && !var3.isBlank()
         ? this.bodyPartTracks.getOrCreate(var1, TrackId.property(var2, var3))
         : null;
   }

   public KeyframeChannel<?> getOrCreateBodyPartTrack(ModelForm var1, int var2, String var3) {
      if (var1 != null && var2 >= 0 && var1.parts.getAllTyped().size() > var2) {
         BodyPart var4 = var1.parts.getAllTyped().get(var2);
         return this.getOrCreateBodyPartTrack(var1, var4.getId(), var3);
      } else {
         return null;
      }
   }

   public void applyBodyPartTracks(ModelForm var1, float var2) {
      this.bodyPartTracks.applyProperties(var1, var2);
   }

   public KeyframeChannel<?>[] getOwnedChannels() {
      return new KeyframeChannel[]{
         this.visible,
         this.model,
         this.texture,
         this.color,
         this.colorOverlay,
         this.cameraOffset,
         this.pose,
         this.itemPose,
         this.rightHandVisible,
         this.leftHandVisible,
         this.rightPose,
         this.leftPose,
         this.rightSwingProgress,
         this.leftSwingProgress,
         this.mainEquipProgress,
         this.offEquipProgress,
         this.activeHand,
         this.activeItem,
         this.showUseParticles,
         this.useTime,
         this.bobPhase,
         this.bobStrength,
         this.renderYaw,
         this.renderPitch,
         this.mainArm,
         this.worldInteraction,
         this.replayInteraction
      };
   }

   private KeyframeChannel<?>[] getRecordedChannels() {
      return new KeyframeChannel[]{
         this.rightSwingProgress,
         this.leftSwingProgress,
         this.mainEquipProgress,
         this.offEquipProgress,
         this.activeHand,
         this.activeItem,
         this.showUseParticles,
         this.useTime,
         this.bobPhase,
         this.bobStrength,
         this.renderYaw,
         this.renderPitch
      };
   }

   private static void addEndKeyframeUntyped(KeyframeChannel<?> var0, int var1) {
      Object var3 = var0.interpolate((float)var1, null);
      if (var3 != null) {
         if (var3 instanceof Pose var4) {
            var3 = var4.copy();
         } else if (var3 instanceof Transform var5) {
            var3 = var5.copy();
         } else if (var3 instanceof Color var6) {
            var3 = var6.copy();
         }

         var0.insert((float)var1, var3);
      }
   }

   private static <T> void reset(KeyframeChannel<T> var0, T var1) {
      var0.insert(0.0F, var1);
   }

   public Form ensureBaseForm(Form var1) {
      Form var2 = this.baseForm.get();
      if (var2 != null) {
         ensureOverlays(var2);
      }

      return var2 != null ? var2 : var1;
   }

   public static void ensureOverlays(Form var0) {
      if (var0 != null) {
         int var1 = BBSSettings.recordingTransformOverlays.get();

         while (var0.additionalTransforms.size() < var1) {
            int var2 = var0.additionalTransforms.size();
            ValueTransform var3 = new ValueTransform("transform_overlay" + var2, new Transform());
            var0.additionalTransforms.add(var3);
            var0.add(var3);
         }

         if (var0 instanceof ModelForm var6) {
            var6.boneTracks.set(Boolean.valueOf(true));
            int var8 = BBSSettings.recordingPoseOverlays.get();

            while (var6.additionalOverlays.size() < var8) {
               int var4 = var6.additionalOverlays.size();
               ValuePose var5 = new ValuePose("pose_overlay" + var4, new Pose());
               var6.additionalOverlays.add(var5);
               var6.add(var5);
            }
         }

         for (BodyPart var9 : var0.parts.getAllTyped()) {
            if (var9.getForm() != null) {
               ensureOverlays(var9.getForm());
            }
         }
      }
   }

   public Pose getBasePose() {
      Form var2 = this.baseForm.get();
      Form var1;
      if (var2 != null && (var1 = FormUtils.getRoot(var2)) instanceof ModelForm) {
         ModelForm var3 = (ModelForm)var1;
         if (var3.pose.get() != null) {
            return var3.pose.get();
         }
      }

      return null;
   }
}
