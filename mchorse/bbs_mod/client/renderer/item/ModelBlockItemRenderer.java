package mchorse.bbs_mod.client.renderer.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.blocks.entities.ModelProperties;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry.DynamicItemRenderer;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_811;
import net.minecraft.class_9279;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public class ModelBlockItemRenderer implements DynamicItemRenderer {
   private Map<class_1799, ModelBlockItemRenderer.Item> map = new HashMap<>();

   public void update() {
      Iterator<ModelBlockItemRenderer.Item> it = this.map.values().iterator();

      while (it.hasNext()) {
         ModelBlockItemRenderer.Item item = it.next();
         if (item.expiration <= 0) {
            it.remove();
         }

         item.expiration--;
         item.entity.getProperties().update(item.formEntity);
         item.formEntity.update();
      }
   }

   public void render(class_1799 stack, class_811 mode, class_4587 matrices, class_4597 vertexConsumers, int light, int overlay) {
      ModelBlockItemRenderer.Item item = this.get(stack);
      if (item != null) {
         ModelProperties properties = item.entity.getProperties();
         Form form = properties.getForm(mode);
         if (form != null) {
            item.expiration = 20;
            Transform transform = properties.getTransform(mode);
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

   public ModelBlockItemRenderer.Item get(class_1799 stack) {
      if (stack == null || stack.method_7909() != BBSMod.MODEL_BLOCK_ITEM) {
         return null;
      } else if (this.map.containsKey(stack)) {
         return this.map.get(stack);
      } else {
         ModelBlockEntity entity = new ModelBlockEntity(class_2338.field_10980, BBSMod.MODEL_BLOCK.method_9564());
         ModelBlockItemRenderer.Item item = new ModelBlockItemRenderer.Item(entity);
         this.map.put(stack, item);
         class_9279 nbtComponent = (class_9279)stack.method_57824(class_9334.field_49611);
         if (nbtComponent == null) {
            return item;
         } else {
            class_1937 world = class_310.method_1551().field_1687;
            if (world != null) {
               entity.method_11014(nbtComponent.method_57463(), world.method_30349());
            }

            return item;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Item {
      public ModelBlockEntity entity;
      public IEntity formEntity;
      public int expiration = 20;

      public Item(ModelBlockEntity entity) {
         this.entity = entity;
         this.formEntity = new StubEntity(class_310.method_1551().field_1687);
      }
   }
}
