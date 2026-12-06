package mchorse.bbs_mod.forms.renderers.utils;

import java.util.IdentityHashMap;
import java.util.Map;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RenderFrame {
   private static final Map<Form, RenderFrame.Entry> ENTRIES = new IdentityHashMap<>();
   private static long epoch;

   public static long getEpoch() {
      return epoch;
   }

   public static boolean isEnabled() {
      return BBSSettings.framePoseCache == null || BBSSettings.framePoseCache.get();
   }

   public static void nextFrame() {
      epoch++;
      ENTRIES.clear();
   }

   public static void invalidate() {
      epoch++;
      ENTRIES.clear();
   }

   public static MatrixCache collect(Form form, IEntity entity, float transition) {
      if (!isEnabled()) {
         return FormUtilsClient.getRenderer(form).collectMatrices(entity, transition);
      } else {
         RenderFrame.Entry entry = ENTRIES.get(form);
         if (entry != null && entry.entity == entity && Float.compare(entry.transition, transition) == 0 && entry.poseVersion == form.getPoseVersion()) {
            BBSProfiler.count(BBSProfiler.Section.FRAME_CACHE_HIT);
            return entry.matrices;
         } else {
            BBSProfiler.count(BBSProfiler.Section.FRAME_CACHE_MISS);
            MatrixCache matrices = FormUtilsClient.getRenderer(form).collectMatrices(entity, transition);
            ENTRIES.put(form, new RenderFrame.Entry(entity, transition, form.getPoseVersion(), matrices));
            return matrices;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Entry(IEntity entity, float transition, int poseVersion, MatrixCache matrices) {
   }
}
