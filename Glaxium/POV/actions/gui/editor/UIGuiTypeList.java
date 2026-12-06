package Glaxium.POV.actions.gui.editor;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiTypeEntry;
import Glaxium.POV.actions.gui.render.GuiActionRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;

public class UIGuiTypeList extends UIList<GuiTypeEntry> {
   public static final int ITEM_HEIGHT = 48;
   private static final GuiPovActionClip PREVIEW_CLIP = new GuiPovActionClip();

   public UIGuiTypeList(Consumer<List<GuiTypeEntry>> var1) {
      super(var1);
      this.scroll.scrollItemSize = 48;
   }

   private static <T> void setChannel(KeyframeChannel<T> var0, T var1) {
      if (var0 != null) {
         if (var0.isEmpty()) {
            var0.insert(0.0F, var1);
         } else {
            ((Keyframe)var0.getKeyframes().get(0)).setValue(var1);
         }
      }
   }

   protected String elementToString(UIContext var1, int var2, GuiTypeEntry var3) {
      return var3 == null ? "" : var3.name + " " + var3.id + " " + var3.category;
   }

   protected void renderElementPart(UIContext var1, GuiTypeEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
      if (var2 != null) {
         int var8 = var4 + 4;
         int var9 = var5 + 3;
         byte var10 = 60;
         byte var11 = 42;
         var1.batcher.box((float)var8, (float)var9, (float)(var8 + var10), (float)(var9 + var11), -2013265920);
         var1.batcher.outline((float)var8, (float)var9, (float)(var8 + var10), (float)(var9 + var11), var7 ? -855638017 : 1157627903);
         this.renderPreview(var1, var2, var8, var9, var10, var11);
         int var12 = var8 + var10 + 10;
         int var13 = var5 + 13;
         float var14 = 1.35F;
         class_1799 var15 = var2.getIcon();
         if (var15 != null && !var15.method_7960()) {
            try {
               var1.batcher.flush();
               class_4587 var16 = var1.batcher.getContext().method_51448();
               var16.method_22903();
               var16.method_46416((float)var12, (float)var13, 100.0F);
               var16.method_22905(var14, var14, 1.0F);
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(true);
               RenderSystem.depthFunc(515);
               RenderSystem.enableCull();
               RenderSystem.clear(256, class_310.field_1703);
               class_308.method_24211();
               var1.batcher.getContext().method_51427(var15, 0, 0);
               var1.batcher.getContext().method_51452();
               class_308.method_24210();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               var16.method_22909();
            } catch (Exception var27) {
            }
         }

         int var28 = var12 + 28;
         class_327 var17 = class_310.method_1551().field_1772;
         int var18 = var7 ? 16777215 : (var6 ? 16773290 : 16777215);
         var1.batcher.textShadow(var2.name, (float)var28, (float)(var5 + 10), var18);
         String var19 = var2.category != null ? var2.category : "GUI";
         int var20 = GuiTypeEntry.getCategoryColor(var2.category);
         int var21 = var17.method_1727(var2.name);
         int var22 = var28 + var21 + 6;
         int var23 = var5 + 9;
         int var24 = var17.method_1727(var19) + 6;
         byte var25 = 10;
         var1.batcher.box((float)var22, (float)var23, (float)(var22 + var24), (float)(var23 + var25), var20 & 16777215 | 855638016);
         var1.batcher.outline((float)var22, (float)var23, (float)(var22 + var24), (float)(var23 + var25), var20 & 16777215 | -1728053248);
         var1.batcher.text(var19, (float)(var22 + 3), (float)(var23 + 1), var20);
         int var26 = var7 ? 13691135 : (var6 ? 11579568 : 8947848);
         var1.batcher.textShadow("minecraft:" + var2.id, (float)var28, (float)(var5 + 25), var26);
      }
   }

   private void renderPreview(UIContext var1, GuiTypeEntry var2, int var3, int var4, int var5, int var6) {
      byte var7 = 2;
      int var8 = var5 - var7 * 2;
      int var9 = var6 - var7 * 2;
      int var10 = var2.regionWidth;
      int var11 = var2.regionHeight;
      if ("creative_inventory".equals(var2.id)) {
         var10 = 195;
         var11 = 192;
      }

      float var12 = Math.min((float)var8 / (float)var10, (float)var9 / (float)var11);
      int var13 = Math.max(1, Math.round((float)var10 * var12));
      int var14 = Math.max(1, Math.round((float)var11 * var12));
      int var15 = var3 + var7 + (var8 - var13) / 2;
      int var16 = var4 + var7 + (var9 - var14) / 2;
      setChannel(PREVIEW_CLIP.state, var2.id);
      setChannel(PREVIEW_CLIP.getDarknessOpacity(var2.id), 0.0F);
      setChannel(PREVIEW_CLIP.getCursorVisible(var2.id), false);
      setChannel(PREVIEW_CLIP.getOpacity(var2.id), 1.0F);
      setChannel(PREVIEW_CLIP.getFurnaceLit(var2.id), 0.0F);
      setChannel(PREVIEW_CLIP.getFurnaceCook(var2.id), 0.0F);
      setChannel(PREVIEW_CLIP.getBrewProgress(var2.id), 0.0F);
      setChannel(PREVIEW_CLIP.getBrewFuel(var2.id), 0.0F);
      setChannel(PREVIEW_CLIP.getBrewBubbles(var2.id), false);
      setChannel(PREVIEW_CLIP.anvilName, "");
      setChannel(PREVIEW_CLIP.getLayout(var2.id), new Transform());
      class_4587 var17 = var1.batcher.getContext().method_51448();
      var17.method_22903();
      var17.method_46416((float)var15 + (float)var13 / 2.0F, (float)var16 + (float)var14 / 2.0F, 0.0F);
      var17.method_22905(var12, var12, 1.0F);
      var17.method_46416((float)(-var10) / 2.0F, (float)(-var11) / 2.0F, 0.0F);
      var1.batcher.flush();
      var1.batcher.getContext().method_44379(var3, var4, var3 + var5, var4 + var6);
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.depthFunc(515);
      RenderSystem.enableCull();
      RenderSystem.clear(256, class_310.field_1703);

      try {
         GuiActionRenderer.renderGuiClip(var17, var1.batcher, null, PREVIEW_CLIP, null, 0.0F, var10, var11, false, true);
         var1.batcher.getContext().method_51452();
      } catch (Exception var22) {
      } finally {
         class_308.method_24210();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         var1.batcher.flush();
         var1.batcher.getContext().method_44380();
         var17.method_22909();
      }
   }

   static {
      PREVIEW_CLIP.tick.set(Integer.valueOf(0));
      PREVIEW_CLIP.duration.set(Integer.valueOf(100));
      PREVIEW_CLIP.enchantBookOpen.insert(0.0F, 0.0F);
      PREVIEW_CLIP.enchantPlayerLevel.insert(0.0F, 0);
      PREVIEW_CLIP.enchantSeed.insert(0.0F, 0);
      PREVIEW_CLIP.enchantOffers.insert(0.0F, "");
      PREVIEW_CLIP.gamemodeSelection.insert(0.0F, 0);
      PREVIEW_CLIP.creativeTab.insert(0.0F, 0);
      PREVIEW_CLIP.creativePage.insert(0.0F, 0);
      PREVIEW_CLIP.creativeScroll.insert(0.0F, 0.0F);
      PREVIEW_CLIP.creativeRow.insert(0.0F, 0);
      PREVIEW_CLIP.anvilName.insert(0.0F, "");
   }
}
