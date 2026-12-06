package mchorse.bbs_mod.forms.renderers.utils;

import java.util.Map;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormMaterial;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FormMaterialLevels {
   public static boolean materialVisible(ModelForm form, String material) {
      if (form != null && material != null && !material.isEmpty()) {
         Boolean override = form.materialVisibilityOverrides.get(material);
         if (override != null) {
            return override;
         } else {
            FormMaterial formMaterial = form.materials.getMaterial(material);
            return formMaterial == null || formMaterial.visible.get();
         }
      } else {
         return true;
      }
   }

   public static Color materialColor(ModelForm form, String material) {
      if (material != null && !material.isEmpty()) {
         Color override = form.materialColorOverrides.get(material);
         if (override != null) {
            return override;
         } else {
            FormMaterial formMaterial = form.materials.getMaterial(material);
            return formMaterial == null ? null : formMaterial.color.get();
         }
      } else {
         return null;
      }
   }

   public static float materialGlow(ModelForm form, String material) {
      if (material != null && !material.isEmpty()) {
         Float override = form.materialLightingOverrides.get(material);
         if (override != null) {
            return 1.0F - MathUtils.clamp(override, 0.0F, 1.0F);
         } else {
            FormMaterial formMaterial = form.materials.getMaterial(material);
            return formMaterial == null ? 0.0F : 1.0F - MathUtils.clamp(formMaterial.lighting.get(), 0.0F, 1.0F);
         }
      } else {
         return 0.0F;
      }
   }

   public static int materialCulling(ModelForm form, String material) {
      if (material != null && !material.isEmpty()) {
         Integer override = form.materialCullingOverrides.get(material);
         if (override != null) {
            return override;
         } else {
            FormMaterial formMaterial = form.materials.getMaterial(material);
            return formMaterial == null ? 0 : formMaterial.culling.get();
         }
      } else {
         return 0;
      }
   }

   public static float pbrSlider(ModelForm form, String material, String property, float staticValue) {
      Map<String, Float> sliders = form.materialPbrOverrides.get(material == null ? "" : material);
      Float override = sliders == null ? null : sliders.get(property);
      return override != null ? override : staticValue;
   }
}
