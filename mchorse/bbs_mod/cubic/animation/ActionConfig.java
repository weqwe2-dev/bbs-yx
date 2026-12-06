package mchorse.bbs_mod.cubic.animation;

import java.util.Objects;
import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;

public class ActionConfig implements IMapSerializable {
   public String name = "";
   public boolean loop = true;
   public float speed = 1.0F;
   public float fade = 5.0F;
   public int tick = 0;

   public ActionConfig() {
   }

   public ActionConfig(String name) {
      this.name = name;
   }

   @Override
   public boolean equals(Object obj) {
      if (super.equals(obj)) {
         return true;
      } else {
         return !(obj instanceof ActionConfig config)
            ? false
            : Objects.equals(this.name, config.name)
               && this.loop == config.loop
               && this.speed == config.speed
               && this.fade == config.fade
               && this.tick == config.tick;
      }
   }

   public ActionConfig copy() {
      ActionConfig config = new ActionConfig(this.name);
      config.loop = this.loop;
      config.speed = this.speed;
      config.fade = this.fade;
      config.tick = this.tick;
      return config;
   }

   public boolean isDefault(String key) {
      return this.isDefault() && this.name.equals(key);
   }

   public boolean isDefault() {
      return this.loop && this.speed == 1.0F && this.fade == 5.0F && this.tick == 0;
   }

   @Override
   public void toData(MapType data) {
      data.putString("name", this.name);
      data.putBool("loop", this.loop);
      data.putFloat("speed", this.speed);
      data.putFloat("fade", this.fade);
      data.putInt("tick", this.tick);
   }

   public void fromData(MapType data) {
      this.name = data.getString("name");
      this.loop = data.getBool("loop");
      this.speed = data.getFloat("speed");
      this.fade = data.getFloat("fade");
      this.tick = data.getInt("tick");
   }
}
