package mchorse.bbs_mod.utils.repos;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.data.IDataSerializable;
import mchorse.bbs_mod.data.types.MapType;

public interface IRepository<T extends IDataSerializable> {
   default T create(String id) {
      return this.create(id, null);
   }

   T create(String var1, MapType var2);

   void load(String var1, Consumer<T> var2);

   void save(String var1, MapType var2);

   void rename(String var1, String var2);

   void delete(String var1);

   void requestKeys(Consumer<Collection<String>> var1);

   default void requestBackups(String id, Consumer<Collection<String>> callback) {
      callback.accept(List.of());
   }

   File getFolder();

   void addFolder(String var1, Consumer<Boolean> var2);

   void renameFolder(String var1, String var2, Consumer<Boolean> var3);

   void deleteFolder(String var1, Consumer<Boolean> var2);
}
