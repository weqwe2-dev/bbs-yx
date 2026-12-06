package mchorse.bbs_mod.cubic.animation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;

public class ActionsConfig implements IMapSerializable {
   private static Map<String, ActionConfig> a = new HashMap<>();
   private static Map<String, ActionConfig> b = new HashMap<>();
   public Map<String, ActionConfig> actions = new HashMap<>();

   public static void removeDefaultActions(Map<String, ActionConfig> map) {
      Iterator<Entry<String, ActionConfig>> it = map.entrySet().iterator();

      while (it.hasNext()) {
         Entry<String, ActionConfig> entry = it.next();
         String key = entry.getKey();
         ActionConfig config = entry.getValue();
         if (config.isDefault(key)) {
            it.remove();
         }
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (super.equals(obj)) {
         return true;
      } else if (obj instanceof ActionsConfig config) {
         a.clear();
         a.putAll(this.actions);
         b.clear();
         b.putAll(config.actions);
         removeDefaultActions(a);
         removeDefaultActions(b);
         return a.equals(b);
      } else {
         return false;
      }
   }

   public void copy(ActionsConfig config) {
      this.actions.clear();

      for (Entry<String, ActionConfig> entry : config.actions.entrySet()) {
         this.actions.put(entry.getKey(), entry.getValue().copy());
      }
   }

   public ActionConfig getConfig(String key) {
      ActionConfig output = this.actions.get(key);
      return output == null ? new ActionConfig(key) : output;
   }

   @Override
   public void toData(MapType data) {
      for (Entry<String, ActionConfig> entry : this.actions.entrySet()) {
         if (entry.getValue().isDefault()) {
            if (!entry.getValue().name.equals(entry.getKey())) {
               data.putString(entry.getKey(), entry.getValue().name);
            }
         } else {
            data.put(entry.getKey(), entry.getValue().toData());
         }
      }
   }

   public void fromData(MapType data) {
      this.actions.clear();

      for (Entry<String, BaseType> entry : data) {
         if (entry.getValue().isMap()) {
            ActionConfig action = new ActionConfig();
            action.fromData(entry.getValue().asMap());
            this.actions.put(entry.getKey(), action);
         } else if (entry.getValue().isString()) {
            ActionConfig action = new ActionConfig();
            action.name = entry.getValue().asString();
            this.actions.put(entry.getKey(), action);
         }
      }
   }
}
