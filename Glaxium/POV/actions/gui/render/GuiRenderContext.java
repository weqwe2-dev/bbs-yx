package Glaxium.POV.actions.gui.render;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiRecipeBook;
import Glaxium.POV.actions.gui.GuiTypeEntry;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.minecraft.HandledScreenPovAccess;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_465;

public final class GuiRenderContext {
   public final class_4587 matrices;
   public final Batcher2D batcher;
   public final ReplayKeyframes replayKeyframes;
   public final GuiPovActionClip clip;
   public final RecordedHandData handData;
   public final RecordedHudData hudData;
   public final float globalTick;
   public final float localTick;
   public final int screenWidth;
   public final int screenHeight;
   public final boolean allowCursor;
   public final boolean showPlayerPreview;
   public final GuiTypeEntry entry;
   public final String guiId;
   public final Transform transform;
   public final float scaleX;
   public final float scaleY;
   public final float opacity;
   public final float bgOpacity;
   public final float originX;
   public final float originY;
   public final float unshiftedOriginX;
   public final boolean recipeOpen;
   public final boolean cursorVisible;
   public final boolean cursorHasItem;
   public final boolean isDragging;
   public final class_1799 cursorStack;
   public final String dragEncoded;
   public final float curScreenX;
   public final float curScreenY;
   public final float cursorGuiX;
   public final float cursorGuiY;
   public final GuiPointerHover hover = new GuiPointerHover();
   public boolean skipEntityPreview;

   private GuiRenderContext(
      class_4587 var1,
      Batcher2D var2,
      ReplayKeyframes var3,
      GuiPovActionClip var4,
      RecordedHandData var5,
      RecordedHudData var6,
      float var7,
      float var8,
      int var9,
      int var10,
      boolean var11,
      boolean var12,
      GuiTypeEntry var13,
      String var14,
      Transform var15,
      float var16,
      float var17,
      float var18,
      float var19,
      float var20,
      float var21,
      float var22,
      boolean var23,
      boolean var24,
      boolean var25,
      boolean var26,
      class_1799 var27,
      String var28,
      float var29,
      float var30,
      float var31,
      float var32
   ) {
      this.matrices = var1;
      this.batcher = var2;
      this.replayKeyframes = var3;
      this.clip = var4;
      this.handData = var5;
      this.hudData = var6;
      this.globalTick = var7;
      this.localTick = var8;
      this.screenWidth = var9;
      this.screenHeight = var10;
      this.allowCursor = var11;
      this.showPlayerPreview = var12;
      this.entry = var13;
      this.guiId = var14;
      this.transform = var15;
      this.scaleX = var16;
      this.scaleY = var17;
      this.opacity = var18;
      this.bgOpacity = var19;
      this.originX = var20;
      this.originY = var21;
      this.unshiftedOriginX = var22;
      this.recipeOpen = var23;
      this.cursorVisible = var24;
      this.cursorHasItem = var25;
      this.isDragging = var26;
      this.cursorStack = var27;
      this.dragEncoded = var28;
      this.curScreenX = var29;
      this.curScreenY = var30;
      this.cursorGuiX = var31;
      this.cursorGuiY = var32;
   }

   public static GuiRenderContext create(
      class_4587 var0, Batcher2D var1, ReplayKeyframes var2, GuiPovActionClip var3, RecordedHandData var4, float var5, int var6, int var7, boolean var8
   ) {
      return create(var0, var1, var2, var3, var4, var5, var6, var7, var8, true);
   }

   public static GuiRenderContext create(
      class_4587 var0,
      Batcher2D var1,
      ReplayKeyframes var2,
      GuiPovActionClip var3,
      RecordedHandData var4,
      float var5,
      int var6,
      int var7,
      boolean var8,
      boolean var9
   ) {
      float var17 = var3.getLocalTick(var5);
      String var18 = var3.state.isEmpty() ? "inventory" : var3.state.interpolate(var17, "inventory");
      GuiTypeEntry var19 = GuiTypeEntry.findById(var18);
      if (var19 == null) {
         var19 = GuiTypeEntry.INVENTORY;
      }

      String var15 = var19.id;
      KeyframeChannel var16;
      Transform var20 = ((var16 = var3.getLayout(var19.id)) != null && !var16.isEmpty() ? var16.interpolate(var17, new Transform()) : new Transform()).copy();
      float var21 = Math.max(0.001F, var20.scale.x);
      float var22 = Math.max(0.001F, var20.scale.y);
      KeyframeChannel var23 = var3.getOpacity(var15);
      float var24 = var23 != null && !var23.isEmpty() ? var23.interpolate(var17, 1.0F) : 1.0F;
      var24 = Math.max(0.0F, Math.min(1.0F, var24));
      KeyframeChannel var25 = var3.getDarknessOpacity(var15);
      float var26 = "gamemode_switcher".equals(var15) ? 0.0F : 1.0F;
      float var27 = var25 != null && !var25.isEmpty() ? var25.interpolate(var17, var26) : var26;
      var27 = Math.max(0.0F, Math.min(1.0F, var27));
      if (var24 <= 0.0F) {
         return null;
      } else {
         RecordedHudData var14;
         if (var2 instanceof ReplayKeyframesPovAccess var28) {
            var14 = var28.bbsPov$getHud();
         } else {
            var14 = null;
         }

         KeyframeChannel var29 = var3.getCursorVisible(var15);
         KeyframeChannel var30 = var3.getCursorLayout(var15);
         KeyframeChannel var31 = var3.getCursorItem(var15);
         boolean var32 = var14 != null && !var14.cursorLayout.isEmpty();
         boolean var33 = var14 != null && !var14.cursorVisible.isEmpty();
         boolean var34 = var14 != null && !var14.cursorItem.isEmpty();
         KeyframeChannel var35 = var33 ? var14.cursorVisible : var29;
         float var13 = var33 ? var5 : var17;
         boolean var37 = var8 && (var35 != null && !var35.isEmpty() ? var35.interpolate(var13, true) : GuiTextRenderer.sampleBool(var29, var17, true));
         class_1799 var38 = class_1799.field_8037;
         boolean var39 = false;
         class_465 var11;
         class_437 var12;
         if (LiveGuiPreviewRenderer.isRenderingLive()
            && (var12 = class_310.method_1551().field_1755) instanceof class_465
            && (var11 = (class_465)var12).method_17577() != null) {
            class_1799 var41 = var11.method_17577().method_34255();
            var38 = var41 == null ? class_1799.field_8037 : var41;
            HandledScreenPovAccess var40;
            if (var11 instanceof HandledScreenPovAccess
               && (var39 = (var40 = (HandledScreenPovAccess)var11).bbsPov$isCursorDragging())
               && var40.bbsPov$getCursorDragSlots() != null
               && var40.bbsPov$getCursorDragSlots().size() > 1) {
               var38 = var38.method_7960() ? class_1799.field_8037 : var38.method_46651(Math.max(0, var40.bbsPov$getDraggedStackRemainder()));
            }
         }

         if (var38 == null || var38.method_7960()) {
            KeyframeChannel var59 = var34 ? var14.cursorItem : var31;
            float var57 = var34 ? var5 : var17;
            if (var59 != null && !var59.isEmpty()) {
               var38 = var59.interpolate(var57, class_1799.field_8037);
            }
         }

         String var10;
         boolean var58 = (var10 = GuiTextRenderer.sampleString(var3.getDragSlots(var15), var17, "")) != null && !var10.isEmpty() || var39;
         boolean var60 = var8 && (var38 != null && !var38.method_7960() || var58);
         int var42 = var19.regionWidth;
         int var43 = var19.regionHeight;
         boolean var44 = GuiRecipeBook.supports(var15) && GuiTextRenderer.sampleBool(var3.getRecipeOpen(var15), var17, false);
         float var45 = ((float)var6 - (float)var42 * var21) / 2.0F + var20.translate.x * 2.0F;
         float var46 = var7 > var43 + 20
            ? (
               "book".equals(var19.id)
                  ? 2.0F * var22 - var20.translate.y * 2.0F
                  : (
                     "gamemode_switcher".equals(var19.id)
                        ? (float)var7 / 2.0F - 58.0F * var22 - var20.translate.y * 2.0F
                        : ((float)var7 - (float)var43 * var22) / 2.0F - var20.translate.y * 2.0F
                  )
            )
            : ((float)var7 - (float)var43 * var22) / 2.0F - var20.translate.y * 2.0F;
         float var47 = var45;
         if (var44) {
            var45 += 77.0F * var21;
         }

         KeyframeChannel var48 = var32 ? var14.cursorLayout : var30;
         float var49 = var32 ? var5 : var17;
         Transform var50 = (var48 != null && !var48.isEmpty() ? var48.interpolate(var49, new Transform()) : new Transform()).copy();
         float var51 = (float)var6 / 2.0F + var50.translate.x * 2.0F;
         float var52 = (float)var7 / 2.0F - var50.translate.y * 2.0F;
         float var53 = (var51 - var45) / var21;
         float var54 = (var52 - var46) / var22;
         return new GuiRenderContext(
            var0,
            var1,
            var2,
            var3,
            var4,
            var14,
            var5,
            var17,
            var6,
            var7,
            var8,
            var9,
            var19,
            var15,
            var20,
            var21,
            var22,
            var24,
            var27,
            var45,
            var46,
            var47,
            var44,
            var37,
            var60,
            var58,
            var38,
            var10,
            var51,
            var52,
            var53,
            var54
         );
      }
   }
}
