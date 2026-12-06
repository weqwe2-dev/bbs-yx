package mchorse.bbs_mod.forms.renderers.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormMaterial;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.OverlayBlend;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FormOverlay {
   private static final int SIZE = 16;
   private static Texture texture;
   private static int lastPixel;
   private static boolean uploaded;
   private static final Color combined = new Color();

   public static Color combine(ModelForm form, String material, ModelGroup group) {
      combined.set(1.0F, 1.0F, 1.0F, 0.0F);
      if (form != null) {
         Color formOverlay = form.overlayColor.get();
         if (formOverlay != null) {
            OverlayBlend.stack(combined, formOverlay);
         }

         Color materialOverlay = materialOverlay(form, material);
         if (materialOverlay != null) {
            OverlayBlend.stack(combined, materialOverlay);
         }
      }

      if (group != null) {
         OverlayBlend.stack(combined, group.overlay);
      }

      return combined.a > 0.0F ? combined : null;
   }

   public static Color materialOverlay(ModelForm form, String material) {
      if (material != null && !material.isEmpty()) {
         Color override = form.materialOverlayOverrides.get(material);
         if (override != null) {
            return override;
         } else {
            FormMaterial formMaterial = form.materials.getMaterial(material);
            return formMaterial == null ? null : formMaterial.overlayColor.get();
         }
      } else {
         return null;
      }
   }

   public static int bind(Color overlay) {
      int pixel = OverlayBlend.toTexturePixel(overlay);
      int previous = RenderSystem.getShaderTexture(1);
      if (texture == null) {
         texture = new Texture();
         RenderSystem.bindTexture(texture.id);
         texture.setFilter(9728);
      }

      if (pixel != lastPixel || !uploaded) {
         Pixels pixels = Pixels.fromSize(16, 16);
         Color color = new Color().set(pixel);
         int i = 0;

         for (int c = 256; i < c; i++) {
            pixels.setColor(i, color);
         }

         pixels.rewindBuffer();
         RenderSystem.bindTexture(texture.id);
         texture.uploadTexture(pixels);
         lastPixel = pixel;
         uploaded = true;
      }

      RenderSystem.setShaderTexture(1, texture.id);
      return previous;
   }

   public static void unbind(int previous) {
      RenderSystem.setShaderTexture(1, previous);
   }
}
