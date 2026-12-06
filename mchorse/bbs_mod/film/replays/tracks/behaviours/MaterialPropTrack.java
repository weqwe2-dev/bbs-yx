package mchorse.bbs_mod.film.replays.tracks.behaviours;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.film.replays.tracks.TrackBehaviour;
import mchorse.bbs_mod.film.replays.tracks.TrackBlend;
import mchorse.bbs_mod.film.replays.tracks.TrackContext;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormMaterial;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class MaterialPropTrack implements TrackBehaviour {
   @Override
   public IKeyframeFactory factory(TrackId track) {
      String property = track.property();
      if ("visible".equals(property)) {
         return KeyframeFactories.BOOLEAN;
      } else if ("color".equals(property) || "color_overlay".equals(property)) {
         return KeyframeFactories.COLOR;
      } else {
         return (IKeyframeFactory)("culling".equals(property) ? KeyframeFactories.INTEGER : KeyframeFactories.FLOAT);
      }
   }

   @Override
   public void apply(TrackContext context, TrackId track, KeyframeChannel channel, float tick, float blend) {
      if (FormUtils.getForm(context.root(), track.formPath()) instanceof ModelForm modelForm) {
         String var15 = track.material();
         String property = track.property();
         KeyframeSegment segment = channel.find(tick);
         FormMaterial staticMaterial = modelForm.materials.getMaterial(var15);
         switch (property) {
            case "visible":
               if (segment != null) {
                  Boolean current = staticMaterial == null || staticMaterial.visible.get();
                  modelForm.materialVisibilityOverrides.put(var15, (Boolean)TrackBlend.value(channel, current, segment, blend));
               } else if (blend >= 1.0F) {
                  modelForm.materialVisibilityOverrides.remove(var15);
               }
               break;
            case "color":
               if (segment != null) {
                  Color current = staticMaterial == null ? Color.white() : staticMaterial.color.get();
                  modelForm.materialColorOverrides.put(var15, (Color)TrackBlend.value(channel, current, segment, blend));
               } else if (blend >= 1.0F) {
                  modelForm.materialColorOverrides.remove(var15);
               }
               break;
            case "color_overlay":
               if (segment != null) {
                  Color current = staticMaterial == null ? new Color(1.0F, 1.0F, 1.0F, 0.0F) : staticMaterial.overlayColor.get();
                  modelForm.materialOverlayOverrides.put(var15, (Color)TrackBlend.value(channel, current, segment, blend));
               } else if (blend >= 1.0F) {
                  modelForm.materialOverlayOverrides.remove(var15);
               }
               break;
            case "lighting":
               if (segment != null) {
                  Float current = staticMaterial == null ? 1.0F : staticMaterial.lighting.get();
                  modelForm.materialLightingOverrides.put(var15, ((Number)TrackBlend.value(channel, current, segment, blend)).floatValue());
               } else if (blend >= 1.0F) {
                  modelForm.materialLightingOverrides.remove(var15);
               }
               break;
            case "culling":
               if (segment != null) {
                  Integer current = staticMaterial == null ? 0 : staticMaterial.culling.get();
                  modelForm.materialCullingOverrides.put(var15, ((Number)TrackBlend.value(channel, current, segment, blend)).intValue());
               } else if (blend >= 1.0F) {
                  modelForm.materialCullingOverrides.remove(var15);
               }
               break;
            default:
               if (segment != null) {
                  Float current = staticMaterial == null ? 0.0F : pbrSlider(staticMaterial, property);
                  float value = ((Number)TrackBlend.value(channel, current, segment, blend)).floatValue();
                  modelForm.materialPbrOverrides.computeIfAbsent(var15, k -> new HashMap<>()).put(property, value);
               } else if (blend >= 1.0F) {
                  removePbr(modelForm, var15, property);
               }
         }
      }
   }

   private static void removePbr(ModelForm modelForm, String material, String property) {
      Map<String, Float> sliders = modelForm.materialPbrOverrides.get(material);
      if (sliders != null) {
         sliders.remove(property);
         if (sliders.isEmpty()) {
            modelForm.materialPbrOverrides.remove(material);
         }
      }
   }

   private static float pbrSlider(FormMaterial material, String property) {
      return switch (property) {
         case "smoothness" -> material.smoothness.get();
         case "metallic" -> material.metallic.get();
         case "sss" -> material.sss.get();
         case "pixel_emission" -> material.pixelEmission.get();
         case "relief" -> material.relief.get();
         default -> 0.0F;
      };
   }
}
