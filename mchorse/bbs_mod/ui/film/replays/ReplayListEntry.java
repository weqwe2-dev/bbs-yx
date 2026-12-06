package mchorse.bbs_mod.ui.film.replays;

import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.utils.categories.CategoryPath;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ReplayListEntry {
   public final ReplayListEntry.Kind kind;
   public final String folderPath;
   public final Replay replay;
   public final int depth;
   public final int lines;
   public final boolean last;
   public final int count;
   public final int color;

   private ReplayListEntry(ReplayListEntry.Kind kind, String folderPath, Replay replay, int depth, int lines, boolean last, int count, int color) {
      this.kind = kind;
      this.folderPath = folderPath == null ? "" : folderPath;
      this.replay = replay;
      this.depth = depth;
      this.lines = lines;
      this.last = last;
      this.count = count;
      this.color = color;
   }

   public static ReplayListEntry folder(String path, int depth, int lines, boolean last, int count, int color) {
      return new ReplayListEntry(ReplayListEntry.Kind.FOLDER, path, null, depth, lines, last, count, color);
   }

   public static ReplayListEntry replay(Replay replay, int depth, int lines, boolean last, int color) {
      return new ReplayListEntry(ReplayListEntry.Kind.REPLAY, "", replay, depth, lines, last, 0, color);
   }

   public boolean isReplay() {
      return this.kind == ReplayListEntry.Kind.REPLAY;
   }

   public boolean isFolder() {
      return this.kind == ReplayListEntry.Kind.FOLDER;
   }

   public String folderName() {
      return CategoryPath.name(this.folderPath);
   }

   @Environment(EnvType.CLIENT)
   public static enum Kind {
      FOLDER,
      REPLAY;
   }
}
