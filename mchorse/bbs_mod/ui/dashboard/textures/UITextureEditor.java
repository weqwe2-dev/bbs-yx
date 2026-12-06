package mchorse.bbs_mod.ui.dashboard.textures;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSResources;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.textures.data.Document;
import mchorse.bbs_mod.ui.dashboard.textures.data.TextureAnimation;
import mchorse.bbs_mod.ui.dashboard.textures.undo.PixelsUndo;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.PNGEncoder;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class UITextureEditor extends UIPixelsEditor {
   private boolean dirty;
   private Consumer<Link> saveCallback;
   private Consumer<Link> renameCallback;

   public void saveCurrentTexture() {
      Link link = this.getTexture();
      if (link != null) {
         File file = this.writeTexture(link);
         if (file != null) {
            this.getContext().notifySuccess(UIKeys.TEXTURES_SAVE_NOTIFICATION.format(file.getName()));
         }
      }
   }

   public void openSaveOverlay() {
      if (this.getTexture() != null) {
         UISaveTextureOverlayPanel panel = new UISaveTextureOverlayPanel(this, link -> {
            File file = this.saveTo(link);
            if (file != null) {
               this.getContext().notifySuccess(UIKeys.TEXTURES_SAVE_NOTIFICATION.format(file.getName()));
            }

            return file != null;
         });
         UIOverlay.addOverlay(this.getContext(), panel, 530, 340);
      }
   }

   public void openResizeOverlay() {
      if (this.document != null && !this.document.layers.isEmpty()) {
         UIResizeTextureOverlayPanel overlayPanel = new UIResizeTextureOverlayPanel(this.document.width, this.document.height, size -> {
            boolean editing = this.isEditing();
            int newW = MathUtils.clamp(size.x, 1, 4096);
            int newH = MathUtils.clamp(size.y, 1, 4096);
            this.setSize(newW, newH);
            this.setDirty(true);
            this.setEditing(editing);
         });
         UIOverlay.addOverlay(this.getContext(), overlayPanel);
      }
   }

   public void openExtractOverlay() {
      if (this.getTexture() != null && this.getPixels() != null) {
         Pixels flattened = this.flattenLayers();
         if (flattened != null) {
            UITextureExtractOverlayPanel panel = new UITextureExtractOverlayPanel(this.getTexture(), flattened);
            panel.onClose(e -> flattened.delete());
            UIOverlay.addOverlay(this.getContext(), panel, 200, 231);
         }
      }
   }

   public UITextureEditor saveCallback(Consumer<Link> saveCallback) {
      this.saveCallback = saveCallback;
      return this;
   }

   public UITextureEditor renameCallback(Consumer<Link> renameCallback) {
      this.renameCallback = renameCallback;
      return this;
   }

   public Link getTexture() {
      return this.document == null ? null : this.document.link;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void dirty() {
      this.setDirty(true);
   }

   public void setDirty(boolean dirty) {
      this.dirty = dirty;
      if (dirty && this.document != null) {
         this.document.revision++;
      }
   }

   @Override
   protected void wasChanged() {
      super.wasChanged();
      this.dirty();
   }

   @Override
   protected void onFillAt(Vector2i pixel) {
      if (this.isEditing() && this.getPixels() != null) {
         this.fillColor(pixel, this.getActiveDrawColor(), Window.isShiftPressed());
      }
   }

   public void fillColor(Vector2i pixel, Color color, boolean colorReplace) {
      int ox = this.getActiveOffsetX();
      int oy = this.getActiveOffsetY();
      PixelsUndo pixelsUndo = new PixelsUndo();
      pixelsUndo.layerIndex = this.document == null ? -1 : this.document.activeLayerIndex;
      Pixels pixels = this.getPixels();
      Color target = pixels.getColor(pixel.x - ox, pixel.y - oy);
      if (target != null) {
         target = target.copy();
         if (colorReplace) {
            for (int x = 0; x < pixels.width; x++) {
               for (int y = 0; y < pixels.height; y++) {
                  if (this.isInsideSelection(x + ox, y + oy)) {
                     Color current = pixels.getColor(x, y);
                     if (current.getARGBColor() == target.getARGBColor() && (!this.isAlphaLockEnabled() || !(current.a <= 0.0F))) {
                        Color c = color;
                        if (this.isAlphaLockEnabled()) {
                           c = color.copy();
                           c.a = current.a;
                        }

                        pixelsUndo.setColor(pixels, x, y, c);
                     }
                  }
               }
            }
         } else {
            this.floodFill(pixelsUndo, pixels, pixel.x - ox, pixel.y - oy, target.getARGBColor(), color.getARGBColor(), ox, oy);
         }

         this.undoManager.pushUndo(pixelsUndo);
         this.updateTexture();
      }
   }

   private void floodFill(PixelsUndo undo, Pixels pixels, int x, int y, int targetColor, int replacementColor, int ox, int oy) {
      if (targetColor != replacementColor) {
         Deque<Vector2i> queue = new ArrayDeque<>();
         queue.add(new Vector2i(x, y));

         while (!queue.isEmpty()) {
            Vector2i point = queue.removeFirst();
            int px = point.x;
            int py = point.y;
            if (px >= 0 && py >= 0 && px < pixels.width && py < pixels.height && this.isInsideSelection(px + ox, py + oy)) {
               Color current = pixels.getColor(px, py);
               if (current != null && current.getARGBColor() == targetColor && (!this.isAlphaLockEnabled() || !(current.a <= 0.0F))) {
                  Color c = new Color().set(replacementColor, true);
                  if (this.isAlphaLockEnabled()) {
                     c.a = current.a;
                  }

                  undo.setColor(pixels, px, py, c);
                  queue.add(new Vector2i(px + 1, py));
                  queue.add(new Vector2i(px - 1, py));
                  queue.add(new Vector2i(px, py + 1));
                  queue.add(new Vector2i(px, py - 1));
               }
            }
         }
      }
   }

   public boolean isAnimated() {
      return this.document != null && this.document.animation != null;
   }

   public void setAnimated(boolean animated) {
      if (this.document != null && animated != this.isAnimated()) {
         this.recordLayerChange(null, () -> {
            this.document.animation = animated ? TextureAnimation.create(this.document.width, this.document.height) : null;
            this.document.removeAnimationOnSave = !animated;
            this.wasChanged();
         });
         this.setFrame(0);
      }
   }

   public void insertFrame(int position) {
      if (this.isAnimated()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         int at = MathUtils.clamp(position, 0, frames.size());
         this.recordLayerChange(null, () -> {
            this.document.bakeOffsets();
            frames.add(at, new TextureAnimation.Frame(this.document.appendImage(), 0));
            this.afterStripChanged();
         });
         this.setFrame(at);
      }
   }

   public List<TextureAnimation.Frame> duplicateFrames(List<TextureAnimation.Frame> selected) {
      List<TextureAnimation.Frame> copies = new ArrayList<>();
      if (this.isAnimated() && !selected.isEmpty()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         this.recordLayerChange(null, () -> {
            this.document.bakeOffsets();

            for (int i = frames.size() - 1; i >= 0; i--) {
               TextureAnimation.Frame frame = frames.get(i);
               if (selected.contains(frame)) {
                  TextureAnimation.Frame copy = new TextureAnimation.Frame(this.document.duplicateImage(frame.index), frame.time);
                  frames.add(i + 1, copy);
                  copies.add(0, copy);
               }
            }

            this.afterStripChanged();
         });
         if (!copies.isEmpty()) {
            this.setFrame(frames.indexOf(copies.get(0)));
         }

         return copies;
      } else {
         return copies;
      }
   }

   public List<TextureAnimation.Frame> duplicateFramesAt(List<TextureAnimation.Frame> selected, int insertion) {
      List<TextureAnimation.Frame> copies = new ArrayList<>();
      if (this.isAnimated() && !selected.isEmpty()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         List<TextureAnimation.Frame> ordered = new ArrayList<>();

         for (TextureAnimation.Frame frame : frames) {
            if (selected.contains(frame)) {
               ordered.add(frame);
            }
         }

         if (ordered.isEmpty()) {
            return copies;
         } else {
            int at = MathUtils.clamp(insertion, 0, frames.size());
            this.recordLayerChange(null, () -> {
               this.document.bakeOffsets();

               for (TextureAnimation.Frame framex : ordered) {
                  copies.add(new TextureAnimation.Frame(this.document.duplicateImage(framex.index), framex.time));
               }

               frames.addAll(at, copies);
               this.afterStripChanged();
            });
            this.setFrame(at);
            return copies;
         }
      } else {
         return copies;
      }
   }

   public boolean removeFrames(List<TextureAnimation.Frame> selected) {
      if (this.isAnimated() && !selected.isEmpty()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         List<TextureAnimation.Frame> going = new ArrayList<>();

         for (TextureAnimation.Frame frame : frames) {
            if (selected.contains(frame)) {
               going.add(frame);
            }
         }

         if (!going.isEmpty() && going.size() < frames.size()) {
            int first = frames.indexOf(going.get(0));
            this.recordLayerChange(null, () -> {
               this.document.bakeOffsets();
               frames.removeAll(going);
               Set<Integer> shown = new HashSet<>();
               List<Integer> orphans = new ArrayList<>();

               for (TextureAnimation.Frame framexx : frames) {
                  shown.add(framexx.index);
               }

               for (TextureAnimation.Frame framex : going) {
                  if (!shown.contains(framex.index) && !orphans.contains(framex.index)) {
                     orphans.add(framex.index);
                  }
               }

               orphans.sort((a, b) -> b - a);

               for (int image : orphans) {
                  this.document.removeImage(image);
               }

               this.afterStripChanged();
            });
            this.setFrame(Math.min(first, frames.size() - 1));
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void moveFrames(List<TextureAnimation.Frame> selected, int insertion) {
      if (this.isAnimated() && !selected.isEmpty()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         List<TextureAnimation.Frame> moving = new ArrayList<>();
         int target = MathUtils.clamp(insertion, 0, frames.size());

         for (int i = 0; i < frames.size(); i++) {
            TextureAnimation.Frame frame = frames.get(i);
            if (selected.contains(frame)) {
               moving.add(frame);
               if (i < target) {
                  target--;
               }
            }
         }

         if (!moving.isEmpty()) {
            int at = target;
            this.recordLayerChange(null, () -> {
               frames.removeAll(moving);
               frames.addAll(at, moving);
               this.wasChanged();
            });
            this.setFrame(at);
         }
      }
   }

   public void setFrameTime(List<TextureAnimation.Frame> selected, int time) {
      if (this.isAnimated() && !selected.isEmpty()) {
         TextureAnimation animation = this.document.animation;
         int value = time > 0 && time != animation.frametime ? time : 0;
         this.recordLayerChange("frame_time", () -> {
            for (TextureAnimation.Frame frame : animation.frames) {
               if (selected.contains(frame)) {
                  frame.time = value;
               }
            }

            this.wasChanged();
         });
      }
   }

   public void setFrametime(int ticks) {
      if (this.isAnimated()) {
         int value = Math.max(1, ticks);
         if (value != this.document.animation.frametime) {
            this.recordLayerChange("frametime", () -> {
               this.document.animation.frametime = value;
               this.wasChanged();
            });
         }
      }
   }

   public void setFrameSize(int width, int height) {
      if (this.isAnimated()) {
         TextureAnimation animation = this.document.animation;
         int w = MathUtils.clamp(width, 1, this.document.width);
         int h = MathUtils.clamp(height, 1, this.document.height);
         if (w != this.document.frameWidth() || h != this.document.frameHeight()) {
            boolean plain = animation.isDefaultSequence(this.document.width, this.document.height);
            this.recordLayerChange("frame_size", () -> {
               animation.width = w;
               animation.height = h;
               if (plain) {
                  animation.fillDefaultFrames(this.document.width, this.document.height);
               }

               this.wasChanged();
            });
            this.setFrame(Math.min(this.getFrame(), animation.frames.size() - 1));
            this.updateWindow(true);
         }
      }
   }

   public void reverseFrames(List<TextureAnimation.Frame> selected) {
      if (this.isAnimated() && !selected.isEmpty()) {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         List<Integer> positions = new ArrayList<>();

         for (int i = 0; i < frames.size(); i++) {
            if (selected.contains(frames.get(i))) {
               positions.add(i);
            }
         }

         if (positions.size() >= 2) {
            this.recordLayerChange(null, () -> {
               List<TextureAnimation.Frame> picked = new ArrayList<>();

               for (int position : positions) {
                  picked.add(frames.get(position));
               }

               for (int ix = 0; ix < positions.size(); ix++) {
                  frames.set(positions.get(ix), picked.get(positions.size() - 1 - ix));
               }

               this.wasChanged();
            });
            this.setFrame(this.getFrame());
         }
      }
   }

   public List<TextureAnimation.Frame> pingPong(List<TextureAnimation.Frame> selected) {
      List<TextureAnimation.Frame> added = new ArrayList<>();
      if (!this.isAnimated()) {
         return added;
      } else {
         List<TextureAnimation.Frame> frames = this.document.animation.frames;
         List<TextureAnimation.Frame> run = new ArrayList<>();

         for (TextureAnimation.Frame frame : frames) {
            if (selected.size() <= 1 || selected.contains(frame)) {
               run.add(frame);
            }
         }

         if (run.size() < 3) {
            return added;
         } else {
            int after = frames.indexOf(run.get(run.size() - 1));

            for (int i = run.size() - 2; i >= 1; i--) {
               TextureAnimation.Frame framex = run.get(i);
               added.add(new TextureAnimation.Frame(framex.index, framex.time));
            }

            this.recordLayerChange(null, () -> {
               frames.addAll(after + 1, added);
               this.wasChanged();
            });
            this.setFrame(after + 1);
            return added;
         }
      }
   }

   public void applyMacroToFrames(PixelMacro macro, List<TextureAnimation.Frame> selected) {
      if (this.isAnimated()) {
         List<int[]> rects = new ArrayList<>();
         Set<Integer> images = new HashSet<>();
         int fw = this.document.frameWidth();
         int fh = this.document.frameHeight();
         int count = this.document.imageCount();

         for (TextureAnimation.Frame frame : selected) {
            if (frame.index >= 0 && frame.index < count && images.add(frame.index)) {
               rects.add(new int[]{0, frame.index * fh, fw, fh});
            }
         }

         this.applyMacro(macro, rects, false);
      }
   }

   private void afterStripChanged() {
      this.setActiveLayer(this.document.activeLayerIndex);
      this.wasChanged();
   }

   public File saveTo(Link link) {
      return this.writeTexture(link);
   }

   private File writeTexture(Link link) {
      if (Link.isAssets(link) && link.path.endsWith(".png")) {
         File file = BBSMod.getAssetsPath(link.path);
         if (link.path.contains("/")) {
            file.getParentFile().mkdirs();
         }

         Pixels pixels = this.flattenLayers();

         Object var5;
         try {
            this.writeAnimation(file);
            PNGEncoder.writeToFile(pixels, file);
            BBSModClient.getTextures().delete(link);
            BBSModClient.getTextures().getExtruder().delete(link);
            BBSResources.markAssetsChanged();
            this.setDirty(false);
            if (!link.equals(this.document.link)) {
               this.document.link = link;
               if (this.renameCallback != null) {
                  this.renameCallback.accept(link);
               }
            }

            this.document.write(Document.datFile(file));
            if (this.saveCallback != null) {
               this.saveCallback.accept(link);
            }

            return file;
         } catch (Exception var9) {
            var9.printStackTrace();
            this.getContext().notifyError(UIKeys.TEXTURES_EXPORT_OVERLAY_ERROR.format(file.getName()));
            var5 = null;
         } finally {
            if (pixels != null) {
               pixels.delete();
            }
         }

         return (File)var5;
      } else {
         this.getContext().notifyError(UIKeys.TEXTURES_SAVE_WRONG_PATH);
         return null;
      }
   }

   private void writeAnimation(File file) {
      if (this.document.animation != null) {
         this.document.animation.write(file, this.document.width, this.document.height);
      } else if (this.document.removeAnimationOnSave) {
         File mcmeta = TextureAnimation.file(file);
         if (mcmeta.isFile()) {
            mcmeta.delete();
         }
      }

      this.document.removeAnimationOnSave = false;
   }

   @Override
   public void setDocument(Document document) {
      super.setDocument(document);
      this.setDirty(false);
      this.setEditing(true);
   }

   @Override
   protected Texture getRenderTexture(UIContext context) {
      if (this.isEditing()) {
         return super.getRenderTexture(context);
      } else {
         Texture original = context.render.getTextures().getTexture(this.getTexture());
         return !this.isDirty() ? original : super.getRenderTexture(context);
      }
   }
}
