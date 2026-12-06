package mchorse.bbs_mod.cubic.render.vao;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record ModelVAOData(float[] vertices, float[] normals, float[] tangents, float[] texCoords) {
}
