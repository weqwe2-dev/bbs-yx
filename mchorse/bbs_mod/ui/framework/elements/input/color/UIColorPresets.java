package mchorse.bbs_mod.ui.framework.elements.input.color;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.settings.values.ui.ValueColors;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIColorPresets extends UIElement {
   public static final int CELL_SIZE = 14;
   public static final int COLUMNS = 10;
   public static final int ROWS = 2;
   private static final int PADDING = 4;
   private static final int[] PRESETS = new int[]{
      15158332,
      15105570,
      15844367,
      9159498,
      3066993,
      1752220,
      3447003,
      4215986,
      10181046,
      15277667,
      16777215,
      13621468,
      9479342,
      5533306,
      2503224,
      0,
      16766888,
      10586239,
      7951688,
      3369246
   };
   private static final ValueColors COLORS = buildPresets();
   private static final int DEFAULT_GAP = 5;
   public UIColorPalette palette;
   private Color defaultColor;
   private Runnable onReset;
   private final Area defaultArea = new Area();

   private static ValueColors buildPresets() {
      ValueColors colors = new ValueColors("presets");
      List<Color> list = new ArrayList<>();

      for (int preset : PRESETS) {
         list.add(Color.rgb(preset));
      }

      colors.setColors(list);
      return colors;
   }

   public UIColorPresets(Consumer<Color> callback) {
      this.palette = new UIColorPalette(COLORS, color -> {
         callback.accept(color);
         this.removeFromParent();
      });
      this.palette.setCellSize(14);
      this.eventPropagataion(EventPropagation.BLOCK_INSIDE).add(this.palette);
   }

   public UIColorPresets withDefault(Color defaultColor, Runnable onReset) {
      this.defaultColor = defaultColor;
      this.onReset = onReset;
      return this;
   }

   private boolean hasDefault() {
      return this.defaultColor != null && this.onReset != null;
   }

   private int defaultWidth() {
      return this.hasDefault() ? 19 : 0;
   }

   public void setup(int x, int y) {
      this.xy(x, y);
   }

   @Override
   public void resize() {
      this.w(148 + this.defaultWidth());
      this.h(36);
      if (this.resizer != null) {
         this.resizer.apply(this.area);
      }

      this.afterResizeApplied();
      this.defaultArea.set(this.area.x + 4, this.area.y + 4, 14, 28);
      this.palette.set(this.area.x + 4 + this.defaultWidth(), this.area.y + 4, 140, 28);
      this.palette.resize();
      if (this.resizer != null) {
         this.resizer.postApply(this.area);
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (context.mouseButton == 0 && this.hasDefault() && this.defaultArea.isInside(context)) {
         this.onReset.run();
         this.removeFromParent();
         return true;
      } else {
         if (!this.area.isInside(context)) {
            this.removeFromParent();
         }

         return super.subMouseClicked(context);
      }
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      if (context.isPressed(256)) {
         this.removeFromParent();
         return true;
      } else {
         return super.subKeyPressed(context);
      }
   }

   @Override
   public void render(UIContext context) {
      context.batcher
         .dropShadow(
            this.area.x, this.area.y, this.area.ex(), this.area.ey(), 10, BBSSettings.panelShadowOpaqueColor(), BBSSettings.panelShadowTransparentColor()
         );
      this.area.render(context.batcher, BBSSettings.raisedSurface());
      this.renderDefault(context);
      super.render(context);
      this.renderDefaultHover(context);
   }

   private void renderDefault(UIContext context) {
      if (this.hasDefault()) {
         int x = this.defaultArea.x;
         int y = this.defaultArea.y;
         int ex = this.defaultArea.ex();
         int ey = this.defaultArea.ey();
         context.batcher.iconArea(Icons.CHECKBOARD, (float)x, (float)y, (float)this.defaultArea.w, (float)this.defaultArea.h);
         UIColorPicker.renderAlphaPreviewQuad(context.batcher, x, y, ex, ey, this.defaultColor);
         int divider = ex + 2;
         context.batcher.box((float)divider, (float)y, (float)(divider + 1), (float)ey, -2013265920);
      }
   }

   private void renderDefaultHover(UIContext context) {
      if (this.hasDefault() && this.defaultArea.isInside(context)) {
         context.batcher.outline((float)this.defaultArea.x, (float)this.defaultArea.y, (float)this.defaultArea.ex(), (float)this.defaultArea.ey(), -1);
         context.requestCursor(221188);
         context.batcher.textCard(UIKeys.VALUE_RESET.get(), (float)(context.mouseX + 6), (float)(context.mouseY + 10));
      }
   }
}
