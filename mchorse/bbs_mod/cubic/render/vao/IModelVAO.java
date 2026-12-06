package mchorse.bbs_mod.cubic.render.vao;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_293;

@Environment(EnvType.CLIENT)
public interface IModelVAO {
   void render(class_293 var1, float var2, float var3, float var4, float var5, int var6, int var7);
}
