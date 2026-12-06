package mchorse.bbs_mod.forms.structure;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record BakedBuffer(ByteBuffer data, int vertexCount) {
   public static final int STRIDE = 32;
}
