package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.ToastPovActionClip;
import Glaxium.POV.actions.toast.ToastPresets;
import Glaxium.POV.actions.toast.ToastTypeEntry;
import Glaxium.POV.actions.toast.editor.UIToastOverlayPanel;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIUnifiedPickOverlayPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_7923;

public class UIToastActionClip extends UIPovActionClip<ToastPovActionClip> {
   public UIButton pickToast;
   public UIElement previewCard;
   public UITextbox customTitle;
   public UITextbox customDescription;
   public UIButton pickItem;
   public UIIcon clearItem;
   public UIButton pickTexture;
   public UIIcon clearTexture;

   public UIToastActionClip(ToastPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.pickToast = new UIButton(IKey.constant("Pick Toast Type"), var1 -> this.openToastPicker());
      this.pickToast.tooltip(IKey.constant("Choose a preset toast from Advancements, Recipes, Tutorials, or System notifications"));
      this.previewCard = new UIElement() {
         @Override
         public void render(UIContext var1) {
            int var2 = this.area.x;
            int var3 = this.area.y;
            int var4 = this.area.w;
            int var5 = this.area.h;
            var1.batcher.box((float)var2, (float)var3, (float)(var2 + var4), (float)(var3 + var5), -870836200);
            var1.batcher.outline((float)var2, (float)var3, (float)(var2 + var4), (float)(var3 + var5), 872415231);
            class_332 var6 = var1.batcher.getContext();
            if (var6 != null) {
               ToastTypeEntry var7 = ToastPresets.getById(UIToastActionClip.this.clip.getPresetId());
               Link var8 = UIToastActionClip.this.clip.getCustomTexture();
               if (var8 != null) {
                  Texture var9 = BBSModClient.getTextures().getTexture(var8);
                  if (var9 != null && var9.isValid() && var9.id > 0) {
                     var1.batcher.fullTexturedBox(var9, (float)(var2 + 6), (float)(var3 + (var5 - 16) / 2), 16.0F, 16.0F);
                  }
               } else {
                  String var16 = UIToastActionClip.this.clip.getEffectiveIcon();
                  class_1799 var10 = UIToastActionClip.createItemStack(var16);
                  RenderSystem.enableBlend();
                  RenderSystem.enableDepthTest();
                  RenderSystem.depthFunc(515);
                  RenderSystem.depthMask(true);
                  if ("recipe".equalsIgnoreCase(UIToastActionClip.this.clip.getEffectiveFrameType())) {
                     var6.method_51448().method_22903();
                     var6.method_51448().method_46416((float)(var2 + 2), (float)(var3 + (var5 - 16) / 2 - 2), 0.0F);
                     var6.method_51448().method_22905(0.6F, 0.6F, 1.0F);
                     var6.method_51427(new class_1799(class_1802.field_8465), 0, 0);
                     var6.method_51448().method_22909();
                  }

                  var6.method_51427(var10, var2 + 6, var3 + (var5 - 16) / 2);
                  RenderSystem.disableDepthTest();
               }

               String var17 = UIToastActionClip.this.clip.getEffectiveTitle();
               String var18 = UIToastActionClip.this.clip.getEffectiveDescription();
               int var11 = Math.max(10, var4 - 34);
               class_327 var12 = var1.batcher.getFont().getRenderer();
               String var13 = var12 != null ? var12.method_27523(var17, var11) : var17;
               String var14 = var12 != null ? var12.method_27523(var18, var11) : var18;
               int var15 = "recipe".equalsIgnoreCase(UIToastActionClip.this.clip.getEffectiveFrameType()) ? -13421773 : -5592406;
               var1.batcher.text(var13, (float)(var2 + 28), (float)(var3 + 4), var7.getTitleColor(), false);
               var1.batcher.text(var14, (float)(var2 + 28), (float)(var3 + 14), var15, false);
            }

            super.render(var1);
         }
      };
      this.previewCard.h(28);
      this.customTitle = new UITextbox(100, var1 -> this.clip.setCustomTitle(var1));
      this.customTitle.tooltip(IKey.constant("Optional custom title override (leave empty to use preset title)"));
      this.customDescription = new UITextbox(100, var1 -> this.clip.setCustomDescription(var1));
      this.customDescription.tooltip(IKey.constant("Optional custom description override (leave empty to use preset description)"));
      this.pickItem = new UIButton(IKey.constant("Pick Item"), var1 -> this.openItemPicker());
      this.pickItem.tooltip(IKey.constant("Select custom item icon for this toast"));
      this.pickItem.h(20);
      this.clearItem = new UIIcon(Icons.CLOSE, var1 -> {
         this.clip.setCustomIcon("");
         this.fillData();
         this.editor.fillData();
      });
      this.clearItem.tooltip(IKey.constant("Reset custom item"));
      this.clearItem.wh(20, 20);
      this.pickTexture = new UIButton(IKey.constant("Pick Texture"), var1 -> this.openTexturePicker());
      this.pickTexture.tooltip(IKey.constant("Choose a custom texture (ignores item icon if selected)"));
      this.pickTexture.h(20);
      this.clearTexture = new UIIcon(Icons.CLOSE, var1 -> {
         this.clip.setCustomTexture(null);
         this.fillData();
         this.editor.fillData();
      });
      this.clearTexture.tooltip(IKey.constant("Remove custom texture"));
      this.clearTexture.wh(20, 20);
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Toast Preset"), new UIElement[]{this.previewCard, this.pickToast}));
      UIElement var1 = UI.row(2, 0, 20, this.pickItem, this.clearItem).h(20);
      UIElement var2 = UI.row(2, 0, 20, this.pickTexture, this.clearTexture).h(20);
      this.panels.add(this.section(IKey.constant("Custom Overrides"), new UIElement[]{this.customTitle, this.customDescription, var1, var2}));
   }

   @Override
   public void fillData() {
      super.fillData();
      if (!this.customTitle.isFocused()) {
         this.customTitle.setText(this.clip.getCustomTitle());
      }

      this.customTitle.placeholder(IKey.constant(this.clip.getEffectiveTitle()));
      if (!this.customDescription.isFocused()) {
         this.customDescription.setText(this.clip.getCustomDescription());
      }

      this.customDescription.placeholder(IKey.constant(this.clip.getEffectiveDescription()));
      String var1 = this.clip.getCustomIcon();
      if (var1 != null && !var1.isEmpty()) {
         String var2 = var1.replace("minecraft:", "");
         this.pickItem.label = IKey.constant("Item: " + var2);
         this.clearItem.setVisible(true);
      } else {
         this.pickItem.label = IKey.constant("Pick Item");
         this.clearItem.setVisible(false);
      }

      Link var3 = this.clip.getCustomTexture();
      if (var3 != null) {
         this.pickTexture.label = IKey.constant("Tex: " + var3.path);
         this.clearTexture.setVisible(true);
      } else {
         this.pickTexture.label = IKey.constant("Pick Texture");
         this.clearTexture.setVisible(false);
      }
   }

   private void openToastPicker() {
      UIContext var1 = this.getContext();
      if (var1 != null) {
         UIToastOverlayPanel var2 = new UIToastOverlayPanel(IKey.constant("Pick Toast"), var1x -> {
            this.clip.applyPreset(var1x);
            this.fillData();
            this.editor.fillData();
         });
         UIOverlay.addOverlay(var1, var2, 240, 200);
      }
   }

   private void openItemPicker() {
      UIContext var1 = this.getContext();
      if (var1 != null) {
         class_1799 var2 = createItemStack(this.clip.getEffectiveIcon());
         UIUnifiedPickOverlayPanel var3 = UIUnifiedPickOverlayPanel.forItem(var1x -> {
            if (var1x != null && !var1x.method_7960()) {
               String var2x = class_7923.field_41178.method_10221(var1x.method_7909()).toString();
               this.clip.setCustomIcon(var2x);
               this.fillData();
               this.editor.fillData();
            }
         }, var2);
         UIOverlay.addOverlay(var1, var3, 280, 240);
      }
   }

   private void openTexturePicker() {
      UIContext var1 = this.getContext();
      if (var1 != null) {
         UITexturePicker.open(var1, this.clip.getCustomTexture(), var1x -> {
            this.clip.setCustomTexture(var1x);
            this.fillData();
            this.editor.fillData();
         });
      }
   }

   private static class_1799 createItemStack(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            class_1792 var1 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60654(var0));
            if (var1 != null && var1 != class_1802.field_8162) {
               return new class_1799(var1);
            }
         } catch (Exception var2) {
         }
      }

      return new class_1799(class_1802.field_8477);
   }
}
