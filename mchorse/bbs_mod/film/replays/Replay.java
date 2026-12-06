package mchorse.bbs_mod.film.replays;

import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.SuperFakePlayer;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.values.ValuePoint;
import mchorse.bbs_mod.data.migration.FormStableIds;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.settings.values.core.ValueForm;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.categories.CategoryPath;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1309;
import org.joml.Vector3d;

public class Replay extends ValueGroup {
   public final ValueForm form = new ValueForm("form");
   public final ReplayKeyframes keyframes = new ReplayKeyframes("keyframes");
   public final FormProperties properties = new FormProperties("properties");
   public final Clips actions = new Clips("actions", BBSMod.getFactoryActionClips());
   public final ValueBoolean enabled = new ValueBoolean("enabled", true);
   public final ValueString category = new ValueString("category", "");
   public final ValueString label = new ValueString("label", "");
   public final ValueString nameTag = new ValueString("name_tag", "");
   public final ValueBoolean shadow = new ValueBoolean("shadow", true);
   public final ValueFloat shadowSize = new ValueFloat("shadow_size", 0.5F);
   public final ValueBoolean shadowFollow = new ValueBoolean("shadow_follow", false);
   public final ValuePoint shadowOffset = new ValuePoint("shadow_offset", new Point(0.0, 0.0, 0.0));
   public final ValueInt looping = new ValueInt("looping", 0);
   public final ValueBoolean actor = new ValueBoolean("actor", false);
   public final ValueBoolean actorPickup = new ValueBoolean("actor_pickup", true);
   public final ValueBoolean fp = new ValueBoolean("fp", false);
   public final ValueBoolean relative = new ValueBoolean("relative", false);
   public final ValuePoint relativeOffset = new ValuePoint("relativeOffset", new Point(0.0, 0.0, 0.0));
   public final ValueBoolean axesPreview = new ValueBoolean("axes_preview", false);
   public final ValueString axesPreviewBone = new ValueString("axes_preview_bone", "");

   public Replay(String id) {
      super(id);
      this.add(this.form);
      this.add(this.keyframes);
      this.add(this.properties);
      this.add(this.actions);
      this.add(this.enabled);
      this.add(this.category);
      this.add(this.label);
      this.add(this.nameTag);
      this.add(this.shadow);
      this.add(this.shadowSize);
      this.add(this.shadowFollow);
      this.add(this.shadowOffset);
      this.add(this.looping);
      this.add(this.actor);
      this.add(this.actorPickup);
      this.add(this.fp);
      this.add(this.relative);
      this.add(this.relativeOffset);
      this.add(this.axesPreview);
      this.add(this.axesPreviewBone);
   }

   public Vector3d getRelativeOrigin() {
      Point offset = this.relativeOffset.get();
      return new Vector3d(
         this.keyframes.x.interpolate(0.0F) + offset.x, this.keyframes.y.interpolate(0.0F) + offset.y, this.keyframes.z.interpolate(0.0F) + offset.z
      );
   }

   public static String normalizeCategory(String raw) {
      return CategoryPath.normalize(raw);
   }

   @Override
   public void fromData(BaseType data) {
      if (data.isMap()) {
         FormStableIds.ensureReplay(data.asMap());
      }

      super.fromData(data);
   }

   public String getName() {
      String label = this.label.get();
      if (!label.isEmpty()) {
         return label;
      } else {
         Form form = this.form.get();
         return form == null ? "-" : form.getDisplayName();
      }
   }

   public void shift(float tick) {
      this.keyframes.shift(tick);
      this.properties.shift(tick);
      this.actions.shift(tick);
   }

   public float getLastKeyframeTick() {
      float last = -1.0F;

      for (KeyframeChannel<?> channel : this.keyframes.getChannels()) {
         last = Math.max(last, lastTick(channel));
      }

      for (KeyframeChannel<?> channel : this.properties.tracks.values()) {
         last = Math.max(last, lastTick(channel));
      }

      return last;
   }

   private static float lastTick(KeyframeChannel<?> channel) {
      List<?> keyframes = channel.getKeyframes();
      return keyframes.isEmpty() ? -1.0F : ((Keyframe)keyframes.get(keyframes.size() - 1)).getTick();
   }

   public void applyActions(class_1309 actor, SuperFakePlayer fakePlayer, Film film, int tick) {
      for (Clip clip : this.actions.getClips(tick)) {
         ((ActionClip)clip).apply(actor, fakePlayer, film, this, tick);
      }
   }

   public void applyClientActions(int tick, IEntity entity, Film film) {
      tick = this.getTick(tick);

      for (Clip clip : this.actions.getClips(tick)) {
         if (clip instanceof ActionClip) {
            ActionClip actionClip = (ActionClip)clip;
            if (actionClip.isClient()) {
               actionClip.applyClient(entity, film, this, tick);
            }
         }
      }
   }

   public int getTick(int tick) {
      return this.looping.get() > 0 ? tick % this.looping.get() : tick;
   }
}
