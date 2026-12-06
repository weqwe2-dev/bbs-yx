package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.clip.GuiClipMigration;
import Glaxium.POV.actions.gui.clip.GuiClipNormalizer;
import Glaxium.POV.actions.gui.clip.GuiSlotChannels;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;

public final class GuiPovActionClip extends PovActionClip {
   public final KeyframeChannel<String> state = this.channel("state", KeyframeFactories.STRING);
   public final KeyframeChannel<Transform> layout = this.channel("gui_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Float> opacity = this.channel("gui_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> darknessOpacity = this.channel("bg_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Transform> cursorLayout = this.channel("cursor_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Boolean> cursorVisible = this.channel("cursor_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<class_1799> cursorItem = this.channel("cursor_item", KeyframeFactories.ITEM_STACK);
   public final KeyframeChannel<Integer> mouseButtons = this.channel("mouse_buttons", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> mouseScroll = this.channel("mouse_scroll", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> creativeTab = this.channel("gui_creative_inventory_tab", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> creativePage = this.channel("gui_creative_inventory_page", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> creativeRow = this.channel("gui_creative_inventory_row", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Float> creativeScroll = this.channel("gui_creative_inventory_scroll", KeyframeFactories.FLOAT);
   public final KeyframeChannel<String> creativeSearch = this.channel("gui_creative_inventory_search", KeyframeFactories.STRING);
   public final KeyframeChannel<Boolean> creativeSearchFocus = this.channel("gui_creative_inventory_search_focus", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> loomRow = this.channel("gui_loom_row", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> stonecutterRow = this.channel("gui_stonecutter_row", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> creativeSearchSelStart = this.channel("gui_creative_inventory_search_sel_start", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> creativeSearchSelEnd = this.channel("gui_creative_inventory_search_sel_end", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> recipeSearchSelStart = this.channel("gui_recipe_search_sel_start", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> recipeSearchSelEnd = this.channel("gui_recipe_search_sel_end", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> recipeOpen = this.channel("gui_recipe_open", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> recipeSearch = this.channel("gui_recipe_search", KeyframeFactories.STRING);
   public final KeyframeChannel<Boolean> recipeSearchFocus = this.channel("gui_recipe_search_focus", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> recipeShowing = this.channel("gui_recipe_showing", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> recipeCategory = this.channel("gui_recipe_category", KeyframeFactories.INTEGER);
   public final KeyframeChannel<String> recipeSelected = this.channel("gui_recipe_selected", KeyframeFactories.STRING);
   public final KeyframeChannel<Integer> recipePage = this.channel("gui_recipe_page", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> recipeButton = this.channel("gui_recipe_button", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> anvilName = this.channel("gui_anvil_name", KeyframeFactories.STRING);
   public final KeyframeChannel<Boolean> anvilNameFocus = this.channel("gui_anvil_name_focus", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> anvilNameSelStart = this.channel("gui_anvil_name_sel_start", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> anvilNameSelEnd = this.channel("gui_anvil_name_sel_end", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> anvilError = this.channel("gui_anvil_error", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> enchantOffers = this.channel("gui_enchant_offers", KeyframeFactories.STRING);
   public final KeyframeChannel<Integer> enchantSeed = this.channel("gui_enchant_seed", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> enchantPlayerLevel = this.channel("gui_enchant_player_level", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> enchantCreative = this.channel("gui_enchant_creative", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> enchantBookOpen = this.channel("gui_enchant_book_open", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Integer> gamemodeSelection = this.channel("gui_gamemode_selection", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> beaconPrimary = this.channel("gui_beacon_primary", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> beaconSecondary = this.channel("gui_beacon_secondary", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> beaconLevel = this.channel("gui_beacon_level", KeyframeFactories.INTEGER);
   public final Map<String, KeyframeChannel<class_1799>> namedSlots = new HashMap<>();
   public final Map<String, Map<String, KeyframeChannel<class_1799>>> guiSlots = new HashMap<>();
   public final Map<String, KeyframeChannel<Transform>> guiLayouts = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiOpacities = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiDarknessOpacities = new HashMap<>();
   public final Map<String, KeyframeChannel<Transform>> guiCursorLayouts = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiCursorVisibilities = new HashMap<>();
   public final Map<String, KeyframeChannel<class_1799>> guiCursorItems = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMouseButtons = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMouseScrolls = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiDragSlots = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiPrimarySlotAnchors = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiCraftingSlotAnchors = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiRecipeOpens = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiRecipeSearches = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiRecipeSearchFocuses = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiRecipeShowings = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiRecipeCategories = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiRecipeSelecteds = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiRecipePages = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiRecipeButtons = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiRecipeSearchSelStarts = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiRecipeSearchSelEnds = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiFurnaceLit = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiFurnaceCook = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiBrewProgress = new HashMap<>();
   public final Map<String, KeyframeChannel<Float>> guiBrewFuel = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiBrewBubbles = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiHorseVariants = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiMountChests = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiBookWritables = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiBookSignings = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiBookPagesIndex = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiBookPages = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiBookTitles = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiBookAuthors = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiBookSelStarts = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiBookSelEnds = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiMerchantOffers = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMerchantProfessions = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMerchantLevels = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMerchantExperiences = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMerchantSelectedOffers = new HashMap<>();
   public final Map<String, KeyframeChannel<Integer>> guiMerchantScrollOffsets = new HashMap<>();
   public final Map<String, KeyframeChannel<String>> guiMerchantTitles = new HashMap<>();
   public final Map<String, KeyframeChannel<Boolean>> guiMerchantCanLevels = new HashMap<>();
   public static final int HORSE_VARIANT_COUNT = 35;
   private final Set<Object> slotKeyframesMovedInBatch = new HashSet<>();
   private float slotKeyframeMoveDelta = Float.NaN;
   private long slotKeyframeMoveTime;

   public GuiPovActionClip() {
      for (int var1 = 0; var1 < 9; var1++) {
         this.registerNamedSlot("crafting_slot_" + var1);
      }

      this.registerNamedSlot("craft_result_slot");

      for (int var9 = 0; var9 < 54; var9++) {
         this.registerNamedSlot("container_slot_" + var9);
      }

      this.registerNamedSlot("anvil_input_0");
      this.registerNamedSlot("anvil_input_1");
      this.registerNamedSlot("anvil_result");
      this.registerNamedSlot("furnace_input");
      this.registerNamedSlot("furnace_fuel");
      this.registerNamedSlot("furnace_result");
      this.registerNamedSlot("enchant_item");
      this.registerNamedSlot("enchant_lapis");
      this.registerNamedSlot("brewing_potion_0");
      this.registerNamedSlot("brewing_potion_1");
      this.registerNamedSlot("brewing_potion_2");
      this.registerNamedSlot("brewing_ingredient");
      this.registerNamedSlot("brewing_fuel");
      this.registerNamedSlot("smithing_template");
      this.registerNamedSlot("smithing_base");
      this.registerNamedSlot("smithing_addition");
      this.registerNamedSlot("smithing_result");
      this.registerNamedSlot("grindstone_top");
      this.registerNamedSlot("grindstone_bottom");
      this.registerNamedSlot("grindstone_result");
      this.registerNamedSlot("stonecutter_input");
      this.registerNamedSlot("stonecutter_result");
      this.registerNamedSlot("cartography_map");
      this.registerNamedSlot("cartography_addition");
      this.registerNamedSlot("cartography_result");
      this.registerNamedSlot("loom_banner");
      this.registerNamedSlot("loom_dye");
      this.registerNamedSlot("loom_pattern");
      this.registerNamedSlot("loom_result");
      this.registerNamedSlot("villager_input_1");
      this.registerNamedSlot("villager_input_2");
      this.registerNamedSlot("villager_result");
      this.registerNamedSlot("horse_saddle");
      this.registerNamedSlot("horse_armor");

      for (int var10 = 0; var10 < 15; var10++) {
         this.registerNamedSlot("horse_chest_" + var10);
      }

      for (GuiSlotSchema var3 : GuiSlotSchema.getAll()) {
         String var4 = "gui_" + var3.guiId + "_";
         this.guiLayouts.put(var3.guiId, this.channel(var4 + "layout", KeyframeFactories.TRANSFORM));
         this.guiOpacities.put(var3.guiId, this.channel(var4 + "opacity", KeyframeFactories.FLOAT));
         this.guiDarknessOpacities.put(var3.guiId, this.channel(var4 + "darkness", KeyframeFactories.FLOAT));
         this.guiCursorLayouts.put(var3.guiId, this.channel(var4 + "cursor_layout", KeyframeFactories.TRANSFORM));
         this.guiCursorVisibilities.put(var3.guiId, this.channel(var4 + "cursor_visible", KeyframeFactories.BOOLEAN));
         this.guiCursorItems.put(var3.guiId, this.channel(var4 + "cursor_item", KeyframeFactories.ITEM_STACK));
         this.guiMouseButtons.put(var3.guiId, this.channel(var4 + "mouse_buttons", KeyframeFactories.INTEGER));
         this.guiMouseScrolls.put(var3.guiId, this.channel(var4 + "mouse_scroll", KeyframeFactories.INTEGER));
         this.guiDragSlots.put(var3.guiId, this.channel(var4 + "drag_slots", KeyframeFactories.STRING));
         this.guiPrimarySlotAnchors.put(var3.guiId, this.channel(var4 + "primary_slot_keys", KeyframeFactories.BOOLEAN));
         this.guiCraftingSlotAnchors.put(var3.guiId, this.channel(var4 + "crafting_slot_keys", KeyframeFactories.BOOLEAN));
         if (GuiRecipeBook.supports(var3.guiId)) {
            this.guiRecipeOpens.put(var3.guiId, this.channel(var4 + "recipe_open", KeyframeFactories.BOOLEAN));
            this.guiRecipeSearches.put(var3.guiId, this.channel(var4 + "recipe_search", KeyframeFactories.STRING));
            this.guiRecipeSearchFocuses.put(var3.guiId, this.channel(var4 + "recipe_search_focus", KeyframeFactories.BOOLEAN));
            this.guiRecipeShowings.put(var3.guiId, this.channel(var4 + "recipe_showing", KeyframeFactories.BOOLEAN));
            this.guiRecipePages.put(var3.guiId, this.channel(var4 + "recipe_page", KeyframeFactories.INTEGER));
            this.guiRecipeButtons.put(var3.guiId, this.channel(var4 + "recipe_button", KeyframeFactories.BOOLEAN));
            this.guiRecipeSearchSelStarts.put(var3.guiId, this.channel(var4 + "recipe_search_sel_start", KeyframeFactories.INTEGER));
            this.guiRecipeSearchSelEnds.put(var3.guiId, this.channel(var4 + "recipe_search_sel_end", KeyframeFactories.INTEGER));
            this.guiRecipeSelecteds.put(var3.guiId, this.channel(var4 + "recipe_selected", KeyframeFactories.STRING));
            if (GuiRecipeBook.hasCategories(var3.guiId)) {
               this.guiRecipeCategories.put(var3.guiId, this.channel(var4 + "recipe_category", KeyframeFactories.INTEGER));
            }
         }

         if (GuiRecipeBook.isFurnace(var3.guiId)) {
            this.guiFurnaceLit.put(var3.guiId, this.channel(var4 + "lit_progress", KeyframeFactories.FLOAT));
            this.guiFurnaceCook.put(var3.guiId, this.channel(var4 + "cook_progress", KeyframeFactories.FLOAT));
         }

         if ("brewing_stand".equals(var3.guiId)) {
            this.guiBrewProgress.put(var3.guiId, this.channel(var4 + "brew_progress", KeyframeFactories.FLOAT));
            this.guiBrewFuel.put(var3.guiId, this.channel(var4 + "fuel_progress", KeyframeFactories.FLOAT));
            this.guiBrewBubbles.put(var3.guiId, this.channel(var4 + "bubbles", KeyframeFactories.BOOLEAN));
         }

         if ("horse".equals(var3.guiId)) {
            this.guiHorseVariants.put(var3.guiId, this.channel(var4 + "variant", KeyframeFactories.INTEGER));
         }

         if ("donkey".equals(var3.guiId)) {
            this.guiMountChests.put(var3.guiId, this.channel(var4 + "chest", KeyframeFactories.BOOLEAN));
         }

         if ("book".equals(var3.guiId)) {
            this.guiBookWritables.put(var3.guiId, this.channel(var4 + "writable", KeyframeFactories.BOOLEAN));
            this.guiBookSignings.put(var3.guiId, this.channel(var4 + "signing", KeyframeFactories.BOOLEAN));
            this.guiBookPagesIndex.put(var3.guiId, this.channel(var4 + "page", KeyframeFactories.INTEGER));
            this.guiBookPages.put(var3.guiId, this.channel(var4 + "pages", KeyframeFactories.STRING));
            this.guiBookTitles.put(var3.guiId, this.channel(var4 + "title", KeyframeFactories.STRING));
            this.guiBookAuthors.put(var3.guiId, this.channel(var4 + "author", KeyframeFactories.STRING));
            this.guiBookSelStarts.put(var3.guiId, this.channel(var4 + "sel_start", KeyframeFactories.INTEGER));
            this.guiBookSelEnds.put(var3.guiId, this.channel(var4 + "sel_end", KeyframeFactories.INTEGER));
         }

         if ("villager".equals(var3.guiId)) {
            this.guiMerchantOffers.put(var3.guiId, this.channel(var4 + "offers", KeyframeFactories.STRING));
            this.guiMerchantProfessions.put(var3.guiId, this.channel(var4 + "profession", KeyframeFactories.INTEGER));
            this.guiMerchantLevels.put(var3.guiId, this.channel(var4 + "level", KeyframeFactories.INTEGER));
            this.guiMerchantExperiences.put(var3.guiId, this.channel(var4 + "experience", KeyframeFactories.INTEGER));
            this.guiMerchantSelectedOffers.put(var3.guiId, this.channel(var4 + "selected_offer", KeyframeFactories.INTEGER));
            this.guiMerchantScrollOffsets.put(var3.guiId, this.channel(var4 + "scroll_offset", KeyframeFactories.INTEGER));
            this.guiMerchantTitles.put(var3.guiId, this.channel(var4 + "title", KeyframeFactories.STRING));
            this.guiMerchantCanLevels.put(var3.guiId, this.channel(var4 + "can_level", KeyframeFactories.BOOLEAN));
         }

         HashMap var5 = new HashMap();

         for (GuiSlotSchema.Slot var7 : var3.slots) {
            String var8 = "gui_" + var3.guiId + "_" + var7.id();
            var5.put(var7.id(), this.channel(var8, KeyframeFactories.ITEM_STACK));
         }

         this.guiSlots.put(var3.guiId, var5);
      }
   }

   public KeyframeChannel<class_1799> registerNamedSlot(String var1) {
      KeyframeChannel var2 = this.channel(var1, KeyframeFactories.ITEM_STACK);
      this.namedSlots.put(var1, var2);
      return var2;
   }

   public KeyframeChannel<class_1799> getNamedSlot(String var1) {
      return this.namedSlots.get(var1);
   }

   public KeyframeChannel<class_1799> getGuiSlot(String var1, String var2) {
      Map var3 = this.guiSlots.get(this.resolveGuiId(var1));
      return var3 == null ? null : (KeyframeChannel)var3.get(var2);
   }

   public List<KeyframeChannel<class_1799>> getGuiSlots(String var1) {
      var1 = this.resolveGuiId(var1);
      GuiSlotSchema var2 = GuiSlotSchema.get(var1);
      ArrayList var3 = new ArrayList();

      for (GuiSlotSchema.Slot var5 : var2.slots) {
         KeyframeChannel var6 = this.getGuiSlot(var1, var5.id());
         if (var6 != null) {
            var3.add(var6);
         }
      }

      return var3;
   }

   public List<KeyframeChannel<class_1799>> getGroupedGuiSlots(String var1) {
      var1 = this.resolveGuiId(var1);
      GuiSlotSchema var2 = GuiSlotSchema.get(var1);
      ArrayList var3 = new ArrayList();

      for (GuiSlotSchema.Slot var5 : var2.getGroupedSlots()) {
         KeyframeChannel var6 = this.getGuiSlot(var1, var5.id());
         if (var6 != null) {
            var3.add(var6);
         }
      }

      return var3;
   }

   public List<KeyframeChannel<class_1799>> getCraftingSlots(String var1) {
      var1 = this.resolveGuiId(var1);
      GuiSlotSchema var2 = GuiSlotSchema.get(var1);
      ArrayList var3 = new ArrayList();

      for (GuiSlotSchema.Slot var5 : var2.getCraftingSlots()) {
         KeyframeChannel var6 = this.getGuiSlot(var1, var5.id());
         if (var6 != null) {
            var3.add(var6);
         }
      }

      return var3;
   }

   public KeyframeChannel<Transform> getLayout(String var1) {
      return this.guiLayouts.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Float> getOpacity(String var1) {
      return this.guiOpacities.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Float> getDarknessOpacity(String var1) {
      return this.guiDarknessOpacities.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Transform> getCursorLayout(String var1) {
      return this.guiCursorLayouts.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getCursorVisible(String var1) {
      return this.guiCursorVisibilities.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<class_1799> getCursorItem(String var1) {
      return this.guiCursorItems.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMouseButtons(String var1) {
      return this.guiMouseButtons.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMouseScroll(String var1) {
      return this.guiMouseScrolls.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getDragSlots(String var1) {
      return this.guiDragSlots.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getPrimarySlotAnchor(String var1) {
      return this.guiPrimarySlotAnchors.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getCraftingSlotAnchor(String var1) {
      return this.guiCraftingSlotAnchors.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getRecipeOpen(String var1) {
      return this.typedOrLegacy(this.guiRecipeOpens, var1, this.recipeOpen);
   }

   public KeyframeChannel<String> getRecipeSearch(String var1) {
      return this.typedOrLegacy(this.guiRecipeSearches, var1, this.recipeSearch);
   }

   public KeyframeChannel<Boolean> getRecipeSearchFocus(String var1) {
      return this.typedOrLegacy(this.guiRecipeSearchFocuses, var1, this.recipeSearchFocus);
   }

   public KeyframeChannel<Boolean> getRecipeShowing(String var1) {
      return this.typedOrLegacy(this.guiRecipeShowings, var1, this.recipeShowing);
   }

   public KeyframeChannel<Integer> getRecipeCategory(String var1) {
      return this.typedOrLegacy(this.guiRecipeCategories, var1, this.recipeCategory);
   }

   public KeyframeChannel<String> getRecipeSelected(String var1) {
      return this.typedOrLegacy(this.guiRecipeSelecteds, var1, this.recipeSelected);
   }

   public KeyframeChannel<Integer> getRecipePage(String var1) {
      return this.typedOrLegacy(this.guiRecipePages, var1, this.recipePage);
   }

   public KeyframeChannel<Boolean> getRecipeButton(String var1) {
      return this.typedOrLegacy(this.guiRecipeButtons, var1, this.recipeButton);
   }

   public KeyframeChannel<Integer> getRecipeSearchSelStart(String var1) {
      return this.typedOrLegacy(this.guiRecipeSearchSelStarts, var1, this.recipeSearchSelStart);
   }

   public KeyframeChannel<Integer> getRecipeSearchSelEnd(String var1) {
      return this.typedOrLegacy(this.guiRecipeSearchSelEnds, var1, this.recipeSearchSelEnd);
   }

   public KeyframeChannel<Float> getFurnaceLit(String var1) {
      return this.guiFurnaceLit.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Float> getFurnaceCook(String var1) {
      return this.guiFurnaceCook.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Float> getBrewProgress(String var1) {
      return this.guiBrewProgress.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Float> getBrewFuel(String var1) {
      return this.guiBrewFuel.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getBrewBubbles(String var1) {
      return this.guiBrewBubbles.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getHorseVariant(String var1) {
      return this.guiHorseVariants.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getMountChest(String var1) {
      return this.guiMountChests.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getBookWritable(String var1) {
      return this.guiBookWritables.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getBookSigning(String var1) {
      return this.guiBookSignings.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getBookPage(String var1) {
      return this.guiBookPagesIndex.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getBookPages(String var1) {
      return this.guiBookPages.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getBookTitle(String var1) {
      return this.guiBookTitles.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getBookAuthor(String var1) {
      return this.guiBookAuthors.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getBookSelStart(String var1) {
      return this.guiBookSelStarts.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getBookSelEnd(String var1) {
      return this.guiBookSelEnds.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getMerchantOffers(String var1) {
      return this.guiMerchantOffers.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMerchantProfession(String var1) {
      return this.guiMerchantProfessions.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMerchantLevel(String var1) {
      return this.guiMerchantLevels.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMerchantExperience(String var1) {
      return this.guiMerchantExperiences.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMerchantSelectedOffer(String var1) {
      return this.guiMerchantSelectedOffers.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Integer> getMerchantScrollOffset(String var1) {
      return this.guiMerchantScrollOffsets.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<String> getMerchantTitle(String var1) {
      return this.guiMerchantTitles.get(this.resolveGuiId(var1));
   }

   public KeyframeChannel<Boolean> getMerchantCanLevel(String var1) {
      return this.guiMerchantCanLevels.get(this.resolveGuiId(var1));
   }

   public boolean isMountChestOpen(String var1, float var2) {
      KeyframeChannel var3 = this.getMountChest(var1);
      if (var3 != null && !var3.isEmpty()) {
         Boolean var4 = var3.interpolate(var2, false);
         return var4 != null && var4;
      } else {
         return false;
      }
   }

   public int sampleHorseVariant(String var1, float var2) {
      KeyframeChannel var3 = this.getHorseVariant(var1);
      if (var3 != null && !var3.isEmpty()) {
         Integer var4 = var3.interpolate(var2, 0);
         return var4 == null ? 0 : Math.max(0, Math.min(34, var4));
      } else {
         return 0;
      }
   }

   public static int packHorseVariant(int var0) {
      int var1 = Math.max(0, Math.min(34, var0));
      return var1 % 7 | var1 / 7 << 8;
   }

   public static int unpackHorseVariant(int var0, int var1) {
      int var2 = Math.max(0, Math.min(6, var0));
      int var3 = Math.max(0, Math.min(4, var1));
      return var3 * 7 + var2;
   }

   private <T> KeyframeChannel<T> typedOrLegacy(Map<String, KeyframeChannel<T>> var1, String var2, KeyframeChannel<T> var3) {
      KeyframeChannel var4 = (KeyframeChannel)var1.get(this.resolveGuiId(var2));
      return var4 != null ? var4 : var3;
   }

   public boolean isSlotAnchor(KeyframeChannel<?> var1) {
      return this.guiPrimarySlotAnchors.containsValue(var1) || this.guiCraftingSlotAnchors.containsValue(var1);
   }

   public void moveSlotKeyframes(KeyframeChannel<?> var1, float var2, float var3) {
      float var4 = var3 - var2;
      long var5 = System.nanoTime();
      if (var5 - this.slotKeyframeMoveTime > 100000000L || Float.isNaN(this.slotKeyframeMoveDelta) || Math.abs(this.slotKeyframeMoveDelta - var4) >= 1.0E-4F) {
         this.slotKeyframesMovedInBatch.clear();
         this.slotKeyframeMoveDelta = var4;
      }

      boolean var7 = false;

      for (Keyframe var9 : var1.getKeyframes()) {
         if (Math.abs(var9.getTick() - var3) < 1.0E-4F && Math.abs(var9.getTick() - var2) >= 1.0E-4F) {
            var7 = true;
            break;
         }
      }

      for (KeyframeChannel var13 : this.getSlotsForAnchor(var1)) {
         for (Keyframe var11 : var13.getKeyframes()) {
            if (Math.abs(var11.getTick() - var2) < 1.0E-4F && this.slotKeyframesMovedInBatch.add(var11)) {
               var11.setTick(var3, false);
            }
         }

         var13.sort();
      }

      this.slotKeyframeMoveTime = var5;
      if (!var7) {
         this.slotKeyframesMovedInBatch.clear();
         this.slotKeyframeMoveDelta = Float.NaN;
      }
   }

   public void removeSlotKeyframes(KeyframeChannel<?> var1, float var2) {
      for (KeyframeChannel var4 : this.getSlotsForAnchor(var1)) {
         for (int var5 = var4.getKeyframes().size() - 1; var5 >= 0; var5--) {
            if (Math.abs(((Keyframe)var4.getKeyframes().get(var5)).getTick() - var2) < 1.0E-4F) {
               var4.remove(var5);
            }
         }
      }
   }

   private List<KeyframeChannel<class_1799>> getSlotsForAnchor(KeyframeChannel<?> var1) {
      for (GuiSlotSchema var3 : GuiSlotSchema.getAll()) {
         if (this.guiCraftingSlotAnchors.get(var3.guiId) == var1) {
            return this.getCraftingSlots(var3.guiId);
         }

         if (this.guiPrimarySlotAnchors.get(var3.guiId) == var1) {
            return var3.groupedSlots ? this.getGroupedGuiSlots(var3.guiId) : this.getGuiSlots(var3.guiId);
         }
      }

      return List.of();
   }

   public String resolveGuiId(String var1) {
      return this.guiLayouts.containsKey(var1) ? var1 : "inventory";
   }

   public List<KeyframeChannel<class_1799>> getContainerSlotsForGui(String var1) {
      return GuiSlotChannels.containerSlots(this, var1);
   }

   @Override
   public PovActionType getActionType() {
      return PovActionType.GUI;
   }

   public void ensureBakingBounds() {
      float var1 = 0.0F;
      float var2 = (float)this.duration.get().intValue();

      for (KeyframeChannel var4 : this.getChannels()) {
         if (var4 != null && !var4.isEmpty() && !isOpacityChannel(var4.getId())) {
            List var5 = var4.getKeyframes();
            Keyframe var6 = (Keyframe)var5.get(0);
            Keyframe var7 = (Keyframe)var5.get(var5.size() - 1);
            if (var6.getTick() > var1) {
               insertBound(var4, var1, var6.getValue());
            }

            if (var7.getTick() < var2) {
               insertBound(var4, var2, var7.getValue());
            }
         }
      }
   }

   private static boolean isOpacityChannel(String var0) {
      return var0 != null && (var0.endsWith("_opacity") || var0.endsWith("_darkness"));
   }

   private static void insertBound(KeyframeChannel var0, float var1, Object var2) {
      if (var2 != null && !var0.has(Math.round(var1))) {
         if (var2 instanceof class_1799 var3) {
            var2 = var3.method_7972();
         } else if (var2 instanceof Transform var4) {
            var2 = var4.copy();
         }

         var0.insert(var1, var2);
      }
   }

   @Override
   public void normalize() {
      super.normalize();
      GuiClipNormalizer.apply(this);
   }

   @Override
   public void fromData(BaseType var1) {
      super.fromData(var1);
      GuiClipMigration.migrate(this, var1);
   }

   @Override
   protected Clip create() {
      return new GuiPovActionClip();
   }
}
