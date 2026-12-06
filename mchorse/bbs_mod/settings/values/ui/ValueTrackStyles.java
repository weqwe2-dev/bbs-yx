package mchorse.bbs_mod.settings.values.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;

public class ValueTrackStyles extends BaseValueBasic<Map<String, ValueTrackStyles.Style>> {
   public ValueTrackStyles(String id) {
      super(id, new LinkedHashMap<>());
   }

   public ValueTrackStyles.Style getStyle(String key) {
      return key == null ? null : this.value.get(key);
   }

   public boolean has(String key) {
      return this.getStyle(key) != null;
   }

   public String name(String key, String fallback) {
      ValueTrackStyles.Style style = this.getStyle(key);
      return style != null && !style.name.isEmpty() ? style.name : fallback;
   }

   public int color(String key, int fallback) {
      ValueTrackStyles.Style style = this.getStyle(key);
      return style != null && style.color != null ? style.color : fallback;
   }

   public void setName(String key, String name) {
      this.edit(key, style -> style.name = name == null ? "" : name.trim());
   }

   public void setColor(String key, Integer color) {
      this.edit(key, style -> style.color = color == null ? null : color & 16777215);
   }

   public void reset(String key) {
      if (this.value.containsKey(key)) {
         this.preNotify();
         this.value.remove(key);
         this.postNotify();
      }
   }

   private void edit(String key, Consumer<ValueTrackStyles.Style> editor) {
      if (key != null && !key.isEmpty()) {
         ValueTrackStyles.Style style = this.value.get(key);
         this.preNotify();
         if (style == null) {
            style = new ValueTrackStyles.Style();
         }

         editor.accept(style);
         if (style.isEmpty()) {
            this.value.remove(key);
         } else {
            this.value.put(key, style);
         }

         this.postNotify();
      }
   }

   @Override
   public BaseType toData() {
      MapType map = new MapType();

      for (Entry<String, ValueTrackStyles.Style> entry : this.value.entrySet()) {
         ValueTrackStyles.Style style = entry.getValue();
         MapType data = new MapType();
         if (!style.name.isEmpty()) {
            data.putString("name", style.name);
         }

         if (style.color != null) {
            data.putInt("color", style.color);
         }

         map.put(entry.getKey(), data);
      }

      return map;
   }

   @Override
   public void fromData(BaseType data) {
      this.value.clear();
      if (data.isMap()) {
         for (Entry<String, BaseType> entry : data.asMap()) {
            if (entry.getValue().isMap()) {
               MapType styleData = entry.getValue().asMap();
               ValueTrackStyles.Style style = new ValueTrackStyles.Style();
               style.name = styleData.getString("name", "");
               if (styleData.has("color")) {
                  style.color = styleData.getInt("color") & 16777215;
               }

               if (!style.isEmpty()) {
                  this.value.put(entry.getKey(), style);
               }
            }
         }
      }
   }

   protected Map<String, ValueTrackStyles.Style> copyValue(Map<String, ValueTrackStyles.Style> value) {
      if (value == null) {
         return null;
      } else {
         Map<String, ValueTrackStyles.Style> copy = new LinkedHashMap<>();

         for (Entry<String, ValueTrackStyles.Style> entry : value.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().copy());
         }

         return copy;
      }
   }

   public static class Style {
      public String name = "";
      public Integer color;

      public boolean isEmpty() {
         return this.name.isEmpty() && this.color == null;
      }

      public ValueTrackStyles.Style copy() {
         ValueTrackStyles.Style style = new ValueTrackStyles.Style();
         style.name = this.name;
         style.color = this.color;
         return style;
      }
   }
}
