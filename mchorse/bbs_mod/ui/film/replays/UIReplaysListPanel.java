package mchorse.bbs_mod.ui.film.replays;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIReplaysListPanel extends UIElement {
   private static final int BAR_HEIGHT = 20;
   private static final int BAR_ICON_SIZE = 20;
   private static final int BAR_ICON_MARGIN = 2;
   private final UIFilmPanel filmPanel;
   public final UIElement content = new UIElement();
   public final UIElement bar = new UIElement();
   public final UIIcon addReplay;
   public final UITextbox search;
   public final UIReplayList replays;
   public final UIForms bodyParts;
   private Replay bodyPartsReplay;
   private final UISection bodyPartsSection = new UISection(L10n.lang("bbs.ui.film.replays.body_parts"));

   public UIReplaysListPanel(UIFilmPanel panel, Consumer<List<Replay>> callback, Consumer<Form> formConsumer, Consumer<String> partConsumer) {
      this.filmPanel = panel;
      this.replays = new UIReplayList(callback, formConsumer, panel);
      this.bodyParts = new UIForms(list -> {
         if (!list.isEmpty()) {
            partConsumer.accept(list.get(0).getPath());
         }
      });
      this.addReplay = new UIIcon(Icons.ADD, b -> this.replays.addReplay());
      this.addReplay.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_ADD);
      this.search = new UITextbox(1000, text -> this.replays.filter(text));
      this.search.placeholder(UIKeys.GENERAL_SEARCH);
      this.bar.relative(this.content).x(0).y(0).w(1.0F).h(20);
      this.addReplay.relative(this.bar).x(0).y(0).w(20).h(20);
      this.search.relative(this.bar).x(22).y(0).w(1.0F, -22).h(20);
      this.bar.add(this.addReplay, this.search);
      this.replays.relative(this.content).x(0).y(0.0F, 20).w(1.0F).h(1.0F, -20);
      int padding = 3;
      this.bodyPartsSection.relative(this.content).x(padding).y(1.0F, -padding).w(1.0F, -padding * 2).anchorY(1.0F);
      this.bodyPartsSection.fields.add(this.bodyParts);
      this.content.add(this.bar, this.bodyPartsSection, this.replays);
      this.content.relative(this).x(0).y(0).w(1.0F).h(1.0F);
      this.add(this.content);
   }

   public String setBodyPartsReplay(Replay replay, String path) {
      double scroll = this.bodyPartsReplay == replay ? this.bodyParts.scroll.getScroll() : 0.0;
      this.bodyPartsReplay = replay;
      if (replay == null) {
         this.bodyParts.clear();
         return "";
      } else {
         this.bodyParts.setForm(replay.form.get());
         this.bodyParts.scroll.setScroll(scroll);
         return this.bodyParts.setCurrentPath(path);
      }
   }

   @Override
   public void resize() {
      boolean visible = this.bodyPartsReplay != null;
      int rowsHeight = this.bodyParts.getList().size() * this.bodyParts.scroll.scrollItemSize;
      int maxHeight = Math.min(160, this.getFlex().getH() / 2);
      this.bodyParts.h(Math.max(1, Math.min(rowsHeight, maxHeight)));
      this.bodyPartsSection.setVisible(visible);
      this.replays.hTo(visible ? this.bodyPartsSection.area : this.content.area, visible ? 0.0F : 1.0F);
      super.resize();
   }

   @Override
   public void render(UIContext context) {
      int barBg = BBSSettings.baseSurface();
      this.addReplay.setEnabled(this.filmPanel.getData() != null);
      context.batcher.box((float)this.bar.area.x, (float)this.bar.area.y, (float)this.bar.area.ex(), (float)this.bar.area.ey(), barBg);
      super.render(context);
   }
}
