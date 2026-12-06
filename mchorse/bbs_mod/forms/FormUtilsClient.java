package mchorse.bbs_mod.forms;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;
import java.util.Stack;
import mchorse.bbs_mod.api.client.events.FormRenderEvents;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.forms.forms.AnchorForm;
import mchorse.bbs_mod.forms.forms.BillboardForm;
import mchorse.bbs_mod.forms.forms.BlockForm;
import mchorse.bbs_mod.forms.forms.ExtrudedForm;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.FramebufferForm;
import mchorse.bbs_mod.forms.forms.ItemForm;
import mchorse.bbs_mod.forms.forms.LabelForm;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.ParticleForm;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.forms.forms.TrailForm;
import mchorse.bbs_mod.forms.forms.VanillaParticleForm;
import mchorse.bbs_mod.forms.forms.VideoForm;
import mchorse.bbs_mod.forms.renderers.AnchorFormRenderer;
import mchorse.bbs_mod.forms.renderers.BillboardFormRenderer;
import mchorse.bbs_mod.forms.renderers.BlockFormRenderer;
import mchorse.bbs_mod.forms.renderers.ExtrudedFormRenderer;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.FramebufferFormRenderer;
import mchorse.bbs_mod.forms.renderers.ItemFormRenderer;
import mchorse.bbs_mod.forms.renderers.LabelFormRenderer;
import mchorse.bbs_mod.forms.renderers.MobFormRenderer;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.ParticleFormRenderer;
import mchorse.bbs_mod.forms.renderers.StructureFormRenderer;
import mchorse.bbs_mod.forms.renderers.TrailFormRenderer;
import mchorse.bbs_mod.forms.renderers.VanillaParticleFormRenderer;
import mchorse.bbs_mod.forms.renderers.VideoFormRenderer;
import mchorse.bbs_mod.forms.structure.BakedStructure;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1088;
import net.minecraft.class_1921;
import net.minecraft.class_4722;
import net.minecraft.class_9799;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class FormUtilsClient {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Set<String> reportedRenderFailures = new HashSet<>();
   private static Map<Class, FormUtilsClient.IFormRendererFactory> map = new HashMap<>();
   private static CustomVertexConsumerProvider customVertexConsumerProvider;
   private static Stack<Form> currentForm = new Stack<>();

   private static CustomVertexConsumerProvider createProvider() {
      SequencedMap<class_1921, class_9799> layers = new Object2ObjectLinkedOpenHashMap();
      assignAllocator(layers, class_4722.method_24073());
      assignAllocator(layers, class_4722.method_24074());
      assignAllocator(layers, class_4722.method_24059());
      assignAllocator(layers, class_1921.method_23577());
      assignAllocator(layers, class_1921.method_23581());
      assignAllocator(layers, class_1921.method_23579());
      assignAllocator(layers, class_4722.method_24076());
      assignAllocator(layers, BlockFormRenderer.OVERLAY_TRANSLUCENT_LAYER);
      assignAllocator(layers, class_4722.method_24067());
      assignAllocator(layers, class_4722.method_24069());
      assignAllocator(layers, class_4722.method_24070());
      assignAllocator(layers, class_4722.method_24071());
      assignAllocator(layers, class_4722.method_45783());
      assignAllocator(layers, class_4722.method_24072());
      assignAllocator(layers, class_1921.method_27949());
      assignAllocator(layers, class_1921.method_23590());
      assignAllocator(layers, class_1921.method_30676());
      assignAllocator(layers, class_1921.method_23591());
      assignAllocator(layers, class_1921.method_29707());
      assignAllocator(layers, class_1921.method_23589());

      for (class_1921 layer : class_1088.field_21772) {
         assignAllocator(layers, layer);
      }

      assignAllocator(layers, BakedStructure.OVERLAY_LAYER);
      return new CustomVertexConsumerProvider(new class_9799(1536), layers);
   }

   public static void setup() {
      register(BillboardForm.class, BillboardFormRenderer::new);
      register(VideoForm.class, VideoFormRenderer::new);
      register(ExtrudedForm.class, ExtrudedFormRenderer::new);
      register(LabelForm.class, LabelFormRenderer::new);
      register(ModelForm.class, ModelFormRenderer::new);
      register(ParticleForm.class, ParticleFormRenderer::new);
      register(BlockForm.class, BlockFormRenderer::new);
      register(ItemForm.class, ItemFormRenderer::new);
      register(AnchorForm.class, AnchorFormRenderer::new);
      register(MobForm.class, MobFormRenderer::new);
      register(VanillaParticleForm.class, VanillaParticleFormRenderer::new);
      register(TrailForm.class, TrailFormRenderer::new);
      register(FramebufferForm.class, FramebufferFormRenderer::new);
      register(StructureForm.class, StructureFormRenderer::new);
   }

   public static CustomVertexConsumerProvider getProvider() {
      if (customVertexConsumerProvider == null) {
         customVertexConsumerProvider = createProvider();
      }

      return customVertexConsumerProvider;
   }

   private static void assignAllocator(SequencedMap<class_1921, class_9799> layers, class_1921 layer) {
      layers.put(layer, new class_9799(layer.method_22722()));
   }

   public static <T extends Form> void register(Class<T> clazz, FormUtilsClient.IFormRendererFactory<T> function) {
      map.put(clazz, function);
   }

   private static FormUtilsClient.IFormRendererFactory findFactory(Class clazz) {
      while (clazz != null && clazz != Object.class) {
         FormUtilsClient.IFormRendererFactory factory = map.get(clazz);
         if (factory != null) {
            return factory;
         }

         clazz = clazz.getSuperclass();
      }

      return null;
   }

   public static Form getCurrentForm() {
      return currentForm.isEmpty() ? null : currentForm.peek();
   }

   public static FormRenderer getRenderer(Form form) {
      if (form == null) {
         return null;
      } else {
         FormRenderer formRenderer = (FormRenderer)form.getRenderer();
         if (formRenderer instanceof FormRenderer) {
            return formRenderer;
         } else {
            FormUtilsClient.IFormRendererFactory factory = findFactory(form.getClass());
            if (factory != null) {
               formRenderer = factory.create(form);
               form.setRenderer(formRenderer);
               return formRenderer;
            } else {
               return null;
            }
         }
      }
   }

   public static void renderUI(Form form, UIContext context, int x1, int y1, int x2, int y2) {
      BBSProfiler.count(BBSProfiler.Section.UI_PREVIEW_RENDERS);
      BBSProfiler.begin(BBSProfiler.Timer.UI_PREVIEWS);
      FormRenderer renderer = getRenderer(form);
      if (renderer != null) {
         renderer.renderUI(context, x1, y1, x2, y2);
      }

      BBSProfiler.end(BBSProfiler.Timer.UI_PREVIEWS);
   }

   public static void renderPreview(Form form, UIContext context, int x1, int y1, int x2, int y2) {
      BBSProfiler.count(BBSProfiler.Section.UI_PREVIEW_RENDERS);
      BBSProfiler.begin(BBSProfiler.Timer.UI_PREVIEWS);
      FormRenderer renderer = getRenderer(form);
      if (renderer != null) {
         renderer.renderPreview(context, x1, y1, x2, y2);
      }

      BBSProfiler.end(BBSProfiler.Timer.UI_PREVIEWS);
   }

   public static void render(Form form, FormRenderingContext context) {
      if (!FormRenderLast.postpone(form, context)) {
         FormRenderer renderer = getRenderer(form);
         if (renderer != null) {
            currentForm.push(form);
            ((FormRenderEvents.Render)FormRenderEvents.BEFORE.invoker()).onFormRender(form, context);

            try {
               renderer.render(context);
            } catch (Exception var4) {
               reportRenderFailure(form, var4);
            }

            ((FormRenderEvents.Render)FormRenderEvents.AFTER.invoker()).onFormRender(form, context);
            currentForm.pop();
         }
      }
   }

   private static void reportRenderFailure(Form form, Exception e) {
      StackTraceElement[] trace = e.getStackTrace();
      String key = form.getClass().getName() + "|" + e.getClass().getName() + "|" + (trace.length == 0 ? "" : trace[0].toString());
      if (reportedRenderFailures.add(key)) {
         LOGGER.error("[BBS form] {} failed to render - further repeats of this failure are silenced.", form.getClass().getSimpleName(), e);
      }
   }

   public static IBoneHierarchy getBoneHierarchy(Form form) {
      FormRenderer renderer = getRenderer(form);
      return renderer == null ? null : renderer.getBoneHierarchy();
   }

   public static List<String> getBones(Form form) {
      FormRenderer renderer = getRenderer(form);
      return renderer != null ? renderer.getBones() : Collections.emptyList();
   }

   @Environment(EnvType.CLIENT)
   public interface IFormRendererFactory<T extends Form> {
      FormRenderer<T> create(T var1);
   }
}
