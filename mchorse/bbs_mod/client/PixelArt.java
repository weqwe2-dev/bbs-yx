package mchorse.bbs_mod.client;

import mchorse.bbs_mod.BBSSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5944;

@Environment(EnvType.CLIENT)
public class PixelArt {
   private static boolean drawingUI;

   public static boolean isEnabled() {
      return BBSSettings.pixelArtSmoothing.get();
   }

   public static void setDrawingUI(boolean drawing) {
      drawingUI = drawing;
   }

   public static class_5944 getTextProgram(boolean intensity) {
      if (drawingUI && isEnabled()) {
         return intensity ? BBSShaders.getPixelArtTextIntensityProgram() : BBSShaders.getPixelArtTextProgram();
      } else {
         return null;
      }
   }
}
