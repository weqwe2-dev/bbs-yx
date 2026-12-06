package Glaxium.POV.config;

import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;

public class BakeToggleAllValue extends ValueBoolean {
   public BakeToggleAllValue(String var1) {
      super(var1, true);
   }

   public Boolean get() {
      return PovSettings.areAllBakeEnabled();
   }

   public void set(Boolean var1) {
      super.set(var1);
      PovSettings.setAllBake(var1 != null && var1);
   }
}
