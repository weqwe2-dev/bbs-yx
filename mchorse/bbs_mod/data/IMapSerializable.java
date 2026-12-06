package mchorse.bbs_mod.data;

import mchorse.bbs_mod.data.types.MapType;

public interface IMapSerializable extends IDataSerializable<MapType> {
   default MapType toData() {
      MapType map = new MapType();
      this.toData(map);
      return map;
   }

   void toData(MapType var1);
}
