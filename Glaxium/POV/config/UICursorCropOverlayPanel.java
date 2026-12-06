package Glaxium.POV.config;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.forms.editors.utils.UICropOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public class UICursorCropOverlayPanel extends UICropOverlayPanel {
   private final CursorCropValue value;
   private final Vector4f workingCrop;

   public UICursorCropOverlayPanel(Link var1, CursorCropValue var2) {
      this(var1, var2, createWorkingCrop(var2));
   }

   private UICursorCropOverlayPanel(Link var1, CursorCropValue var2, Vector4f var3) {
      super(var1, var3);
      this.value = var2;
      this.workingCrop = var3;
      this.title.label = IKey.constant("Crop Cursor");
      this.cropEditor.relative(this.content).xy(0, 0).w(1.0F).h(1.0F, -32);
      UIButton var4 = new UIButton(IKey.constant("Cancel"), var1x -> this.close());
      UIButton var5 = new UIButton(IKey.constant("OK"), var1x -> {
         normalizeBottomEdge(this.workingCrop);
         this.value.set(new Vector4f(this.workingCrop));
         this.close();
      });
      UIElement var6 = new UIElement();
      var6.relative(this.content).x(6).y(1.0F, -26).w(1.0F, -12).h(20);
      var4.relative(var6).xy(0, 0).w(0.5F, -3).h(1.0F);
      var5.relative(var6).x(0.5F, 3).y(0).w(0.5F, -3).h(1.0F);
      var6.add(var4, var5);
      this.content.add(var6);
   }

   private static Vector4f createWorkingCrop(CursorCropValue var0) {
      Vector4f var1 = new Vector4f((Vector4fc)var0.get());
      normalizeBottomEdge(var1);
      return var1;
   }

   private static void normalizeBottomEdge(Vector4f var0) {
      if (var0.w == 1.0F) {
         var0.w = 0.0F;
      }
   }
}
