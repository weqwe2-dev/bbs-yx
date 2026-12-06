package mchorse.bbs_mod.film;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.migration.FilmStableIds;
import mchorse.bbs_mod.data.migration.SaveVersion;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.film.markers.FilmMarkers;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.Replays;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.settings.values.numeric.ValueLong;
import mchorse.bbs_mod.utils.categories.Categories;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public class Film extends ValueGroup {
   public final Clips camera = new Clips("camera", BBSMod.getFactoryCameraClips());
   public final Replays replays = new Replays("replays");
   public final Categories replayCategories = new Categories("replay_categories");
   public final FilmMarkers markers = new FilmMarkers("markers");
   public final ValueFloat hp = new ValueFloat("hp", 20.0F);
   public final ValueFloat hunger = new ValueFloat("hunger", 20.0F);
   public final ValueInt xpLevel = new ValueInt("xp_level", 0);
   public final ValueFloat xpProgress = new ValueFloat("xp_progress", 0.0F);
   public final ValueFloat mobRecordingRadius = new ValueFloat("mob_recording_radius", 0.0F);
   public final ValueString description = new ValueString("description", "");
   public final ValueString createdAt = new ValueString("created_at", "");
   public final ValueLong timeSpentActive = new ValueLong("time_spent_active", 0L);

   public Film() {
      super("");
      this.replays.synced();
      this.add(this.camera);
      this.add(this.replays);
      this.add(this.replayCategories);
      this.add(this.markers);
      this.add(this.hp);
      this.add(this.hunger);
      this.add(this.xpLevel);
      this.add(this.xpProgress);
      this.add(this.mobRecordingRadius);
      this.add(this.description);
      this.add(this.createdAt);
      this.add(this.timeSpentActive);
   }

   @Override
   public void fromData(BaseType data) {
      if (data.isMap() && SaveVersion.read(data.asMap()) < 2) {
         new FilmStableIds().migrate(data.asMap());
      }

      super.fromData(data);
      FilmLegacy.migrateHotbar(this, data);
   }

   public void stampCreationTimeNow() {
      this.createdAt.set(Instant.now().toString());
   }

   public static String formatCreatedAtForDisplay(String isoUtc) {
      if (isoUtc != null && !isoUtc.isEmpty()) {
         try {
            return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
               .withLocale(Locale.getDefault())
               .format(Instant.parse(isoUtc).atZone(ZoneId.systemDefault()));
         } catch (DateTimeException var2) {
            return isoUtc;
         }
      } else {
         return null;
      }
   }

   public Replay getFirstPersonReplay() {
      for (Replay replay : this.replays.getList()) {
         if (replay.fp.get()) {
            return replay;
         }
      }

      return null;
   }

   public boolean hasFirstPerson() {
      return this.getFirstPersonReplay() != null;
   }

   public int calculateDuration() {
      int duration = this.camera.calculateDuration();

      for (Replay replay : this.replays.getList()) {
         if (replay.enabled.get()) {
            for (KeyframeChannel<?> channel : replay.keyframes.getChannels()) {
               duration = Math.max(duration, (int)channel.getLength() + 1);
            }
         }
      }

      return duration;
   }
}
