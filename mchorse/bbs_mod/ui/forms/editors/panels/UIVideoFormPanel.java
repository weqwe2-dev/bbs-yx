package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.VideoForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.clips.UIVideoClip;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIStringOverlayPanel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIVideoFormPanel extends UIFormPanel<VideoForm> {
   public UIVideoFormPanel(UIForm editor) {
      super(editor);
      UIButton pickVideo = new UIButton(UIKeys.CAMERA_PANELS_VIDEO_PICK, b -> {
         UIStringOverlayPanel panel = UIStringOverlayPanel.links(UIKeys.CAMERA_PANELS_VIDEO_PICK, UIVideoClip.getVideoLinks(), l -> this.form.video.set(l));
         UIOverlay.addOverlay(this.getContext(), panel.set(this.form.video.get()));
      });
      this.options.add(pickVideo);
      this.options
         .add(
            new IUIElement[]{
               UIValues.toggle(UIKeys.CAMERA_PANELS_VIDEO_LOOP, () -> this.form.loop),
               UIValues.toggle(UIKeys.FORMS_EDITORS_VIDEO_BILLBOARD, () -> this.form.billboard)
            }
         );
      this.options
         .add(
            new IUIElement[]{
               UI.label(UIKeys.FORMS_EDITORS_VIDEO_PLAYBACK).marginTop(3),
               UIValues.trackpad(() -> this.form.videoOffset).tooltip(UIKeys.FORMS_EDITORS_VIDEO_OFFSET)
            }
         );
   }
}
