package mchorse.bbs_mod.ui.utils.resizers;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AutomaticResizer implements IResizer, IParentResizer {
   public UIElement parent;
   public int margin;
   public int padding;
   public int height;

   public AutomaticResizer(UIElement parent, int margin) {
      this.parent = parent;
      this.margin = margin;
      this.setup();
   }

   public AutomaticResizer padding(int padding) {
      this.padding = padding;
      return this;
   }

   public AutomaticResizer height(int height) {
      this.height = height;
      return this;
   }

   public void setup() {
      for (IUIElement child : this.parent.getChildren()) {
         if (child instanceof UIElement element) {
            element.resizer(this.child(element));
         }
      }
   }

   public IResizer child(UIElement element) {
      return new ChildResizer(this, element);
   }

   public List<ChildResizer> getResizers() {
      List<ChildResizer> resizers = new ArrayList<>();

      for (IUIElement element : this.parent.getChildren()) {
         if (element instanceof UIElement) {
            UIElement elem = (UIElement)element;
            if (elem.resizer() instanceof ChildResizer) {
               resizers.add((ChildResizer)elem.resizer());
            }
         }
      }

      return resizers;
   }

   @Override
   public void add(UIElement parent, UIElement child) {
      child.resizer(this.child(child));
   }

   @Override
   public void remove(UIElement parent, UIElement child) {
      IResizer resizer = child.resizer();
      if (resizer instanceof ChildResizer) {
         child.resizer(((ChildResizer)resizer).resizer);
      }
   }
}
