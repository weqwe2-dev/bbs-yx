package mchorse.bbs_mod.ui.utils.keys;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum KeyAction {
   PRESSED,
   RELEASED,
   REPEAT;

   public static KeyAction get(int action) {
      if (action == 1) {
         return PRESSED;
      } else {
         return action == 2 ? REPEAT : RELEASED;
      }
   }
}
