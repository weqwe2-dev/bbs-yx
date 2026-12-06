package Glaxium.POV.actions.gui.clip;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;

public final class GuiClipMigration {
   private GuiClipMigration() {
   }

   public static void migrate(GuiPovActionClip var0, BaseType var1) {
      if (var1 instanceof MapType var2) {
         if (var2.has("scale") && var0.layout.isEmpty()) {
            float var3 = var2.getFloat("scale", 1.0F);
            Transform var4 = new Transform();
            var4.scale.set(var3, var3, 1.0F);
            var0.layout.insert(0.0F, var4);
         }

         if (var2.has("opacity") && var0.opacity.isEmpty()) {
            var0.opacity.insert(0.0F, var2.getFloat("opacity", 1.0F));
         }

         if (var2.has("darknessOpacity") && var0.darknessOpacity.isEmpty()) {
            var0.darknessOpacity.insert(0.0F, var2.getFloat("darknessOpacity", 1.0F));
         }

         String var6 = var0.state.isEmpty() ? "inventory" : var0.state.get(0).getValue();
         migrateLegacyCommon(var0, var6);
         migrateLegacySlots(var0, var6);
      }

      for (GuiSlotSchema var7 : GuiSlotSchema.getAll()) {
         if (var7.hasCraftingSlots()) {
            populateCraftingAnchor(var0, var7.guiId);
         }
      }
   }

   private static void migrateLegacyCommon(GuiPovActionClip var0, String var1) {
      copyIfEmpty(var0.getLayout(var1), var0.layout);
      copyIfEmpty(var0.getOpacity(var1), var0.opacity);
      copyIfEmpty(var0.getDarknessOpacity(var1), var0.darknessOpacity);
      copyIfEmpty(var0.getCursorLayout(var1), var0.cursorLayout);
      copyIfEmpty(var0.getCursorVisible(var1), var0.cursorVisible);
      copyIfEmpty(var0.getCursorItem(var1), var0.cursorItem);
      copyIfEmpty(var0.getMouseButtons(var1), var0.mouseButtons);
      copyIfEmpty(var0.getMouseScroll(var1), var0.mouseScroll);
      migrateLegacyRecipe(var0, var1);
   }

   private static void migrateLegacyRecipe(GuiPovActionClip var0, String var1) {
      String var2 = GuiRecipeBook.supports(var1) ? var0.resolveGuiId(var1) : "inventory";
      copyIfEmpty(var0.getRecipeOpen(var2), var0.recipeOpen);
      copyIfEmpty(var0.getRecipeSearch(var2), var0.recipeSearch);
      copyIfEmpty(var0.getRecipeSearchFocus(var2), var0.recipeSearchFocus);
      copyIfEmpty(var0.getRecipeShowing(var2), var0.recipeShowing);
      copyIfEmpty(var0.getRecipeCategory(var2), var0.recipeCategory);
      copyIfEmpty(var0.getRecipeSelected(var2), var0.recipeSelected);
      copyIfEmpty(var0.getRecipePage(var2), var0.recipePage);
      copyIfEmpty(var0.getRecipeButton(var2), var0.recipeButton);
      copyIfEmpty(var0.getRecipeSearchSelStart(var2), var0.recipeSearchSelStart);
      copyIfEmpty(var0.getRecipeSearchSelEnd(var2), var0.recipeSearchSelEnd);
   }

   private static void migrateLegacySlots(GuiPovActionClip var0, String var1) {
      GuiSlotSchema var2 = GuiSlotSchema.get(var1);

      for (GuiSlotSchema.Slot var4 : var2.slots) {
         KeyframeChannel var5 = GuiSlotChannels.legacySlot(var0, var1, var4.id());
         copyIfEmpty(var0.getGuiSlot(var1, var4.id()), var5);
      }
   }

   private static void populateCraftingAnchor(GuiPovActionClip var0, String var1) {
      KeyframeChannel var2 = var0.guiCraftingSlotAnchors.get(var1);
      if (var2 != null && var2.isEmpty()) {
         for (KeyframeChannel var4 : var0.getCraftingSlots(var1)) {
            for (Keyframe var6 : var4.getKeyframes()) {
               var2.insert(var6.getTick(), true);
            }
         }
      }
   }

   public static <T> void copyIfEmpty(KeyframeChannel<T> var0, KeyframeChannel<T> var1) {
      if (var0 != null && var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         var0.copyOver(var1, 0);
      }
   }
}
