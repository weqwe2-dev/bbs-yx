package mchorse.bbs_mod.utils.iris;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.irisshaders.iris.pbr.loader.PBRTextureLoader;
import net.irisshaders.iris.pbr.loader.PBRTextureLoader.PBRTextureConsumer;
import net.irisshaders.iris.pbr.texture.PBRType;
import net.irisshaders.iris.targets.backed.NativeImageBackedSingleColorTexture;
import net.minecraft.class_1044;
import net.minecraft.class_3300;

@Environment(EnvType.CLIENT)
public class IrisPbrConstLoader implements PBRTextureLoader {
   private NativeImageBackedSingleColorTexture defaultNormalTexture;
   private final LinkedHashMap<String, Texture> normalCache = new LinkedHashMap<>();

   public void load(class_1044 abstractTexture, class_3300 resourceManager, PBRTextureConsumer pbrTextureConsumer) {
      if (abstractTexture instanceof IrisPbrConstWrapper wrapper) {
         pbrTextureConsumer.acceptSpecularTexture(new IrisPbrConstLoader.StaticTexture(this.makeSpecular(wrapper)));
         if (wrapper.relief > 0.0F) {
            String cacheKey = wrapper.albedo + "#" + Math.round(wrapper.relief * 255.0F);
            Texture normal = this.normalCache.get(cacheKey);
            if (normal == null) {
               normal = this.makeNormal(wrapper);
               if (normal != null) {
                  this.normalCache.put(cacheKey, normal);
                  Iterator<Texture> it = this.normalCache.values().iterator();

                  while (this.normalCache.size() > 6 && it.hasNext()) {
                     it.next().delete();
                     it.remove();
                  }
               }
            }

            if (normal != null) {
               pbrTextureConsumer.acceptNormalTexture(new IrisPbrConstLoader.SharedTexture(normal));
               return;
            }
         }

         if (this.defaultNormalTexture == null) {
            this.defaultNormalTexture = new NativeImageBackedSingleColorTexture(PBRType.NORMAL.getDefaultValue());
         }

         Link normalKey = new Link(wrapper.albedo.source, StringUtils.removeExtension(wrapper.albedo.path) + "_n.png");
         pbrTextureConsumer.acceptNormalTexture(new IrisTextureWrapper(normalKey, this.defaultNormalTexture, -1));
      }
   }

   private Texture makeSpecular(IrisPbrConstWrapper wrapper) {
      int r = Math.round(MathUtils.clamp(wrapper.smoothness, 0.0F, 1.0F) * 255.0F);
      int g = wrapper.metallic <= 0.0F ? 10 : (wrapper.metallic >= 1.0F ? 255 : Math.round(10.0F + wrapper.metallic * 219.0F));
      int b = wrapper.sss <= 0.0F ? 0 : Math.round(65.0F + MathUtils.clamp(wrapper.sss, 0.0F, 1.0F) * 190.0F);
      int a = wrapper.emission <= 0.0F ? 255 : Math.round(MathUtils.clamp(wrapper.emission, 0.0F, 1.0F) * 254.0F);
      Pixels pixels = Pixels.fromSize(1, 1);
      pixels.setColor(0, 0, new Color((float)r / 255.0F, (float)g / 255.0F, (float)b / 255.0F, (float)a / 255.0F));
      pixels.rewindBuffer();
      return Texture.textureFromPixels(pixels, 9728);
   }

   private Texture makeNormal(IrisPbrConstWrapper wrapper) {
      try {
         Pixels albedo = BBSModClient.getTextures().getPixels(wrapper.albedo);
         if (albedo == null) {
            return null;
         } else {
            int w = albedo.width;
            int h = albedo.height;
            float strength = MathUtils.clamp(wrapper.relief, 0.0F, 1.0F) * 4.0F;
            float[] height = new float[w * h];

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  Color color = albedo.getColor(x, y);
                  height[x + y * w] = (color.r + color.g + color.b) / 3.0F;
               }
            }

            Pixels normal = Pixels.fromSize(w, h);

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  float hl = height[Math.max(x - 1, 0) + y * w];
                  float hr = height[Math.min(x + 1, w - 1) + y * w];
                  float hu = height[x + Math.max(y - 1, 0) * w];
                  float hd = height[x + Math.min(y + 1, h - 1) * w];
                  float nx = (hl - hr) * strength;
                  float ny = (hd - hu) * strength;
                  float nz = 1.0F;
                  float length = (float)Math.sqrt((double)(nx * nx + ny * ny + nz * nz));
                  normal.setColor(x, y, new Color(nx / length * 0.5F + 0.5F, ny / length * 0.5F + 0.5F, 1.0F, height[x + y * w]));
               }
            }

            normal.rewindBuffer();
            return Texture.textureFromPixels(normal, 9728);
         }
      } catch (Exception var18) {
         return null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class SharedTexture extends class_1044 {
      private final Texture texture;

      public SharedTexture(Texture texture) {
         this.texture = texture;
      }

      public void method_4625(class_3300 manager) throws IOException {
      }

      public int method_4624() {
         return this.texture.id;
      }

      public void close() {
      }
   }

   @Environment(EnvType.CLIENT)
   public static class StaticTexture extends class_1044 {
      private final Texture texture;

      public StaticTexture(Texture texture) {
         this.texture = texture;
      }

      public void method_4625(class_3300 manager) throws IOException {
      }

      public int method_4624() {
         return this.texture.id;
      }

      public void close() {
         this.texture.delete();
      }
   }
}
