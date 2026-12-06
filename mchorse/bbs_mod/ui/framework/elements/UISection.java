package mchorse.bbs_mod.ui.framework.elements;

import java.util.Map;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.resizers.ChildResizer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

@Environment(EnvType.CLIENT)
public class UISection extends UIElement {
   private static final int HEADER_HEIGHT = 10;
   private static final int ARROW_SIZE = 8;
   private static final int ICON_WIDTH = 20;
   private static final int PADDING = 4;
   private static final Area HEADER = new Area();
   private static final Area HOVER = new Area();
   public UILabel title;
   public UIElement fields;
   private boolean expanded = true;
   private Consumer<UISection> callback;

   public UISection() {
      this(IKey.EMPTY);
   }

   public UISection(IKey title) {
      this.title = new UILabel(title) {
         @Override
         public void render(UIContext context) {
            UISection.this.renderHeader(context, this);
         }
      };
      this.title.h(10);
      this.fields = new UIElement();
      this.fields.column().stretch().vertical().height(20);
      this.column(3).stretch().vertical().padding(4);
      this.add(new IUIElement[]{this.title, this.fields});
   }

   public UISection title(IKey title) {
      this.title.label = title;
      return this;
   }

   public UISection onToggle(Consumer<UISection> callback) {
      this.callback = this.callback == null ? callback : this.callback.andThen(callback);
      return this;
   }

   public UISection remember(Map<String, Boolean> folds, String key, boolean defaultExpanded) {
      this.setExpanded(folds.getOrDefault(key, defaultExpanded));
      return this.onToggle(section -> folds.put(key, section.isExpanded()));
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public void toggle() {
      this.setExpanded(!this.expanded);
   }

   public void setExpanded(boolean expanded) {
      if (this.expanded != expanded) {
         this.expanded = expanded;
         if (expanded) {
            this.add(this.fields);
         } else {
            this.fields.removeFromParent();
         }

         if (this.callback != null) {
            this.callback.accept(this);
         }

         this.resizeParent();
      }
   }

   public void resizeParent() {
      UIElement parent = this.getParent();
      if (parent != null) {
         while (parent.getParent() != null && parent.resizer() instanceof ChildResizer) {
            parent = parent.getParent();
         }

         parent.resize();
      }
   }

   @Override
   public void render(UIContext context) {
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), BBSSettings.raisedSurface());
      if (this.headerArea().isInside(context)) {
         Area header = this.headerArea();
         RowStyle.hover(context.batcher, header.x, header.y, header.w, header.h, 0);
      }

      boolean lightInputs = BBSSettings.lightInputs;
      BBSSettings.lightInputs = false;

      try {
         super.render(context);
      } finally {
         BBSSettings.lightInputs = lightInputs;
      }
   }

   private void renderHeader(UIContext context, UILabel title) {
      Area header = title.area;
      HEADER.set(header.x, header.y, header.w, header.h + 1);
      renderHeader(context, HEADER, title.label, null, this.expanded, title.color);
   }

   private Area headerArea() {
      HOVER.set(this.area.x, this.area.y, this.area.w, this.title.area.ey() + 4 - this.area.y);
      return HOVER;
   }

   public static void renderHeader(UIContext context, Area area, IKey title, Icon icon, Boolean expanded, int color) {
      FontRenderer font = context.batcher.getFont();
      int x = area.x;
      int right = area.ex();
      if (icon != null) {
         context.batcher.icon(icon, -1, (float)x, (float)area.my(), 0.0F, 0.5F);
         x += 20;
      }

      if (expanded != null) {
         renderArrow(context, (float)right - 4.0F, (float)area.my(), expanded, color);
         right -= 10;
      }

      String label = font.limitToWidth(title.get(), right - x);
      context.batcher.textShadow(label, (float)x, (float)area.my(font.getHeight()), color);
   }

   public static void renderArrow(UIContext context, float cx, float cy, boolean expanded) {
      renderArrow(context, cx, cy, expanded, -1);
   }

   public static void renderArrow(UIContext context, float cx, float cy, boolean expanded, int color) {
      class_4587 matrices = context.batcher.getContext().method_51448();
      matrices.method_22903();
      matrices.method_46416(cx, cy, 0.0F);
      matrices.method_49278(class_7833.field_40718.rotationDegrees(expanded ? 90.0F : 0.0F), 0.0F, 0.0F, 0.0F);
      context.batcher.icon(Icons.ARROW_SMALL, color, 0.0F, 0.0F, 0.5F, 0.5F);
      matrices.method_22909();
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.headerArea().isInside(context)) {
         this.toggle();
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }
}
