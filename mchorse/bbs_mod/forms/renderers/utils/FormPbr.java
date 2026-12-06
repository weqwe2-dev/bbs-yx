package mchorse.bbs_mod.forms.renderers.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormMaterial;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.iris.IrisUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FormPbr {
   private static final Map<ModelForm, Map<String, String>> VARIANT_KEYS = new WeakHashMap<>();

   public static Texture resolveAlbedo(ModelForm form, String material, Link link, Texture texture) {
      if (form != null && link != null && texture != null && BBSRendering.isIrisShadersEnabled()) {
         String materialKey = material == null ? "" : material;
         float[] sliders = sliders(form, materialKey);
         if (sliders == null && !materialKey.isEmpty()) {
            materialKey = "";
            sliders = sliders(form, materialKey);
         }

         if (sliders == null) {
            return texture;
         } else {
            float smoothness = sliders[0];
            float metallic = sliders[1];
            float sss = sliders[2];
            float emission = sliders[3];
            float relief = sliders[4];
            Map<String, String> byMaterial = VARIANT_KEYS.get(form);
            if (byMaterial == null) {
               byMaterial = new HashMap<>();
               VARIANT_KEYS.put(form, byMaterial);
            }

            String variantKey = byMaterial.get(materialKey);
            if (variantKey == null) {
               variantKey = "pbr:" + materialKey + ":" + System.identityHashCode(form);
               byMaterial.put(materialKey, variantKey);
            }

            Texture variant = BBSModClient.getTextures().getVariant(link, variantKey);
            if (variant != null && variant != BBSModClient.getTextures().getError()) {
               IrisUtils.trackPbrVariant(variant, link, smoothness, metallic, sss, emission, relief);
               return variant;
            } else {
               return texture;
            }
         }
      } else {
         return texture;
      }
   }

   private static float[] sliders(ModelForm form, String material) {
      FormMaterial formMaterial = form.materials.getMaterial(material);
      float[] values = new float[]{
         effective(form, material, formMaterial, "smoothness"),
         effective(form, material, formMaterial, "metallic"),
         effective(form, material, formMaterial, "sss"),
         effective(form, material, formMaterial, "pixel_emission"),
         effective(form, material, formMaterial, "relief")
      };

      for (float value : values) {
         if (value > 0.0F) {
            return values;
         }
      }

      return null;
   }

   private static float effective(ModelForm form, String material, FormMaterial formMaterial, String property) {
      float staticValue = 0.0F;
      if (formMaterial != null) {
         staticValue = switch (property) {
            case "smoothness" -> formMaterial.smoothness.get();
            case "metallic" -> formMaterial.metallic.get();
            case "sss" -> formMaterial.sss.get();
            case "pixel_emission" -> formMaterial.pixelEmission.get();
            case "relief" -> formMaterial.relief.get();
            default -> 0.0F;
         };
      }

      return FormMaterialLevels.pbrSlider(form, material, property, staticValue);
   }
}
