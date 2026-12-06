package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.GuiTypeEntry;
import Glaxium.POV.actions.gui.editor.UIGuiSlotEditor;
import Glaxium.POV.actions.gui.editor.UIGuiTypeOverlayPanel;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;

public class UIGuiActionClip extends UIPovActionClip<GuiPovActionClip> {
   public UIButton editKeyframes;
   public UIButton guiType;
   public UIKeyframeEditor keyframes;
   public UIElement guiKeyframesSection;
   public UISection guiSettingsSection;
   public UIGuiSlotEditor slotEditor;
   private boolean wasSlotSelected = false;
   private Keyframe<?> lastSelectedKeyframe = null;

   public UIGuiActionClip(GuiPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.keyframes = new UIKeyframeEditor(var1 -> new UIFilmKeyframes(this.editor, var1));
      this.keyframes.view.duration(() -> this.clip.duration.get());
      this.slotEditor = new UIGuiSlotEditor(this.clip, this.editor);
      this.editKeyframes = new UIButton(IKey.constant("Edit Keyframes"), var1 -> {
         this.updateKeyframeSheets();
         this.editor.embedView(this.keyframes);
         this.keyframes.view.resetView();
         if (this.keyframes.view.getGraph() != null) {
            this.keyframes.view.getGraph().clearSelection();
         }
      });
      this.guiType = new UIButton(IKey.constant("GUI Type"), var1 -> {
         String var2 = this.clip.state.isEmpty() ? "inventory" : this.clip.state.get(0).getValue();
         UIOverlay.addOverlay(this.getContext(), new UIGuiTypeOverlayPanel(var1x -> {
            this.editor.editMultiple(this.clip.state, var1xx -> {
               if (var1xx.isEmpty()) {
                  var1xx.insert(0.0F, var1x.id);
               } else {
                  var1xx.get(0).setValue(var1x.id);
               }
            });
            this.updateGuiTypeButton(var1x.id);
            this.updateKeyframeSheets();
         }, var2), 340, 360);
      });
   }

   private void updateKeyframeSheets() {
      String var2 = this.clip.state.isEmpty() ? "inventory" : this.clip.state.get(0).getValue();
      GuiSlotSchema var3 = GuiSlotSchema.get(var2);
      this.keyframes.view.removeAllSheets();
      float var4 = "gamemode_switcher".equals(var2) ? 0.0F : 1.0F;
      this.keyframes
         .view
         .addSheet(
            new UIKeyframeSheet("gui_layout", IKey.constant("GUI Layout"), 4891615, this.clip.getLayout(var2), null).icon(Icons.LAYOUT).seed(Transform::new)
         );
      this.keyframes
         .view
         .addSheet(
            new UIKeyframeSheet("gui_opacity", IKey.constant("GUI Opacity"), 16777215, this.clip.getOpacity(var2), null).icon(Icons.COLOR).seed(() -> 1.0F)
         );
      this.keyframes
         .view
         .addSheet(
            new UIKeyframeSheet("bg_opacity", IKey.constant("Darkness Opacity"), 8947848, this.clip.getDarknessOpacity(var2), null)
               .icon(Icons.SHAPES)
               .seed(() -> var4)
         );
      if ("donkey".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("gui_slot_saddle", IKey.constant("Saddle"), 5636095, this.clip.getGuiSlot(var2, "saddle"), null).icon(Icons.KEY_CAP));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("gui_slots", IKey.constant("Donkey Slots"), 5636095, this.clip.getPrimarySlotAnchor(var2), null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> true)
            );
      } else if (var3.groupedSlots && !var3.slots.isEmpty()) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("gui_slots", IKey.constant(GuiTypeEntry.findById(var2).name + " Slots"), 5636095, this.clip.getPrimarySlotAnchor(var2), null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> true)
            );
      } else {
         int var5 = 0;

         for (GuiSlotSchema.Slot var7 : var3.slots) {
            if (!var3.isCraftingSlot(var7)) {
               this.keyframes
                  .view
                  .addSheet(
                     new UIKeyframeSheet(
                           "gui_slot_" + var7.id(),
                           IKey.constant(var7.label()),
                           var5++ % 2 == 0 ? 5636095 : 16755285,
                           this.clip.getGuiSlot(var2, var7.id()),
                           null
                        )
                        .icon(Icons.KEY_CAP)
                  );
            }
         }
      }

      KeyframeChannel var1;
      if (("inventory".equals(var2) || "crafting_table".equals(var2)) && (var1 = this.clip.getCraftingSlotAnchor(var2)) != null) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("crafting_grid", IKey.constant("inventory".equals(var2) ? "Crafting 2x2" : "Crafting 3x3"), 16755285, var1, null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> true)
            );
      }

      if (GuiRecipeBook.supports(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_open", IKey.constant("Recipe Book"), 5622920, this.clip.getRecipeOpen(var2), null)
                  .icon(Icons.LOOKING)
                  .seed(() -> false)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_showing", IKey.constant("Showing Craftable"), 8969557, this.clip.getRecipeShowing(var2), null)
                  .icon(Icons.VISIBLE)
                  .seed(() -> false)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_search", IKey.constant("Recipe Search"), 16777215, this.clip.getRecipeSearch(var2), null)
                  .icon(Icons.SEARCH)
                  .seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_search_focus", IKey.constant("Recipe Search Focus"), 14540253, this.clip.getRecipeSearchFocus(var2), null)
                  .icon(Icons.POINTER)
                  .seed(() -> false)
            );
         if (GuiRecipeBook.hasCategories(var2)) {
            this.keyframes
               .view
               .addSheet(
                  new UIKeyframeSheet("recipe_category", IKey.constant("Recipe Category"), 11176191, this.clip.getRecipeCategory(var2), null)
                     .icon(Icons.LIST)
                     .seed(() -> 0)
               );
         }

         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_page", IKey.constant("Recipe Page"), 8961023, this.clip.getRecipePage(var2), null).icon(Icons.CURVES).seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_selected", IKey.constant("Selected Recipe"), 16764006, this.clip.getRecipeSelected(var2), null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("recipe_button", IKey.constant("Recipe Button"), 5609983, this.clip.getRecipeButton(var2), null)
                  .icon(Icons.POINTER)
                  .seed(() -> false)
            );
      }

      if (GuiRecipeBook.isFurnace(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("furnace_lit", IKey.constant("Furnace Fire"), 16737826, this.clip.getFurnaceLit(var2), null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0.0F)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("furnace_cook", IKey.constant("Cook Arrow"), 16764006, this.clip.getFurnaceCook(var2), null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0.0F)
            );
      }

      if ("brewing_stand".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("brew_progress", IKey.constant("Brew Arrow"), 16777215, this.clip.getBrewProgress(var2), null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0.0F)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("brew_fuel", IKey.constant("Fuel Bar"), 16763972, this.clip.getBrewFuel(var2), null).icon(Icons.CURVES).seed(() -> 0.0F)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("brew_bubbles", IKey.constant("Bubbles"), 8969727, this.clip.getBrewBubbles(var2), null)
                  .icon(Icons.BUBBLE)
                  .seed(() -> false)
            );
      }

      if ("anvil".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("anvil_name", IKey.constant("Anvil Name"), 16777215, this.clip.anvilName, null).icon(Icons.SEARCH).seed(() -> ""));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("anvil_name_focus", IKey.constant("Anvil Caret"), 14540253, this.clip.anvilNameFocus, null)
                  .icon(Icons.POINTER)
                  .seed(() -> false)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("anvil_error", IKey.constant("Anvil Cross"), 16733525, this.clip.anvilError, null).icon(Icons.CLOSE).seed(() -> false)
            );
      }

      if ("gamemode_switcher".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("gamemode_selection", IKey.constant("Gamemode"), 5636010, this.clip.gamemodeSelection, null)
                  .icon(Icons.WRENCH)
                  .seed(() -> 0)
            );
      }

      if ("beacon".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("beacon_level", IKey.constant("Beacon Level"), 5635976, this.clip.beaconLevel, null).icon(Icons.CURVES).seed(() -> 0));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("beacon_primary", IKey.constant("Primary Power"), 5636010, this.clip.beaconPrimary, null).icon(Icons.KEY_CAP).seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("beacon_secondary", IKey.constant("Secondary Power"), 16733525, this.clip.beaconSecondary, null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> 0)
            );
      }

      if ("creative_inventory".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("creative_tab", IKey.constant("Creative Tab"), 11176191, this.clip.creativeTab, null).icon(Icons.LIST).seed(() -> 0));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("creative_page", IKey.constant("Creative Page"), 10062079, this.clip.creativePage, null).icon(Icons.LIST).seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("creative_row", IKey.constant("Creative Scroll Row"), 8961023, this.clip.creativeRow, null).icon(Icons.CURVES).seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("creative_search", IKey.constant("Creative Search"), 16777215, this.clip.creativeSearch, null)
                  .icon(Icons.SEARCH)
                  .seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("creative_search_focus", IKey.constant("Creative Search Focus"), 14540253, this.clip.creativeSearchFocus, null)
                  .icon(Icons.POINTER)
                  .seed(() -> false)
            );
      } else if ("loom".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("loom_row", IKey.constant("Loom Scroll Row"), 8961023, this.clip.loomRow, null).icon(Icons.CURVES).seed(() -> 0));
      } else if ("stonecutter".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("stonecutter_row", IKey.constant("Stonecutter Scroll Row"), 8961023, this.clip.stonecutterRow, null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0)
            );
      }

      if ("book".equals(var2)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("book_page", IKey.constant("Book Page"), 8961023, this.clip.getBookPage(var2), null).icon(Icons.LIST).seed(() -> 0));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("book_pages", IKey.constant("Book Pages"), 16777215, this.clip.getBookPages(var2), null).icon(Icons.SEARCH).seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("book_writable", IKey.constant("Writable"), 8965256, this.clip.getBookWritable(var2), null)
                  .icon(Icons.LOCKED)
                  .seed(() -> false)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("book_signing", IKey.constant("Signing"), 16764006, this.clip.getBookSigning(var2), null)
                  .icon(Icons.KEY_CAP)
                  .seed(() -> false)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("book_title", IKey.constant("Book Title"), 14540253, this.clip.getBookTitle(var2), null).icon(Icons.SEARCH).seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("book_author", IKey.constant("Book Author"), 12887172, this.clip.getBookAuthor(var2), null)
                  .icon(Icons.PLAYER)
                  .seed(() -> "")
            );
      }

      if ("donkey".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("donkey_chest", IKey.constant("Donkey Chest"), 16764006, this.clip.getMountChest(var2), null)
                  .icon(Icons.LOCKED)
                  .seed(() -> false)
            );
      } else if ("horse".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("horse_variant", IKey.constant("Horse Variant"), 12887172, this.clip.getHorseVariant(var2), null)
                  .icon(Icons.PLAYER)
                  .seed(() -> 0)
            );
      } else if ("villager".equals(var2)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_profession", IKey.constant("Profession"), 4500036, this.clip.getMerchantProfession(var2), null)
                  .icon(Icons.PLAYER)
                  .seed(() -> 1)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_level", IKey.constant("Villager Level"), 16763904, this.clip.getMerchantLevel(var2), null)
                  .icon(Icons.MORE)
                  .seed(() -> 1)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_experience", IKey.constant("Villager XP"), 5635925, this.clip.getMerchantExperience(var2), null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_can_level", IKey.constant("Show XP Bar"), 8978312, this.clip.getMerchantCanLevel(var2), null)
                  .icon(Icons.VISIBLE)
                  .seed(() -> true)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_selected", IKey.constant("Selected Trade"), 4491519, this.clip.getMerchantSelectedOffer(var2), null)
                  .icon(Icons.POINTER)
                  .seed(() -> 0)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("merchant_scroll", IKey.constant("Trade Scroll"), 11184810, this.clip.getMerchantScrollOffset(var2), null)
                  .icon(Icons.CURVES)
                  .seed(() -> 0)
            );
      }
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.guiKeyframesSection = this.section(IKey.constant("GUI Keyframes"), new UIElement[]{this.editKeyframes});
      this.panels.add(this.guiKeyframesSection);
      this.guiSettingsSection = this.section(IKey.constant("GUI Settings"), new UIElement[]{this.guiType});
      this.panels.add(this.guiSettingsSection);
      this.slotEditor.full(this);
      this.slotEditor.setVisible(false);
      this.add(this.slotEditor);
   }

   @Override
   public void fillData() {
      super.fillData();
      String var1 = this.clip.state.isEmpty() ? "inventory" : this.clip.state.get(0).getValue();
      this.updateGuiTypeButton(var1);
      this.updateKeyframeSheets();
      this.wasSlotSelected = false;
      if (this.panels != null) {
         this.panels.setVisible(true);
      }

      if (this.slotEditor != null) {
         this.slotEditor.setVisible(false);
      }

      this.updateSelectedKeyframeView();
   }

   @Override
   public void render(UIContext var1) {
      this.updateSelectedKeyframeView();
      super.render(var1);
   }

   private void updateSelectedKeyframeView() {
      Keyframe var2 = null;
      UIKeyframeSheet var3 = null;
      boolean var1 = this.keyframes != null && this.keyframes.hasParent();
      if (var1 && this.keyframes.view != null) {
         if (this.keyframes.view.getGraph() != null && (var2 = this.keyframes.view.getGraph().getSelected()) != null) {
            var3 = this.keyframes.view.getGraph().getSheet(var2);
         }

         if (var2 == null && this.keyframes.view.getDopeSheet() != null && (var2 = this.keyframes.view.getDopeSheet().getSelected()) != null) {
            var3 = this.keyframes.view.getDopeSheet().getSheet(var2);
         }
      } else if (!var1 && this.keyframes != null && this.keyframes.view != null) {
         if (this.keyframes.view.getGraph() != null && this.keyframes.view.getGraph().getSelected() != null) {
            this.keyframes.view.getGraph().clearSelection();
         }

         if (this.keyframes.view.getDopeSheet() != null && this.keyframes.view.getDopeSheet().getSelected() != null) {
            this.keyframes.view.getDopeSheet().clearSelection();
         }
      }

      String var5 = this.clip.state.isEmpty() ? "inventory" : this.clip.state.get(0).getValue();
      GuiSlotSchema var6 = GuiSlotSchema.get(var5);
      boolean var7 = false;
      if (var2 != null && var3 != null) {
         String var8 = var3.id != null ? var3.id : "";
         if ("gui_slots".equals(var8) && var6.getGroupedSlots().size() > 9) {
            var7 = true;
         }
      }

      if (var7) {
         if (this.lastSelectedKeyframe != var2) {
            this.lastSelectedKeyframe = var2;
            this.slotEditor.configure(var5, UIGuiSlotEditor.Mode.GUI, var2.getTick());
         }
      } else {
         this.lastSelectedKeyframe = null;
      }

      if (this.wasSlotSelected != var7) {
         this.wasSlotSelected = var7;
         if (this.panels != null) {
            this.panels.setVisible(!var7);
         }

         if (this.slotEditor != null) {
            this.slotEditor.setVisible(var7);
         }

         this.resize();
      }
   }

   private void updateGuiTypeButton(String var1) {
      GuiTypeEntry var2 = GuiTypeEntry.findById(var1);
      String var3 = var2 == null ? (var1 != null && !var1.isBlank() ? var1 : "None") : var2.name;
      this.guiType.label = IKey.constant("GUI: " + var3);
   }
}
