package Glaxium.POV.config;

import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.ui.UISettingsOverlayPanel;
import mchorse.bbs_mod.settings.ui.UIValueFactory;
import mchorse.bbs_mod.settings.ui.UIValueMap;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.joml.Vector4f;

public final class UICursorCropSetting {
   private UICursorCropSetting() {
   }

   public static void register() {
      UIValueMap.register(BakeToggleAllValue.class, (var0, var1) -> {
         UIToggle var2 = UIValueFactory.booleanUI(var0, var1x -> {
            PovSettings.setAllBake(var1x.getValue());
            if (var1 instanceof UISettingsOverlayPanel var2x) {
               var2x.refresh();
            }
         });
         var2.resetFlex();
         var2.valueBinding(() -> var2.setValue(PovSettings.areAllBakeEnabled()));
         return List.of(var2);
      });
      UIValueMap.register(CursorTextureValue.class, (var0, var1) -> {
         UIButton var2 = new UIButton(IKey.constant("Pick Texture"), var2x -> UITexturePicker.open(var1.getContext(), var0.get(), var1xx -> {
               Link var2xx = var0.get();
               var0.set(var1xx);
               if ((var2xx == null && var1xx != null || var2xx != null && !var2xx.equals(var1xx)) && PovSettings.cursorCrop != null) {
                  PovSettings.cursorCrop.set(new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
               }
            }));
         var2.h(20);
         UIIcon var3 = new UIIcon(Icons.CLOSE, var1x -> {
            var0.set(null);
            if (PovSettings.cursorCrop != null) {
               PovSettings.cursorCrop.set(new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
            }
         });
         var3.wh(20, 20);
         var3.tooltip(IKey.constant("Remove custom cursor texture"));
         UIElement var4 = UI.row(2, 0, 20, var2, var3).h(20);
         var4.w(90);
         var4.valueBinding(() -> {
            Link var3x = var0.get();
            if (var3x != null) {
               var2.label = IKey.constant("Tex: " + var3x.path);
               var3.setVisible(true);
            } else {
               var2.label = IKey.constant("Pick Texture");
               var3.setVisible(false);
            }
         });
         return List.of(UIValueFactory.column(var4, var0));
      });
      UIValueMap.register(CursorCropValue.class, (var0, var1) -> {
         UIButton var2 = new UIButton(IKey.constant("Edit Crop..."), var2x -> {
            Link var3 = PovSettings.cursorTexture == null ? null : PovSettings.cursorTexture.get();
            if (var3 != null) {
               Texture var5 = BBSModClient.getTextures().getTexture(var3);
               if (var5 != null && var5.isValid() && var5.width > 0 && var5.height > 0) {
                  UIOverlay.addOverlay(var1.getContext(), new UICursorCropOverlayPanel(var3, var0), 0.5F, 0.5F);
               }
            }
         });
         var2.w(90);
         return List.of(UIValueFactory.column(var2, var0));
      });
   }
}
