package Glaxium.POV.actions.gui.render;

import Glaxium.POV.actions.bossbar.render.BossBarActionRenderer;
import Glaxium.POV.actions.chat.render.ChatActionRenderer;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.data.GuiCapture;
import Glaxium.POV.actions.gui.data.GuiSnapshot;
import Glaxium.POV.actions.gui.recording.GuiSnapshotCapture;
import Glaxium.POV.actions.menu.render.MenuActionRenderer;
import Glaxium.POV.actions.menu.schema.MenuTypeResolver;
import Glaxium.POV.hud.HudMount;
import Glaxium.POV.hud.HudState;
import Glaxium.POV.hud.render.HeldItemTooltipRenderer;
import Glaxium.POV.hud.render.HudRenderer;
import Glaxium.POV.render.PovCrosshairRenderer;
import Glaxium.POV.render.PovCursorRenderer;
import Glaxium.POV.render.PovViewportMetrics;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map.Entry;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_408;
import net.minecraft.class_423;
import net.minecraft.class_437;
import net.minecraft.class_746;
import net.minecraft.class_8251;
import org.joml.Matrix4f;

public final class LiveGuiPreviewRenderer {
   private static final GuiPovActionClip LIVE_CLIP = new GuiPovActionClip();
   private static final Transform LIVE_CURSOR_TRANSFORM = new Transform();
   private static boolean isRendering = false;

   public static boolean isRenderingLive() {
      return isRendering;
   }

   private LiveGuiPreviewRenderer() {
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

   public static void render(Batcher2D var0, float var1) {
      class_310 var2 = class_310.method_1551();
      class_437 var3 = var2.field_1755;
      class_746 var4 = var2.field_1724;
      if (var4 != null) {
         String var5 = MenuTypeResolver.resolveLive(var3, var4);
         boolean var6 = var5 != null;
         boolean var7 = "sleep".equals(var5) && !(var3 instanceof class_423);
         boolean var8 = var6 && !var7;
         int var9 = PovViewportMetrics.getMinecraftScaledWidth();
         int var10 = PovViewportMetrics.getMinecraftScaledHeight();
         GuiCapture var11 = !var6 && var3 != null ? GuiSnapshotCapture.capture(var3, var9, var10) : null;
         GuiSnapshot var12 = var11 == null ? null : var11.snapshot;
         String var13 = var12 == null ? "" : var12.guiType;
         boolean var14 = var3 instanceof class_408;
         if (var11 != null) {
            LIVE_CLIP.tick.set(Integer.valueOf(0));
            LIVE_CLIP.duration.set(Integer.valueOf(100));
            setChannel(LIVE_CLIP.state, var13);
            setChannel(LIVE_CLIP.getCursorVisible(var13), var12.cursorVisible);
            setChannel(LIVE_CLIP.getOpacity(var13), 1.0F);
            setChannel(LIVE_CLIP.getDarknessOpacity(var13), "gamemode_switcher".equals(var13) ? 0.0F : 1.0F);
            LIVE_CURSOR_TRANSFORM.translate.set(var12.cursorTx, var12.cursorTy, 0.0F);
            setChannel(LIVE_CLIP.getCursorLayout(var13), LIVE_CURSOR_TRANSFORM);
            applyCapturedExtras(var11, var13);
         } else if (var8 || var14) {
            updateLiveCursorFromMouse(var9, var10);
         }

         Matrix4f var15 = new Matrix4f(RenderSystem.getProjectionMatrix());
         Matrix4f var16 = new Matrix4f().ortho(0.0F, (float)var9, (float)var10, 0.0F, -1000.0F, 3000.0F);
         RenderSystem.setProjectionMatrix(var16, class_8251.field_43361);
         isRendering = true;

         try {
            HudState var18 = createLiveHudState(var4, var12);
            if (var7 && var18 != null) {
               var18.cursorVisible = false;
            }

            boolean var17 = "sleep".equals(var5) && !var7;
            if (var18 != null && !var17) {
               HudRenderer.renderHotbar(var0.getContext().method_51448(), var0, var18, 0, 0, var9, var10);
               var0.flush();
               if (var11 == null && !var14) {
                  HeldItemTooltipRenderer.renderLive(var0, var18, var9, var10);
               }
            }

            if (var11 != null) {
               GuiActionRenderer.renderGuiClip(var0.getContext().method_51448(), var0, null, LIVE_CLIP, null, 0.0F, var9, var10);
            }

            BossBarActionRenderer.renderLive(var0, var9, var10);
            if (var6) {
               MenuActionRenderer.renderLive(var0, var9, var10);
            }

            if (var14) {
               ChatActionRenderer.renderLiveChat(var0, (class_408)var3, var9, var10);
            }

            if (var18 == null || var11 == null && !var8 && !var14) {
               if (var7) {
                  PovCrosshairRenderer.render(var0, var9, var10);
               }
            } else {
               PovCursorRenderer.render(var0, var18, var9, var10);
            }
         } finally {
            isRendering = false;
            RenderSystem.setProjectionMatrix(var15, class_8251.field_43360);
         }
      }
   }

   private static HudState createLiveHudState(class_746 var0, GuiSnapshot var1) {
      if (var0 == null) {
         return null;
      } else {
         HudState var3 = new HudState();
         var3.visible = true;
         var3.alpha = 1.0F;
         var3.selectedSlot = var0.method_31548().field_7545;
         var3.offhandItem = var0.method_6079();

         for (int var4 = 0; var4 < 9; var4++) {
            var3.items[var4] = var0.method_31548().method_5438(var4);
         }

         boolean var2;
         var3.statusBarsVisible = var2 = !var0.method_7337() && !var0.method_7325();
         if (var2) {
            var3.health = var0.method_6032();
            var3.healthContainer = var0.method_6063();
            var3.previousHealth = var3.health;
            var3.lastHealth = var3.health;
            var3.recentHealthLow = var3.health;
            var3.recentHealthHigh = var3.health;
            var3.absorptionContainer = var3.absorption = var0.method_6067();
            var3.armor = (float)var0.method_6096();
            var3.hunger = (float)var0.method_7344().method_7586();
            class_1309 var6 = HudMount.jumpingMount(var0);
            int var5 = HudMount.heartSlots(var6);
            var3.mountHealthContainer = (float)(var5 * 2);
            var3.mountHealth = var6 == null ? 0.0F : var6.method_6032();
            var3.air = (float)var0.method_5669();
            var3.experience = var0.field_7510;
            var3.experienceLevel = var0.field_7520;
            var3.hardcore = var0.method_37908().method_8401().method_152();
         }

         var3.cursorVisible = true;
         var3.cursorLayout.copy(LIVE_CURSOR_TRANSFORM);
         var3.cursorItem = var1 == null ? class_1799.field_8037 : var1.cursorItem;
         return var3;
      }
   }

   private static void updateLiveCursorFromMouse(int var0, int var1) {
      class_310 var2 = class_310.method_1551();
      double var3 = var2.field_1729.method_1603() * (double)var2.method_22683().method_4486() / (double)var2.method_22683().method_4480();
      double var5 = var2.field_1729.method_1604() * (double)var2.method_22683().method_4502() / (double)var2.method_22683().method_4507();
      LIVE_CURSOR_TRANSFORM.translate.set((float)((var3 - (double)var0 / 2.0) / 2.0), (float)(((double)var1 / 2.0 - var5) / 2.0), 0.0F);
   }

   private static void applyCapturedExtras(GuiCapture var0, String var1) {
      GuiSnapshot var2 = var0.snapshot;

      for (Entry var4 : var2.slots.entrySet()) {
         setChannel(LIVE_CLIP.getGuiSlot(var1, (String)var4.getKey()), (class_1799)var4.getValue());
      }

      setChannel(LIVE_CLIP.getDragSlots(var1), var2.dragging ? var2.dragEncoded : "");
      setChannel(LIVE_CLIP.getCursorItem(var1), var2.cursorItem);
      if (var0.creative != null) {
         setChannel(LIVE_CLIP.creativeTab, var0.creative.tab);
         setChannel(LIVE_CLIP.creativePage, var0.creative.page);
         setChannel(LIVE_CLIP.creativeRow, var0.creative.row);
         setChannel(LIVE_CLIP.creativeScroll, var0.creative.scroll);
         setChannel(LIVE_CLIP.creativeSearch, var0.creative.search);
         setChannel(LIVE_CLIP.creativeSearchFocus, var0.creative.searchFocused);
         setChannel(LIVE_CLIP.creativeSearchSelStart, var0.creative.searchSelStart);
         setChannel(LIVE_CLIP.creativeSearchSelEnd, var0.creative.searchSelEnd);
      }

      if (var0.loom != null) {
         setChannel(LIVE_CLIP.loomRow, var0.loom.row);
      }

      if (var0.stonecutter != null) {
         setChannel(LIVE_CLIP.stonecutterRow, var0.stonecutter.row);
      }

      if (var0.anvil != null) {
         setChannel(LIVE_CLIP.anvilName, var0.anvil.name);
         setChannel(LIVE_CLIP.anvilNameFocus, var0.anvil.focused);
         setChannel(LIVE_CLIP.anvilNameSelStart, var0.anvil.selStart);
         setChannel(LIVE_CLIP.anvilNameSelEnd, var0.anvil.selEnd);
         setChannel(LIVE_CLIP.anvilError, var0.anvil.error);
      }

      if (var0.enchantment != null) {
         setChannel(LIVE_CLIP.enchantOffers, var0.enchantment.offers);
         setChannel(LIVE_CLIP.enchantSeed, var0.enchantment.seed);
         setChannel(LIVE_CLIP.enchantPlayerLevel, var0.enchantment.playerLevel);
         setChannel(LIVE_CLIP.enchantCreative, var0.enchantment.creative);
         setChannel(LIVE_CLIP.enchantBookOpen, var0.enchantment.bookOpen);
      }

      if (var0.beacon != null) {
         setChannel(LIVE_CLIP.beaconLevel, var0.beacon.level);
         setChannel(LIVE_CLIP.beaconPrimary, var0.beacon.primary);
         setChannel(LIVE_CLIP.beaconSecondary, var0.beacon.secondary);
      }

      if (var0.furnace != null) {
         setChannel(LIVE_CLIP.getFurnaceLit(var1), var0.furnace.lit);
         setChannel(LIVE_CLIP.getFurnaceCook(var1), var0.furnace.cook);
      }

      if (var0.mount != null) {
         if ("horse".equals(var1)) {
            setChannel(LIVE_CLIP.getHorseVariant(var1), var0.mount.horseVariant);
         }

         if ("donkey".equals(var1)) {
            setChannel(LIVE_CLIP.getMountChest(var1), var0.mount.chestOpen);
         }
      }

      if (var0.brewing != null) {
         setChannel(LIVE_CLIP.getBrewProgress(var1), var0.brewing.progress);
         setChannel(LIVE_CLIP.getBrewFuel(var1), var0.brewing.fuel);
         setChannel(LIVE_CLIP.getBrewBubbles(var1), var0.brewing.bubbles);
      }

      if (var0.merchant != null) {
         setChannel(LIVE_CLIP.getMerchantOffers(var1), var0.merchant.offers);
         setChannel(LIVE_CLIP.getMerchantProfession(var1), var0.merchant.profession);
         setChannel(LIVE_CLIP.getMerchantLevel(var1), var0.merchant.level);
         setChannel(LIVE_CLIP.getMerchantExperience(var1), var0.merchant.experience);
         setChannel(LIVE_CLIP.getMerchantSelectedOffer(var1), var0.merchant.selectedOffer);
         setChannel(LIVE_CLIP.getMerchantScrollOffset(var1), var0.merchant.scrollOffset);
         setChannel(LIVE_CLIP.getMerchantTitle(var1), var0.merchant.title);
         setChannel(LIVE_CLIP.getMerchantCanLevel(var1), var0.merchant.canLevel);
      }

      if (var0.recipeBook != null) {
         setChannel(LIVE_CLIP.getRecipeOpen(var1), var0.recipeBook.open);
         setChannel(LIVE_CLIP.getRecipeSearch(var1), var0.recipeBook.search);
         setChannel(LIVE_CLIP.getRecipeSearchFocus(var1), var0.recipeBook.searchFocused);
         setChannel(LIVE_CLIP.getRecipeSearchSelStart(var1), var0.recipeBook.searchSelStart);
         setChannel(LIVE_CLIP.getRecipeSearchSelEnd(var1), var0.recipeBook.searchSelEnd);
         setChannel(LIVE_CLIP.getRecipeShowing(var1), var0.recipeBook.showing);
         setChannel(LIVE_CLIP.getRecipePage(var1), var0.recipeBook.page);
         setChannel(LIVE_CLIP.getRecipeButton(var1), var0.recipeBook.buttonSelected);
         setChannel(LIVE_CLIP.getRecipeSelected(var1), var0.recipeBook.selected);
         if (GuiRecipeBook.hasCategories(var1)) {
            setChannel(LIVE_CLIP.getRecipeCategory(var1), var0.recipeBook.category);
         }
      }

      if (var0.book != null) {
         setChannel(LIVE_CLIP.getBookWritable(var1), var0.book.writable);
         setChannel(LIVE_CLIP.getBookSigning(var1), var0.book.signing);
         setChannel(LIVE_CLIP.getBookPage(var1), var0.book.page);
         setChannel(LIVE_CLIP.getBookPages(var1), var0.book.pages);
         setChannel(LIVE_CLIP.getBookTitle(var1), var0.book.title);
         setChannel(LIVE_CLIP.getBookAuthor(var1), var0.book.author);
         setChannel(LIVE_CLIP.getBookSelStart(var1), var0.book.selStart);
         setChannel(LIVE_CLIP.getBookSelEnd(var1), var0.book.selEnd);
      }

      if (var0.gamemode != null) {
         setChannel(LIVE_CLIP.gamemodeSelection, var0.gamemode.selection);
      }
   }
}
