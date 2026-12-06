package mchorse.bbs_mod.ui.textures;

import java.io.File;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.texture.AnimatedTexture;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.resources.GifFrames;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITextureInfoPanel extends UIElement {
   public static final int WIDTH = 150;
   private static final int PADDING = 8;
   public UIToggle linear;
   public UIToggle mipmap;
   public UIButton edit;
   public UIIcon copy;
   private final UITextureBrowser browser;
   private final UIElement controls;
   private Link link;
   private Texture texture;
   private boolean animated;
   private int frames;
   private int length;
   private int files = -1;

   public UITextureInfoPanel(UITextureBrowser browser) {
      this.browser = browser;
      this.linear = new UIToggle(UIKeys.TEXTURES_LINEAR, b -> {
         if (this.texture != null) {
            int filter = b.getValue() ? 9729 : 9728;
            if (this.texture.isReallyMipmap()) {
               filter = b.getValue() ? 9985 : 9984;
            }

            this.texture.bind();
            this.texture.setFilter(filter);
         }
      });
      this.mipmap = new UIToggle(UIKeys.TEXTURES_MIPMAP, b -> {
         if (this.texture != null) {
            this.texture.bind();
            if (!this.texture.isMipmap()) {
               this.texture.generateMipmap();
            }

            this.texture.setParameter(33085, b.getValue() ? 4 : 0);
         }
      });
      this.edit = new UIButton(UIKeys.GENERAL_EDIT, b -> this.browser.openInEditor(this.link));
      this.copy = new UIIcon(Icons.COPY, b -> {
         if (this.link != null) {
            Window.setClipboard(this.link.toString());
         }
      });
      this.copy.tooltip(UIKeys.TEXTURES_COPY, Direction.LEFT);
      this.controls = UI.column(5, 0, this.linear, this.mipmap, this.edit);
      this.controls.relative(this).x(8).y(1.0F, -8).w(1.0F, -16).anchorY(1.0F);
      this.add(new IUIElement[]{this.controls, this.copy});
   }

   public void set(Link link) {
      this.link = link;
      this.texture = null;
      this.animated = false;
      this.frames = 0;
      this.length = 0;
      this.files = -1;
      boolean file = link != null && !link.path.endsWith("/") && !link.path.isEmpty();
      if (file) {
         Texture texture = BBSModClient.getTextures().getTexture(link);
         if (texture != null && texture != BBSModClient.getTextures().getError()) {
            this.texture = texture;
            this.texture.bind();
            this.linear.setValue(this.texture.isLinear());
            this.mipmap.setValue(this.texture.isReallyMipmap());
         }

         File sidecar = TextureFiles.file(new Link(link.source, link.path + ".mcmeta"));
         this.animated = sidecar != null && sidecar.isFile() || GifFrames.isGif(link);
         AnimatedTexture animation = BBSModClient.getTextures().animatedTextures.get(link);
         if (animation != null) {
            this.frames = animation.index.getKeyframes().size();
            this.length = animation.length;
         }
      } else if (link != null) {
         int count = 0;

         for (Link l : BBSMod.getProvider().getLinksFromPath(link, false)) {
            if (TextureFiles.isTexture(l)) {
               count++;
            }
         }

         this.files = count;
      }

      this.controls.setVisible(this.texture != null);
      this.copy.setVisible(link != null);
   }

   @Override
   public void resize() {
      super.resize();
      this.copy.area.set(this.area.ex() - 8 - 16, this.area.y + 8, 16, 16);
   }

   @Override
   public void render(UIContext context) {
      this.area.render(context.batcher, BBSSettings.color(BBSSettings.chromeSurface(), -2013265920));
      FontRenderer font = context.batcher.getFont();
      int x = this.area.x + 8;
      int y = this.area.y + 8;
      int w = this.area.w - 16;
      if (this.link == null) {
         String label = UIKeys.TEXTURES_BROWSER_INFO_EMPTY.get();
         context.batcher.text(label, (float)this.area.mx(font.getWidth(label)), (float)(this.area.my() - 4), -7829368);
         super.render(context);
      } else {
         String name = this.link.path.isEmpty()
            ? this.link.source
            : (this.link.path.endsWith("/") ? this.link.path.substring(0, this.link.path.length() - 1) : this.link.path);
         name = name.substring(name.lastIndexOf(47) + 1);
         context.batcher.textShadow(font.limitToWidth(name, w - 20), (float)x, (float)(y + 4));
         y += 22;
         Texture texture = this.texture == null ? null : BBSModClient.getTextures().getTexture(this.link);
         if (texture != null) {
            int tw = Math.max(1, texture.width);
            int th = Math.max(1, texture.height);
            float scale = Math.min((float)w / (float)tw, (float)w / (float)th);
            int fw = Math.max(1, Math.round((float)tw * scale));
            int fh = Math.max(1, Math.round((float)th * scale));
            int fx = x + (w - fw) / 2;
            context.batcher.iconArea(Icons.CHECKBOARD, (float)fx, (float)y, (float)fw, (float)fh);
            context.batcher.fullTexturedBox(texture, (float)fx, (float)y, (float)fw, (float)fh);
            y += fh + 8;
            context.batcher.text(this.texture.width + " × " + this.texture.height, (float)x, (float)y, -5592406);
            y += 12;
            if (this.animated) {
               String label = this.frames > 0
                  ? UIKeys.TEXTURES_BROWSER_INFO_ANIMATION.format(String.valueOf(this.frames), String.valueOf(this.length)).get()
                  : UIKeys.TEXTURES_BROWSER_INFO_ANIMATED.get();
               context.batcher.text(font.limitToWidth(label, w), (float)x, (float)y, -5592406);
               y += 12;
            }

            if (!TextureFiles.canModify(this.link)) {
               context.batcher.icon(Icons.GEAR, -5592406, (float)x, (float)(y - 4));
               context.batcher.text(UIKeys.TEXTURES_BROWSER_INFO_READ_ONLY.get(), (float)(x + 18), (float)y, -5592406);
               y += 12;
            }
         } else if (this.files >= 0) {
            context.batcher.icon(Icons.FOLDER, (float)(x + w / 2), (float)(y + 24), 0.5F, 0.5F);
            y += 56;
            context.batcher.text(UIKeys.TEXTURES_BROWSER_INFO_FILES.format(String.valueOf(this.files)).get(), (float)x, (float)y, -5592406);
            y += 12;
         }

         y += 4;

         for (String line : font.wrap(this.link.toString(), w)) {
            if (y > this.controls.area.y - 16) {
               break;
            }

            context.batcher.text(line, (float)x, (float)y, -7829368);
            y += font.getHeight() + 2;
         }

         super.render(context);
      }
   }
}
