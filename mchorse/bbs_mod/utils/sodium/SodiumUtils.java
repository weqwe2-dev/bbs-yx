package mchorse.bbs_mod.utils.sodium;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import mchorse.bbs_mod.forms.renderers.utils.RecolorVertexSodiumConsumer;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4588;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SodiumUtils {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static boolean resolved;
   private static boolean available;
   private static Method optionsMethod;
   private static Field performanceField;
   private static Field blockFaceCullingField;
   private static Field fogOcclusionField;
   private static boolean savedBlockFaceCulling;
   private static boolean savedFogOcclusion;
   private static boolean disabled;

   public static class_4588 createVertexBuffer(class_4588 b, Color color) {
      return new RecolorVertexSodiumConsumer(b, color);
   }

   public static void disablePointCameraCulling() {
      if (resolve()) {
         try {
            Object performance = getPerformanceSettings();
            if (performance == null) {
               return;
            }

            savedBlockFaceCulling = blockFaceCullingField.getBoolean(performance);
            savedFogOcclusion = fogOcclusionField.getBoolean(performance);
            disabled = true;
            blockFaceCullingField.setBoolean(performance, false);
            fogOcclusionField.setBoolean(performance, false);
         } catch (Throwable var1) {
            disable(var1);
         }
      }
   }

   public static void restorePointCameraCulling() {
      if (disabled) {
         disabled = false;
         if (available) {
            try {
               Object performance = getPerformanceSettings();
               if (performance == null) {
                  return;
               }

               blockFaceCullingField.setBoolean(performance, savedBlockFaceCulling);
               fogOcclusionField.setBoolean(performance, savedFogOcclusion);
            } catch (Throwable var1) {
               disable(var1);
            }
         }
      }
   }

   private static Object getPerformanceSettings() throws Exception {
      Object options = optionsMethod.invoke(null);
      return options == null ? null : performanceField.get(options);
   }

   private static boolean resolve() {
      if (resolved) {
         return available;
      } else {
         resolved = true;

         try {
            Class<?> clientMod = Class.forName("net.caffeinemc.mods.sodium.client.SodiumClientMod");
            optionsMethod = clientMod.getMethod("options");
            performanceField = optionsMethod.getReturnType().getField("performance");
            Class<?> performanceClass = performanceField.getType();
            blockFaceCullingField = performanceClass.getField("useBlockFaceCulling");
            fogOcclusionField = performanceClass.getField("useFogOcclusion");
            available = true;
         } catch (Throwable var2) {
            LOGGER.warn("[BBS] Sodium's performance options could not be resolved, leaving its point-camera culling alone under ortho", var2);
            available = false;
         }

         return available;
      }
   }

   private static void disable(Throwable t) {
      if (available) {
         LOGGER.warn("[BBS] failed to toggle Sodium's point-camera culling, giving up on it", t);
      }

      available = false;
   }
}
