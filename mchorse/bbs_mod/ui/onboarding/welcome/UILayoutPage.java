package mchorse.bbs_mod.ui.onboarding.welcome;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.ui.EditorLayoutNode;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UILayoutPage extends UIWelcomePage {
   private static final int CARD_H = 64;
   private static final int CARD_GAP = 6;
   private static final int DESCRIPTION_H = 12;
   private static final int NAME_H = 14;
   private static final int SEAM = 1;
   private static final int ICON_ROOM = 18;
   private final List<UILayoutPage.UILayoutCard> cards = new ArrayList<>();
   private String selected;

   public UILayoutPage() {
      super(UIKeys.ONBOARDING_LAYOUT_TITLE, UIKeys.ONBOARDING_LAYOUT_SLOGAN);
      UIElement row = new UIElement();
      UIElement description = new UIElement();
      row.row(6).height(64);

      for (LayoutPresets.Preset preset : LayoutPresets.ALL) {
         UILayoutPage.UILayoutCard card = new UILayoutPage.UILayoutCard(preset, c -> this.apply(c.preset));
         this.cards.add(card);
         row.add(card);
      }

      description.h(12);
      description.add(new UIRenderable(context -> this.renderDescription(context, description.area)));
      this.body.column(8).vertical().stretch();
      this.body.add(row, description);
   }

   private void apply(LayoutPresets.Preset preset) {
      UIContext context = this.getContext();
      MapType data = preset.getData();
      if (data != null && context != null && context.menu instanceof UIDashboard dashboard) {
         UIFilmPanel film = dashboard.getPanel(UIFilmPanel.class);
         if (film != null) {
            film.applyLayoutPreset(data);
            this.selected = preset.id;
         }
      }
   }

   private void renderDescription(UIContext context, Area area) {
      LayoutPresets.Preset shown = null;

      for (UILayoutPage.UILayoutCard card : this.cards) {
         if (card.isHovered()) {
            shown = card.preset;
            break;
         }

         if (card.preset.id.equals(this.selected)) {
            shown = card.preset;
         }
      }

      if (shown != null) {
         FontRenderer font = context.batcher.getFont();
         String text = font.limitToWidth(shown.description.get(), area.w);
         context.batcher.text(text, (float)(area.mx() - font.getWidth(text) / 2), (float)(area.my() - font.getHeight() / 2), DIMMED, false);
      }
   }

   @Environment(EnvType.CLIENT)
   private class UILayoutCard extends UIClickable<UILayoutPage.UILayoutCard> {
      public final LayoutPresets.Preset preset;

      public UILayoutCard(LayoutPresets.Preset preset, Consumer<UILayoutPage.UILayoutCard> callback) {
         super(callback);
         this.preset = preset;
      }

      public boolean isHovered() {
         return this.hover;
      }

      protected UILayoutPage.UILayoutCard get() {
         return this;
      }

      @Override
      protected void renderSkin(UIContext context) {
         FontRenderer font = context.batcher.getFont();
         Area area = this.area;
         int primary = BBSSettings.primaryColor.get() & 16777215;
         int schematicH = area.h - 14;
         boolean current = this.preset.id.equals(UILayoutPage.this.selected);
         context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + schematicH), BBSSettings.deepSurface());
         EditorLayoutNode tree = this.preset.getTree();
         if (tree != null) {
            this.renderNode(context, tree, area.x + 1, area.y + 1, area.w - 2, schematicH - 2, primary);
         }

         if (current) {
            context.batcher.outline((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + schematicH), 0xFF000000 | primary, 2);
         } else if (this.hover) {
            context.batcher.outline((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + schematicH), Colors.setA(-1, 0.5F), 1);
         }

         String name = font.limitToWidth(this.preset.name.get(), area.w);
         context.batcher
            .text(
               name, (float)(area.mx() - font.getWidth(name) / 2), (float)(area.y + schematicH + 4), !this.hover && !current ? UIWelcomePage.DIMMED : -1, false
            );
      }

      private void renderNode(UIContext context, EditorLayoutNode node, int x, int y, int w, int h, int primary) {
         if (w > 0 && h > 0) {
            if (node instanceof EditorLayoutNode.SplitterNode splitter) {
               if (splitter.isHorizontal()) {
                  int h1 = Math.round((float)h * splitter.getRatio());
                  this.renderNode(context, splitter.getFirst(), x, y, w, h1 - 1, primary);
                  this.renderNode(context, splitter.getSecond(), x, y + h1 + 1, w, h - h1 - 1, primary);
               } else {
                  int w1 = Math.round((float)w * splitter.getRatio());
                  this.renderNode(context, splitter.getFirst(), x, y, w1 - 1, h, primary);
                  this.renderNode(context, splitter.getSecond(), x + w1 + 1, y, w - w1 - 1, h, primary);
               }
            } else {
               String id = node instanceof EditorLayoutNode.PanelNode panel
                  ? panel.getPanelId()
                  : (node instanceof EditorLayoutNode.StackNode stack ? stack.getActivePanelId() : null);
               int fill = "preview".equals(id) ? -2013265920 | primary : Colors.setA(-1, "main".equals(id) ? 0.22F : 0.12F);
               context.batcher.box((float)x, (float)y, (float)(x + w), (float)(y + h), fill);
               Icon icon = this.iconOf(id);
               if (icon != null && w >= 18 && h >= 18) {
                  context.batcher.icon(icon, Colors.setA(-1, 0.8F), (float)x + (float)w / 2.0F, (float)y + (float)h / 2.0F, 0.5F, 0.5F);
               }
            }
         }
      }

      private Icon iconOf(String id) {
         if (id == null) {
            return null;
         } else {
            return switch (id) {
               case "preview" -> Icons.VIDEO_CAMERA;
               case "main" -> Icons.FILM;
               case "editArea" -> Icons.EDITOR;
               case "replaysList" -> Icons.LIST;
               case "replayProps" -> Icons.PROPERTIES;
               default -> null;
            };
         }
      }
   }
}
