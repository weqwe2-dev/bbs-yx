package mchorse.bbs_mod.forms.structure;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.structures.UIStructureSaveMenu;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.renderers.InputRenderer;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import net.minecraft.class_239.class_240;
import net.minecraft.class_293.class_5596;

@Environment(EnvType.CLIENT)
public class StructureWand {
   public static final int COLOR_A = 5223679;
   public static final int COLOR_B = 16756810;
   private static final float FACE_HOVER = 0.28F;
   private static final float CORNER_FILL = 0.3F;
   private static final float GHOST = 0.35F;
   private static final int STEP = 1;
   private static final Color COLOR = new Color();
   private static final String[] TOOLTIP = new String[]{
      "item.bbs.structure_wand.tooltip.corners", "item.bbs.structure_wand.tooltip.faces", "item.bbs.structure_wand.tooltip.save"
   };
   private static final int ROW = 20;
   private static final int COLUMN_GAP = 18;
   private static String lastName = "";
   private static String pendingRecent;
   private static class_2350 face;
   private static class_2338 pick;

   public static void register() {
      AttackBlockCallback.EVENT
         .register((AttackBlockCallback)(player, world, hand, pos, direction) -> isHolding(player, hand) ? class_1269.field_5814 : class_1269.field_5811);
      UseBlockCallback.EVENT
         .register((UseBlockCallback)(player, world, hand, hitResult) -> isHolding(player, hand) ? class_1269.field_5814 : class_1269.field_5811);
      ItemTooltipCallback.EVENT.register((ItemTooltipCallback)(stack, context, type, lines) -> {
         if (stack.method_31574(BBSMod.STRUCTURE_WAND_ITEM)) {
            for (String line : TOOLTIP) {
               lines.add(class_2561.method_43471(line).method_27692(class_124.field_1080));
            }
         }
      });
   }

   public static boolean onAttack() {
      class_310 mc = class_310.method_1551();
      if (!isActive(mc)) {
         return false;
      } else {
         if (Window.isAltPressed()) {
            StructureSelection.clear();
         } else {
            StructureSelection.setA(pick(mc));
         }

         mc.field_1724.method_6104(getHand(mc.field_1724));
         return true;
      }
   }

   public static boolean onUse() {
      class_310 mc = class_310.method_1551();
      if (!isActive(mc)) {
         return false;
      } else {
         if (Window.isAltPressed()) {
            if (StructureSelection.isReady()) {
               openSave();
            }
         } else {
            StructureSelection.setB(pick(mc));
            mc.field_1724.method_6104(getHand(mc.field_1724));
         }

         return true;
      }
   }

   public static boolean onScroll(double vertical) {
      class_310 mc = class_310.method_1551();
      if (isActive(mc) && face != null && vertical != 0.0 && StructureSelection.isReady()) {
         int amount = vertical > 0.0 ? -1 : 1;
         if (Window.isAltPressed()) {
            StructureSelection.move(face, amount);
         } else {
            StructureSelection.push(face, amount);
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isActive(class_310 mc) {
      return mc.field_1724 != null && mc.field_1755 == null && isHolding(mc.field_1724);
   }

   private static class_2338 pick(class_310 mc) {
      class_239 hit = mc.field_1765;
      if (hit instanceof class_3965 blockHit && hit.method_17783() == class_240.field_1332) {
         return blockHit.method_17777();
      }

      float tickDelta = mc.method_60646().method_60637(false);
      class_243 eye = mc.field_1724.method_5836(tickDelta);
      class_243 look = mc.field_1724.method_5828(tickDelta);
      double reach = mc.field_1724.method_55754();
      return class_2338.method_49638(eye.method_1019(look.method_1021(reach)));
   }

   private static boolean isHolding(class_1657 player, class_1268 hand) {
      return player.method_5998(hand).method_31574(BBSMod.STRUCTURE_WAND_ITEM);
   }

   private static boolean isHolding(class_1657 player) {
      return isHolding(player, class_1268.field_5808) || isHolding(player, class_1268.field_5810);
   }

   public static boolean isHolding() {
      class_1657 player = class_310.method_1551().field_1724;
      return player != null && isHolding(player);
   }

   private static class_1268 getHand(class_1657 player) {
      return isHolding(player, class_1268.field_5808) ? class_1268.field_5808 : class_1268.field_5810;
   }

   private static void openSave() {
      UIScreen.open(new UIStructureSaveMenu(lastName, StructureWand::save));
   }

   public static void save(String name, boolean toRecent) {
      if (!name.isEmpty() && StructureSelection.isReady()) {
         lastName = name;
         pendingRecent = toRecent ? name : null;
         ClientNetwork.sendSaveStructure(name, StructureSelection.getMin(), StructureSelection.getMax());
      }
   }

   public static void onSaved(boolean ok, String name) {
      class_310 mc = class_310.method_1551();
      StructureManager.invalidate();
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470((ok ? UIKeys.STRUCTURE_WAND_SAVED : UIKeys.STRUCTURE_WAND_SAVE_FAILED).format(name).get()), true);
      }

      if (ok && name.equals(pendingRecent)) {
         addRecentForm(name);
      }

      pendingRecent = null;
   }

   private static void addRecentForm(String path) {
      StructureForm form = new StructureForm();
      form.structure.set(StructureManager.assetId(path));
      BBSModClient.getFormCategories().getRecentForms().getCategories().get(0).addForm(form);
   }

   public static void renderWorld(WorldRenderContext context) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && isHolding(mc.field_1724)) {
         float tickDelta = context.tickCounter().method_60637(false);
         class_243 camera = context.camera().method_19326();
         class_238 box = StructureSelection.getBox();
         pick = pick(mc);
         face = box == null ? null : findFace(mc.field_1724.method_5836(tickDelta), mc.field_1724.method_5828(tickDelta), box);
         class_4587 stack = context.matrixStack();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         if (box != null) {
            renderBox(stack, camera, box);
         }

         class_2338 a = StructureSelection.getA();
         class_2338 b = StructureSelection.getB();
         if (a != null) {
            renderCorner(stack, camera, a, 5223679);
         }

         if (b != null) {
            renderCorner(stack, camera, b, 16756810);
         }

         if (!pick.equals(a) && !pick.equals(b)) {
            renderGhost(stack, camera, pick);
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      } else {
         face = null;
         pick = null;
      }
   }

   private static class_2350 findFace(class_243 origin, class_243 direction, class_238 box) {
      double tNear = Double.NEGATIVE_INFINITY;
      double tFar = Double.POSITIVE_INFINITY;
      class_2350 near = null;
      class_2350 far = null;

      for (class_2351 axis : class_2351.values()) {
         double o = origin.method_18043(axis);
         double d = direction.method_18043(axis);
         double lo = box.method_1001(axis);
         double hi = box.method_990(axis);
         if (Math.abs(d) < 1.0E-9) {
            if (o < lo || o > hi) {
               return null;
            }
         } else {
            double tLo = (lo - o) / d;
            double tHi = (hi - o) / d;
            class_2350 loFace = class_2350.method_10169(axis, class_2352.field_11060);
            class_2350 hiFace = class_2350.method_10169(axis, class_2352.field_11056);
            double tEnter = Math.min(tLo, tHi);
            double tExit = Math.max(tLo, tHi);
            if (tEnter > tNear) {
               tNear = tEnter;
               near = tLo < tHi ? loFace : hiFace;
            }

            if (tExit < tFar) {
               tFar = tExit;
               far = tLo < tHi ? hiFace : loFace;
            }
         }
      }

      if (!(tNear > tFar) && !(tFar < 0.0)) {
         return tNear > 0.0 ? near : far;
      } else {
         return null;
      }
   }

   private static void renderBox(class_4587 stack, class_243 camera, class_238 box) {
      float w = (float)box.method_17939();
      float h = (float)box.method_17940();
      float d = (float)box.method_17941();
      COLOR.set(BBSSettings.primaryColor.get());
      stack.method_22903();
      stack.method_22904(box.field_1323 - camera.field_1352, box.field_1322 - camera.field_1351, box.field_1321 - camera.field_1350);
      if (face != null) {
         RenderSystem.setShader(class_757::method_34540);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         fillFace(builder, stack, face, w, h, d, COLOR.r, COLOR.g, COLOR.b, 0.28F);
         class_286.method_43433(builder.method_60800());
      }

      Draw.renderBox(stack, 0.0, 0.0, 0.0, (double)w, (double)h, (double)d, COLOR.r, COLOR.g, COLOR.b, 1.0F);
      if (face != null) {
         boolean positive = face.method_10171() == class_2352.field_11056;
         class_2351 axis = face.method_10166();
         float x = axis == class_2351.field_11048 && positive ? w : 0.0F;
         float y = axis == class_2351.field_11052 && positive ? h : 0.0F;
         float z = axis == class_2351.field_11051 && positive ? d : 0.0F;
         Draw.renderBox(
            stack,
            (double)x,
            (double)y,
            (double)z,
            axis == class_2351.field_11048 ? 0.0 : (double)w,
            axis == class_2351.field_11052 ? 0.0 : (double)h,
            axis == class_2351.field_11051 ? 0.0 : (double)d,
            1.0F,
            1.0F,
            1.0F,
            0.9F
         );
      }

      stack.method_22909();
   }

   private static void fillFace(class_287 builder, class_4587 stack, class_2350 side, float w, float h, float d, float r, float g, float b, float a) {
      switch (side) {
         case field_11039:
            Draw.fillQuad(builder, stack, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, d, 0.0F, h, d, 0.0F, h, 0.0F, r, g, b, a);
            break;
         case field_11034:
            Draw.fillQuad(builder, stack, w, 0.0F, 0.0F, w, 0.0F, d, w, h, d, w, h, 0.0F, r, g, b, a);
            break;
         case field_11033:
            Draw.fillQuad(builder, stack, 0.0F, 0.0F, 0.0F, w, 0.0F, 0.0F, w, 0.0F, d, 0.0F, 0.0F, d, r, g, b, a);
            break;
         case field_11036:
            Draw.fillQuad(builder, stack, 0.0F, h, 0.0F, w, h, 0.0F, w, h, d, 0.0F, h, d, r, g, b, a);
            break;
         case field_11043:
            Draw.fillQuad(builder, stack, 0.0F, 0.0F, 0.0F, w, 0.0F, 0.0F, w, h, 0.0F, 0.0F, h, 0.0F, r, g, b, a);
            break;
         case field_11035:
            Draw.fillQuad(builder, stack, 0.0F, 0.0F, d, w, 0.0F, d, w, h, d, 0.0F, h, d, r, g, b, a);
      }
   }

   private static void renderCorner(class_4587 stack, class_243 camera, class_2338 pos, int color) {
      float r = Colors.getR(color);
      float g = Colors.getG(color);
      float b = Colors.getB(color);
      stack.method_22903();
      stack.method_22904(
         (double)pos.method_10263() - camera.field_1352, (double)pos.method_10264() - camera.field_1351, (double)pos.method_10260() - camera.field_1350
      );
      RenderSystem.setShader(class_757::method_34540);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      Draw.fillBox(builder, stack, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, r, g, b, 0.3F);
      class_286.method_43433(builder.method_60800());
      Draw.renderBox(stack, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, r, g, b, 1.0F);
      stack.method_22909();
   }

   private static void renderGhost(class_4587 stack, class_243 camera, class_2338 pos) {
      stack.method_22903();
      stack.method_22904(
         (double)pos.method_10263() - camera.field_1352, (double)pos.method_10264() - camera.field_1351, (double)pos.method_10260() - camera.field_1350
      );
      Draw.renderBox(stack, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 1.0F, 1.0F, 1.0F, 0.35F);
      stack.method_22909();
   }

   public static void renderHud(Batcher2D batcher) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1724 != null && mc.field_1755 == null && !mc.field_1690.field_1842 && isHolding(mc.field_1724)) {
         FontRenderer font = batcher.getFont();
         boolean ready = StructureSelection.isReady();
         List<StructureWand.Hint> plain = new ArrayList<>();
         List<StructureWand.Hint> alt = new ArrayList<>();
         plain.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_CORNER_A.get(), 5223679, StructureWand.Glyph.LMB));
         plain.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_CORNER_B.get(), 16756810, StructureWand.Glyph.RMB));
         if (ready) {
            alt.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_CLEAR.get(), -1, StructureWand.Glyph.ALT, StructureWand.Glyph.LMB));
            alt.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_SAVE.get(), -1, StructureWand.Glyph.ALT, StructureWand.Glyph.RMB));
            if (face != null) {
               plain.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_PUSH.get(), -1, StructureWand.Glyph.WHEEL));
               alt.add(new StructureWand.Hint(UIKeys.STRUCTURE_WAND_MOVE.get(), -1, StructureWand.Glyph.ALT, StructureWand.Glyph.WHEEL));
            }
         }

         int leftWidth = columnWidth(font, plain);
         int rightWidth = columnWidth(font, alt);
         int total = leftWidth + (rightWidth == 0 ? 0 : 18 + rightWidth);
         int rows = Math.max(plain.size(), alt.size());
         int width = mc.method_22683().method_4486();
         int height = mc.method_22683().method_4502();
         int y = height - 54 - rows * 20;
         int x = (width - total) / 2;
         renderStatus(batcher, font, ready, width, y - 13);

         for (int i = 0; i < rows; i++) {
            if (i < plain.size()) {
               plain.get(i).render(batcher, x, y + i * 20);
            }

            if (i < alt.size()) {
               alt.get(i).render(batcher, x + leftWidth + 18, y + i * 20);
            }
         }
      }
   }

   private static int columnWidth(FontRenderer font, List<StructureWand.Hint> hints) {
      int width = 0;

      for (StructureWand.Hint hint : hints) {
         width = Math.max(width, hint.width(font));
      }

      return width;
   }

   private static void renderStatus(Batcher2D batcher, FontRenderer font, boolean ready, int width, int y) {
      int statusColor = -1;
      String detail = null;
      String status;
      if (ready) {
         class_2382 size = StructureSelection.getSize();
         status = size.method_10263() + " × " + size.method_10264() + " × " + size.method_10260();
         detail = UIKeys.STRUCTURE_WAND_BLOCKS.format(String.valueOf(StructureSelection.getVolume())).get();
      } else {
         if (StructureSelection.isEmpty()) {
            return;
         }

         class_2338 corner = StructureSelection.getA() != null ? StructureSelection.getA() : StructureSelection.getB();
         status = (StructureSelection.getA() != null ? "A" : "B") + "  " + corner.method_10263() + "  " + corner.method_10264() + "  " + corner.method_10260();
         statusColor = StructureSelection.getA() != null ? 5223679 : 16756810;
      }

      String line = detail == null ? status : status + "   ·   " + detail;
      int lineX = (width - font.getWidth(line)) / 2;
      batcher.textShadow(status, (float)lineX, (float)y, statusColor);
      if (detail != null) {
         batcher.textShadow("   ·   " + detail, (float)(lineX + font.getWidth(status)), (float)y, -5592406);
      }
   }

   @Environment(EnvType.CLIENT)
   private static enum Glyph {
      LMB,
      RMB,
      WHEEL,
      ALT;
   }

   @Environment(EnvType.CLIENT)
   private static record Hint(String label, int color, StructureWand.Glyph... glyphs) {
      private static final int JOIN = 9;
      private static final int AFTER = 5;

      public int width(FontRenderer font) {
         int width = 0;

         for (int i = 0; i < this.glyphs.length; i++) {
            width += glyphWidth(font, this.glyphs[i]) + (i > 0 ? 9 : 0);
         }

         return width + 5 + font.getWidth(this.label);
      }

      public void render(Batcher2D batcher, int x, int y) {
         FontRenderer font = batcher.getFont();

         for (int i = 0; i < this.glyphs.length; i++) {
            if (i > 0) {
               batcher.textShadow("+", (float)(x + 2), (float)y + (float)(20 - font.getHeight()) / 2.0F, -5592406);
               x += 9;
            }

            x += renderGlyph(batcher, this.glyphs[i], x, y);
         }

         batcher.textShadow(this.label, (float)(x + 5), (float)y + (float)(20 - font.getHeight()) / 2.0F, this.color);
      }

      private static int glyphWidth(FontRenderer font, StructureWand.Glyph glyph) {
         return glyph == StructureWand.Glyph.ALT ? 16 + font.getWidth("Alt") : 14;
      }

      private static int renderGlyph(Batcher2D batcher, StructureWand.Glyph glyph, int x, int y) {
         if (glyph == StructureWand.Glyph.ALT) {
            int width = glyphWidth(batcher.getFont(), glyph);
            batcher.icon(Icons.KEY_CAP_LEFT, (float)x, (float)y);
            batcher.iconArea(Icons.KEY_CAP_REPEATABLE, (float)(x + 4), (float)y, (float)(width - 8), 20.0F);
            batcher.icon(Icons.KEY_CAP_RIGHT, (float)(x + width), (float)y, 1.0F, 0.0F);
            batcher.text("Alt", (float)(x + 8), (float)(y + 5), -16777216);
            return width;
         } else {
            InputRenderer.renderMouseButtons(
               batcher, x, y + 1, 0, glyph == StructureWand.Glyph.LMB, glyph == StructureWand.Glyph.RMB, glyph == StructureWand.Glyph.WHEEL, false
            );
            return 14;
         }
      }
   }
}
