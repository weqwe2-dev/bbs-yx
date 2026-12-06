package mchorse.bbs_mod.cubic.model.config;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.cubic.model.ArmorSlot;
import mchorse.bbs_mod.cubic.model.ArmorType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ArmorSlotsValue extends ValueGroup {
   public ArmorSlotsValue(String id) {
      super(id);

      for (ArmorType type : ArmorType.values()) {
         this.add(new ArmorSlotValue(type.name().toLowerCase()));
      }
   }

   public ArmorSlotValue slot(ArmorType type) {
      return this.get(type.name().toLowerCase()) instanceof ArmorSlotValue slot ? slot : null;
   }

   public boolean hasActive() {
      for (ArmorType type : ArmorType.values()) {
         ArmorSlotValue slot = this.slot(type);
         if (slot != null && slot.isActive()) {
            return true;
         }
      }

      return false;
   }

   public Map<ArmorType, ArmorSlot> toMap() {
      Map<ArmorType, ArmorSlot> map = new HashMap<>();

      for (ArmorType type : ArmorType.values()) {
         ArmorSlotValue slot = this.slot(type);
         if (slot != null && slot.isActive()) {
            map.put(type, slot.toSlot());
         }
      }

      return map;
   }

   @Override
   protected boolean canPersist(BaseValue value) {
      if (value instanceof ArmorSlotValue slot && slot.isActive()) {
         return true;
      }

      return false;
   }
}
