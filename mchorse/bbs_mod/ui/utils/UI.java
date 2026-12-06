package mchorse.bbs_mod.ui.utils;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UI {
   public static UIElement row(UIElement... elements) {
      return row(3, elements);
   }

   public static UIElement row(int margin, UIElement... elements) {
      return row(margin, 0, elements);
   }

   public static UIElement row(int margin, int padding, UIElement... elements) {
      return row(margin, padding, 0, elements);
   }

   public static UIElement row(int margin, int padding, int height, UIElement... elements) {
      UIElement element = new UIElement();
      element.row(margin).padding(padding).height(height);
      element.add(elements);
      return element;
   }

   public static UIElement column(UIElement... elements) {
      return column(3, elements);
   }

   public static UIElement column(int margin, UIElement... elements) {
      return column(margin, 0, elements);
   }

   public static UIElement column(int margin, int padding, UIElement... elements) {
      return column(margin, padding, 0, elements);
   }

   public static UIElement column(int margin, int padding, int height, UIElement... elements) {
      UIElement element = new UIElement();
      element.column(margin).vertical().stretch().padding(padding).height(height);
      element.add(elements);
      return element;
   }

   public static UILabel label(IKey label) {
      return label(label, Batcher2D.getDefaultTextRenderer().getHeight());
   }

   public static UILabel label(IKey label, int height) {
      return label(label, height, -1);
   }

   public static UILabel label(IKey label, int height, int color) {
      UILabel element = new UILabel(label, color);
      element.h(height);
      return element;
   }

   public static UIElement labelRow(IKey label, UIElement element) {
      return labelRow(label, 90, element);
   }

   public static UIElement labelRow(IKey label, int controlWidth, UIElement element) {
      return labelRow(label(label, 16).labelAnchor(0.0F, 0.5F), controlWidth, element);
   }

   public static UIElement labelRow(UIElement label, UIElement element) {
      return labelRow(label, 90, element);
   }

   public static UIElement labelRow(UIElement label, int controlWidth, UIElement element) {
      UIElement row = new UIElement();
      row.row(3).preferred(0).height(16);
      row.add(label, element.w(controlWidth));
      return row;
   }

   public static UIScrollView scrollView(UIElement... elements) {
      return scrollView(3, elements);
   }

   public static UIScrollView scrollView(int margin, UIElement... elements) {
      return scrollView(margin, 0, elements);
   }

   public static UIScrollView scrollView(int margin, int padding, UIElement... elements) {
      return scrollView(margin, padding, 0, elements);
   }

   public static UIScrollView scrollView(int margin, int padding, int width, UIElement... elements) {
      UIScrollView scrollView = new UIScrollView();
      scrollView.column(margin).vertical().stretch().scroll().width(width).padding(padding);
      scrollView.add(elements);
      return scrollView;
   }

   public static UIElement strip(UIIcon... icons) {
      return strip(16, icons);
   }

   public static UIElement strip(int size, UIIcon... icons) {
      UIElement strip = new UIElement();
      strip.row(0).height(size);

      for (UIIcon icon : icons) {
         icon.wh(size, size);
         strip.add(icon);
      }

      return strip;
   }
}
