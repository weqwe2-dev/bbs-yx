package mchorse.bbs_mod.mixin.client.iris;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.uniforms.custom.CustomUniforms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({CustomUniforms.class})
public interface CustomUniformsAccessor {
   @Accessor(
      value = "uniformOrder",
      remap = false
   )
   List bbs$uniformOrder();
}
