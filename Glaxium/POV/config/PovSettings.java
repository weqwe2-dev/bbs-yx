package Glaxium.POV.config;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.SettingsBuilder;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.joml.Vector4f;

public final class PovSettings {
   public static BakeToggleAllValue toggleAll;
   public static ValueBoolean bakeActions;
   public static ValueBoolean bakeCameraShake;
   public static ValueBoolean bakeParticles;
   public static ValueBoolean bakeBossBars;
   public static ValueBoolean bakeScreenEffects;
   public static CursorTextureValue cursorTexture;
   public static CursorCropValue cursorCrop;
   public static ValueFloat cursorDefaultScale;

   private PovSettings() {
   }

   public static void register(SettingsBuilder var0) {
      var0.category("pov", Icons.LOOKING);
      toggleAll = new BakeToggleAllValue("toggle_all");
      var0.register(toggleAll);
      bakeActions = var0.getBoolean("bake_actions", true);
      bakeCameraShake = var0.getBoolean("bake_camera_shake", true);
      bakeParticles = var0.getBoolean("bake_particles", true);
      bakeBossBars = var0.getBoolean("bake_boss_bars", true);
      bakeScreenEffects = var0.getBoolean("bake_screen_effects", true);
      cursorTexture = new CursorTextureValue("cursor_texture");
      var0.register(cursorTexture);
      cursorCrop = new CursorCropValue("cursor_crop");
      var0.register(cursorCrop);
      cursorDefaultScale = var0.getFloat("cursor_default_scale", 1.0F, 0.01F, 10.0F);
   }

   public static void setAllBake(boolean var0) {
      if (bakeActions != null) {
         bakeActions.set(Boolean.valueOf(var0));
      }

      if (bakeCameraShake != null) {
         bakeCameraShake.set(Boolean.valueOf(var0));
      }

      if (bakeParticles != null) {
         bakeParticles.set(Boolean.valueOf(var0));
      }

      if (bakeBossBars != null) {
         bakeBossBars.set(Boolean.valueOf(var0));
      }

      if (bakeScreenEffects != null) {
         bakeScreenEffects.set(Boolean.valueOf(var0));
      }
   }

   public static boolean areAllBakeEnabled() {
      return isBakeGui() && isBakeCameraShake() && isBakeParticles() && isBakeBossBars() && isBakeScreenEffects();
   }

   public static boolean isBakeGui() {
      return bakeActions != null && bakeActions.get();
   }

   public static boolean isBakeActions() {
      return isBakeGui();
   }

   public static boolean isBakeCameraShake() {
      return bakeCameraShake != null && bakeCameraShake.get();
   }

   public static boolean isBakeMenu() {
      return isBakeGui();
   }

   public static boolean isBakeParticles() {
      return bakeParticles != null && bakeParticles.get();
   }

   public static boolean isBakeBossBars() {
      return bakeBossBars != null && bakeBossBars.get();
   }

   public static boolean isBakeStatusEffects() {
      return isBakeGui();
   }

   public static boolean isBakeToasts() {
      return isBakeGui();
   }

   public static boolean isBakeScreenEffects() {
      return bakeScreenEffects != null && bakeScreenEffects.get();
   }

   public static boolean isBakeAnyActions() {
      return isBakeGui() || isBakeCameraShake() || isBakeParticles() || isBakeBossBars() || isBakeScreenEffects();
   }

   public static float getCursorDefaultScale() {
      return cursorDefaultScale == null ? 1.0F : cursorDefaultScale.get();
   }

   public static void renderCursor(Batcher2D var0) {
      Link var2 = cursorTexture == null ? null : cursorTexture.get();
      Texture var1;
      if (var2 != null && (var1 = BBSModClient.getTextures().getTexture(var2)) != null && var1.isValid() && var1.width > 0 && var1.height > 0) {
         Vector4f var4 = cursorCrop == null ? null : cursorCrop.get();
         float var5 = var4 == null ? 0.0F : clampCrop(var4.x, (float)var1.width);
         float var6 = var4 == null ? 0.0F : clampCrop(var4.y, (float)var1.height);
         float var7 = var4 == null ? 0.0F : clampCrop(var4.z, (float)var1.width - var5);
         float var8 = var4 == null ? 0.0F : clampCrop(var4.w, (float)var1.height - var6);
         float var9 = (float)var1.width - var5 - var7;
         float var10 = (float)var1.height - var6 - var8;
         if (var9 > 0.0F && var10 > 0.0F) {
            var0.texturedBox(var1, -1, 0.0F, 0.0F, var9, var10, var5, var6, (float)var1.width - var7, (float)var1.height - var8);
         }
      } else {
         var0.icon(Icons.CURSOR, 0.0F, 0.0F);
      }
   }

   private static float clampCrop(float var0, float var1) {
      return Float.isFinite(var0) ? Math.max(0.0F, Math.min(var0, var1)) : 0.0F;
   }
}
