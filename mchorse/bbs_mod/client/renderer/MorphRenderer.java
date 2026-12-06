package mchorse.bbs_mod.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.selectors.ISelectorOwnerProvider;
import mchorse.bbs_mod.selectors.SelectorOwner;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.morphing.UIMorphingPanel;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import net.minecraft.class_922;

@Environment(EnvType.CLIENT)
public class MorphRenderer {
   public static boolean hidePlayer = false;

   public static boolean renderPlayer(class_742 player, float f, float g, class_4587 matrixStack, class_4597 vertexConsumerProvider, int i) {
      if (hidePlayer && FormUtilsClient.getCurrentForm() instanceof MobForm form && !form.isPlayer()) {
         return true;
      } else {
         Morph morph = Morph.getMorph(player);
         if (morph != null && morph.getForm() != null) {
            if (canRender()) {
               RenderSystem.enableDepthTest();
               float bodyYaw = Lerps.lerp(player.field_6220, player.field_6283, g);
               int overlay = class_922.method_23622(player, 0.0F);
               matrixStack.method_22903();
               matrixStack.method_22907(class_7833.field_40716.rotationDegrees(-bodyYaw));
               DeathPose.apply(matrixStack, player.field_6213, g);
               FormUtilsClient.render(
                  morph.getForm(),
                  new FormRenderingContext()
                     .set(FormRenderType.ENTITY, morph.entity, matrixStack, i, overlay, g)
                     .camera(class_310.method_1551().field_1773.method_19418())
               );
               matrixStack.method_22909();
               RenderSystem.disableDepthTest();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean canRender() {
      if (UIScreen.getCurrentMenu() instanceof UIDashboard dashboard && dashboard.getPanels().panel instanceof UIMorphingPanel morphingPanel) {
         return !morphingPanel.palette.editor.isEditing();
      }

      return true;
   }

   public static boolean renderLivingEntity(class_1309 livingEntity, float f, float g, class_4587 matrixStack, class_4597 vertexConsumerProvider, int i, int o) {
      if (!(livingEntity instanceof ISelectorOwnerProvider)) {
         return false;
      } else {
         SelectorOwner owner = ((ISelectorOwnerProvider)livingEntity).getOwner();
         owner.check();
         Form form = owner.getForm();
         if (form != null) {
            RenderSystem.enableDepthTest();
            float bodyYaw = Lerps.lerp(livingEntity.field_6220, livingEntity.field_6283, g);
            matrixStack.method_22903();
            matrixStack.method_22907(class_7833.field_40716.rotationDegrees(-bodyYaw));
            DeathPose.apply(matrixStack, livingEntity.field_6213, g);
            FormUtilsClient.render(
               form,
               new FormRenderingContext()
                  .set(FormRenderType.ENTITY, owner.entity, matrixStack, i, o, g)
                  .camera(class_310.method_1551().field_1773.method_19418())
            );
            matrixStack.method_22909();
            RenderSystem.disableDepthTest();
            return true;
         } else {
            return false;
         }
      }
   }
}
