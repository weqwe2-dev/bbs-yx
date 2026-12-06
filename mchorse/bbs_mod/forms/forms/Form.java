package mchorse.bbs_mod.forms.forms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.FormPropertyAliases;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.ITickable;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.forms.states.AnimationState;
import mchorse.bbs_mod.forms.states.AnimationStates;
import mchorse.bbs_mod.forms.states.StatePlayer;
import mchorse.bbs_mod.forms.values.ValueAnchor;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.settings.values.base.BaseValueGroup;
import mchorse.bbs_mod.settings.values.core.StableIds;
import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.settings.values.ui.ValueStringKeys;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1309;
import net.minecraft.class_5134;

public abstract class Form extends ValueGroup {
   public static final String DISABLED_ALL = "*";
   public final ValueBoolean visible = new ValueBoolean("visible", true);
   public final ValueBoolean pickable = new ValueBoolean("pickable", true);
   public final ValueStringKeys disabledTracks = new ValueStringKeys("disabled_tracks");
   public final ValueString trackName = new ValueString("track_name", "");
   public final ValueFloat lighting = new ValueFloat("lighting", 1.0F);
   public final ValueColor overlayColor = new ValueColor("color_overlay", new Color(1.0F, 1.0F, 1.0F, 0.0F));
   public final ValueInt renderLayer = new ValueInt("render_layer", 0);
   public final ValueBoolean renderLast = new ValueBoolean("render_last", false);
   public static final int LAYER_AUTO = 0;
   public static final int LAYER_SOLID = 1;
   public static final int LAYER_CUTOUT = 2;
   public static final int LAYER_TRANSLUCENT = 3;
   public final ValueString name = new ValueString("name", "");
   public final ValueTransform transform = new ValueTransform("transform", new Transform());
   public final ValueTransform transformOverlay = new ValueTransform("transform_overlay", new Transform());
   public final ValueFloat uiScale = new ValueFloat("uiScale", 1.0F);
   public final ValueAnchor anchor = new ValueAnchor("anchor", new Anchor());
   public final ValueBoolean shaderShadow = new ValueBoolean("shaderShadow", true);
   public final ValueBoolean additiveColor = new ValueBoolean("additive_color", false);
   public final List<ValueTransform> additionalTransforms = new ArrayList<>();
   public final List<ValuePose> additionalOverlays = new ArrayList<>();
   public final ValueBoolean hitbox = new ValueBoolean("hitbox", false);
   public final ValueFloat hitboxWidth = new ValueFloat("hitboxWidth", 0.5F);
   public final ValueFloat hitboxHeight = new ValueFloat("hitboxHeight", 1.8F);
   public final ValueFloat hitboxSneakMultiplier = new ValueFloat("hitboxSneakMultiplier", 0.9F);
   public final ValueFloat hitboxEyeHeight = new ValueFloat("hitboxEyeHeight", 0.9F);
   public final ValueFloat hp = new ValueFloat("hp", 20.0F);
   public final ValueFloat speed = new ValueFloat("movement_speed", 0.1F);
   public final ValueFloat stepHeight = new ValueFloat("step_height", 0.5F);
   public final ValueInt hotkey = new ValueInt("keybind", 0);
   public final BodyPartManager parts = new BodyPartManager("parts");
   public final AnimationStates states = new AnimationStates("states");
   protected Object renderer;
   protected String cachedID;
   private final List<StatePlayer> statePlayers = new ArrayList<>();
   private int poseVersion;

   public int getPoseVersion() {
      this.syncOverlayTracks();
      return this.poseVersion;
   }

   public void bumpPoseVersion() {
      this.poseVersion++;
   }

   @Override
   public void postNotify(BaseValue value, int flag) {
      this.poseVersion++;
      super.postNotify(value, flag);
   }

   public Form() {
      super("");
      this.disabledTracks.invisible();
      this.trackName.invisible();
      this.name.invisible();
      this.uiScale.invisible();
      this.shaderShadow.invisible();
      this.additiveColor.invisible();
      this.pickable.invisible();
      this.renderLayer.invisible();
      this.renderLast.invisible();
      this.add(this.visible);
      this.add(this.pickable);
      this.add(this.disabledTracks);
      this.add(this.trackName);
      this.add(this.lighting);
      this.add(this.overlayColor);
      this.add(this.renderLayer);
      this.add(this.renderLast);
      this.add(this.name);
      this.add(this.transform);
      this.add(this.transformOverlay);
      this.syncOverlayTracks();
      this.add(this.uiScale);
      this.add(this.anchor);
      this.add(this.shaderShadow);
      this.add(this.additiveColor);
      this.hitbox.invisible();
      this.hitboxWidth.invisible();
      this.hitboxHeight.invisible();
      this.hitboxSneakMultiplier.invisible();
      this.hitboxEyeHeight.invisible();
      this.add(this.hitbox);
      this.add(this.hitboxWidth);
      this.add(this.hitboxHeight);
      this.add(this.hitboxSneakMultiplier);
      this.add(this.hitboxEyeHeight);
      this.hp.invisible();
      this.speed.invisible();
      this.stepHeight.invisible();
      this.add(this.hp);
      this.add(this.speed);
      this.add(this.stepHeight);
      this.hotkey.invisible();
      this.add(this.hotkey);
      this.add(this.parts);
      this.add(this.states);
   }

   public final void syncOverlayTracks() {
      int transforms = BBSSettings.recordingTransformOverlays == null ? 0 : BBSSettings.recordingTransformOverlays.get();
      int poses = this instanceof IPosedForm && super.get("pose") != null && BBSSettings.recordingPoseOverlays != null
         ? BBSSettings.recordingPoseOverlays.get()
         : 0;
      boolean changed = this.additionalTransforms.size() != transforms || this.additionalOverlays.size() != poses;

      while (this.additionalTransforms.size() > transforms) {
         this.remove(this.additionalTransforms.remove(this.additionalTransforms.size() - 1));
      }

      while (this.additionalOverlays.size() > poses) {
         this.remove(this.additionalOverlays.remove(this.additionalOverlays.size() - 1));
      }

      while (this.additionalTransforms.size() < transforms) {
         ValueTransform value = new ValueTransform("transform_overlay" + this.additionalTransforms.size(), new Transform());
         this.additionalTransforms.add(value);
         this.add(value);
      }

      while (this.additionalOverlays.size() < poses) {
         ValuePose value = new ValuePose("pose_overlay" + this.additionalOverlays.size(), new Pose());
         this.additionalOverlays.add(value);
         this.add(value);
      }

      if (changed) {
         this.bumpPoseVersion();
      }
   }

   @Override
   public List<BaseValue> getAll() {
      this.syncOverlayTracks();
      return super.getAll();
   }

   @Override
   public BaseValue get(String key) {
      this.syncOverlayTracks();
      return super.get(key);
   }

   @Override
   public BaseValueBasic getBasic(String key) {
      this.syncOverlayTracks();
      return super.getBasic(key);
   }

   @Override
   public void copy(BaseValueGroup group) {
      this.syncOverlayTracks();
      super.copy(group);
   }

   public Object getRenderer() {
      return this.renderer;
   }

   public void setRenderer(Object renderer) {
      this.renderer = renderer;
   }

   public Form getParentForm() {
      for (BaseValue parentValue = this.getParent(); parentValue != null; parentValue = parentValue.getParent()) {
         if (parentValue instanceof Form) {
            return (Form)parentValue;
         }
      }

      return null;
   }

   public boolean findState(int hotkey, IStateFoundCallback callback) {
      if (callback == null) {
         return false;
      } else {
         for (AnimationState state : this.states.getAllTyped()) {
            if (state.keybind.get() == hotkey) {
               callback.acceptState(this, state);
               return true;
            }
         }

         return false;
      }
   }

   public void clearStatePlayers() {
      this.statePlayers.clear();
   }

   public void playState(AnimationState state) {
      if (state != null) {
         if (state.looping.get()) {
            for (StatePlayer statePlayer : this.statePlayers) {
               if (statePlayer.getState() == state) {
                  statePlayer.expire();
                  return;
               }
            }
         }

         this.statePlayers.add(new StatePlayer(state));
      }
   }

   public void playState(String stateId) {
      this.playState(this.states.getById(stateId));
   }

   public void playMain() {
      this.clearStatePlayers();
      this.playState(this.states.getMainRandom());
   }

   public void applyStates(float transition) {
      if (!this.statePlayers.isEmpty()) {
         this.poseVersion++;
      }

      for (StatePlayer statePlayer : this.statePlayers) {
         statePlayer.assignValues(this, transition);
      }
   }

   public void unapplyStates() {
      if (!this.statePlayers.isEmpty()) {
         this.poseVersion++;
      }

      for (StatePlayer statePlayer : this.statePlayers) {
         statePlayer.resetValues(this);
      }
   }

   public void onMorph(class_1309 entity) {
      float hp = this.hp.get();
      float speed = this.speed.get();
      float stepHeight = this.stepHeight.get();
      if (hp != 20.0F) {
         entity.method_5996(class_5134.field_23716).method_6192((double)hp);
         entity.method_6033(hp);
      }

      if (speed != 0.1F) {
         entity.method_5996(class_5134.field_23719).method_6192((double)speed);
      }

      if (stepHeight != 0.5F) {
         entity.method_5996(class_5134.field_47761).method_6192((double)stepHeight);
      }
   }

   public void onDemorph(class_1309 entity) {
      entity.method_5996(class_5134.field_23716).method_6192(20.0);
      entity.method_6033(20.0F);
      entity.method_5996(class_5134.field_23719).method_6192(0.1F);
      entity.method_5996(class_5134.field_47761).method_6192(0.5);
   }

   public String getFormId() {
      if (this.cachedID == null) {
         this.cachedID = BBSMod.getForms().getType(this).toString();
      }

      return this.cachedID;
   }

   public String getFormIdOrName() {
      String name = this.name.get();
      return name.isEmpty() ? this.getFormId() : name;
   }

   public Icon getIcon() {
      return Icons.GEAR;
   }

   public final String getDisplayName() {
      String name = this.name.get();
      return !name.isEmpty() ? name : this.getDefaultDisplayName();
   }

   protected String getDefaultDisplayName() {
      return this.getFormId();
   }

   public String getTrackName(String property) {
      String custom = this.trackName.get();
      if (property.isEmpty()) {
         return custom;
      } else {
         TrackId track = TrackId.parse(property);
         String last;
         if (track == null) {
            int slash = property.lastIndexOf(47);
            last = slash == -1 ? property : property.substring(slash + 1);
         } else {
            last = track.label();
         }

         boolean address = StableIds.isStableId(last) || StringUtils.isInteger(last);
         String leaf = address ? "" : last;
         String owner = this.getTrackLabel();
         if (owner.isEmpty()) {
            return leaf;
         } else {
            return leaf.isEmpty() ? owner : owner + "/" + leaf;
         }
      }
   }

   public String getTrackLabel() {
      String custom = this.trackName.get();
      if (!custom.isEmpty()) {
         return custom;
      } else {
         List<String> names = new ArrayList<>();

         for (Form form = this; form.getParentForm() != null; form = form.getParentForm()) {
            names.add(form.getDisplayName());
         }

         Collections.reverse(names);
         return String.join("/", names);
      }
   }

   public void update(IEntity entity) {
      this.parts.update(entity);
      if (this.renderer instanceof ITickable) {
         ((ITickable)this.renderer).tick(entity);
      }

      Iterator<StatePlayer> it = this.statePlayers.iterator();

      while (it.hasNext()) {
         StatePlayer next = it.next();
         next.update();
         if (next.canBeRemoved()) {
            it.remove();
         }
      }
   }

   @Override
   protected String resolveReadKey(String key) {
      return FormPropertyAliases.resolve(key);
   }

   @Override
   public void fromData(BaseType data) {
      this.syncOverlayTracks();
      if (data instanceof MapType map && map.has("bodyParts")) {
         MapType bodyParts = map.getMap("bodyParts");
         if (bodyParts.has("parts")) {
            map.remove("bodyParts");
            map.put("parts", bodyParts.getList("parts"));
         }
      }

      super.fromData(data);
      Set<String> migratedTracks = new LinkedHashSet<>();

      for (String track : this.disabledTracks.get()) {
         migratedTracks.add(FormPropertyAliases.resolve(track));
      }

      this.disabledTracks.get().clear();
      this.disabledTracks.get().addAll(migratedTracks);
      if (data instanceof MapType mapx) {
         FormUtils.readOldStateTriggers(this, mapx);
         if (mapx.has("animatable") && !mapx.getBool("animatable", true)) {
            this.disabledTracks.get().add("*");
         }

         if (this.additiveColor.get()) {
            if (this.get("color") instanceof ValueColor colorValue) {
               Color color = colorValue.get();
               this.overlayColor.set(new Color(color.r, color.g, color.b, color.a));
               colorValue.set(Color.white());
            }

            this.additiveColor.set(Boolean.valueOf(false));
         }
      }
   }

   @Override
   public BaseType toData() {
      this.syncOverlayTracks();
      BaseType data = super.toData();
      if (data instanceof MapType map) {
         BBSMod.getForms().appendId(this, map);
      }

      return data;
   }
}
