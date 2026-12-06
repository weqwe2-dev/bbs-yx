package mchorse.bbs_mod.settings.values;

import mchorse.bbs_mod.settings.values.base.BaseValue;

public interface IValueNotifier {
   default void preNotify() {
      this.preNotify(0);
   }

   void preNotify(int var1);

   default void preNotify(BaseValue value, int flag) {
      if (this.getParent() != null) {
         this.getParent().preNotify(value, flag);
      }
   }

   default void postNotify() {
      this.postNotify(0);
   }

   void postNotify(int var1);

   default void postNotify(BaseValue value, int flag) {
      if (this.getParent() != null) {
         this.getParent().postNotify(value, flag);
      }
   }

   BaseValue getParent();
}
