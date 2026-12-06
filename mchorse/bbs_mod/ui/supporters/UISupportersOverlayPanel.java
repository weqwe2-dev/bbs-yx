package mchorse.bbs_mod.ui.supporters;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;

public class UISupportersOverlayPanel extends UIOverlayPanel {
   public UISupportersOverlayPanel() {
      super(IKey.constant("BBS MS Supporters & Credits"));
      UIScrollView var1 = UI.scrollView(8, 10);
      var1.full(this.content);
      UIElement var2 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            super.render(var1);
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            FontRenderer var4 = var3.getFont();
            int var5 = 0xFF000000 | BBSSettings.primaryColor();
            var3.dropShadow(var2.x, var2.y, var2.ex(), var2.ey(), 8, 939524096, 0);
            var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.raisedSurface());
            var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.ex() - 1), (float)(var2.y + 2), 385875967);
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), var5);
            String var6 = SupporterEntry.ALL.size() + " FEATURED";
            int var7 = var4.getWidth(var6) + 10;
            UISupportersOverlayPanel.drawBadge(var3, var6, Colors.lerp(-15920872, var5, 0.22F), var5, var2.ex() - var7 - 8, var2.y + 8);
            int var8 = Math.max(40, var2.w - 24);
            var3.textShadow("§lBBS MS §r2.7.1", (float)(var2.x + 12), (float)(var2.y + 8), -1);
            var3.text(
               var4.limitToWidth("Created by AtroChaos  ·  BBS Engine by McHorse & Wemppy", Math.max(40, var8 - var7 - 8)),
               (float)(var2.x + 12),
               (float)(var2.y + 12 + var4.getHeight()),
               -4932405,
               false
            );
            String var9 = "Click any creator or supporter card below to open their YouTube channel";
            var3.text(var4.limitToWidth(var9, var8), (float)(var2.x + 12), (float)(var2.y + 24 + var4.getHeight() * 2), -7629401, false);
         }
      };
      var2.h(54);
      var1.add(var2);

      for (SupporterEntry var4 : SupporterEntry.ALL) {
         var1.add(new UISupportersOverlayPanel.SupporterCard(var4));
      }

      UIElement var5 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            super.render(var1);
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.deepSurface());
            var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.ex() - 1), (float)(var2.y + 2), 285212671);
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            FontRenderer var4 = var3.getFont();
            String var5 = "Credits: AtroChaos (BBS MS Creator & Emotecraft Runtime)  ·  McHorse & Wemppy (BBS)";
            var3.text(
               var4.limitToWidth(var5, Math.max(40, var2.w - 16)),
               (float)(var2.x + 8),
               (float)var2.y + (float)(var2.h - var4.getHeight()) / 2.0F,
               -6379592,
               false
            );
         }
      };
      var5.h(26);
      var1.add(var5);
      this.content.add(var1);
   }

   public static void open(UIContext var0) {
      if (var0 != null) {
         UIOverlay.addOverlay(var0, new UISupportersOverlayPanel(), 0.72F, 0.84F);
      }
   }

   public static void drawCoverTexture(Batcher2D var0, Texture var1, int var2, float var3, float var4, float var5, float var6) {
      if (var1 != null && var1.width > 0 && var1.height > 0 && !(var5 <= 0.0F) && !(var6 <= 0.0F)) {
         float var7 = (float)var1.width;
         float var8 = (float)var1.height;
         float var9 = var7 / var8;
         float var10 = var5 / var6;
         float var11;
         float var12;
         float var13;
         float var14;
         if (var10 > var9) {
            float var15 = var7 / var10;
            var11 = 0.0F;
            var12 = var7;
            var13 = (var8 - var15) * 0.5F;
            var14 = var13 + var15;
         } else {
            float var16 = var8 * var10;
            var11 = (var7 - var16) * 0.5F;
            var12 = var11 + var16;
            var13 = 0.0F;
            var14 = var8;
         }

         var0.texturedBox(var1, var2, var3, var4, var5, var6, var11, var13, var12, var14, var1.width, var1.height);
      }
   }

   public static Texture getTexture(Link var0) {
      return var0 == null ? null : BBSModClient.getTextures().getTexture(var0);
   }

   public static void drawBadge(Batcher2D var0, String var1, int var2, int var3, int var4, int var5) {
      FontRenderer var6 = var0.getFont();
      byte var7 = 5;
      int var8 = var6.getWidth(var1) + var7 * 2;
      int var9 = var6.getHeight() + 4;
      var0.box((float)var4, (float)var5, (float)(var4 + var8), (float)(var5 + var9), var2);
      var0.outline((float)var4, (float)var5, (float)(var4 + var8), (float)(var5 + var9), Colors.setA(var3, 0.45F));
      var0.text(var1, (float)(var4 + var7), (float)(var5 + 2), var3, false);
   }

   private static class SupporterCard extends UIClickable<SupporterEntry> {
      private final SupporterEntry entry;

      public SupporterCard(SupporterEntry var1) {
         super(var0 -> UIUtils.openWebLink(var0.url));
         this.entry = var1;
         this.h(96);
         this.tooltip(IKey.constant("Open " + var1.name + " on YouTube"), Direction.TOP);
      }

      protected SupporterEntry get() {
         return this.entry;
      }

      @Override
      protected void renderSkin(UIContext var1) {
         Area var2 = this.area;
         Batcher2D var3 = var1.batcher;
         FontRenderer var4 = var3.getFont();
         int var5 = 0xFF000000 | this.entry.accentColor;
         int var6 = this.hover ? var5 : BBSSettings.dividerColor();
         int var7 = this.hover ? BBSSettings.raisedSurface() : BBSSettings.deepSurface();
         var3.dropShadow(var2.x, var2.y, var2.ex(), var2.ey(), 8, this.hover ? Colors.setA(var5, 0.22F) : 805306368, 0);
         var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var7);
         byte var8 = 58;
         Texture var9 = UISupportersOverlayPanel.getTexture(this.entry.banner);
         if (var9 != null) {
            UISupportersOverlayPanel.drawCoverTexture(var3, var9, -1, (float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.w - 2), (float)var8);
            var3.gradientVBox(
               (float)(var2.x + 1), (float)(var2.y + 16), (float)(var2.ex() - 1), (float)(var2.y + 1 + var8), 302517008, this.hover ? -938865388 : -586543852
            );
         } else {
            var3.gradientVBox(
               (float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.ex() - 1), (float)(var2.y + 1 + var8), Colors.setA(var5, 0.35F), -586543852
            );
         }

         var3.box(
            (float)(var2.x + 1), (float)(var2.y + var8), (float)(var2.ex() - 1), (float)(var2.y + var8 + 1), Colors.setA(var5, this.hover ? 0.55F : 0.22F)
         );
         var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.x + 4), (float)(var2.ey() - 1), var5);
         int var10 = var4.getWidth(this.entry.badge) + 10;
         UISupportersOverlayPanel.drawBadge(var3, this.entry.badge, Colors.lerp(-15920872, var5, 0.24F), var5, var2.ex() - var10 - 6, var2.y + 6);
         int var11 = var2.y + var8 + 1;
         byte var12 = 28;
         int var13 = var2.x + 10;
         int var14 = var2.y + var8 - 12;
         var3.box((float)(var13 - 1), (float)(var14 - 1), (float)(var13 + var12 + 1), (float)(var14 + var12 + 1), -16118510);
         Texture var15 = UISupportersOverlayPanel.getTexture(this.entry.logo);
         if (var15 != null) {
            var3.fullTexturedBox(var15, -1, (float)var13, (float)var14, (float)var12, (float)var12);
         }

         var3.outline((float)(var13 - 1), (float)(var14 - 1), (float)(var13 + var12 + 1), (float)(var14 + var12 + 1), var5);
         int var16 = var13 + var12 + 10;
         String var17 = "YouTube";
         byte var18 = 6;
         int var19 = var4.getWidth(var17) + 18;
         int var20 = var19 + var18 * 2;
         int var21 = Math.max(40, var2.ex() - var16 - var20 - 14);
         var3.textShadow(var4.limitToWidth(this.entry.name, var21), (float)var16, (float)(var11 + 6), -1);
         var3.text(var4.limitToWidth(this.entry.role + "  ·  " + this.entry.url, var21), (float)var16, (float)(var11 + 8 + var4.getHeight()), -6379592, false);
         int var22 = var2.ex() - var20 - 8;
         int var23 = var11 + 8;
         byte var24 = 20;
         int var25 = this.hover ? -13954023 : Colors.lerp(var7, -16118508, 0.35F);
         int var26 = this.hover ? -45747 : BBSSettings.dividerColor();
         var3.box((float)var22, (float)var23, (float)(var22 + var20), (float)(var23 + var24), var25);
         var3.outline((float)var22, (float)var23, (float)(var22 + var20), (float)(var23 + var24), var26);
         var3.icon(Icons.YOUTUBE, this.hover ? -42406 : -4932405, (float)(var22 + var18), (float)(var23 + 2));
         var3.text(var17, (float)(var22 + var18 + 18), (float)var23 + (float)(var24 - var4.getHeight()) / 2.0F, this.hover ? -1 : -3813927, false);
         var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var6);
      }
   }
}
