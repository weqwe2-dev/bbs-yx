package mchorse.bbs_mod.utils.iris;

import java.io.IOException;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.CollectionUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1044;
import net.minecraft.class_3300;

@Environment(EnvType.CLIENT)
public class IrisTextureWrapper extends class_1044 {
   public final Link texture;
   public final class_1044 fallback;
   public final int index;

   public IrisTextureWrapper(Link texture, int index) {
      this(texture, null, index);
   }

   public IrisTextureWrapper(Link texture, class_1044 fallback, int index) {
      this.texture = texture;
      this.fallback = fallback;
      this.index = index;
   }

   public void method_4625(class_3300 manager) throws IOException {
   }

   public int method_4624() {
      Texture texture = BBSModClient.getTextures().getTexture(this.texture, 9728, true);
      if (texture != null && texture != BBSModClient.getTextures().getError()) {
         if (this.index >= 0 && texture.getParent() != null) {
            Texture frame = CollectionUtils.getSafe(texture.getParent().textures, this.index);
            if (frame != null) {
               return frame.id;
            }
         }

         return texture.id;
      } else {
         return this.fallback == null ? -1 : this.fallback.method_4624();
      }
   }

   public void close() {
      BBSModClient.getTextures().delete(this.texture);
   }
}
