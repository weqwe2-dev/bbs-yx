package mchorse.bbs_mod.forms.forms;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.cubic.animation.ActionsConfig;
import mchorse.bbs_mod.cubic.constraints.BoneConstraintsIO;
import mchorse.bbs_mod.cubic.ik.BoneIKIO;
import mchorse.bbs_mod.cubic.physics.BonePhysicsIO;
import mchorse.bbs_mod.cubic.physics.WindControl;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.utils.ValueBones;
import mchorse.bbs_mod.forms.forms.utils.ValueMaterials;
import mchorse.bbs_mod.forms.values.ValueActionsConfig;
import mchorse.bbs_mod.forms.values.ValueShapeKeys;
import mchorse.bbs_mod.obj.shapes.ShapeKeys;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.core.ValueLink;
import mchorse.bbs_mod.settings.values.core.ValueLinks;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.settings.values.core.ValueWindControl;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.pose.Pose;
import org.joml.Vector3f;

public class ModelForm extends Form implements IPosedForm {
   public static final Icon ICON = Icons.POSE;
   public final ValueLink texture = new ValueLink("texture", null);
   public final ValueLinks materialTextures = new ValueLinks("material_textures");
   public final ValueString model = new ValueString("model", "");
   public final ValuePose pose = new ValuePose("pose", new Pose());
   public final ValuePose poseOverlay = new ValuePose("pose_overlay", new Pose());
   public final ValueActionsConfig actions = new ValueActionsConfig("actions", new ActionsConfig());
   public final ValueColor color = new ValueColor("color", Color.white());
   public final ValueMaterials materials = new ValueMaterials("materials");
   public final ValueShapeKeys shapeKeys = new ValueShapeKeys("shape_keys", new ShapeKeys());
   public final ValueBoolean boneTracks = new ValueBoolean("bone_tracks", true);
   public final ValueBones bones = new ValueBones("bones");
   public final ValueWindControl wind = new ValueWindControl("wind", new WindControl());
   public final ValueBoolean cemSitting = new ValueBoolean("cem_sitting", false);
   public final ValueBoolean cemTamed = new ValueBoolean("cem_tamed", false);
   public final ValueBoolean cemAggressive = new ValueBoolean("cem_aggressive", false);
   public final ValueBoolean cemOnShoulder = new ValueBoolean("cem_on_shoulder", false);
   public final ValueBoolean cemBurning = new ValueBoolean("cem_burning", false);
   public final ValueBoolean cemInLava = new ValueBoolean("cem_in_lava", false);
   public final ValueBoolean cemClimbing = new ValueBoolean("cem_climbing", false);
   public final ValueBoolean cemCrawling = new ValueBoolean("cem_crawling", false);
   public final ValueFloat cemHealth = new ValueFloat("cem_health", 1.0F);
   public final transient Map<String, Link> materialTextureOverrides = new HashMap<>();
   public final transient Map<String, Color> materialColorOverrides = new HashMap<>();
   public final transient Map<String, Color> materialOverlayOverrides = new HashMap<>();
   public final transient Map<String, Float> materialLightingOverrides = new HashMap<>();
   public final transient Map<String, Integer> materialCullingOverrides = new HashMap<>();
   public final transient Map<String, Boolean> materialVisibilityOverrides = new HashMap<>();
   public final transient Map<String, Map<String, Float>> materialPbrOverrides = new HashMap<>();
   public final transient Map<String, Vector3f> ikTargetOverrides = new HashMap<>();
   public final transient Map<String, Vector3f> poleTargetOverrides = new HashMap<>();
   public final transient Map<String, Float> ikTargetWeights = new HashMap<>();
   public final transient Map<String, Float> poleTargetWeights = new HashMap<>();
   public final transient Map<String, Vector3f> physicsTargetOverrides = new HashMap<>();
   public final transient Map<String, Float> physicsTargetWeights = new HashMap<>();

   public ModelForm() {
      this.add(this.texture);
      this.materialTextures.invisible();
      this.add(this.materialTextures);
      this.add(this.model);
      this.add(this.pose);
      this.add(this.poseOverlay);
      this.syncOverlayTracks();
      this.add(this.actions);
      this.add(this.color);
      this.materials.invisible();
      this.add(this.materials);
      this.add(this.shapeKeys);
      this.boneTracks.invisible();
      this.add(this.boneTracks);
      this.bones.invisible();
      this.add(this.bones);
      this.wind.invisible();
      this.add(this.wind);
      this.add(this.cemSitting);
      this.add(this.cemTamed);
      this.add(this.cemAggressive);
      this.add(this.cemOnShoulder);
      this.add(this.cemBurning);
      this.add(this.cemInLava);
      this.add(this.cemClimbing);
      this.add(this.cemCrawling);
      this.add(this.cemHealth);
   }

   @Override
   public ValuePose getPose() {
      return this.pose;
   }

   @Override
   public ValuePose getPoseOverlay() {
      return this.poseOverlay;
   }

   @Override
   public boolean hasBoneTracks() {
      return this.boneTracks.get();
   }

   @Override
   public void fromData(BaseType data) {
      super.fromData(data);
      if (data instanceof MapType map) {
         if (map.has("constraints", 0)) {
            BoneConstraintsIO.read(map.getMap("constraints"), this.bones, false);
         }

         if (map.has("ik", 0)) {
            BoneIKIO.read(map.getMap("ik"), this.bones, false);
         }

         if (map.has("physics", 0)) {
            BonePhysicsIO.read(map.getMap("physics"), this.bones, this.wind, false);
         }
      }
   }

   @Override
   public String getDefaultDisplayName() {
      return this.model.get();
   }

   @Override
   public Icon getIcon() {
      return ICON;
   }
}
