package mchorse.bbs_mod.forms.renderers.utils;

import mchorse.bbs_mod.utils.colors.Color;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_293;
import net.minecraft.class_4588;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class RecolorVertexSodiumConsumer extends RecolorVertexConsumer implements VertexBufferWriter {
   public RecolorVertexSodiumConsumer(class_4588 consumer, Color color) {
      super(consumer, color);
      newColor = color;
   }

   public void push(MemoryStack memoryStack, long l, int i, class_293 vertexFormat) {
      if (this.consumer instanceof VertexBufferWriter writer) {
         writer.push(memoryStack, l, i, vertexFormat);
      }
   }
}
