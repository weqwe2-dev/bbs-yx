package mchorse.bbs_mod.settings.values.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;

public class ValueStringMap extends BaseValueBasic<Map<String, String>> {
   public ValueStringMap(String id) {
      super(id, new LinkedHashMap<>());
   }

   @Override
   public BaseType toData() {
      MapType map = new MapType();

      for (Entry<String, String> entry : this.value.entrySet()) {
         map.putString(entry.getKey(), entry.getValue());
      }

      return map;
   }

   @Override
   public void fromData(BaseType data) {
      this.value.clear();
      if (data.isMap()) {
         for (Entry<String, BaseType> entry : data.asMap()) {
            if (entry.getValue().isString()) {
               this.value.put(entry.getKey(), entry.getValue().asString());
            }
         }
      }
   }

   protected Map<String, String> copyValue(Map<String, String> value) {
      return value == null ? null : new LinkedHashMap<>(value);
   }
}
