package mchorse.bbs_mod.forms.renderers.utils;

import java.util.IdentityHashMap;
import java.util.Map;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FormFrameCache {
   private final Map<Form, FormFrameCache.Entry> entries = new IdentityHashMap<>();

   public static MatrixCache collect(FormFrameCache cache, Form form, IEntity entity, float transition) {
      return cache == null ? RenderFrame.collect(form, entity, transition) : cache.collect(form, entity, transition);
   }

   public MatrixCache collect(Form form, IEntity entity, float transition) {
      FormFrameCache.Entry entry = this.entries.get(form);
      if (entry != null && entry.entity == entity && Float.compare(entry.transition, transition) == 0) {
         return entry.matrices;
      } else {
         MatrixCache matrices = RenderFrame.collect(form, entity, transition);
         this.entries.put(form, new FormFrameCache.Entry(entity, transition, matrices));
         return matrices;
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Entry(IEntity entity, float transition, MatrixCache matrices) {
   }
}
