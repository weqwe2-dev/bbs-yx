package mchorse.bbs_mod.film;

import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record FilmTarget(FilmTarget.Kind kind, String bone, TransformSpace space) {
   public static final FilmTarget NONE = new FilmTarget(FilmTarget.Kind.NONE, null, TransformSpace.LOCAL);

   public static FilmTarget bone(String bone, TransformSpace space) {
      return new FilmTarget(FilmTarget.Kind.BONE, bone, space == null ? TransformSpace.LOCAL : space);
   }

   public static FilmTarget anchor(TransformSpace space) {
      return new FilmTarget(FilmTarget.Kind.ANCHOR, null, space == null ? TransformSpace.LOCAL : space);
   }

   public static FilmTarget root(TransformSpace space) {
      return new FilmTarget(FilmTarget.Kind.ROOT, null, space == null ? TransformSpace.LOCAL : space);
   }

   public boolean is(FilmTarget.Kind kind) {
      return this.kind == kind;
   }

   public boolean isNone() {
      return this.kind == FilmTarget.Kind.NONE;
   }

   public String boneOrNull() {
      return this.kind == FilmTarget.Kind.BONE ? this.bone : null;
   }

   @Environment(EnvType.CLIENT)
   public static enum Kind {
      NONE,
      ROOT,
      ANCHOR,
      BONE;
   }
}
