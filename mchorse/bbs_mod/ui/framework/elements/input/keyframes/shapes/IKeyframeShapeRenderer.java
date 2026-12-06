package mchorse.bbs_mod.ui.framework.elements.input.keyframes.shapes;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface IKeyframeShapeRenderer {
   IKey getLabel();

   Icon getIcon();

   void renderKeyframe(UIContext var1, class_287 var2, Matrix4f var3, int var4, int var5, int var6, int var7);

   default void renderKeyframeBackground(UIContext uiContext, class_287 builder, Matrix4f matrix4f, int x, int y, int offset, int c) {
   }
}
