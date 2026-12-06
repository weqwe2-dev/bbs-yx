package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.statuseffect.StatusEffectEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.clips.Clip;

public final class StatusEffectsPovActionClip extends PovActionClip {
   private final List<StatusEffectEntry> effects = new ArrayList<>();

   @Override
   public PovActionType getActionType() {
      return PovActionType.STATUS_EFFECTS;
   }

   public List<StatusEffectEntry> getEffects() {
      return this.effects;
   }

   public void addEffect(StatusEffectEntry var1) {
      if (var1 != null && !this.hasEffect(var1.getEffectId())) {
         this.effects.add(var1);
      }
   }

   public void removeEffect(StatusEffectEntry var1) {
      this.effects.remove(var1);
   }

   public boolean hasEffect(String var1) {
      if (var1 == null) {
         return false;
      } else {
         for (StatusEffectEntry var3 : this.effects) {
            if (var1.equalsIgnoreCase(var3.getEffectId())) {
               return true;
            }
         }

         return false;
      }
   }

   public void moveUp(int var1) {
      if (var1 > 0 && var1 < this.effects.size()) {
         Collections.swap(this.effects, var1, var1 - 1);
      }
   }

   public void moveDown(int var1) {
      if (var1 >= 0 && var1 < this.effects.size() - 1) {
         Collections.swap(this.effects, var1, var1 + 1);
      }
   }

   @Override
   public BaseType toData() {
      BaseType var1 = super.toData();
      MapType var2 = var1 instanceof MapType ? (MapType)var1 : new MapType();
      ListType var3 = new ListType();

      for (StatusEffectEntry var5 : this.effects) {
         MapType var6 = new MapType();
         var5.toData(var6);
         var3.add(var6);
      }

      var2.put("status_effects", var3);
      return var2;
   }

   @Override
   public void fromData(BaseType var1) {
      super.fromData(var1);
      this.effects.clear();
      BaseType var2;
      MapType var3;
      if (var1 instanceof MapType && (var3 = (MapType)var1).has("status_effects") && (var2 = var3.get("status_effects")) instanceof ListType) {
         for (BaseType var6 : (ListType)var2) {
            if (var6 instanceof MapType var7) {
               StatusEffectEntry var8 = new StatusEffectEntry();
               var8.fromData(var7);
               this.effects.add(var8);
            }
         }
      }
   }

   @Override
   protected Clip create() {
      StatusEffectsPovActionClip var1 = new StatusEffectsPovActionClip();

      for (StatusEffectEntry var3 : this.effects) {
         var1.addEffect(var3.copy());
      }

      return var1;
   }
}
