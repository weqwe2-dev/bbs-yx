package mchorse.bbs_mod.ui.film.utils.shader;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.iris.ShaderMenu;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIShaderOptionCell extends UIElement {
   public static final int CELL_HEIGHT = 20;
   private static final int MIN_VALUE_WIDTH = 44;
   private static final int LABEL_PADDING = 6;
   private static final float ADDED_BORDER_LIGHTEN = 0.4F;
   public final ShaderMenu.Cell cell;
   private final Consumer<UIShaderOptionCell> callback;
   private final UIToggle toggle;
   private String label = "";
   private String value;
   private final Double numericValue;
   private boolean added;
   private boolean hover;

   public UIShaderOptionCell(ShaderMenu.Cell cell, Consumer<UIShaderOptionCell> callback) {
      this.cell = cell;
      this.callback = callback;
      this.value = cell.type == ShaderMenu.CellType.PROFILE
         ? (cell.profileName == null ? "" : cell.profileName)
         : (cell.currentValue == null ? "" : cell.currentValue);
      this.numericValue = parseNumeric(cell.currentValue);
      this.h(20);
      if (cell.type == ShaderMenu.CellType.OPTION && cell.booleanOption) {
         this.toggle = new UIToggle(IKey.constant(""), "true".equals(cell.currentValue), null);
         this.toggle.setEnabled(false);
         this.toggle.relative(this).x(6).y(0).w(1.0F, -12).h(1.0F);
         this.add(this.toggle);
      } else {
         this.toggle = null;
      }
   }

   private static Double parseNumeric(String value) {
      if (value == null) {
         return null;
      } else {
         try {
            return Double.parseDouble(value.trim());
         } catch (NumberFormatException var2) {
            return null;
         }
      }
   }

   public UIShaderOptionCell label(String label) {
      this.label = label == null ? "" : label;
      if (this.toggle != null) {
         this.toggle.label(IKey.constant(this.label));
      }

      return this;
   }

   public UIShaderOptionCell value(String value) {
      this.value = value == null ? "" : value;
      return this;
   }

   public UIShaderOptionCell added(boolean added) {
      this.added = added;
      return this;
   }

   public boolean isAdded() {
      return this.added;
   }

   public boolean isActivatable() {
      if (!this.isEnabled()) {
         return false;
      } else if (this.cell.type == ShaderMenu.CellType.LINK) {
         return true;
      } else {
         return this.cell.type != ShaderMenu.CellType.OPTION ? false : this.cell.curvable && !this.added;
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (context.mouseButton == 0 && this.isActivatable() && this.area.isInside(context)) {
         UIUtils.playClick();
         if (this.callback != null) {
            this.callback.accept(this);
         }

         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public void render(UIContext context) {
      this.hover = this.area.isInside(context);
      if (this.isActivatable() && this.hover) {
         context.requestCursor(221188);
      }

      this.renderSkin(context);
      super.render(context);
   }

   private void renderSkin(UIContext context) {
      if (this.cell.type != ShaderMenu.CellType.EMPTY) {
         Batcher2D batcher = context.batcher;
         FontRenderer font = batcher.getFont();
         Area a = this.area;
         boolean activatable = this.isActivatable();
         boolean lightBackground = activatable || this.added;
         int fill = lightBackground ? BBSSettings.primaryColor.get() | 0xFF000000 : -2013265920;
         if (activatable && this.hover) {
            fill = Colors.mulRGB(fill, 0.85F);
         }

         batcher.surfaceBox(a.x, a.y, a.ex(), a.ey(), fill, true, false);
         if (this.added) {
            batcher.outline((float)a.x, (float)a.y, (float)a.ex(), (float)a.ey(), addedBorderColor(), 2);
         }

         if (this.toggle == null) {
            int textY = a.my(font.getHeight());
            int valueWidth = 0;
            if (this.cell.type == ShaderMenu.CellType.OPTION || this.cell.type == ShaderMenu.CellType.PROFILE) {
               int var15 = Math.max(44, font.getWidth(this.value) + 8);
               valueWidth = Math.min(var15, a.w - 12);
               int vx = a.ex() - valueWidth - 2;
               int vy = a.y + 2;
               int vh = a.h - 4;
               int boxColor = this.cell.slider && this.numericValue != null ? BBSSettings.chromeSurface() : -2013265920;
               batcher.box((float)vx, (float)vy, (float)(vx + valueWidth), (float)(vy + vh), boxColor);
               int tx = vx + (valueWidth - font.getWidth(this.value)) / 2;
               batcher.text(this.value, (float)tx, (float)textY, -1, true);
            } else if (this.cell.type == ShaderMenu.CellType.LINK) {
               String arrow = ">";
               valueWidth = font.getWidth(arrow) + 6;
               batcher.text(arrow, (float)(a.ex() - 6 - font.getWidth(arrow)), (float)textY, this.textColor(false), true);
            }

            int labelWidth = a.w - 12 - valueWidth;
            if (labelWidth > 0) {
               boolean nonCurvableOption = this.cell.type == ShaderMenu.CellType.OPTION && !this.cell.curvable;
               batcher.text(font.limitToWidth(this.label, labelWidth), (float)(a.x + 6), (float)textY, this.textColor(nonCurvableOption), true);
            }
         }
      }
   }

   private static int addedBorderColor() {
      return Colors.lerp(BBSSettings.primaryColor.get() | 0xFF000000, Colors.opaque(-1), 0.4F);
   }

   private int textColor(boolean nonCurvableOption) {
      return nonCurvableOption ? -7829368 : -1;
   }
}
