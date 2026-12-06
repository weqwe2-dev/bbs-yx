package mchorse.bbs_mod.ui.dashboard.textures.frames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.textures.PixelMacro;
import mchorse.bbs_mod.ui.dashboard.textures.UIPixelsEditor;
import mchorse.bbs_mod.ui.dashboard.textures.UITextureEditor;
import mchorse.bbs_mod.ui.dashboard.textures.UITexturePainter;
import mchorse.bbs_mod.ui.dashboard.textures.data.Document;
import mchorse.bbs_mod.ui.dashboard.textures.data.TextureAnimation;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.overlay.UINumberOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIStrip;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFramesPanel extends UIElement {
   public static final int BAR_HEIGHT = 20;
   public static final int MAX_TIME = 32000;
   private final UITexturePainter painter;
   private UITextureEditor editor;
   private final UIFrameStrip strip;
   private final UIIcon play;
   private final UILabel counter;
   private final UITrackpad time;
   private final UIIcon onion;
   private boolean onionSkin;
   private boolean playing;
   private long playStart;
   private int playOffset;

   public UIFramesPanel(UITexturePainter painter) {
      this.painter = painter;
      this.play = new UIIcon(() -> this.playing ? Icons.PAUSE : Icons.PLAY, b -> this.togglePlaying());
      this.play.tooltip(UIKeys.TEXTURES_FRAMES_PLAY);
      UIIcon prev = new UIIcon(Icons.FRAME_PREV, b -> this.stepOrJump(-1));
      UIIcon next = new UIIcon(Icons.FRAME_NEXT, b -> this.stepOrJump(1));
      UIIcon add = new UIIcon(Icons.ADD, b -> this.addFrame(!Window.isShiftPressed()));
      prev.tooltip(UIKeys.TEXTURES_FRAMES_PREV);
      next.tooltip(UIKeys.TEXTURES_FRAMES_NEXT);
      add.tooltip(UIKeys.TEXTURES_FRAMES_ADD);
      this.counter = UI.label(IKey.raw(""));
      this.counter.labelAnchor(0.5F, 0.5F);
      this.counter.w(50);
      this.time = new UITrackpad(v -> this.applyTime(v.intValue()));
      this.time.limit(0.0, 32000.0).integer();
      this.time.tooltip(UIKeys.TEXTURES_FRAMES_TIME);
      this.time.w(60);
      this.onion = new UIIcon(Icons.ONION_SKIN, b -> this.toggleOnionSkin());
      this.onion.tooltip(UIKeys.TEXTURES_FRAMES_ONION);
      this.onion.highlight(() -> this.onionSkin, Direction.BOTTOM);
      UIStrip bar = new UIStrip(20);
      bar.relative(this).w(1.0F).h(20);
      bar.add(this.play, prev, next, this.counter, this.time, this.onion, add);
      this.strip = new UIFrameStrip(this);
      this.strip.relative(this).y(20).w(1.0F).h(1.0F, -20);
      this.add(new IUIElement[]{bar, this.strip});
   }

   public void setEditor(UITextureEditor editor) {
      this.editor = editor;
      this.playing = false;
      if (editor != null) {
         editor.setOnionSkin(this.onionSkin);
      }

      this.sync();
   }

   private void toggleOnionSkin() {
      this.onionSkin = !this.onionSkin;
      if (this.editor != null) {
         this.editor.setOnionSkin(this.onionSkin);
      }
   }

   public Document document() {
      return this.editor == null ? null : this.editor.getDocument();
   }

   public TextureAnimation animation() {
      Document document = this.document();
      return document == null ? null : document.animation;
   }

   public int checkerboardColor() {
      return UIPixelsEditor.checkerboardColor(this.painter.getBackgroundBrightness());
   }

   public int shown() {
      return this.editor != null && this.animation() != null ? this.editor.getFrame() : -1;
   }

   private TextureAnimation.Frame shownFrame() {
      TextureAnimation animation = this.animation();
      int shown = this.shown();
      return animation != null && shown >= 0 && shown < animation.frames.size() ? animation.frames.get(shown) : null;
   }

   private List<TextureAnimation.Frame> target() {
      if (!this.strip.selection.isEmpty()) {
         return new ArrayList<>(this.strip.selection.getItems());
      } else {
         TextureAnimation.Frame shown = this.shownFrame();
         return shown == null ? Collections.emptyList() : Collections.singletonList(shown);
      }
   }

   public void show(int position) {
      if (this.editor != null) {
         this.playing = false;
         this.editor.setFrame(position);
         this.sync();
      }
   }

   public void step(int delta) {
      if (this.editor != null) {
         this.playing = false;
         this.editor.stepFrame(delta);
         this.selectShown();
         this.sync();
      }
   }

   public void jump(int position) {
      if (this.editor != null && this.animation() != null) {
         this.playing = false;
         this.editor.setFrame(position);
         this.selectShown();
         this.sync();
      }
   }

   public void first() {
      this.jump(0);
   }

   public void last() {
      TextureAnimation animation = this.animation();
      if (animation != null) {
         this.jump(animation.frames.size() - 1);
      }
   }

   private void stepOrJump(int delta) {
      if (!Window.isShiftPressed()) {
         this.step(delta);
      } else if (delta < 0) {
         this.first();
      } else {
         this.last();
      }
   }

   public void insert(int position) {
      if (this.editor != null && this.animation() != null) {
         this.playing = false;
         this.editor.insertFrame(position);
         this.selectShown();
         this.sync();
      }
   }

   public void addFrame(boolean copy) {
      TextureAnimation.Frame shown = this.shownFrame();
      if (copy && shown != null) {
         this.duplicate(Collections.singletonList(shown));
      } else {
         this.insert(this.shown() + 1);
      }
   }

   public void copyTo(List<TextureAnimation.Frame> frames, int insertion) {
      if (this.editor != null) {
         this.playing = false;
         List<TextureAnimation.Frame> copies = this.editor.duplicateFramesAt(frames, insertion);
         if (!copies.isEmpty()) {
            this.strip.selection.setAll(copies);
         }

         this.sync();
      }
   }

   public void duplicate(List<TextureAnimation.Frame> frames) {
      if (this.editor != null) {
         this.playing = false;
         List<TextureAnimation.Frame> copies = this.editor.duplicateFrames(frames);
         if (!copies.isEmpty()) {
            this.strip.selection.setAll(copies);
         }

         this.sync();
      }
   }

   public void remove(List<TextureAnimation.Frame> frames) {
      if (this.editor != null) {
         this.playing = false;
         if (!this.editor.removeFrames(frames)) {
            this.getContext().notifyError(UIKeys.TEXTURES_FRAMES_LAST);
         } else {
            this.strip.selection.clear();
            this.selectShown();
            this.sync();
         }
      }
   }

   public void move(List<TextureAnimation.Frame> frames, int insertion) {
      if (this.editor != null) {
         this.playing = false;
         this.editor.moveFrames(frames, insertion);
         this.sync();
      }
   }

   public void reverse(List<TextureAnimation.Frame> frames) {
      if (this.editor != null) {
         this.playing = false;
         this.editor.reverseFrames(frames);
         this.sync();
      }
   }

   public void pingPong(List<TextureAnimation.Frame> frames) {
      if (this.editor != null) {
         this.playing = false;
         List<TextureAnimation.Frame> added = this.editor.pingPong(frames);
         if (!added.isEmpty()) {
            this.strip.selection.setAll(added);
         }

         this.sync();
      }
   }

   public void macro(PixelMacro macro, List<TextureAnimation.Frame> frames) {
      if (this.editor != null) {
         this.editor.applyMacroToFrames(macro, frames);
      }
   }

   public void askTime(List<TextureAnimation.Frame> frames) {
      TextureAnimation animation = this.animation();
      if (this.editor != null && animation != null && !frames.isEmpty()) {
         UINumberOverlayPanel panel = new UINumberOverlayPanel(UIKeys.TEXTURES_FRAMES_TIME_TITLE, UIKeys.TEXTURES_FRAMES_TIME_MESSAGE, v -> {
            this.editor.setFrameTime(frames, v.intValue());
            this.sync();
         });
         panel.value.limit(0.0, 32000.0).integer().setValue((double)animation.timeOf(frames.get(0)));
         UIOverlay.addOverlay(this.getContext(), panel);
      }
   }

   private void applyTime(int ticks) {
      if (this.editor != null) {
         this.editor.setFrameTime(this.target(), ticks);
      }
   }

   private void selectShown() {
      TextureAnimation.Frame shown = this.shownFrame();
      if (shown != null) {
         this.strip.selection.set(shown, null);
      }
   }

   public void sync() {
      TextureAnimation animation = this.animation();
      if (animation == null) {
         this.strip.selection.clear();
         this.playing = false;
      } else {
         this.strip.selection.retain(animation.frames::contains);
         if (this.strip.selection.isEmpty()) {
            this.selectShown();
         }

         TextureAnimation.Frame shown = this.shownFrame();
         if (shown != null) {
            this.time.setValue((double)animation.timeOf(shown));
            this.strip.scrollTo(this.shown());
         }
      }
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      if (Window.isCtrlPressed() && context.mouseWheel != 0.0 && this.area.isInside(context) && this.animation() != null) {
         this.step(context.mouseWheel > 0.0 ? -1 : 1);
         return true;
      } else {
         return super.subMouseScrolled(context);
      }
   }

   public void togglePlaying() {
      TextureAnimation animation = this.animation();
      if (!this.playing && animation != null) {
         int offset = 0;
         int i = 0;

         for (int shown = this.shown(); i < shown && i < animation.frames.size(); i++) {
            offset += animation.timeOf(animation.frames.get(i));
         }

         this.playing = true;
         this.playStart = this.getContext().getTick();
         this.playOffset = offset;
      } else {
         this.playing = false;
      }
   }

   @Override
   public void render(UIContext context) {
      this.area.render(context.batcher, BBSSettings.chromeSurface());
      TextureAnimation animation = this.animation();
      if (animation != null && this.editor != null) {
         if (this.playing) {
            int frame = animation.frameAt(this.playOffset + (int)(context.getTick() - this.playStart));
            if (frame != this.editor.getFrame()) {
               this.editor.setFrame(frame);
               this.selectShown();
               this.time.setValue((double)animation.timeOf(animation.frames.get(frame)));
            }
         }

         this.counter.label = IKey.raw(this.shown() + 1 + "/" + animation.frames.size());
      }

      super.render(context);
   }
}
