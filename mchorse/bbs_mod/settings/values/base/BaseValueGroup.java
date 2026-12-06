package mchorse.bbs_mod.settings.values.base;

import java.util.List;
import mchorse.bbs_mod.utils.DataPath;

public abstract class BaseValueGroup extends BaseValue {
   public BaseValueGroup(String id) {
      super(id);
   }

   public abstract List<BaseValue> getAll();

   public abstract BaseValue get(String var1);

   @Override
   public void reset() {
      for (BaseValue value : this.getAll()) {
         value.reset();
      }
   }

   @Override
   public boolean isDefault() {
      for (BaseValue value : this.getAll()) {
         if (!value.isDefault()) {
            return false;
         }
      }

      return true;
   }

   public BaseValue findRecursively(DataPath path) {
      BaseValue value = this.get(path.size() <= 0 ? "" : path.strings.get(0));
      if (value == null && !path.strings.isEmpty()) {
         value = this.searchRecursively(path);
      }

      return value;
   }

   public BaseValue getRecursively(DataPath path) {
      BaseValue value = this.findRecursively(path);
      if (value == null) {
         throw new IllegalStateException("Property by path " + path + " can't be found!");
      } else {
         return value;
      }
   }

   private BaseValue searchRecursively(DataPath splits) {
      int i = 0;
      BaseValue current = this;

      while (current != null && i < splits.size() - 1) {
         if (current instanceof BaseValueGroup) {
            current = ((BaseValueGroup)current).get(splits.strings.get(++i));
         } else {
            current = null;
         }
      }

      return current == null ? null : current;
   }

   public abstract void copy(BaseValueGroup var1);
}
