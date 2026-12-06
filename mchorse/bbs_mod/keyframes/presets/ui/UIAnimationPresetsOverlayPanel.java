package mchorse.bbs_mod.keyframes.presets.ui;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetManager;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetSummary;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;

public class UIAnimationPresetsOverlayPanel extends UIOverlayPanel {
   private static final Map<UIKeyframes, UIAnimationPresetsOverlayPanel.UIPresetToolbarButton> BUTTONS = new WeakHashMap<>();
   private final UIKeyframes keyframes;
   private final UIElement toolbar;
   private final UITextbox search;
   private final UIIcon saveSelectedBtn;
   private final UIIcon saveAllBtn;
   private final UIIcon openFolderBtn;
   private final UIScrollView list;

   public static void attachToKeyframes(UIKeyframes var0) {
      if (var0 != null) {
         UIAnimationPresetsOverlayPanel.UIPresetToolbarButton var1 = new UIAnimationPresetsOverlayPanel.UIPresetToolbarButton(var1x -> open(var0));
         var1.relative(var0).x(1.0F, -24).y(2).w(20).h(20);
         var0.add(var1);
         BUTTONS.put(var0, var1);
      }
   }

   public static boolean tryClickPresetButton(UIKeyframes var0, UIContext var1) {
      if (var0 != null && var1 != null) {
         UIAnimationPresetsOverlayPanel.UIPresetToolbarButton var2 = BUTTONS.get(var0);
         if (var2 != null && var2.area.isInside(var1) && var1.mouseButton == 0) {
            open(var0);
            UIUtils.playClick();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void open(UIKeyframes var0) {
      if (var0 != null) {
         UIContext var1 = var0.getContext();
         if (var1 != null) {
            UIAnimationPresetsOverlayPanel var2 = new UIAnimationPresetsOverlayPanel(var0);
            UIOverlay.addOverlay(var1, var2, 360, 280);
         }
      }
   }

   public UIAnimationPresetsOverlayPanel(UIKeyframes var1) {
      super(IKey.constant("Animation Presets"));
      this.keyframes = var1;
      this.toolbar = new UIElement();
      this.toolbar.relative(this.content).x(0).y(0).w(1.0F).h(24);
      this.search = new UITextbox(var1x -> this.refreshList());
      this.search.placeholder(IKey.constant("Search presets..."));
      this.saveSelectedBtn = new UIIcon(Icons.SAVED, var1x -> this.promptSave(true));
      this.saveSelectedBtn.tooltip(IKey.constant("Save selected keyframes as preset"), Direction.BOTTOM);
      this.saveAllBtn = new UIIcon(Icons.FILE, var1x -> this.promptSave(false));
      this.saveAllBtn.tooltip(IKey.constant("Save entire timeline animation as preset"), Direction.BOTTOM);
      this.openFolderBtn = new UIIcon(Icons.FOLDER, var0 -> {
         UIUtils.openFolder(AnimationPresetManager.getPresetsDirectory());
         UIUtils.playClick();
      });
      this.openFolderBtn.tooltip(IKey.constant("Open presets folder in file manager"), Direction.BOTTOM);
      this.toolbar.add(this.search, this.saveSelectedBtn, this.saveAllBtn, this.openFolderBtn);
      this.list = new UIScrollView();
      this.list.relative(this.content).x(0).y(28).w(1.0F).h(1.0F, -28);
      this.list.column().vertical().stretch().scroll().padding(4);
      this.content.add(this.toolbar, this.list);
      this.refreshList();
   }

   private void promptSave(boolean var1) {
      UIContext var2 = this.getContext();
      if (var2 != null) {
         IKey var3 = var1 ? IKey.constant("Save Selected Keyframes") : IKey.constant("Save Full Animation");
         IKey var4 = var1 ? IKey.constant("Enter name for selected keyframes preset:") : IKey.constant("Enter name for timeline preset:");
         UIPromptOverlayPanel var5 = new UIPromptOverlayPanel(var3, var4, var2x -> {
            MapType var3x = AnimationPresetManager.serializeFromTimeline(this.keyframes, var1);
            if (var3x.keys().isEmpty()) {
               var3x = AnimationPresetManager.serializeFromTimeline(this.keyframes, false);
            }

            if (!var3x.keys().isEmpty()) {
               AnimationPresetManager.savePreset(var2x, var3x);
               UIUtils.playClick();
               this.refreshList();
            }
         });
         var5.text.filename();
         UIOverlay.addOverlay(var2, var5);
      }
   }

   public void refreshList() {
      this.list.removeAll();
      String var1 = this.search.getText();
      List var2 = AnimationPresetManager.listPresets(var1);
      if (var2.isEmpty()) {
         UIElement var3 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               Batcher2D var3 = var1.batcher;
               var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), 1610612736);
               var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), 822083583);
               String var4 = "§7No presets found. Click §b[Save Full Animation]§7 above!";
               int var5 = var2.x + (var2.w - var3.getFont().getWidth(var4)) / 2;
               var3.text(var4, (float)Math.max(var2.x + 8, var5), (float)(var2.y + 14), -6379592, false);
               super.render(var1);
            }
         };
         var3.h(38);
         this.list.add(var3);
      } else {
         for (AnimationPresetSummary var4 : var2) {
            this.list.add(new UIAnimationPresetCard(var4, this.keyframes, this::refreshList));
         }
      }

      this.resize();
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.toolbar.area;
      int var2 = var1.ex();
      this.openFolderBtn.area.set(var2 - 22, var1.y + 2, 20, 20);
      var2 -= 26;
      this.saveAllBtn.area.set(var2 - 22, var1.y + 2, 20, 20);
      var2 -= 26;
      this.saveSelectedBtn.area.set(var2 - 22, var1.y + 2, 20, 20);
      var2 -= 30;
      this.search.area.set(var1.x + 4, var1.y + 2, Math.max(60, var2 - var1.x - 8), 20);
   }

   public static class UIPresetToolbarButton extends UIIcon {
      public UIPresetToolbarButton(Consumer<UIIcon> var1) {
         super(Icons.SAVED, var1);
         this.tooltip(IKey.constant("Animation Presets (Save/Load Keyframes)"), Direction.BOTTOM);
         this.wh(20, 20);
      }

      @Override
      public void render(UIContext var1) {
         Area var2 = this.area;
         var1.batcher.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -803727336);
         var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), 1627389951);
         super.render(var1);
      }
   }
}
