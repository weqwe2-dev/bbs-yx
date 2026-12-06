package mchorse.bbs_mod.utils;

import mchorse.bbs_mod.utils.interps.Lerps;

public enum Direction {
   TOP(0.5F, 0.0F),
   LEFT(0.0F, 0.5F),
   BOTTOM(0.5F, 1.0F),
   RIGHT(1.0F, 0.5F);

   public final float anchorX;
   public final float anchorY;
   public final int factorX;
   public final int factorY;

   private Direction(float anchorX, float anchorY) {
      this.anchorX = anchorX;
      this.anchorY = anchorY;
      this.factorX = (int)Lerps.lerp(-1.0F, 1.0F, anchorX);
      this.factorY = (int)Lerps.lerp(-1.0F, 1.0F, anchorY);
   }

   public boolean isHorizontal() {
      return this == LEFT || this == RIGHT;
   }

   public boolean isVertical() {
      return this == TOP || this == BOTTOM;
   }

   public Direction opposite() {
      if (this == TOP) {
         return BOTTOM;
      } else if (this == BOTTOM) {
         return TOP;
      } else {
         return this == LEFT ? RIGHT : LEFT;
      }
   }
}
