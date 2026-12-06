package mchorse.bbs_mod.client.renderer.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.items.GunProperties;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.model_blocks.UIModelBlockEditorMenu;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry.DynamicItemRenderer;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_811;

@Environment(EnvType.CLIENT)
public class GunItemRenderer implements DynamicItemRenderer {
   private Map<class_1799, GunItemRenderer.Item> map = new HashMap<>();

   public void update() {
      Iterator<GunItemRenderer.Item> it = this.map.values().iterator();

      while (it.hasNext()) {
         GunItemRenderer.Item item = it.next();
         if (item.expiration <= 0) {
            it.remove();
         }

         item.expiration--;
         item.properties.update(item.formEntity);
         item.formEntity.update();
      }
   }

   public void render(class_1799 stack, class_811 mode, class_4587 matrices, class_4597 vertexConsumers, int light, int overlay) {
      GunItemRenderer.Item item = this.get(stack);
      if (item != null) {
         GunProperties properties = item.properties;
         Form form = properties.getForm(mode);
         Transform transform = properties.getTransform(mode);
         boolean zoom = mode.method_29998() && BBSModClient.getGunZoom() != null && properties.getZoomForm() != null;
         if (zoom) {
            form = properties.getZoomForm();
            transform = properties.zoomTransform;
         }

         if (UIScreen.getCurrentMenu() instanceof UIModelBlockEditorMenu editorMenu && editorMenu.currentSection == editorMenu.sectionZoom) {
            form = editorMenu.getGunProperties().getZoomForm();
            transform = editorMenu.getGunProperties().zoomTransform;
         }

         if (form != null) {
            item.expiration = 20;
            matrices.method_22903();
            matrices.method_46416(0.5F, 0.0F, 0.5F);
            MatrixStackUtils.applyTransform(matrices, transform);
            RenderSystem.enableDepthTest();
            FormUtilsClient.render(
               form,
               new FormRenderingContext()
                  .set(
                     FormRenderType.fromModelMode(mode), item.formEntity, matrices, light, overlay, class_310.method_1551().method_60646().method_60637(false)
                  )
                  .camera(class_310.method_1551().field_1773.method_19418())
            );
            RenderSystem.disableDepthTest();
            matrices.method_22909();
         }
      }
   }

   public GunItemRenderer.Item get(class_1799 stack) {
      if (stack == null || stack.method_7909() != BBSMod.GUN_ITEM) {
         return null;
      } else if (this.map.containsKey(stack)) {
         return this.map.get(stack);
      } else {
         GunItemRenderer.Item item = new GunItemRenderer.Item(GunProperties.get(stack));
         this.map.put(stack, item);
         return item;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Item {
      public GunProperties properties;
      public IEntity formEntity;
      public int expiration = 20;

      public Item(GunProperties properties) {
         this.properties = properties;
         this.formEntity = new StubEntity(class_310.method_1551().field_1687);
      }
   }
}
