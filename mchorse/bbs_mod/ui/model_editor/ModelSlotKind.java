package mchorse.bbs_mod.ui.model_editor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum ModelSlotKind {
   ITEM_MAIN(false, false),
   ITEM_OFF(false, true),
   ARMOR(false, false),
   FIRST_PERSON_MAIN(true, false),
   FIRST_PERSON_OFF(true, true),
   POSE(false, false),
   ANCHOR(false, false),
   CUBE(false, false);

   public final boolean firstPerson;
   public final boolean offHand;

   private ModelSlotKind(boolean firstPerson, boolean offHand) {
      this.firstPerson = firstPerson;
      this.offHand = offHand;
   }
}
