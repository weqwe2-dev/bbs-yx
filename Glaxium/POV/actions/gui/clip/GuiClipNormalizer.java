package Glaxium.POV.actions.gui.clip;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.clip.PovActionClip;
import java.util.Map;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public final class GuiClipNormalizer {
   private GuiClipNormalizer() {
   }

   public static void apply(GuiPovActionClip var0) {
      PovActionClip.constant(var0.state);
      PovActionClip.constant(var0.mouseButtons);
      PovActionClip.constant(var0.mouseScroll);
      PovActionClip.constant(var0.cursorVisible);
      PovActionClip.constant(var0.creativeTab);
      PovActionClip.constant(var0.creativePage);
      PovActionClip.constant(var0.creativeSearch);
      PovActionClip.constant(var0.creativeSearchFocus);
      PovActionClip.constant(var0.loomRow);
      PovActionClip.constant(var0.stonecutterRow);
      PovActionClip.constant(var0.creativeSearchSelStart);
      PovActionClip.constant(var0.creativeSearchSelEnd);
      PovActionClip.constant(var0.recipeSearchSelStart);
      PovActionClip.constant(var0.recipeSearchSelEnd);
      PovActionClip.constant(var0.recipeOpen);
      PovActionClip.constant(var0.recipeSearch);
      PovActionClip.constant(var0.recipeSearchFocus);
      PovActionClip.constant(var0.recipeShowing);
      PovActionClip.constant(var0.recipeCategory);
      PovActionClip.constant(var0.recipeSelected);
      PovActionClip.constant(var0.recipePage);
      PovActionClip.constant(var0.recipeButton);
      PovActionClip.constant(var0.anvilName);
      PovActionClip.constant(var0.anvilNameFocus);
      PovActionClip.constant(var0.anvilNameSelStart);
      PovActionClip.constant(var0.anvilNameSelEnd);
      PovActionClip.constant(var0.anvilError);
      PovActionClip.constant(var0.enchantOffers);
      PovActionClip.constant(var0.enchantSeed);
      PovActionClip.constant(var0.enchantPlayerLevel);
      PovActionClip.constant(var0.enchantCreative);
      PovActionClip.constant(var0.gamemodeSelection);
      PovActionClip.clamp(var0.gamemodeSelection, 0, 3);
      PovActionClip.constant(var0.beaconPrimary);
      PovActionClip.constant(var0.beaconSecondary);
      PovActionClip.constant(var0.beaconLevel);
      PovActionClip.clamp(var0.beaconPrimary, 0, 5);
      PovActionClip.clamp(var0.beaconSecondary, 0, 2);
      PovActionClip.clamp(var0.beaconLevel, 0, 4);
      PovActionClip.clamp(var0.creativeScroll, 0.0F, 1.0F);
      PovActionClip.clamp(var0.opacity, 0.0F, 1.0F);
      PovActionClip.clamp(var0.darknessOpacity, 0.0F, 1.0F);

      for (KeyframeChannel var2 : var0.namedSlots.values()) {
         PovActionClip.constant(var2);
      }

      for (Map var7 : var0.guiSlots.values()) {
         for (KeyframeChannel var4 : var7.values()) {
            PovActionClip.constant(var4);
         }
      }

      for (String var8 : var0.guiLayouts.keySet()) {
         PovActionClip.constant(var0.guiCursorVisibilities.get(var8));
         PovActionClip.constant(var0.guiMouseButtons.get(var8));
         PovActionClip.constant(var0.guiMouseScrolls.get(var8));
         PovActionClip.constant(var0.guiDragSlots.get(var8));
         PovActionClip.constant(var0.guiCursorItems.get(var8));
         PovActionClip.constant(var0.guiPrimarySlotAnchors.get(var8));
         PovActionClip.constant(var0.guiCraftingSlotAnchors.get(var8));
         PovActionClip.constant(var0.guiRecipeOpens.get(var8));
         PovActionClip.constant(var0.guiRecipeSearches.get(var8));
         PovActionClip.constant(var0.guiRecipeSearchFocuses.get(var8));
         PovActionClip.constant(var0.guiRecipeShowings.get(var8));
         PovActionClip.constant(var0.guiRecipeCategories.get(var8));
         PovActionClip.constant(var0.guiRecipeSelecteds.get(var8));
         PovActionClip.constant(var0.guiRecipePages.get(var8));
         PovActionClip.constant(var0.guiRecipeButtons.get(var8));
         PovActionClip.constant(var0.guiRecipeSearchSelStarts.get(var8));
         PovActionClip.constant(var0.guiRecipeSearchSelEnds.get(var8));
         if (var0.guiFurnaceLit.get(var8) != null) {
            PovActionClip.clamp(var0.guiFurnaceLit.get(var8), 0.0F, 1.0F);
            PovActionClip.clamp(var0.guiFurnaceCook.get(var8), 0.0F, 1.0F);
         }

         if (var0.guiBrewProgress.get(var8) != null) {
            PovActionClip.clamp(var0.guiBrewProgress.get(var8), 0.0F, 1.0F);
            PovActionClip.clamp(var0.guiBrewFuel.get(var8), 0.0F, 1.0F);
            PovActionClip.constant(var0.guiBrewBubbles.get(var8));
         }

         if (var0.guiHorseVariants.get(var8) != null) {
            PovActionClip.constant(var0.guiHorseVariants.get(var8));
         }

         if (var0.guiMountChests.get(var8) != null) {
            PovActionClip.constant(var0.guiMountChests.get(var8));
         }

         if (var0.guiMerchantSelectedOffers.get(var8) != null) {
            PovActionClip.constant(var0.guiMerchantOffers.get(var8));
            PovActionClip.constant(var0.guiMerchantProfessions.get(var8));
            PovActionClip.constant(var0.guiMerchantLevels.get(var8));
            PovActionClip.constant(var0.guiMerchantExperiences.get(var8));
            PovActionClip.constant(var0.guiMerchantSelectedOffers.get(var8));
            PovActionClip.constant(var0.guiMerchantScrollOffsets.get(var8));
            PovActionClip.constant(var0.guiMerchantTitles.get(var8));
            PovActionClip.constant(var0.guiMerchantCanLevels.get(var8));
         }

         if (var0.guiBookWritables.get(var8) != null) {
            PovActionClip.constant(var0.guiBookWritables.get(var8));
            PovActionClip.constant(var0.guiBookSignings.get(var8));
            PovActionClip.constant(var0.guiBookPagesIndex.get(var8));
            PovActionClip.constant(var0.guiBookPages.get(var8));
            PovActionClip.constant(var0.guiBookTitles.get(var8));
            PovActionClip.constant(var0.guiBookAuthors.get(var8));
            PovActionClip.constant(var0.guiBookSelStarts.get(var8));
            PovActionClip.constant(var0.guiBookSelEnds.get(var8));
         }

         PovActionClip.clamp(var0.guiOpacities.get(var8), 0.0F, 1.0F);
         PovActionClip.clamp(var0.guiDarknessOpacities.get(var8), 0.0F, 1.0F);
      }
   }
}
