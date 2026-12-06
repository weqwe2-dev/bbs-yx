package mchorse.bbs_mod.particles.vanilla;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_4089;

@Environment(EnvType.CLIENT)
public class VanillaParticlePreview {
   private static final Map<class_2960, Optional<VanillaParticlePreview.Preview>> PREVIEWS = new HashMap<>();

   public static void clearCache() {
      PREVIEWS.clear();
   }

   public static void render(UIContext context, class_2960 particle, float x, float y, float size, int fallbackColor) {
      if (!(size <= 0.0F)) {
         VanillaParticlePreview.Preview preview = PREVIEWS.computeIfAbsent(particle, VanillaParticlePreview::loadPreview).orElse(null);
         if ((preview == null ? null : class_310.method_1551().method_1531().method_4619(preview.atlas())) instanceof class_1059 atlas) {
            class_1058 sprite = atlas.method_4608(preview.sprite());
            context.batcher
               .texturedBox(
                  atlas.method_4624(),
                  preview.color(),
                  x,
                  y,
                  size,
                  size,
                  sprite.method_4594(),
                  sprite.method_4593(),
                  sprite.method_4577(),
                  sprite.method_4575(),
                  1,
                  1
               );
         } else {
            context.batcher.scaledIcon(Icons.PARTICLE, fallbackColor, x, y, size);
         }
      }
   }

   private static Optional<VanillaParticlePreview.Preview> loadPreview(class_2960 particle) {
      int color = -1;
      if (particle.method_12836().equals("minecraft")) {
         String resource = particle.method_12832();

         String blockSprite = switch (resource) {
            case "block" -> "block/stone";
            case "block_marker" -> "item/barrier";
            case "item", "item_snowball" -> "item/snowball";
            case "item_slime" -> "item/slime_ball";
            default -> null;
         };
         if (blockSprite != null) {
            return Optional.of(new VanillaParticlePreview.Preview(class_1059.field_5275, class_2960.method_60654(blockSprite), color));
         }

         color = sampleColor(particle.method_12832());
         if (particle.method_12832().equals("explosion_emitter")) {
            particle = class_2960.method_60654("explosion");
         } else if (particle.method_12832().equals("gust_emitter")) {
            particle = class_2960.method_60654("gust");
         }
      }

      class_2960 definition = class_2960.method_60655(particle.method_12836(), "particles/" + particle.method_12832() + ".json");
      Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(definition);
      if (resource.isPresent()) {
         try (Reader reader = resource.get().method_43039()) {
            List<class_2960> textures = class_4089.method_18828(JsonParser.parseReader(reader).getAsJsonObject()).method_18826();
            if (textures != null && !textures.isEmpty()) {
               return Optional.of(new VanillaParticlePreview.Preview(class_1059.field_17898, textures.get(textures.size() / 2), color));
            }

            return Optional.empty();
         } catch (RuntimeException | IOException var9) {
         }
      }

      return Optional.empty();
   }

   private static int sampleColor(String particle) {
      return switch (particle) {
         case "dust" -> -53200;
         case "dust_color_transition" -> -11154245;
         case "falling_dust" -> -2372960;
         case "smoke", "large_smoke", "ash" -> -7829368;
         case "dust_plume" -> -4413547;
         case "dripping_water", "falling_water", "dripping_dripstone_water", "falling_dripstone_water", "rain", "splash", "fishing" -> -12558081;
         case "dripping_lava", "falling_lava", "landing_lava", "dripping_dripstone_lava", "falling_dripstone_lava" -> -39424;
         case "dripping_honey", "falling_honey", "landing_honey", "falling_nectar" -> -19154;
         case "dripping_obsidian_tear", "falling_obsidian_tear", "landing_obsidian_tear" -> -8239642;
         case "portal", "reverse_portal", "dragon_breath", "witch" -> -5026330;
         case "happy_villager", "composter", "totem_of_undying" -> -10040269;
         case "sneeze" -> -4995277;
         case "falling_spore_blossom", "spore_blossom_air" -> -11429084;
         case "crimson_spore" -> -1677722;
         case "warped_spore" -> -15092826;
         case "mycelium" -> -5601110;
         case "underwater", "dolphin" -> -10053121;
         case "squid_ink" -> -13421756;
         case "glow_squid_ink", "glow", "scrape" -> -10035764;
         case "wax_on" -> -26291;
         case "note" -> -10040269;
         default -> -1;
      };
   }

   @Environment(EnvType.CLIENT)
   private static record Preview(class_2960 atlas, class_2960 sprite, int color) {
   }
}
