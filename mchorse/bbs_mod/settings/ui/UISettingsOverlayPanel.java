package mchorse.bbs_mod.settings.ui;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.Settings;
import mchorse.bbs_mod.settings.value.ValueKeyCombo;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISettingsOverlayPanel extends UIOverlayPanel {
   private static final int SIDE_WIDTH = 130;
   public UITextbox search;
   public UIScrollView sections;
   public UIScrollView options;
   private Settings settings;
   private ValueGroup category;
   private UIIcon currentModule;
   private String filter = "";
   private final Map<String, UIIcon> moduleButtons = new HashMap<>();

   public UISettingsOverlayPanel() {
      super(UIKeys.CONFIG_TITLE);
      this.search = new UITextbox(100, str -> {
         this.filter = str.toLowerCase().trim();
         this.refresh();
      });
      this.search.placeholder(UIKeys.GENERAL_SEARCH);
      this.search.relative(this.content).x(6).y(8).w(118).h(20);
      this.sections = new UIScrollView(ScrollDirection.VERTICAL);
      this.sections.relative(this.content).x(4).y(34).w(122).h(1.0F, -38);
      this.sections.column(2).vertical().stretch().scroll().padding(2).height(16);
      this.options = new UIScrollView(ScrollDirection.VERTICAL);
      this.options.scroll.scrollSpeed = 51;
      this.options.relative(this.content).x(130).y(0).w(1.0F, -130).h(1.0F);
      this.options.column().scroll().vertical().stretch().padding(8).height(20);
      UIIcon defaultButton = null;
      String defaultMod = null;

      for (Settings settings : BBSMod.getSettings().modules.values()) {
         UIIcon icon = new UIIcon(settings.icon, b -> this.selectConfig(settings.getId(), b));
         icon.tooltip(L10n.lang(UIValueFactory.getTitleKey(settings)), Direction.LEFT);
         icon.highlight(() -> this.currentModule == icon, Direction.LEFT);
         this.icons.add(icon);
         this.moduleButtons.put(settings.getId(), icon);
         if (defaultButton == null || settings.getId().equals("bbs")) {
            defaultButton = icon;
            defaultMod = settings.getId();
         }
      }

      this.content.add(this.search, this.sections, this.options);
      this.selectConfig(defaultMod, defaultButton);
      this.markContainer();
   }

   public boolean isCurrent(ValueGroup category) {
      return this.filter.isEmpty() && this.category == category;
   }

   public void selectConfig(String mod, UIIcon button) {
      this.settings = BBSMod.getSettings().modules.get(mod);
      this.currentModule = button;
      this.filter = "";
      this.search.setText("");
      this.buildSections();
   }

   public void showCategory(String mod, String categoryId) {
      this.selectConfig(mod, this.moduleButtons.get(mod));
      if (this.settings != null) {
         ValueGroup group = this.settings.categories.get(categoryId);
         if (group != null) {
            this.selectCategory(group);
         }
      }
   }

   public void selectCategory(ValueGroup category) {
      this.category = category;
      if (!this.filter.isEmpty()) {
         this.filter = "";
         this.search.setText("");
      }

      this.refresh();
   }

   private void buildSections() {
      this.sections.removeAll();
      this.category = null;

      for (ValueGroup category : this.settings.categories.values()) {
         if (category.isVisible()) {
            if (this.category == null) {
               this.category = category;
            }

            this.sections.add(new UISettingsOverlayPanel.UISectionButton(this, category));
         }
      }

      this.sections.resize();
      this.refresh();
   }

   public void refresh() {
      if (this.settings != null) {
         this.options.removeAll();
         if (this.filter.isEmpty()) {
            if (this.category != null) {
               this.options.add(new UISettingsOverlayPanel.UISectionHeader(this, this.category));
               this.appendValues(this.category, false);
            }
         } else {
            boolean first = true;

            for (ValueGroup category : this.settings.categories.values()) {
               if (category.isVisible() && this.hasMatch(category)) {
                  UISettingsOverlayPanel.UISectionHeader header = new UISettingsOverlayPanel.UISectionHeader(this, category);
                  if (!first) {
                     header.marginTop(16);
                  }

                  this.options.add(header);
                  this.appendValues(category, true);
                  first = false;
               }
            }
         }

         this.options.resize();
      }
   }

   public void applyVideoPreset(int width, int height) {
      BBSSettings.videoWidth.set(Integer.valueOf(width));
      BBSSettings.videoHeight.set(Integer.valueOf(height));
      BBSSettings.videoFrameRate.set(Integer.valueOf(60));
      this.refresh();
   }

   public void addVideoPresets(ContextMenuManager menu) {
      menu.action(Icons.FILM, UIKeys.VIDEO_SETTINGS_PRESETS_720p, () -> this.applyVideoPreset(1280, 720));
      menu.action(Icons.FILM, UIKeys.VIDEO_SETTINGS_PRESETS_1080P, () -> this.applyVideoPreset(1920, 1080));
      menu.action(Icons.FILM, UIKeys.VIDEO_SETTINGS_PRESETS_SHORTS_1080P, () -> this.applyVideoPreset(1080, 1920));
      menu.action(Icons.FILM, UIKeys.VIDEO_SETTINGS_PRESETS_1440P, () -> this.applyVideoPreset(2560, 1440));
      menu.action(Icons.FILM, UIKeys.VIDEO_SETTINGS_PRESETS_4K, () -> this.applyVideoPreset(3840, 2160));
   }

   private void appendValues(ValueGroup category, boolean filtered) {
      Set<BaseValue> drawn = new HashSet<>();

      for (BaseValue value : category.getAll()) {
         if (!drawn.contains(value)) {
            UISettingsLayout.IValueRow row = UISettingsLayout.getRow(value);
            List<BaseValue> values = row == null ? Collections.singletonList(value) : row.getValues();
            drawn.addAll(values);
            if (this.isVisible(values) && (!filtered || this.matches(values))) {
               for (UIElement element : row == null ? UIValueMap.create(value, this) : row.create(this)) {
                  this.options.add(element);
               }
            }
         }
      }
   }

   private boolean isVisible(List<BaseValue> values) {
      for (BaseValue value : values) {
         if (this.isValueVisible(value)) {
            return true;
         }
      }

      return false;
   }

   private boolean matches(List<BaseValue> values) {
      for (BaseValue value : values) {
         if (this.matches(value)) {
            return true;
         }
      }

      return false;
   }

   private boolean hasMatch(ValueGroup category) {
      for (BaseValue value : category.getAll()) {
         if (this.isValueVisible(value) && this.matches(value)) {
            return true;
         }
      }

      return false;
   }

   private boolean matches(BaseValue value) {
      IKey key = L10n.lang(UIValueFactory.getValueLabelKey(value));
      if (value instanceof ValueKeyCombo combo) {
         key = combo.get().label;
      }

      String label = key.get().toLowerCase();
      return label.contains(this.filter) || value.getId().toLowerCase().contains(this.filter);
   }

   private boolean isValueVisible(BaseValue value) {
      if (!value.isVisible()) {
         return false;
      } else if (value == BBSSettings.editorPreviewCustomWidth || value == BBSSettings.editorPreviewCustomHeight) {
         return BBSSettings.editorPreviewSizeMode.get() == 1;
      } else {
         return value == BBSSettings.editorPreviewResolutionScale ? BBSSettings.editorPreviewSizeMode.get() == 2 : true;
      }
   }

   @Override
   protected void renderBackground(UIContext context) {
      super.renderBackground(context);
      int x = this.content.area.x;
      int y = this.content.area.y;
      int ey = this.content.area.ey();
      context.batcher.box((float)x, (float)y, (float)(x + 130), (float)ey, BBSSettings.chromeSurface());
   }

   @Environment(EnvType.CLIENT)
   public static class UISectionButton extends UIClickable<UISettingsOverlayPanel.UISectionButton> {
      private final UISettingsOverlayPanel panel;
      private final ValueGroup category;
      private final IKey label;

      public UISectionButton(UISettingsOverlayPanel panel, ValueGroup category) {
         super(null);
         this.panel = panel;
         this.category = category;
         this.label = L10n.lang(UIValueFactory.getCategoryTitleKey(category));
         this.callback = b -> panel.selectCategory(category);
         this.tooltip(L10n.lang(UIValueFactory.getCategoryTooltipKey(category)), Direction.RIGHT);
      }

      protected UISettingsOverlayPanel.UISectionButton get() {
         return this;
      }

      @Override
      protected void renderSkin(UIContext context) {
         Icon icon = this.category.icon != null ? this.category.icon : this.panel.settings.icon;
         boolean current = this.panel.isCurrent(this.category);
         RowStyle.row(context.batcher, this.area.x, this.area.y, this.area.w, this.area.h, 0, false, this.hover, current);
         context.batcher.icon(icon, RowStyle.iconColor(this.hover || current), (float)(this.area.x + 5), (float)this.area.my(), 0.0F, 0.5F);
         FontRenderer font = context.batcher.getFont();
         String label = font.limitToWidth(this.label.get(), this.area.w - 28);
         context.batcher.text(label, (float)(this.area.x + 23), (float)this.area.my(font.getHeight()), RowStyle.textColor(this.hover || current), true);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class UISectionHeader extends UIElement {
      private static final Area HEADER = new Area();
      private final ValueGroup category;
      private final IKey label;

      public UISectionHeader(UISettingsOverlayPanel panel, ValueGroup category) {
         this.category = category;
         this.label = L10n.lang(UIValueFactory.getCategoryTitleKey(category));
         this.h(18);
         if (category.getId().equals("video")) {
            UIIcon presets = new UIIcon(Icons.FILM, b -> b.getContext().replaceContextMenu(panel::addVideoPresets));
            presets.tooltip(UIKeys.GENERAL_PRESETS);
            presets.wh(16, 16);
            presets.relative(this).x(1.0F, -4).y(0.5F, -1).anchor(1.0F, 0.5F);
            this.add(presets);
         }
      }

      @Override
      public void render(UIContext context) {
         HEADER.set(this.area.x, this.area.y - 1, this.area.w, this.area.h);
         UISection.renderHeader(context, HEADER, this.label, this.category.icon, null, -1);
         context.batcher.box((float)this.area.x, (float)(this.area.ey() - 1), (float)this.area.ex(), (float)this.area.ey(), BBSSettings.dividerColor());
         super.render(context);
      }
   }
}
