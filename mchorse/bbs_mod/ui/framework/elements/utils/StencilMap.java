package mchorse.bbs_mod.ui.framework.elements.utils;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StencilMap {
   public int objectIndex;
   public Map<Integer, Pair<Form, String>> indexMap = new HashMap<>();
   public boolean increment = true;

   public void setIncrement(boolean increment) {
      this.increment = increment;
   }

   public void setup() {
      this.objectIndex = 20;
      this.indexMap.clear();

      for (Gizmo.Handle handle : Gizmo.Handle.values()) {
         this.indexMap.put(handle.index, new Pair<>(null, handle.name().toLowerCase()));
      }
   }

   public void addPicking(Form form) {
      this.addPicking(form, "");
   }

   public void addPicking(Form form, String bone) {
      if (this.increment) {
         this.indexMap.put(this.objectIndex, new Pair<>(form, bone));
         this.objectIndex++;
      } else {
         this.indexMap.put(this.objectIndex, new Pair<>(form, ""));
      }
   }
}
