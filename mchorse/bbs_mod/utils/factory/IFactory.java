package mchorse.bbs_mod.utils.factory;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import mchorse.bbs_mod.data.IDataSerializable;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.resources.Link;

public interface IFactory<T, D> {
   Link getType(T var1);

   T create(Link var1);

   default T createUnknown(Link type, MapType data) {
      return null;
   }

   default MapType toData(T object) {
      MapType data = new MapType();
      if (object instanceof IDataSerializable) {
         BaseType baseData = ((IDataSerializable)object).toData();
         if (baseData.isMap()) {
            data = baseData.asMap();
         }

         this.appendId(object, data);
      }

      return data;
   }

   default void appendId(T object, MapType data) {
      data.putString(this.getTypeKey(), this.getType(object).toString());
   }

   default T fromData(MapType data) {
      if (data == null) {
         return null;
      } else {
         Link type = Link.create(data.getString(this.getTypeKey()));
         if (type.path.isEmpty()) {
            return null;
         } else {
            T object;
            try {
               object = this.create(type);
            } catch (IllegalStateException var5) {
               object = this.createUnknown(type, data);
               if (object == null) {
                  throw var5;
               }
            }

            if (object instanceof IDataSerializable) {
               ((IDataSerializable)object).fromData(data);
            }

            return object;
         }
      }
   }

   default String getTypeKey() {
      return "type";
   }

   D getData(T var1);

   D getData(Link var1);

   Collection<Link> getKeys();

   default Collection<String> getStringKeys() {
      Set<String> keys = new HashSet<>();

      for (Link link : this.getKeys()) {
         keys.add(link.toString());
      }

      return keys;
   }
}
