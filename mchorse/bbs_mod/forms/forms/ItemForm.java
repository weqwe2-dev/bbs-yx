package mchorse.bbs_mod.forms.forms;

import mchorse.bbs_mod.forms.values.ValueModelTransformationMode;
import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.mc.ValueItemStack;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import net.minecraft.class_7923;
import net.minecraft.class_811;

public class ItemForm extends Form {
   public static final Icon ICON = Icons.LINE;
   public final ValueItemStack stack = new ValueItemStack("item_stack");
   public final ValueModelTransformationMode modelTransform = new ValueModelTransformationMode("modelTransform", class_811.field_4315);
   public final ValueColor color = new ValueColor("color", Color.white());

   public ItemForm() {
      this.add(this.stack);
      this.add(this.modelTransform);
      this.add(this.color);
   }

   @Override
   protected String getDefaultDisplayName() {
      return class_7923.field_41178.method_10221(this.stack.get().method_7909()).toString();
   }

   @Override
   public Icon getIcon() {
      return ICON;
   }
}
