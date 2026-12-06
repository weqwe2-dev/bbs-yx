package mchorse.bbs_mod.cubic.model;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class View implements IMapSerializable {
   public String headBone = "head";
   public boolean pitch = true;
   public float constraint = 45.0F;

   @Override
   public void toData(MapType data) {
      data.putString("head_bone", this.headBone);
      data.putBool("pitch", this.pitch);
      data.putFloat("head_limit", this.constraint);
   }

   public void fromData(MapType data) {
      this.headBone = data.getString("head", this.headBone);
      this.pitch = data.getBool("pitch", this.pitch);
      this.constraint = data.getFloat("head_limit", this.constraint);
   }
}
