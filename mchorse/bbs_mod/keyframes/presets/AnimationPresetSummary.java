package mchorse.bbs_mod.keyframes.presets;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AnimationPresetSummary {
   private final String name;
   private final File file;
   private final int keyframeCount;
   private final int trackCount;
   private final float durationTicks;
   private final List<String> tracks;
   private final long lastModified;

   public AnimationPresetSummary(String var1, File var2, int var3, int var4, float var5, List<String> var6, long var7) {
      this.name = var1 == null ? "" : var1;
      this.file = var2;
      this.keyframeCount = var3;
      this.trackCount = var4;
      this.durationTicks = var5;
      this.tracks = (List<String>)(var6 == null ? Collections.emptyList() : new ArrayList<>(var6));
      this.lastModified = var7;
   }

   public String getName() {
      return this.name;
   }

   public File getFile() {
      return this.file;
   }

   public int getKeyframeCount() {
      return this.keyframeCount;
   }

   public int getTrackCount() {
      return this.trackCount;
   }

   public float getDurationTicks() {
      return this.durationTicks;
   }

   public List<String> getTracks() {
      return this.tracks;
   }

   public long getLastModified() {
      return this.lastModified;
   }

   public String getFormattedDuration() {
      float var1 = this.durationTicks / 20.0F;
      return String.format(Locale.ROOT, "%.1fs (%dt)", var1, (int)this.durationTicks);
   }
}
