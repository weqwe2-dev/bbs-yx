package mchorse.bbs_mod.mixin.client.emotecraft;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.ui.UICoOpOverlayPanel;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.dashboard.panels.landing.ILandingHost;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingRow;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingScreen;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.supporters.SupporterEntry;
import mchorse.bbs_mod.ui.supporters.UISupportersOverlayPanel;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UILandingScreen.class},
   remap = false
)
public abstract class MixinUILandingScreen {
   @Shadow
   @Final
   private UIElement card;
   @Shadow
   @Final
   private UIElement banner;
   @Shadow
   @Final
   private UIElement menu;
   @Shadow
   @Final
   private String bannerVersion;
   @Unique
   private long bbsMsSpotlightStarted;
   @Unique
   private UIElement bbsMsAsidePanel;

   @Inject(
      method = {"<init>(Lmchorse/bbs_mod/ui/dashboard/panels/landing/ILandingHost;)V"},
      at = {@At("TAIL")},
      require = 0
   )
   private void onInitTail(ILandingHost var1, CallbackInfo var2) {
      this.bbsMsSpotlightStarted = System.currentTimeMillis();
      final UIElement var3 = (UIElement)this;
      if (this.menu != null) {
         List var4 = this.menu.getChildren();

         while (var4.size() > 4) {
            this.menu.remove((IUIElement)var4.get(var4.size() - 1));
         }

         this.menu
            .add(
               new UILandingRow(Icons.USER, IKey.constant("Co-Op Studio"), var1x -> UICoOpOverlayPanel.open(var3.getContext()))
                  .accent()
                  .tooltip(IKey.constant("Multiplayer Filmmaking, Crew & Friends"), Direction.RIGHT),
               new UILandingRow(Icons.HEART, IKey.constant("Supporters"), var1x -> UISupportersOverlayPanel.open(var3.getContext()))
                  .accent()
                  .tooltip(IKey.constant("View BBS MS creators & supporters"), Direction.RIGHT),
               new UILandingRow(Icons.YOUTUBE, IKey.constant("AtroChaos"), var0 -> UIUtils.openWebLink("https://www.youtube.com/@AtroChaosMC"))
                  .tooltip(IKey.constant("Open AtroChaos on YouTube"), Direction.RIGHT)
            );
      }

      if (this.banner != null) {
         UIClickable var9 = new UIClickable<Void>(var1x -> {
            SupporterEntry var2x = SupporterEntry.getRotatingSpotlight(this.bbsMsSpotlightStarted);
            UIUtils.openWebLink(var2x.url);
         }) {
            protected Void get() {
               return null;
            }

            @Override
            protected void renderSkin(UIContext var1) {
               SupporterEntry var2 = SupporterEntry.getRotatingSpotlight(MixinUILandingScreen.this.bbsMsSpotlightStarted);
               Area var3 = this.area;
               Batcher2D var4 = var1.batcher;
               FontRenderer var5 = var4.getFont();
               int var6 = 0xFF000000 | var2.accentColor;
               var4.dropShadow(var3.x, var3.y, var3.ex(), var3.ey(), 8, 1677721600, 0);
               Texture var7 = UISupportersOverlayPanel.getTexture(var2.banner);
               if (var7 != null) {
                  UISupportersOverlayPanel.drawCoverTexture(var4, var7, -1, (float)var3.x, (float)var3.y, (float)var3.w, (float)var3.h);
                  var4.gradientHBox(
                     (float)var3.x,
                     (float)var3.y,
                     (float)var3.ex(),
                     (float)var3.ey(),
                     this.hover ? -603255276 : -368374252,
                     this.hover ? 1745554964 : -1911878124
                  );
               } else {
                  var4.box((float)var3.x, (float)var3.y, (float)var3.ex(), (float)var3.ey(), -670034916);
               }

               var4.box((float)var3.x, (float)(var3.y + 3), (float)(var3.x + 2), (float)(var3.ey() - 4), var6);
               var4.outline((float)var3.x, (float)var3.y, (float)var3.ex(), (float)var3.ey(), this.hover ? var6 : 1224736767);
               int var8 = SupporterEntry.ALL.size();
               byte var9 = 5;
               byte var10 = 2;
               int var11 = var8 * var9 + (var8 - 1) * var10;
               int var12 = var3.ex() - var11 - 6;

               for (int var13 = 0; var13 < var8; var13++) {
                  boolean var14 = SupporterEntry.ALL.get(var13) == var2;
                  int var15 = var12 + var13 * (var9 + var10);
                  var4.box((float)var15, (float)(var3.y + 6), (float)(var15 + var9), (float)(var3.y + 8), var14 ? var6 : 1224736767);
               }

               long var24 = Math.max(0L, System.currentTimeMillis() - MixinUILandingScreen.this.bbsMsSpotlightStarted);
               float var25 = (float)(var24 % 4500L) / 4500.0F;
               int var16 = Math.max(0, Math.round((float)(var3.w - 2) * (1.0F - var25)));
               var4.box((float)(var3.x + 1), (float)(var3.ey() - 2), (float)(var3.ex() - 1), (float)(var3.ey() - 1), 620756991);
               var4.box((float)(var3.x + 1), (float)(var3.ey() - 2), (float)(var3.x + 1 + var16), (float)(var3.ey() - 1), Colors.setA(var6, 0.85F));
               byte var17 = 26;
               int var18 = var3.x + 8;
               int var19 = var3.y + 8;
               Texture var20 = UISupportersOverlayPanel.getTexture(var2.logo);
               if (var20 != null) {
                  var4.fullTexturedBox(var20, -1, (float)var18, (float)var19, (float)var17, (float)var17);
               }

               var4.outline((float)var18, (float)var19, (float)(var18 + var17), (float)(var19 + var17), var6);
               int var21 = var18 + var17 + 8;
               int var22 = Math.max(24, var12 - var21 - 4);
               int var23 = Math.max(30, var3.ex() - var21 - 8);
               var4.text(var5.limitToWidth(var2.badge, var22), (float)var21, (float)(var3.y + 7), var6, false);
               var4.textShadow(var5.limitToWidth(var2.name, var23), (float)var21, (float)(var3.y + 10 + var5.getHeight()), -1);
            }
         };
         var9.relative(this.banner).x(1.0F, -188).y(10).wh(178, 42);
         var9.tooltip(IKey.constant("Click to open featured channel"), Direction.LEFT);
         this.banner.add(var9);
      }

      if (this.card != null) {
         UIElement var10 = new UIElement() {
            @Override
            public void resize() {
               int var1 = var3.area.ex() - MixinUILandingScreen.this.card.area.ex();
               this.setVisible(var1 >= 216);
               if (var1 >= 216) {
                  this.w(Math.min(238, var1 - 20));
               }

               super.resize();
            }

            @Override
            public void render(UIContext var1) {
               int var2 = var3.area.ex() - MixinUILandingScreen.this.card.area.ex();
               if (var2 >= 216 && this.isVisible()) {
                  Area var3x = this.area;
                  Batcher2D var4 = var1.batcher;
                  FontRenderer var5 = var4.getFont();
                  int var6 = 0xFF000000 | BBSSettings.primaryColor();
                  var4.dropShadow(var3x.x, var3x.y, var3x.ex(), var3x.ey(), 14, 1879048192, 0);
                  var4.box((float)var3x.x, (float)var3x.y, (float)var3x.ex(), (float)var3x.ey(), BBSSettings.baseSurface());
                  var4.box((float)(var3x.x + 1), (float)(var3x.y + 1), (float)(var3x.ex() - 1), (float)(var3x.y + 2), 352321535);
                  var4.outline((float)var3x.x, (float)var3x.y, (float)var3x.ex(), (float)var3x.ey(), BBSSettings.dividerColor());
                  var4.box((float)(var3x.x + 10), (float)(var3x.y + 8), (float)(var3x.x + 12), (float)(var3x.y + 18), var6);
                  var4.textShadow("BBS MS Supporters", (float)(var3x.x + 16), (float)(var3x.y + 9), -1);
                  String var7 = String.valueOf(SupporterEntry.ALL.size());
                  int var8 = var5.getWidth(var7) + 8;
                  int var9 = var3x.ex() - var8 - 10;
                  var4.box((float)var9, (float)(var3x.y + 7), (float)(var9 + var8), (float)(var3x.y + 19), Colors.lerp(-15920872, var6, 0.2F));
                  var4.outline((float)var9, (float)(var3x.y + 7), (float)(var9 + var8), (float)(var3x.y + 19), Colors.setA(var6, 0.45F));
                  var4.text(var7, (float)(var9 + 4), (float)(var3x.y + 9), var6, false);
                  var4.box((float)(var3x.x + 10), (float)(var3x.y + 22), (float)(var3x.ex() - 10), (float)(var3x.y + 23), BBSSettings.dividerColor());
                  super.render(var1);
               }
            }
         };
         var10.relative(this.card).x(1.0F, 12).y(0).wh(224, 360);
         UIScrollView var5 = UI.scrollView(6);
         var5.relative(var10).xy(10, 28).w(1.0F, -20).h(1.0F, -58);

         for (final SupporterEntry var7 : SupporterEntry.ALL) {
            UIClickable var8 = new UIClickable<SupporterEntry>(var0 -> UIUtils.openWebLink(var0.url)) {
               protected SupporterEntry get() {
                  return var7;
               }

               @Override
               protected void renderSkin(UIContext var1) {
                  Area var2 = this.area;
                  Batcher2D var3 = var1.batcher;
                  FontRenderer var4 = var3.getFont();
                  int var5 = 0xFF000000 | var7.accentColor;
                  var3.box(
                     (float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), this.hover ? BBSSettings.raisedSurface() : BBSSettings.deepSurface()
                  );
                  Texture var6 = UISupportersOverlayPanel.getTexture(var7.banner);
                  if (var6 != null) {
                     UISupportersOverlayPanel.drawCoverTexture(var3, var6, -1, (float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.w - 2), 34.0F);
                     var3.gradientVBox(
                        (float)(var2.x + 1),
                        (float)(var2.y + 8),
                        (float)(var2.ex() - 1),
                        (float)(var2.y + 35),
                        268962576,
                        this.hover ? -1005974252 : -703984364
                     );
                  } else {
                     var3.gradientVBox(
                        (float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.ex() - 1), (float)(var2.y + 35), Colors.setA(var5, 0.3F), -703984364
                     );
                  }

                  var3.box(
                     (float)(var2.x + 1), (float)(var2.y + 35), (float)(var2.ex() - 1), (float)(var2.y + 36), Colors.setA(var5, this.hover ? 0.55F : 0.22F)
                  );
                  var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.x + 3), (float)(var2.ey() - 1), var5);
                  var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), this.hover ? var5 : BBSSettings.dividerColor());
                  String var7x = var7.creator ? "CREATOR" : "SUPPORTER";
                  int var8 = var4.getWidth(var7x) + 8;
                  int var9 = var2.ex() - var8 - 5;
                  var3.box((float)var9, (float)(var2.y + 5), (float)(var9 + var8), (float)(var2.y + 7 + var4.getHeight()), Colors.lerp(-15920872, var5, 0.26F));
                  var3.outline((float)var9, (float)(var2.y + 5), (float)(var9 + var8), (float)(var2.y + 7 + var4.getHeight()), Colors.setA(var5, 0.5F));
                  var3.text(var7x, (float)(var9 + 4), (float)(var2.y + 6), var5, false);
                  byte var10 = 22;
                  int var11 = var2.x + 8;
                  int var12 = var2.y + 39;
                  Texture var13 = UISupportersOverlayPanel.getTexture(var7.logo);
                  if (var13 != null) {
                     var3.fullTexturedBox(var13, -1, (float)var11, (float)var12, (float)var10, (float)var10);
                  }

                  var3.outline((float)var11, (float)var12, (float)(var11 + var10), (float)(var12 + var10), var5);
                  int var14 = var11 + var10 + 7;
                  int var15 = Math.max(30, var2.ex() - var14 - 24);
                  var3.textShadow(var4.limitToWidth(var7.name, var15), (float)var14, (float)(var2.y + 39), -1);
                  var3.text(var4.limitToWidth(var7.role, var15), (float)var14, (float)(var2.y + 41 + var4.getHeight()), var5, false);
                  var3.icon(Icons.YOUTUBE, this.hover ? -42406 : 2025110731, (float)(var2.ex() - 21), (float)(var2.y + 43));
               }
            };
            var8.h(68).tooltip(IKey.constant("Open " + var7.name + " on YouTube"), Direction.LEFT);
            var5.add(var8);
         }

         UILandingRow var11 = new UILandingRow(
               Icons.HEART, IKey.constant("All Supporters & Credits"), var1x -> UISupportersOverlayPanel.open(var3.getContext())
            )
            .accent();
         var11.relative(var10).x(10).y(1.0F, -24).w(1.0F, -20);
         var10.add(var5, var11);
         this.bbsMsAsidePanel = var10;
         var3.add(var10);
      }
   }

   @Inject(
      method = {"renderBannerCaption(Lmchorse/bbs_mod/ui/framework/UIContext;Lmchorse/bbs_mod/ui/utils/Area;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void onRenderBannerCaption(UIContext var1, Area var2, CallbackInfo var3) {
      FontRenderer var4 = var1.batcher.getFont();
      String var5 = "§lBBS MS";
      String var6 = "by ";
      String var7 = "AtroChaos";
      int var8 = var4.getWidth(var5);
      int var9 = this.bannerVersion.isEmpty() ? 0 : var4.getWidth(this.bannerVersion) + 16;
      int var10 = var2.x + 10;
      int var11 = var4.getHeight() + 14;
      int var12 = var2.ey() - 10 - var11;
      int var13 = var8 + var9 + 18;
      int var14 = var12 + 7;
      int var15 = -854536;
      int var16 = -4932145;
      int var17 = 0xFF000000 | BBSSettings.primaryColor();
      var1.batcher.gradientVBox((float)var2.x, (float)(var12 - 26), (float)var2.ex(), (float)var2.ey(), 461072, -1475933936);
      var1.batcher.box((float)var10, (float)var12, (float)(var10 + var13), (float)(var12 + var11), -938470371);
      var1.batcher.outline((float)var10, (float)var12, (float)(var10 + var13), (float)(var12 + var11), 687011320);
      var1.batcher.box((float)var10, (float)(var12 + 4), (float)(var10 + 2), (float)(var12 + var11 - 4), var17);
      var1.batcher.text(var5, (float)(var10 + 9), (float)var14, var15, false);
      if (!this.bannerVersion.isEmpty()) {
         int var18 = var10 + 9 + var8 + 7;
         var1.batcher.box((float)var18, (float)var14, (float)(var18 + 1), (float)(var14 + var4.getHeight()), 1085586895);
         var1.batcher.text(this.bannerVersion, (float)(var18 + 8), (float)var14, var16, false);
      }

      int var26 = var4.getWidth(var6);
      int var19 = var4.getWidth(var7);
      byte var20 = 8;
      int var21 = var26 + var19 + var20 * 2;
      int var22 = var2.ex() - 10 - var21;
      int var23 = var10 + var13 + 6;
      if (var22 >= var23) {
         var1.batcher.box((float)var22, (float)var12, (float)(var22 + var21), (float)(var12 + var11), -1206905827);
         var1.batcher.outline((float)var22, (float)var12, (float)(var22 + var21), (float)(var12 + var11), 619902456);
         var1.batcher.text(var6, (float)(var22 + var20), (float)var14, var16, false);
         var1.batcher.text(var7, (float)(var22 + var20 + var26), (float)var14, var15, false);
      } else {
         int var24 = var19 + var20 * 2;
         int var25 = var2.ex() - 10 - var24;
         if (var25 >= var23) {
            var1.batcher.box((float)var25, (float)var12, (float)(var25 + var24), (float)(var12 + var11), -1206905827);
            var1.batcher.outline((float)var25, (float)var12, (float)(var25 + var24), (float)(var12 + var11), 619902456);
            var1.batcher.text(var7, (float)(var25 + var20), (float)var14, var15, false);
         }
      }

      var3.cancel();
   }
}
