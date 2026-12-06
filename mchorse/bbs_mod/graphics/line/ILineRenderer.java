package mchorse.bbs_mod.graphics.line;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface ILineRenderer<T> {
   void render(class_287 var1, Matrix4f var2, LinePoint<T> var3);
}
