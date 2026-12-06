package mchorse.bbs_mod.forms.forms;

import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.mc.ValueBlockState;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import net.minecraft.class_7923;

public class BlockForm extends Form {
   public static final Icon ICON = Icons.BLOCK;
   public final ValueBlockState blockState = new ValueBlockState("block_state");
   public final ValueColor color = new ValueColor("color", Color.white());

   public BlockForm() {
      this.add(this.blockState);
      this.add(this.color);
   }

   @Override
   protected String getDefaultDisplayName() {
      return class_7923.field_41175.method_10221(this.blockState.get().method_26204()).toString();
   }

   @Override
   public Icon getIcon() {
      return ICON;
   }
}
