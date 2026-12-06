package mchorse.bbs_mod.forms;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CategoryPreferences {
   private final List<ValueBoolean> visibility = new ArrayList<>();

   public ValueBoolean visible(String id) {
      return this.visible(id, true);
   }

   public ValueBoolean visible(String id, boolean defaultValue) {
      for (ValueBoolean visibility : this.visibility) {
         if (visibility.getId().equals(id)) {
            return visibility;
         }
      }

      ValueBoolean value = new ValueBoolean(id, defaultValue);
      value.postCallback((v, f) -> {
         if (f != 1) {
            this.write();
         }
      });
      this.visibility.add(value);
      return value;
   }

   public void remove(String id) {
      this.visibility.removeIf(visibility -> visibility.getId().equals(id));
      this.write();
   }

   public void read() {
      try {
         if (DataToString.read(BBSMod.getSettingsPath("categories.json")) instanceof MapType map) {
            for (String key : map.keys()) {
               BaseType entry = map.get(key);
               boolean visible = entry.isMap() ? entry.asMap().getBool("visible", true) : map.getBool(key);
               this.visible(key, visible).set(Boolean.valueOf(visible), 1);
            }
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }
   }

   public void write() {
      MapType type = new MapType();

      for (ValueBoolean value : this.visibility) {
         type.putBool(value.getId(), value.get());
      }

      DataToString.writeSilently(BBSMod.getSettingsPath("categories.json"), type, true);
   }
}
