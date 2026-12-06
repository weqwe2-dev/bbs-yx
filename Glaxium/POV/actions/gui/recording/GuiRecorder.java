package Glaxium.POV.actions.gui.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.data.GuiCapture;
import Glaxium.POV.actions.gui.data.GuiSnapshot;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.List;
import java.util.Objects;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3872;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_473;
import net.minecraft.class_5289;

public final class GuiRecorder {
   private GuiPovActionClip recordingGuiClip;
   private float lastRecordedCurTx = Float.NaN;
   private float lastRecordedCurTy = Float.NaN;
   private float lastCursorKeyTick = Float.NaN;
   private boolean cursorWasMoving;

   public void reset() {
      this.recordingGuiClip = null;
      this.lastRecordedCurTx = Float.NaN;
      this.lastRecordedCurTy = Float.NaN;
      this.lastCursorKeyTick = Float.NaN;
      this.cursorWasMoving = false;
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      this.finalizeGuiClip(var1, var2);
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (PovSettings.isBakeActions()) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            class_437 var3 = class_310.method_1551().field_1755;
            if (var3 instanceof class_473 || var3 instanceof class_3872) {
               this.recordBookGui(var1, var2, var3);
            } else if (var3 instanceof class_5289) {
               this.recordGamemodeSwitcherGui(var1, var2, var3);
            } else if (var3 instanceof class_465 var5) {
               class_310 var6 = class_310.method_1551();
               GuiCapture var7 = GuiSnapshotCapture.captureOrInventory(var5, var6.method_22683().method_4486(), var6.method_22683().method_4502());
               GuiSnapshot var8 = var7.snapshot;
               String var9 = var8.guiType;
               String var4 = this.recordingGuiClip != null && !this.recordingGuiClip.state.isEmpty() ? this.recordingGuiClip.state.get(0).getValue() : null;
               if (var4 != null && !var4.equals(var9)) {
                  this.finalizeGuiClip(var1, var2.tick);
               }

               if (this.recordingGuiClip == null) {
                  this.recordingGuiClip = (GuiPovActionClip)var1.bbsPov$getActions().add(PovActionType.GUI, var2.tick, 1);
                  this.recordingGuiClip.state.insert(0.0F, var9);
                  RecordedHudData var11 = var1 != null ? var1.bbsPov$getHud() : null;
                  if (var11 != null) {
                     var11.cursorVisible.insert((float)var2.tick, true);
                  }

                  this.recordingGuiClip.getCursorVisible(var9).insert(0.0F, true);
               }

               float var23 = (float)(var2.tick - this.recordingGuiClip.tick.get());
               this.recordingGuiClip.duration.set(Integer.valueOf(Math.max(1, (int)var23 + 1)));
               this.recordCapturedExtras(var7, var9, var23);
               this.recordCursorMotion(var1, var2, var9, var8, 0.0F);
               this.recordValueChannel(this.recordingGuiClip.getDragSlots(var9), var8.dragging ? var8.dragEncoded : "", var23);
               RecordedHudData var12 = var1.bbsPov$getHud();
               if (var12 != null) {
                  this.recordItemChannel(var12.cursorItem, var8.cursorItem, (float)var2.tick);
               }

               this.recordItemChannel(this.recordingGuiClip.getCursorItem(var9), var8.cursorItem, var23);
               GuiSlotSchema var13 = GuiSlotSchema.get(var9);
               boolean var14 = "creative_inventory".equals(var9) && var7.creative != null && var7.creative.inventoryTab;
               boolean var15 = !"creative_inventory".equals(var9) || var14;
               boolean var16 = false;
               boolean var17 = false;
               boolean var18 = !"donkey".equals(var9) || this.recordingGuiClip.isMountChestOpen(var9, var23);

               for (GuiSlotSchema.Slot var20 : var15 ? var13.slots : List.of()) {
                  if (!var13.isChestSlot(var20) || var18) {
                     class_1799 var21 = var8.slots.getOrDefault(var20.id(), class_1799.field_8037);
                     boolean var22 = this.recordItemChannel(this.recordingGuiClip.getGuiSlot(var9, var20.id()), var21, var23);
                     if (var13.isCraftingSlot(var20)) {
                        var17 |= var22;
                     } else if (!var13.groupedSlots || !var13.isEquipmentSlot(var20)) {
                        var16 |= var22;
                     }
                  }
               }

               if (var16) {
                  this.insertAnchor(this.recordingGuiClip.getPrimarySlotAnchor(var9), var23);
               }

               if (var17) {
                  this.insertAnchor(this.recordingGuiClip.getCraftingSlotAnchor(var9), var23);
               }
            } else {
               this.finalizeGuiClip(var1, var2.tick);
            }
         }
      }
   }

   private void finalizeGuiClip(ReplayKeyframesPovAccess var1, int var2) {
      if (this.recordingGuiClip != null) {
         String var4 = this.recordingGuiClip.state.isEmpty() ? "inventory" : this.recordingGuiClip.state.get(0).getValue();
         float var5 = (float)(var2 - this.recordingGuiClip.tick.get());
         if (!Float.isNaN(this.lastRecordedCurTx) && !Float.isNaN(this.lastCursorKeyTick)) {
            this.insertCursorKey(this.recordingGuiClip.getCursorLayout(var4), var5, this.lastRecordedCurTx, this.lastRecordedCurTy);
         }

         this.recordingGuiClip.getCursorVisible(var4).insert(var5, false);
         this.recordingGuiClip.getCursorItem(var4).insert(var5, class_1799.field_8037);
         RecordedHudData var3 = var1 != null ? var1.bbsPov$getHud() : null;
         if (var3 != null) {
            float var7 = (float)var2;
            if (!Float.isNaN(this.lastRecordedCurTx) && !Float.isNaN(this.lastCursorKeyTick) && var7 > this.lastCursorKeyTick) {
               this.insertCursorKey(var3.cursorLayout, var7, this.lastRecordedCurTx, this.lastRecordedCurTy);
            }

            if (class_310.method_1551().field_1755 == null) {
               var3.cursorVisible.insert(var7, false);
            }

            var3.cursorItem.insert(var7, class_1799.field_8037);
         }

         this.recordingGuiClip.ensureBakingBounds();
         this.recordingGuiClip = null;
         this.lastRecordedCurTx = Float.NaN;
         this.lastRecordedCurTy = Float.NaN;
         this.lastCursorKeyTick = Float.NaN;
         GuiSnapshotCapture.resetScreenCaches();
      }
   }

   private void recordGamemodeSwitcherGui(ReplayKeyframesPovAccess var1, Recorder var2, class_437 var3) {
      String var5 = "gamemode_switcher";
      String var4 = this.recordingGuiClip != null && !this.recordingGuiClip.state.isEmpty() ? this.recordingGuiClip.state.get(0).getValue() : null;
      if (var4 != null && !var4.equals(var5)) {
         this.finalizeGuiClip(var1, var2.tick);
      }

      if (this.recordingGuiClip == null) {
         this.recordingGuiClip = (GuiPovActionClip)var1.bbsPov$getActions().add(PovActionType.GUI, var2.tick, 1);
         this.recordingGuiClip.state.insert(0.0F, var5);
         this.recordingGuiClip.getDarknessOpacity(var5).insert(0.0F, 0.0F);
         RecordedHudData var7 = var1 != null ? var1.bbsPov$getHud() : null;
         if (var7 != null) {
            var7.cursorVisible.insert((float)var2.tick, true);
         }

         this.recordingGuiClip.getCursorVisible(var5).insert(0.0F, true);
      }

      float var13 = (float)(var2.tick - this.recordingGuiClip.tick.get());
      this.recordingGuiClip.duration.set(Integer.valueOf(Math.max(1, (int)var13 + 1)));
      class_310 var8 = class_310.method_1551();
      GuiCapture var9 = GuiSnapshotCapture.capture(var3, var8.method_22683().method_4486(), var8.method_22683().method_4502());
      int var10 = var9 != null && var9.gamemode != null ? var9.gamemode.selection : 0;
      GuiSnapshot var11 = var9 == null ? null : var9.snapshot;
      this.recordValueChannel(this.recordingGuiClip.gamemodeSelection, var10, var13);
      this.recordCursorMotion(var1, var2, var5, var11, 0.0F);
      this.recordItemChannel(this.recordingGuiClip.getCursorItem(var5), class_1799.field_8037, var13);
      RecordedHudData var12 = var1.bbsPov$getHud();
      if (var12 != null) {
         this.recordItemChannel(var12.cursorItem, class_1799.field_8037, (float)var2.tick);
      }
   }

   private void recordBookGui(ReplayKeyframesPovAccess var1, Recorder var2, class_437 var3) {
      String var5 = "book";
      String var4 = this.recordingGuiClip != null && !this.recordingGuiClip.state.isEmpty() ? this.recordingGuiClip.state.get(0).getValue() : null;
      if (var4 != null && !var4.equals(var5)) {
         this.finalizeGuiClip(var1, var2.tick);
      }

      if (this.recordingGuiClip == null) {
         this.recordingGuiClip = (GuiPovActionClip)var1.bbsPov$getActions().add(PovActionType.GUI, var2.tick, 1);
         this.recordingGuiClip.state.insert(0.0F, var5);
         RecordedHudData var7 = var1 != null ? var1.bbsPov$getHud() : null;
         if (var7 != null) {
            var7.cursorVisible.insert((float)var2.tick, true);
         }

         this.recordingGuiClip.getCursorVisible(var5).insert(0.0F, true);
      }

      float var11 = (float)(var2.tick - this.recordingGuiClip.tick.get());
      this.recordingGuiClip.duration.set(Integer.valueOf(Math.max(1, (int)var11 + 1)));
      class_310 var8 = class_310.method_1551();
      GuiCapture var9 = GuiSnapshotCapture.capture(var3, var8.method_22683().method_4486(), var8.method_22683().method_4502());
      this.recordCapturedExtras(var9, var5, var11);
      this.recordCursorMotion(var1, var2, var5, var9 == null ? null : var9.snapshot, 0.0F);
      this.recordItemChannel(this.recordingGuiClip.getCursorItem(var5), class_1799.field_8037, var11);
      RecordedHudData var10 = var1.bbsPov$getHud();
      if (var10 != null) {
         this.recordItemChannel(var10.cursorItem, class_1799.field_8037, (float)var2.tick);
      }
   }

   private void recordCapturedExtras(GuiCapture var1, String var2, float var3) {
      if (var1 != null && this.recordingGuiClip != null) {
         if (var1.anvil != null) {
            this.recordValueChannel(this.recordingGuiClip.anvilName, var1.anvil.name, var3);
            this.recordValueChannel(this.recordingGuiClip.anvilNameFocus, var1.anvil.focused, var3);
            this.recordValueChannel(this.recordingGuiClip.anvilNameSelStart, var1.anvil.selStart, var3);
            this.recordValueChannel(this.recordingGuiClip.anvilNameSelEnd, var1.anvil.selEnd, var3);
            this.recordValueChannel(this.recordingGuiClip.anvilError, var1.anvil.error, var3);
         }

         if (var1.creative != null) {
            this.recordValueChannel(this.recordingGuiClip.creativeTab, var1.creative.tab, var3);
            this.recordValueChannel(this.recordingGuiClip.creativePage, var1.creative.page, var3);
            this.recordHeldRow(this.recordingGuiClip.creativeRow, var1.creative.row, var3);
            this.recordValueChannel(this.recordingGuiClip.creativeSearch, var1.creative.search, var3);
            this.recordValueChannel(this.recordingGuiClip.creativeSearchFocus, var1.creative.searchFocused, var3);
            this.recordValueChannel(this.recordingGuiClip.creativeSearchSelStart, var1.creative.searchSelStart, var3);
            this.recordValueChannel(this.recordingGuiClip.creativeSearchSelEnd, var1.creative.searchSelEnd, var3);
         }

         if (var1.loom != null) {
            this.recordHeldRow(this.recordingGuiClip.loomRow, var1.loom.row, var3);
         }

         if (var1.stonecutter != null) {
            this.recordHeldRow(this.recordingGuiClip.stonecutterRow, var1.stonecutter.row, var3);
         }

         if (var1.enchantment != null) {
            this.recordValueChannel(this.recordingGuiClip.enchantOffers, var1.enchantment.offers, var3);
            this.recordValueChannel(this.recordingGuiClip.enchantSeed, var1.enchantment.seed, var3);
            this.recordValueChannel(this.recordingGuiClip.enchantPlayerLevel, var1.enchantment.playerLevel, var3);
            this.recordValueChannel(this.recordingGuiClip.enchantCreative, var1.enchantment.creative, var3);
            this.recordValueChannel(this.recordingGuiClip.enchantBookOpen, var1.enchantment.bookOpen, var3);
         }

         if (var1.beacon != null) {
            this.recordValueChannel(this.recordingGuiClip.beaconPrimary, var1.beacon.primary, var3);
            this.recordValueChannel(this.recordingGuiClip.beaconSecondary, var1.beacon.secondary, var3);
            this.recordValueChannel(this.recordingGuiClip.beaconLevel, var1.beacon.level, var3);
         }

         if (var1.furnace != null) {
            this.recordValueChannel(this.recordingGuiClip.getFurnaceLit(var2), var1.furnace.lit, var3);
            this.recordValueChannel(this.recordingGuiClip.getFurnaceCook(var2), var1.furnace.cook, var3);
         }

         if (var1.mount != null) {
            if ("horse".equals(var2)) {
               this.recordValueChannel(this.recordingGuiClip.getHorseVariant(var2), var1.mount.horseVariant, var3);
            }

            if ("donkey".equals(var2)) {
               this.recordValueChannel(this.recordingGuiClip.getMountChest(var2), var1.mount.chestOpen, var3);
            }
         }

         if (var1.brewing != null) {
            this.recordValueChannel(this.recordingGuiClip.getBrewProgress(var2), var1.brewing.progress, var3);
            this.recordValueChannel(this.recordingGuiClip.getBrewFuel(var2), var1.brewing.fuel, var3);
            this.recordValueChannel(this.recordingGuiClip.getBrewBubbles(var2), var1.brewing.bubbles, var3);
         }

         if (var1.merchant != null) {
            this.recordValueChannel(this.recordingGuiClip.getMerchantOffers(var2), var1.merchant.offers, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantProfession(var2), var1.merchant.profession, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantLevel(var2), var1.merchant.level, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantExperience(var2), var1.merchant.experience, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantSelectedOffer(var2), var1.merchant.selectedOffer, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantScrollOffset(var2), var1.merchant.scrollOffset, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantTitle(var2), var1.merchant.title, var3);
            this.recordValueChannel(this.recordingGuiClip.getMerchantCanLevel(var2), var1.merchant.canLevel, var3);
         }

         if (var1.recipeBook != null && GuiRecipeBook.supports(var2)) {
            this.recordValueChannel(this.recordingGuiClip.getRecipeOpen(var2), var1.recipeBook.open, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeSearch(var2), var1.recipeBook.search, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeSearchFocus(var2), var1.recipeBook.searchFocused, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeSearchSelStart(var2), var1.recipeBook.searchSelStart, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeSearchSelEnd(var2), var1.recipeBook.searchSelEnd, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeShowing(var2), var1.recipeBook.showing, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipePage(var2), var1.recipeBook.page, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeButton(var2), var1.recipeBook.buttonSelected, var3);
            this.recordValueChannel(this.recordingGuiClip.getRecipeSelected(var2), var1.recipeBook.selected, var3);
            if (GuiRecipeBook.hasCategories(var2)) {
               this.recordValueChannel(this.recordingGuiClip.getRecipeCategory(var2), var1.recipeBook.category, var3);
            }
         }

         if (var1.book != null) {
            this.recordValueChannel(this.recordingGuiClip.getBookWritable(var2), var1.book.writable, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookSigning(var2), var1.book.signing, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookPage(var2), var1.book.page, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookPages(var2), var1.book.pages, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookTitle(var2), var1.book.title, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookAuthor(var2), var1.book.author, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookSelStart(var2), var1.book.selStart, var3);
            this.recordValueChannel(this.recordingGuiClip.getBookSelEnd(var2), var1.book.selEnd, var3);
         }
      }
   }

   public void sampleCursor(ReplayKeyframesPovAccess var1, Recorder var2, float var3) {
      if (this.recordingGuiClip != null && !var2.hasNotStarted() && var2.tick >= 0) {
         String var4 = this.recordingGuiClip.state.isEmpty() ? "inventory" : this.recordingGuiClip.state.get(0).getValue();
         this.recordCursorMotion(var1, var2, var4, null, var3);
      }
   }

   private void recordCursorMotion(ReplayKeyframesPovAccess var1, Recorder var2, String var3, GuiSnapshot var4, float var5) {
      if (PovSettings.isBakeActions()) {
         class_310 var9 = class_310.method_1551();
         float var7;
         float var8;
         if (var4 != null) {
            var8 = var4.cursorTx;
            var7 = var4.cursorTy;
         } else {
            double var10 = var9.field_1729.method_1603() * (double)var9.method_22683().method_4486() / (double)var9.method_22683().method_4480();
            double var12 = var9.field_1729.method_1604() * (double)var9.method_22683().method_4502() / (double)var9.method_22683().method_4507();
            double var14 = (double)var9.method_22683().method_4486() / 2.0;
            double var16 = (double)var9.method_22683().method_4502() / 2.0;
            var8 = (float)((var10 - var14) / 2.0);
            var7 = (float)((var16 - var12) / 2.0);
         }

         float var18 = Math.max(0.0F, Math.min(1.0F, var5));
         float var11 = (float)var2.tick + var18;
         float var19 = var11 - (float)this.recordingGuiClip.tick.get().intValue();
         RecordedHudData var13 = var1 != null ? var1.bbsPov$getHud() : null;
         KeyframeChannel var20 = this.recordingGuiClip.getCursorLayout(var3);
         KeyframeChannel var15 = var13 != null ? var13.cursorLayout : null;
         boolean var6 = Math.abs(var8 - this.lastRecordedCurTx) > 0.005F || Math.abs(var7 - this.lastRecordedCurTy) > 0.005F;
         if (Float.isNaN(this.lastCursorKeyTick)) {
            if (var13 != null) {
               var13.cursorVisible.insert(var11, true);
            }

            this.recordingGuiClip.getCursorVisible(var3).insert(var19, true);
            if (var15 != null && !var15.getKeyframes().isEmpty()) {
               int var17 = var15.getKeyframes().size() - 1;
               ((Keyframe)var15.getKeyframes().get(var17)).getInterpolation().setInterp(Interpolations.CONST);
            }

            this.insertCursorKey(var20, var19, var8, var7);
            if (var15 != null) {
               this.insertCursorKey(var15, var11, var8, var7);
            }

            this.lastRecordedCurTx = var8;
            this.lastRecordedCurTy = var7;
            this.lastCursorKeyTick = var11;
            this.cursorWasMoving = false;
         } else if (var6) {
            if (var11 > this.lastCursorKeyTick + 0.05F) {
               if (var11 - this.lastCursorKeyTick > 0.5F && !this.cursorWasMoving) {
                  this.insertCursorKey(var20, var19 - 0.05F, this.lastRecordedCurTx, this.lastRecordedCurTy);
                  if (var15 != null) {
                     this.insertCursorKey(var15, var11 - 0.05F, this.lastRecordedCurTx, this.lastRecordedCurTy);
                  }
               }

               this.insertCursorKey(var20, var19, var8, var7);
               if (var15 != null) {
                  this.insertCursorKey(var15, var11, var8, var7);
               }

               this.lastRecordedCurTx = var8;
               this.lastRecordedCurTy = var7;
               this.lastCursorKeyTick = var11;
               this.cursorWasMoving = true;
            }
         } else if (this.cursorWasMoving) {
            this.insertCursorKey(var20, var19, var8, var7);
            if (var15 != null) {
               this.insertCursorKey(var15, var11, var8, var7);
            }

            this.lastRecordedCurTx = var8;
            this.lastRecordedCurTy = var7;
            this.lastCursorKeyTick = var11;
            this.cursorWasMoving = false;
         }
      }
   }

   private boolean recordItemChannel(KeyframeChannel<class_1799> var1, class_1799 var2, float var3) {
      if (var1 == null) {
         return false;
      } else {
         class_1799 var4 = var2 == null ? class_1799.field_8037 : var2.method_7972();
         if (var1.isEmpty()) {
            var1.insert(0.0F, var4);
            return true;
         } else {
            List var6 = var1.getKeyframes();
            class_1799 var7 = (class_1799)((Keyframe)var6.get(var6.size() - 1)).getValue();
            if (!class_1799.method_7973(var7, var4)) {
               var1.insert(var3, var4);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private void insertAnchor(KeyframeChannel<Boolean> var1, float var2) {
      if (var1 != null) {
         var1.insert(var2, true);
      }
   }

   private <T> void recordValueChannel(KeyframeChannel<T> var1, T var2, float var3) {
      if (var1 != null) {
         if (var1.isEmpty()) {
            var1.insert(0.0F, var2);
         } else {
            List var4 = var1.getKeyframes();
            Keyframe var5 = (Keyframe)var4.get(var4.size() - 1);
            Object var6 = var5.getValue();
            if (!Objects.equals(var6, var2)) {
               if (var3 - var5.getTick() > 1.0F) {
                  var1.insert(var3 - 1.0F, var6);
               }

               var1.insert(var3, var2);
            }
         }
      }
   }

   private void recordHeldRow(KeyframeChannel<Integer> var1, int var2, float var3) {
      if (var1.isEmpty()) {
         var1.insert(0.0F, var2);
      } else {
         List var4 = var1.getKeyframes();
         Keyframe var5 = (Keyframe)var4.get(var4.size() - 1);
         if ((Integer)var5.getValue() != var2) {
            if (var3 - var5.getTick() > 1.0F) {
               var1.insert(var3 - 1.0F, (Integer)var5.getValue());
            }

            var1.insert(var3, var2);
         }
      }
   }

   private void insertCursorKey(KeyframeChannel<Transform> var1, float var2, float var3, float var4) {
      if (var1 != null) {
         Transform var5 = new Transform();
         var5.translate.set(var3, var4, 0.0F);
         int var6 = var1.insert(var2, var5);
         if (var6 >= 0 && var6 < var1.getKeyframes().size()) {
            ((Keyframe)var1.getKeyframes().get(var6)).getInterpolation().setInterp(Interpolations.LINEAR);
         }
      }
   }
}
