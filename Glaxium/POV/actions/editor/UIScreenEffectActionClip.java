package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.actions.screeneffect.ScreenEffectEntry;
import Glaxium.POV.actions.screeneffect.ScreenEffectPresetEntry;
import Glaxium.POV.actions.screeneffect.ScreenEffectPresets;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIUnifiedPickOverlayPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.context.ContextAction;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuIcon;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_7923;

public class UIScreenEffectActionClip extends UIPovActionClip<ScreenEffectPovActionClip> {
   public static ScreenEffectPovActionClip currentClip;
   public static UIScreenEffectActionClip currentPanel;
   public UIScreenEffectActionClip.UIScreenEffectList effectsList;
   public UIButton editKeyframes;
   public UIKeyframeEditor keyframes;
   public UIButton pickTotemItem;
   public UIIcon clearTotemItem;
   public UIElement totemSection;
   public UIColor effectColor;
   public UIElement colorSection;
   private ScreenEffectEntry selected;

   public UIScreenEffectActionClip(ScreenEffectPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
      currentClip = var1;
      currentPanel = this;
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      currentClip = this.clip;
      currentPanel = this;
      this.keyframes = new UIKeyframeEditor(var1 -> new UIFilmKeyframes(this.editor, var1));
      this.keyframes.view.full(this.keyframes).w(1.0F);
      this.keyframes.view.duration(() -> this.clip.duration.get());
      this.editKeyframes = new UIButton(IKey.constant("Edit Keyframes"), var1 -> {
         currentClip = this.clip;
         currentPanel = this;
         this.updateKeyframeSheets();
         this.editor.embedView(this.keyframes);
         this.keyframes.view.resetView();
         if (this.keyframes.view.getGraph() != null) {
            this.keyframes.view.getGraph().clearSelection();
         }
      });
      this.pickTotemItem = new UIButton(IKey.constant("Pick Item"), var1 -> this.openTotemItemPicker());
      this.pickTotemItem.tooltip(IKey.constant("Select item to display during totem popup"));
      this.pickTotemItem.h(20);
      this.clearTotemItem = new UIIcon(Icons.CLOSE, var1 -> {
         this.clip.totemItem.set("minecraft:totem_of_undying");
         this.fillData();
         this.editor.fillData();
      });
      this.clearTotemItem.tooltip(IKey.constant("Reset to default Totem of Undying"));
      this.clearTotemItem.wh(20, 20);
      this.totemSection = UI.column(UI.label(IKey.constant("Totem Item")), UI.row(this.pickTotemItem, this.clearTotemItem));
      this.effectColor = new UIColor(var1 -> {
         if (this.selected != null) {
            String var2 = this.selected.getEffectId().toLowerCase();
            Color var3 = Color.rgb(var1);
            switch (var2) {
               case "fire":
                  this.clip.fireColor.set(var3);
                  break;
               case "portal":
                  this.clip.portalColor.set(var3);
                  break;
               case "frost":
                  this.clip.frostColor.set(var3);
                  break;
               case "underwater":
                  this.clip.underwaterColor.set(var3);
            }

            this.editor.fillData();
         }
      });
      this.colorSection = UI.column(UI.label(IKey.constant("Tint Color")), this.effectColor);
      this.effectsList = new UIScreenEffectActionClip.UIScreenEffectList(this, var1 -> {
         List var2 = this.effectsList.getCurrent();
         this.selected = var2 != null && !var2.isEmpty() ? (ScreenEffectEntry)var2.get(0) : null;
         this.updateDetailSections();
      });
      this.effectsList.h(160);
   }

   public void updateKeyframeSheets() {
      this.keyframes.view.removeAllSheets();
      List var1 = this.clip.getActiveEffectList();
      int var2 = 0;

      for (String var4 : var1) {
         ScreenEffectPresetEntry var5 = ScreenEffectPresets.getById(var4);
         String var6 = var5 != null ? var5.name : var4.toUpperCase();
         int var7 = UIKeyframeEditor.COLORS[var2++ % UIKeyframeEditor.COLORS.length];
         String var9 = var4.toLowerCase();

         Icon var8 = switch (var9) {
            case "vignette" -> Icons.OUTLINE_SPHERE;
            case "night_vision" -> Icons.LIGHT;
            case "blindness" -> Icons.INVISIBLE;
            case "darkness" -> Icons.SPHERE;
            case "spyglass" -> Icons.LOOKING;
            case "frost" -> Icons.SNOWFLAKE;
            case "portal" -> Icons.MAZE;
            case "fire" -> Icons.SUN;
            case "pumpkin" -> Icons.HEART_ALT;
            case "suffocation" -> Icons.BLOCK;
            case "totem" -> Icons.HEART;
            case "underwater" -> Icons.DROP;
            case "nausea" -> Icons.BUBBLE;
            default -> Icons.IMAGE;
         };
         UIKeyframeSheet.Section var12 = new UIKeyframeSheet.Section("screen_effect/" + var4, IKey.constant(var6), var8, var7);
         String var13 = var4.toLowerCase();
         switch (var13) {
            case "vignette":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.vignetteVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12, new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Opacity"), 16777215, this.clip.vignetteOpacity, null).icon(Icons.FADING)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_color", IKey.constant("Tint Color"), 5635925, this.clip.vignetteColor, null).icon(Icons.COLOR).seed(Color::new)
               );
               break;
            case "night_vision":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.nightVisionVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Brightness / Opacity"), 16777045, this.clip.nightVisionOpacity, null).icon(Icons.LIGHT)
               );
               this.addSheet(var12, new UIKeyframeSheet(var4 + "_flash", IKey.constant("Flash"), 16777215, this.clip.nightVisionFlash, null).icon(Icons.FADING));
               break;
            case "blindness":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.blindnessVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Blindness Opacity"), 3355443, this.clip.blindnessOpacity, null).icon(Icons.FADING)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_radius", IKey.constant("Circle Radius (Blocks)"), 5592405, this.clip.blindnessRadius, null).icon(Icons.SPHERE)
               );
               break;
            case "darkness":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.darknessVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Darkness Opacity / Pulse"), 3355443, this.clip.darknessOpacity, null)
                     .icon(Icons.FADING)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_radius", IKey.constant("Circle Radius (Blocks)"), 5592405, this.clip.darknessRadius, null).icon(Icons.SPHERE)
               );
               break;
            case "spyglass":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.spyglassVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_scale", IKey.constant("Spyglass Scale"), 5636095, this.clip.spyglassScale, null)
                     .icon(Icons.SCALE)
                     .seed(() -> 1.12F)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_zoom", IKey.constant("Zoom"), 16777045, this.clip.spyglassZoom, null).icon(Icons.SEARCH).seed(() -> 0.102F)
               );
               break;
            case "frost":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.frostVisible, null).icon(Icons.VISIBLE).seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_progress", IKey.constant("Frost Progress"), 5636095, this.clip.frostProgress, null)
                     .icon(Icons.SNOWFLAKE)
                     .seed(() -> 1.0F)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_zoom", IKey.constant("Zoom Multiplier"), 5614335, this.clip.frostZoom, null).icon(Icons.SEARCH).seed(() -> 1.0F)
               );
               break;
            case "portal":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.portalVisible, null).icon(Icons.VISIBLE).seed(() -> true)
               );
               this.addSheet(
                  var12, new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Portal Opacity"), 11141290, this.clip.portalOpacity, null).icon(Icons.FADING)
               );
               break;
            case "fire":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.fireVisible, null).icon(Icons.VISIBLE).seed(() -> true)
               );
               break;
            case "pumpkin":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.pumpkinVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12, new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Pumpkin Opacity"), 16755200, this.clip.pumpkinOpacity, null).icon(Icons.FADING)
               );
               break;
            case "suffocation":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.suffocationVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_block", IKey.constant("Block ID"), 13421772, this.clip.suffocationBlock, null)
                     .icon(Icons.BLOCK)
                     .seed(() -> "minecraft:stone")
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Suffocation Opacity"), 8947848, this.clip.suffocationOpacity, null).icon(Icons.FADING)
               );
               break;
            case "totem":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.totemVisible, null).icon(Icons.VISIBLE).seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_progress", IKey.constant("Pop Progress"), 16777045, this.clip.totemProgress, null)
                     .icon(Icons.PLAY)
                     .seed(() -> 0.0F)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_flipped", IKey.constant("Flipped (Left Hand)"), 5614335, this.clip.totemFlipped, null)
                     .icon(Icons.FLIP_HORIZONTAL)
                     .seed(() -> false)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_particles", IKey.constant("Totem Particles"), 5636095, this.clip.totemParticles, null)
                     .icon(Icons.PARTICLE)
                     .seed(() -> true)
               );
               break;
            case "underwater":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.underwaterVisible, null)
                     .icon(Icons.VISIBLE)
                     .seed(() -> true)
               );
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Underwater Opacity"), 5614335, this.clip.underwaterOpacity, null)
                     .icon(Icons.DROP)
                     .seed(() -> 0.1F)
               );
               break;
            case "nausea":
               this.addSheet(
                  var12,
                  new UIKeyframeSheet(var4 + "_visible", IKey.constant("Visible"), 5635925, this.clip.nauseaVisible, null).icon(Icons.VISIBLE).seed(() -> true)
               );
               this.addSheet(
                  var12, new UIKeyframeSheet(var4 + "_distortion", IKey.constant("Distortion"), 5635925, this.clip.nauseaDistortion, null).icon(Icons.CURVES)
               );
               this.addSheet(
                  var12, new UIKeyframeSheet(var4 + "_opacity", IKey.constant("Overlay Opacity"), 5635925, this.clip.nauseaOpacity, null).icon(Icons.FADING)
               );
         }
      }
   }

   private void addSheet(UIKeyframeSheet.Section var1, UIKeyframeSheet var2) {
      if (var2 != null) {
         var2.section = var1;
         this.keyframes.view.addSheet(var2);
      }
   }

   public void openAddEffectMenu(UIContext var1) {
      var1.replaceContextMenu(
         var2 -> {
            if (this.selected != null) {
               var2.icons.add(new MenuIcon(MenuVerb.REMOVE, () -> {
                  this.clip.removeEffect(this.selected);
                  this.selected = null;
                  this.refreshList();
                  this.updateKeyframeSheets();
                  this.editor.fillData();
               }));
            }

            var2.action(
               Icons.SUN,
               IKey.constant("Environment & Vision"),
               () -> var1.replaceContextMenu(
                     var2x -> this.populateCategoryMenu(
                           var1,
                           var2x,
                           List.of(
                              ScreenEffectPresets.VIGNETTE,
                              ScreenEffectPresets.NIGHT_VISION,
                              ScreenEffectPresets.BLINDNESS,
                              ScreenEffectPresets.DARKNESS,
                              ScreenEffectPresets.SPYGLASS
                           )
                        )
                  )
            );
            var2.action(
               Icons.CLOSE,
               IKey.constant("Hazards & Environment"),
               () -> var1.replaceContextMenu(
                     var2x -> this.populateCategoryMenu(
                           var1,
                           var2x,
                           List.of(
                              ScreenEffectPresets.FIRE,
                              ScreenEffectPresets.UNDERWATER,
                              ScreenEffectPresets.FROST,
                              ScreenEffectPresets.PORTAL,
                              ScreenEffectPresets.SUFFOCATION,
                              ScreenEffectPresets.PUMPKIN
                           )
                        )
                  )
            );
            var2.action(
               Icons.SAVED,
               IKey.constant("Status & Popups"),
               () -> var1.replaceContextMenu(var2x -> this.populateCategoryMenu(var1, var2x, List.of(ScreenEffectPresets.NAUSEA, ScreenEffectPresets.TOTEM)))
            );
         }
      );
   }

   private void populateCategoryMenu(UIContext var1, ContextMenuManager var2, List<ScreenEffectPresetEntry> var3) {
      for (ScreenEffectPresetEntry var5 : var3) {
         if (!this.clip.hasEffect(var5.id)) {
            var2.actions.add(new UIScreenEffectActionClip.ScreenEffectContextAction(var5, () -> {
               ScreenEffectEntry var2x = new ScreenEffectEntry(var5.id);
               this.clip.addEffect(var2x);
               this.selected = var2x;
               this.refreshList();
               this.updateKeyframeSheets();
               this.editor.fillData();
            }));
         }
      }
   }

   private void refreshList() {
      this.effectsList.setList(this.clip.getEffects());
      if (this.selected != null && this.clip.getEffects().contains(this.selected)) {
         this.effectsList.setCurrentScroll(this.selected);
      } else if (!this.clip.getEffects().isEmpty()) {
         this.selected = this.clip.getEffects().get(0);
         this.effectsList.setCurrentScroll(this.selected);
      } else {
         this.selected = null;
      }

      this.updateKeyframeSheets();
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels
         .add(this.section(IKey.constant("Screen Effects"), new UIElement[]{this.editKeyframes, this.effectsList, this.totemSection, this.colorSection}));
   }

   private void openTotemItemPicker() {
      UIContext var1 = this.getContext();
      if (var1 != null) {
         String var2 = this.clip.totemItem.get();
         class_1799 var3 = createItemStack(var2 != null && !var2.isEmpty() ? var2 : "minecraft:totem_of_undying");
         UIUnifiedPickOverlayPanel var4 = UIUnifiedPickOverlayPanel.forItem(var1x -> {
            if (var1x != null && !var1x.method_7960()) {
               String var2x = class_7923.field_41178.method_10221(var1x.method_7909()).toString();
               this.clip.totemItem.set(var2x);
               this.fillData();
               this.editor.fillData();
            }
         }, var3);
         UIOverlay.addOverlay(var1, var4, 280, 240);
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

         return new class_1799(class_1802.field_8288);
      } else {
         return new class_1799(class_1802.field_8288);
      }
   }

   private void updateDetailSections() {
      boolean var1 = this.selected != null && "totem".equalsIgnoreCase(this.selected.getEffectId());
      this.totemSection.setVisible(var1);
      if (var1) {
         String var2 = this.clip.totemItem.get();
         if (var2 != null && !var2.isEmpty()) {
            String var3 = var2.replace("minecraft:", "");
            this.pickTotemItem.label = IKey.constant("Item: " + var3);
            this.clearTotemItem.setVisible(!"minecraft:totem_of_undying".equals(var2));
         } else {
            this.pickTotemItem.label = IKey.constant("Pick Item");
            this.clearTotemItem.setVisible(false);
         }
      }

      boolean var7 = this.selected != null && isColorableEffect(this.selected.getEffectId());
      this.colorSection.setVisible(var7);
      if (var7) {
         String var5 = this.selected.getEffectId().toLowerCase();

         Color var8 = switch (var5) {
            case "fire" -> (Color)this.clip.fireColor.get();
            case "portal" -> (Color)this.clip.portalColor.get();
            case "frost" -> (Color)this.clip.frostColor.get();
            case "underwater" -> (Color)this.clip.underwaterColor.get();
            default -> Color.white();
         };
         if (var8 != null) {
            this.effectColor.picker.setColor(var8.getRGBColor());
         }
      }
   }

   private static boolean isColorableEffect(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.toLowerCase();
         return "fire".equals(var1) || "portal".equals(var1) || "frost".equals(var1) || "underwater".equals(var1);
      }
   }

   @Override
   public void fillData() {
      super.fillData();
      currentClip = this.clip;
      currentPanel = this;
      this.refreshList();
      this.updateDetailSections();
   }

   public static class ScreenEffectContextAction extends ContextAction {
      private final ScreenEffectPresetEntry preset;

      public ScreenEffectContextAction(ScreenEffectPresetEntry var1, Runnable var2) {
         super(Icons.NONE, IKey.constant(var1.name), var2);
         this.preset = var1;
      }

      @Override
      public int getWidth(FontRenderer var1) {
         return 32 + var1.getWidth(this.label.get());
      }

      @Override
      public void render(UIContext var1, FontRenderer var2, int var3, int var4, int var5, int var6, boolean var7, boolean var8) {
         this.renderBackground(var1, var3, var4, var5, var6, var7, var8);
         int var9 = var3 + 3;
         int var10 = var4 + (var6 - 16) / 2;
         var1.batcher.box((float)(var9 - 1), (float)(var10 - 1), (float)(var9 + 17), (float)(var10 + 17), -872415232);
         class_332 var11 = var1.batcher.getContext();
         if (var11 != null) {
            class_1799 var12 = this.preset.createIconStack();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(true);
            var11.method_51427(var12, var9, var10);
            RenderSystem.disableDepthTest();
         }

         var1.batcher.text(this.label.get(), (float)(var3 + 24), (float)(var4 + (var6 - var2.getHeight()) / 2 + 1), -1, false);
      }
   }

   public static class UIScreenEffectList extends UIList<ScreenEffectEntry> {
      private final UIScreenEffectActionClip parent;

      public UIScreenEffectList(UIScreenEffectActionClip var1, Consumer<List<ScreenEffectEntry>> var2) {
         super(var2);
         this.parent = var1;
         this.scroll.scrollItemSize = 22;
         this.emptyState(IKey.constant("Right-click to add screen effects"));
      }

      @Override
      public boolean subMouseClicked(UIContext var1) {
         if (var1.mouseButton == 1 && this.area.isInside(var1)) {
            this.parent.openAddEffectMenu(var1);
            return true;
         } else {
            return super.subMouseClicked(var1);
         }
      }

      @Override
      public void render(UIContext var1) {
         var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -871099372);
         var1.batcher.outline((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), 872415231);
         super.render(var1);
      }

      public void renderListElement(UIContext var1, ScreenEffectEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         RowStyle.row(var1.batcher, var4, var5, this.area.w, var8, this.rowColor(var2), this.isHeader(var2), var6, var7);
         this.renderElementPart(var1, var2, var3, var4, var5, var6, var7);
      }

      protected void renderElementPart(UIContext var1, ScreenEffectEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         int var9 = var4 + 3;
         int var10 = var5 + (var8 - 16) / 2;
         var1.batcher.box((float)(var9 - 1), (float)(var10 - 1), (float)(var9 + 17), (float)(var10 + 17), -872415232);
         class_332 var11 = var1.batcher.getContext();
         if (var11 != null) {
            class_1799 var12 = var2.createIconStack();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(true);
            var11.method_51427(var12, var9, var10);
            RenderSystem.disableDepthTest();
         }

         int var14 = var4 + 24;
         String var13 = var2.getDisplayName();
         var1.batcher.textShadow(var13, (float)var14, (float)(var5 + (var8 - var1.batcher.getFont().getHeight()) / 2), RowStyle.textColor(var6 || var7));
      }
   }
}
