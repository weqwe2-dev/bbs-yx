package mchorse.bbs_mod.utils.iris;

import java.io.IOException;
import mchorse.bbs_mod.resources.Link;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1044;
import net.minecraft.class_3300;

@Environment(EnvType.CLIENT)
public class IrisPbrConstWrapper extends class_1044 {
   public final Link albedo;
   public final int glId;
   public final float smoothness;
   public final float metallic;
   public final float sss;
   public final float emission;
   public final float relief;

   public IrisPbrConstWrapper(Link albedo, int glId, float smoothness, float metallic, float sss, float emission, float relief) {
      this.albedo = albedo;
      this.glId = glId;
      this.smoothness = smoothness;
      this.metallic = metallic;
      this.sss = sss;
      this.emission = emission;
      this.relief = relief;
   }

   public void method_4625(class_3300 manager) throws IOException {
   }

   public int method_4624() {
      return this.glId;
   }

   public void close() {
   }
}
