package mchorse.bbs_mod.mixin.client.iris;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({IrisRenderingPipeline.class})
public interface IrisRenderingPipelineAccessor {
   @Accessor(
      value = "loadedShaders",
      remap = false
   )
   Set bbs$loadedShaders();
}
