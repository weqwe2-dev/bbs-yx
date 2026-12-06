package mchorse.bbs_mod.utils.manager;

import java.util.Collection;
import mchorse.bbs_mod.data.IDataSerializable;
import mchorse.bbs_mod.data.types.MapType;

public interface IManager<T extends IDataSerializable> {
   boolean exists(String var1);

   default T create(String id) {
      return this.create(id, null);
   }

   T create(String var1, MapType var2);

   T load(String var1);

   boolean save(String var1, MapType var2);

   boolean rename(String var1, String var2);

   boolean delete(String var1);

   Collection<String> getKeys();
}
