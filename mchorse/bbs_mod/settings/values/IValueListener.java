package mchorse.bbs_mod.settings.values;

import mchorse.bbs_mod.settings.values.base.BaseValue;

public interface IValueListener {
   int FLAG_DEFAULT = 0;
   int FLAG_UNMERGEABLE = 1;
   int FLAG_BATCH = 2;

   void accept(BaseValue var1, int var2);
}
