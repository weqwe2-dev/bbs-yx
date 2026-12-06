package mchorse.bbs_mod.ui.framework.elements.input.keyframes.shapes;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class TriangleKeyframeShapeRenderer implements IKeyframeShapeRenderer {
   @Override
   public IKey getLabel() {
      return UIKeys.KEYFRAMES_SHAPES_TRIANGLE;
   }

   @Override
   public Icon getIcon() {
      return Icons.TRIANGLE;
   }

   @Override
   public void renderKeyframe(UIContext uiContext, class_287 builder, Matrix4f matrix, int x, int y, int offset, int c) {
      float fOffset = (float)offset * 1.75F;
      builder.method_22918(matrix, (float)x, (float)y - fOffset, 0.0F).method_39415(c);
      builder.method_22918(matrix, (float)x - fOffset, (float)y + fOffset, 0.0F).method_39415(c);
      builder.method_22918(matrix, (float)x + fOffset, (float)y + fOffset, 0.0F).method_39415(c);
      builder.method_22918(matrix, (float)x + fOffset, (float)y + fOffset, 0.0F).method_39415(c);
   }
}
