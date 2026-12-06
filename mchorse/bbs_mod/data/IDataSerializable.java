package mchorse.bbs_mod.data;

import mchorse.bbs_mod.data.types.BaseType;

public interface IDataSerializable<T extends BaseType> {
   T toData();

   void fromData(T var1);
}
