package mchorse.bbs_mod.ui.dashboard.panels.landing;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValueRecentData;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public class UILandingScreen extends UIElement {
   private static final int CARD_W = 440;
   private static final int CARD_H = 360;
   private static final int BANNER_H = 180;
   private static final int BANNER_MARGIN = 12;
   private static final int PADDING = 10;
   private static final int HEADER_H = 16;
   private static final int HEADER_MARGIN = 6;
   private static final int MENU_W = 150;
   private static final int GUTTER = 20;
   private static final int GROUP_GAP = 10;
   private static final int RECENT_X = 180;
   private static final int CONTENT_Y = 192;
   private static final int LIST_Y = 214;
   private static final int DIMMED = Colors.setA(-1, 0.7F);
   private static final int MUTED = Colors.setA(-1, 0.5F);
   private static final Link[] BANNERS = new Link[]{
      Link.assets("textures/banners/bg1.png"), Link.assets("textures/banners/bg2.png"), Link.assets("textures/banners/bg3.png")
   };
   private static final double BANNER_HOLD_SECONDS = 6.0;
   private static final double BANNER_FADE_SECONDS = 2.0;
   private static long bannerStarted;
   public static final String DISCORD_LINK = "https://discord.gg/66mVb7Ezjj";
   public static final String TUTORIALS_LINK = "https://www.youtube.com/watch?v=yY5uE3PVd5Y&list=PLM5Z4FJ0AVdw";
   public static final String WIKI_LINK = "https://github.com/Wemppy4/bbs-fs/wiki";
   private final ILandingHost host;
   private final LandingBackdrop backdrop = new LandingBackdrop();
   private final UIElement card;
   private final UIElement banner;
   private final UIElement menu;
   private final UILandingRow folder;
   private final UIRecentDataList recent;
   private final String bannerVersion = getReleaseVersion();
   private Set<String> known;

   public UILandingScreen(ILandingHost host) {
      this.host = host;
      this.card = new UIElement();
      this.card.relative(this).xy(0.5F, 0.5F).wh(440, 360).anchor(0.5F);
      this.banner = new UIElement();
      this.banner.relative(this.card).xy(0, 0).w(1.0F).h(180);
      this.banner.add(new UIRenderable(context -> this.renderBanner(context, this.banner.area)));
      this.banner.add(new UIRenderable(context -> this.renderBannerCaption(context, this.banner.area)));
      UILabel title = UI.label(host.getTitle()).color(DIMMED);
      title.labelAnchor(0.0F, 0.5F);
      title.relative(this.card).xy(10, 192).w(150).h(16);
      UILabel recentTitle = UI.label(UIKeys.PANELS_LANDING_RECENT).color(DIMMED);
      recentTitle.labelAnchor(0.0F, 0.5F);
      recentTitle.relative(this.card).xy(180, 192).w(250).h(16);
      IKey createLabel = host.getCreateLabel();
      UILandingRow list = new UILandingRow(Icons.MORE, host.getListLabel(), b -> host.openDataManager());
      UIElement gap = new UIElement();
      UILandingRow discord = new UILandingRow(Icons.DISCORD, IKey.constant("Discord"), b -> UIUtils.openWebLink("https://discord.gg/66mVb7Ezjj"));
      UILandingRow tutorials = new UILandingRow(
         Icons.PLAY, UIKeys.SUPPORTERS_TUTORIALS, b -> UIUtils.openWebLink("https://www.youtube.com/watch?v=yY5uE3PVd5Y&list=PLM5Z4FJ0AVdw")
      );
      UILandingRow wiki = new UILandingRow(Icons.HELP, UIKeys.SUPPORTERS_WIKI, b -> UIUtils.openWebLink("https://github.com/Wemppy4/bbs-fs/wiki"));
      this.folder = new UILandingRow(Icons.FOLDER, UIKeys.PANELS_CONTEXT_OPEN, b -> this.openFolder());
      gap.h(10);
      List<UIElement> rows = new ArrayList<>();
      if (createLabel == null) {
         list.accent();
      } else {
         UILandingRow create = new UILandingRow(Icons.ADD, createLabel, b -> host.addNewData(this.getContext()));
         create.accent();
         rows.add(create);
      }

      rows.add(list);
      rows.add(this.folder);
      rows.add(gap);
      rows.add(discord);
      rows.add(tutorials);
      rows.add(wiki);
      this.menu = UI.column(0, rows.toArray(new UIElement[0]));
      this.menu.relative(this.card).xy(10, 214).w(150).h(1.0F, -224);
      this.recent = new UIRecentDataList(entries -> this.open(entries.get(0)), host::getTabIcon);
      this.recent.relative(this.card).xy(180, 214).w(250).h(1.0F, -224);
      this.recent.context(this::fillRecentMenu);
      this.card.add(new UIRenderable(context -> this.renderCard(context, this.card.area)));
      this.card.add(this.banner, title, recentTitle, this.menu);
      this.card.add(new UIRenderable(this::renderEmptyHint), this.recent);
      this.add(new IUIElement[]{new UIRenderable(this::renderBackdrop), this.card});
      this.refresh();
   }

   public UIElement getCard() {
      return this.card;
   }

   public static String getVersion() {
      String version = getReleaseVersion();
      return "BBS FS" + (version.isEmpty() ? "" : " " + version);
   }

   private static String getReleaseVersion() {
      return FabricLoader.getInstance().getModContainer("bbs").map(mod -> {
         String version = mod.getMetadata().getVersion().getFriendlyString();
         int dash = version.lastIndexOf(45);
         return dash > 0 ? version.substring(0, dash) : version;
      }).orElse("");
   }

   @Override
   public void setVisible(boolean visible) {
      boolean wasVisible = this.isVisible();
      super.setVisible(visible);
      if (visible && !wasVisible) {
         this.refresh();
         this.host.requestNames();
      }
   }

   public void fillNames(Collection<String> names) {
      this.known = new HashSet<>(names);
      this.refresh();
   }

   private void refresh() {
      boolean hasFolder = this.host.getDataFolder() != null;
      if (this.folder.isVisible() != hasFolder) {
         this.folder.setVisible(hasFolder);
         this.menu.resize();
      }

      List<ValueRecentData.Entry> entries = new ArrayList<>();

      for (ValueRecentData.Entry entry : BBSSettings.recentData.get(this.host.getRecentType())) {
         if (this.known == null || this.known.contains(entry.id)) {
            entries.add(entry);
         }
      }

      this.recent.setList(entries);
      this.recent.deselect();
   }

   private void open(ValueRecentData.Entry entry) {
      this.host.pickData(entry.id);
   }

   private void openFolder() {
      File folder = this.host.getDataFolder();
      if (folder != null) {
         UIUtils.openFolder(folder);
      }
   }

   private void fillRecentMenu(ContextMenuManager menu) {
      ValueRecentData.Entry entry = this.recent.getEntryAtCursor(this.getContext());
      if (entry != null) {
         menu.action(this.host.getTabIcon(entry.id), UIKeys.PANELS_LANDING_OPEN, () -> this.open(entry));
         menu.action(Icons.MORE, UIKeys.PANELS_LANDING_SHOW_IN_MANAGER, () -> this.host.showInList(entry.id));
         menu.action(Icons.REMOVE, UIKeys.PANELS_LANDING_FORGET, () -> this.forget(entry));
      }
   }

   private void forget(ValueRecentData.Entry entry) {
      BBSSettings.recentData.forget(this.host.getRecentType(), entry.id);
      this.refresh();
   }

   private void renderBackdrop(UIContext context) {
      this.backdrop.render(context, this.area);
   }

   private void renderCard(UIContext context, Area area) {
      int bg = BBSSettings.raisedSurface();
      int border = BBSSettings.color(BBSSettings.dividerColor(), 570425344);
      context.batcher.dropShadow(area.x, area.y, area.ex(), area.ey(), 14, -2013265920, 0);
      context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), bg);
      context.batcher.outline((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), border);
   }

   private void renderEmptyHint(UIContext context) {
      if (this.recent.getList().isEmpty()) {
         FontRenderer font = context.batcher.getFont();
         Area area = this.recent.area;
         List<String> lines = font.wrap(UIKeys.PANELS_LANDING_RECENT_EMPTY.get(), area.w - 20);
         int lineH = font.getHeight() + 2;
         int y = area.my() - lines.size() * lineH / 2;

         for (String line : lines) {
            context.batcher.text(line, (float)(area.mx() - font.getWidth(line) / 2), (float)y, MUTED, false);
            y += lineH;
         }
      }
   }

   private void renderBannerCaption(UIContext context, Area area) {
      FontRenderer font = context.batcher.getFont();
      String brand = "§lBBS FS";
      String credit = "render by ";
      String artist = "Kizrum";
      int brandWidth = font.getWidth(brand);
      int versionWidth = this.bannerVersion.isEmpty() ? 0 : font.getWidth(this.bannerVersion) + 16;
      int x = area.x + 10;
      int height = font.getHeight() + 14;
      int y = area.ey() - 10 - height;
      int width = brandWidth + versionWidth + 18;
      int textY = y + 7;
      int ink = -854792;
      int secondary = -4932405;
      context.batcher.gradientVBox((float)area.x, (float)(y - 24), (float)area.ex(), (float)area.ey(), 461072, -1610151664);
      context.batcher.box((float)x, (float)y, (float)(x + width), (float)(y + height), -1072688099);
      context.batcher.outline((float)x, (float)y, (float)(x + width), (float)(y + height), 687011064);
      context.batcher.box((float)x, (float)(y + 4), (float)(x + 2), (float)(y + height - 4), 0xFF000000 | BBSSettings.primaryColor.get());
      context.batcher.text(brand, (float)(x + 9), (float)textY, ink, false);
      if (!this.bannerVersion.isEmpty()) {
         int dividerX = x + 9 + brandWidth + 7;
         context.batcher.box((float)dividerX, (float)textY, (float)(dividerX + 1), (float)(textY + font.getHeight()), 1085586635);
         context.batcher.text(this.bannerVersion, (float)(dividerX + 8), (float)textY, secondary, false);
      }

      int creditX = area.ex() - 10 - font.getWidth(credit) - font.getWidth(artist);
      context.batcher.text(credit, (float)creditX, (float)textY, secondary, false);
      context.batcher.text(artist, (float)(creditX + font.getWidth(credit)), (float)textY, ink, false);
   }

   private void renderBanner(UIContext context, Area area) {
      for (Link link : BANNERS) {
         BBSModClient.getTextures().getTexture(link);
      }

      if (bannerStarted == 0L) {
         bannerStarted = System.nanoTime();
      }

      double duration = 8.0;
      double time = (double)(System.nanoTime() - bannerStarted) / 1.0E9;
      double cycle = time % (duration * (double)BANNERS.length);
      int current = (int)(cycle / duration);
      float progress = (float)Math.max(0.0, (cycle % duration - 6.0) / 2.0);
      float alpha = progress * progress * (3.0F - 2.0F * progress);
      this.renderBannerImage(context, area, BANNERS[current], 1.0F);
      if (alpha > 0.0F) {
         this.renderBannerImage(context, area, BANNERS[(current + 1) % BANNERS.length], alpha);
      }
   }

   private void renderBannerImage(UIContext context, Area area, Link bannerLink, float alpha) {
      Texture texture = BBSModClient.getTextures().getTexture(bannerLink);
      if (texture != null) {
         float texW = (float)texture.width;
         float texH = (float)texture.height;
         float areaW = (float)area.w;
         float areaH = (float)area.h;
         float texAspect = texW / texH;
         float areaAspect = areaW / areaH;
         float u1;
         float u2;
         float v1;
         float v2;
         if (areaAspect > texAspect) {
            float cropH = texW / areaAspect;
            u1 = 0.0F;
            u2 = texW;
            v1 = (texH - cropH) * 0.5F;
            v2 = v1 + cropH;
         } else {
            float cropW = texH * areaAspect;
            u1 = (texW - cropW) * 0.5F;
            u2 = u1 + cropW;
            v1 = 0.0F;
            v2 = texH;
         }

         context.batcher
            .texturedBox(
               texture, Colors.setA(-1, alpha), (float)area.x, (float)area.y, (float)area.w, (float)area.h, u1, v1, u2, v2, texture.width, texture.height
            );
      }
   }
}
