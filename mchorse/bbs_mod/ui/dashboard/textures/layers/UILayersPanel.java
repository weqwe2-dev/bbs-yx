package mchorse.bbs_mod.ui.dashboard.textures.layers;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.window.ImageClipboard;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.textures.UITextureEditor;
import mchorse.bbs_mod.ui.dashboard.textures.UITexturePainter;
import mchorse.bbs_mod.ui.dashboard.textures.data.Document;
import mchorse.bbs_mod.ui.dashboard.textures.data.TextureLayer;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UILayersPanel extends UIElement {
   private static final int CONTROLS_GAP = 16;
   private UITexturePainter painter;
   private UIScrollView list;
   private UIIcon addLayer;
   private UISliderTrackpad opacity;
   public UITextureEditor currentEditor;

   public UILayersPanel(UITexturePainter painter) {
      this.painter = painter;
      this.list = UI.scrollView(5, 5);
      this.list.scroll.cancelScrolling();
      UILabel label = UI.label(UIKeys.TEXTURES_LAYERS).background();
      label.relative(this).w(1.0F).h(20);
      label.labelAnchor(0.5F, 0.5F);
      this.addLayer = new UIIcon(Icons.ADD, b -> this.openAddLayerMenu());
      this.addLayer.tooltip(UIKeys.TEXTURES_LAYERS_ADD);
      this.addLayer.h(16);
      this.opacity = new UISliderTrackpad(v -> {
         Document document = this.document();
         TextureLayer active = document == null ? null : document.getActiveLayer();
         if (active != null) {
            this.currentEditor.recordLayerChange("opacity", () -> {
               active.opacity = v.floatValue() / 100.0F;
               this.currentEditor.dirty();
            });
         }
      });
      this.opacity.limit(0.0, 100.0).integer().setValue(100.0);
      this.opacity.tooltip(UIKeys.TEXTURES_LAYERS_OPACITY);
      UIElement controls = UI.row(this.addLayer, this.opacity);
      controls.relative(this).x(3).y(1.0F, -21).w(1.0F, -6).h(16);
      this.list.relative(this).y(20).w(1.0F).hTo(controls.area, 0.0F, -16);
      this.add(new IUIElement[]{label, controls, this.list});
   }

   public void setEditor(UITextureEditor editor) {
      this.currentEditor = editor;
      this.updateLayers();
   }

   private Document document() {
      return this.currentEditor == null ? null : this.currentEditor.getDocument();
   }

   private void openAddLayerMenu() {
      if (this.currentEditor != null) {
         this.getContext().replaceContextMenu(menu -> {
            menu.icon(MenuVerb.ADD, this::addLayer).label(UIKeys.TEXTURES_LAYERS_ADD_EMPTY);
            menu.action(Icons.IMAGE, UIKeys.TEXTURES_LAYERS_ADD_IMAGE, this::addImageLayer);
            if (ImageClipboard.hasImage()) {
               menu.action(Icons.PASTE, UIKeys.TEXTURES_LAYERS_CONTEXT_PASTE, () -> this.currentEditor.pasteImage());
            }

            if (this.currentEditor.hasSelection()) {
               menu.action(Icons.OUTLINE, UIKeys.TEXTURES_LAYERS_FROM_SELECTION, this::addLayerFromSelection);
            }
         });
      }
   }

   private void addLayer() {
      Document document = this.document();
      if (document != null) {
         this.currentEditor.recordLayerChange(null, () -> {
            Pixels newPixels = Pixels.fromSize(document.width, document.height);
            TextureLayer layer = new TextureLayer(UIKeys.TEXTURES_LAYERS_DEFAULT_NAME.format(String.valueOf(document.layers.size() + 1)).get(), newPixels);
            document.layers.add(layer);
            this.currentEditor.setActiveLayer(document.layers.size() - 1);
            this.updateLayers();
            this.currentEditor.dirty();
         });
      }
   }

   private void addLayerFromSelection() {
      if (this.currentEditor != null) {
         this.currentEditor.createLayerFromSelection();
         this.updateLayers();
      }
   }

   private void addImageLayer() {
      if (this.currentEditor != null) {
         UITexturePicker.findAllTextures(this.getContext(), null, path -> {
            Link link = Link.create(path);

            try {
               Pixels loaded = BBSModClient.getTextures().getPixels(link);
               if (loaded != null) {
                  this.currentEditor.recordLayerChange(null, () -> {
                     Document document = this.currentEditor.getDocument();
                     Pixels newPixels = Pixels.fromSize(document.width, document.height);
                     newPixels.draw(loaded, 0, 0);
                     loaded.delete();
                     TextureLayer layer = new TextureLayer(StringUtils.fileName(path), newPixels);
                     document.layers.add(layer);
                     this.currentEditor.setActiveLayer(document.layers.size() - 1);
                     this.updateLayers();
                     this.currentEditor.dirty();
                  });
               }
            } catch (Exception var4) {
               var4.printStackTrace();
            }
         });
      }
   }

   public void updateLayers() {
      this.list.removeAll();
      Document document = this.document();
      if (document != null) {
         for (int i = document.layers.size() - 1; i >= 0; i--) {
            this.list.add(new UILayerElement(this, document.layers.get(i), i));
         }

         TextureLayer active = document.getActiveLayer();
         if (active != null) {
            this.opacity.setValue((double)(active.opacity * 100.0F));
         }
      }

      this.list.resize();
   }
}
