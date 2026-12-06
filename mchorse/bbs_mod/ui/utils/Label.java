package mchorse.bbs_mod.ui.utils;

import java.util.Objects;
import mchorse.bbs_mod.l10n.keys.IKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Label<T> {
   public IKey title;
   public T value;

   public Label(IKey title, T value) {
      this.title = title;
      this.value = value;
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof Label label) ? super.equals(obj) : Objects.equals(this.title, label.title) && Objects.equals(this.value, label.value);
   }
}
