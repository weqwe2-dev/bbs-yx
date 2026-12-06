package Glaxium.POV.editor.section;

import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.pose.Transform;

public final class HudEditorSection implements PovEditorSection {
   public static final HudEditorSection INSTANCE = new HudEditorSection();

   private HudEditorSection() {
   }

   @Override
   public void fillSheets(UIPovEditor var1, boolean var2) {
      Replay var4 = var1.getReplay();
      if (var4 != null) {
         ReplayKeyframes var3 = var4.keyframes;
         if (var4.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var5 = (ReplayKeyframesPovAccess)var3;
            RecordedHudData var6 = var5.bbsPov$getHud();
            if (var6 == null) {
               return;
            }

            var6.ensureNativeSlotDefaults(var4.keyframes);
            int var7 = 0;
            UIKeyframeSheet var8 = var1.createSheet(
               "Layout", var6.layout, Icons.LAYOUT, var7++, null, () -> var6.layout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            UIKeyframeSheet var9 = var1.createSheet(
               "Slots",
               var6.slotsLayout,
               Icons.HOTBAR,
               var7++,
               null,
               () -> var6.slotsLayout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            var9.setParent(var8);
            UIKeyframeSheet var10 = var1.createSheet(
               "Hearts",
               var6.heartsLayout,
               Icons.HEART,
               var7++,
               null,
               () -> var6.heartsLayout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            var10.setParent(var8);
            UIKeyframeSheet var11 = var1.createSheet(
               "Food",
               var6.foodLayout,
               Icons.CROPS,
               var7++,
               null,
               () -> var6.foodLayout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            var11.setParent(var8);
            UIKeyframeSheet var12 = var1.createSheet(
               "XP Bar",
               var6.expLayout,
               Icons.SHARD,
               var7++,
               null,
               () -> var6.expLayout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            var12.setParent(var8);
            var7 = var1.addSheet("Visible", var6.visible, Icons.VISIBLE, var7, () -> var6.visible.interpolate((float)var1.getReplayTick(), true));
            var7 = var1.addSheet(
               "Status Bars", var6.statusBarsVisible, Icons.HEART, var7, () -> var6.statusBarsVisible.interpolate((float)var1.getReplayTick(), true)
            );
            var7 = var1.addSheet("Crosshair", var6.crosshair, Icons.POINTER, var7, () -> var6.crosshair.interpolate((float)var1.getReplayTick(), true));
            var7 = var1.addSheet(
               "Cursor Layout",
               var6.cursorLayout,
               Icons.POINTER,
               var7,
               () -> var6.cursorLayout.interpolate((float)var1.getFilmPanel().getCursor(), new Transform()).copy()
            );
            var7 = var1.addSheet("Cursor Visible", var6.cursorVisible, Icons.LOOKING, var7, () -> false);
            var7 = var1.addSheet("Cursor Item", var6.cursorItem, Icons.BLOCK, var7);
            var7 = var1.addSheet("Selected Slot", var4.keyframes.selectedSlot, Icons.POINTER, var7);

            for (int var13 = 0; var13 < var4.keyframes.hotbar.size(); var13++) {
               var7 = var1.addSheet("Slot " + (var13 + 1), var4.keyframes.hotbar.get(var13), Icons.HOTBAR, var7);
            }

            var7 = var1.addSheet("Inventory Slots", var6.inventoryAnchor, Icons.KEY_CAP, var7, () -> true);
            var7 = var1.addSheet("Offhand", var4.keyframes.offHand, Icons.LIMB, var7);
            var7 = var1.addSheet("Health", var6.health, Icons.HEART, var7);
            var7 = var1.addSheet("Previous Health", var6.previousHealth, Icons.HEART, var7);
            var7 = var1.addSheet("Health Flash", var6.heartFlash, Icons.HEART_ALT, var7);
            var7 = var1.addSheet("Health Container", var6.healthContainer, Icons.HEART_ALT, var7);
            var7 = var1.addSheet("Absorption", var6.absorption, Icons.HEART, var7);
            var7 = var1.addSheet("Absorption Container", var6.absorptionContainer, Icons.HEART_ALT, var7);
            var7 = var1.addSheet("Heart Type", var6.heartType, Icons.HEART, var7);
            var7 = var1.addSheet("Hardcore", var6.hardcore, Icons.SKULL, var7);
            var7 = var1.addSheet("Heart Regeneration", var6.regeneration, Icons.HEART, var7);
            var7 = var1.addSheet("Armor", var6.armor, Icons.ARMOR_CHESTPLATE, var7);
            var7 = var1.addSheet("Hunger", var6.hunger, Icons.CROPS, var7);
            var7 = var1.addSheet("Hunger Effect", var6.hungerEffect, Icons.CROPS, var7);
            var7 = var1.addSheet("Mount Health", var6.mountHealth, Icons.HEART, var7);
            var7 = var1.addSheet("Mount Health Container", var6.mountHealthContainer, Icons.HEART_ALT, var7);
            var7 = var1.addSheet("Air", var6.air, Icons.BUBBLE, var7);
            var7 = var1.addSheet("Experience", var6.experience, Icons.SHARD, var7);
            var7 = var1.addSheet("Experience Level", var6.experienceLevel, Icons.SHARD, var7);
            var1.addSheet("Golden Heart Flash", var6.absorptionFlash, Icons.HEART_ALT, var7);
            return;
         }
      }
   }
}
