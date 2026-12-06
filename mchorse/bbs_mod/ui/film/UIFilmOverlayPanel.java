package mchorse.bbs_mod.ui.film;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.panels.UIDataDashboardPanel;
import mchorse.bbs_mod.ui.dashboard.panels.overlay.UIDataOverlayPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIListOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.DataPath;
import mchorse.bbs_mod.utils.repos.IRepository;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFilmOverlayPanel extends UIDataOverlayPanel<Film> {
   public UIFilmOverlayPanel(IKey title, UIDataDashboardPanel<Film> panel, Consumer<String> callback) {
      super(title, panel, callback);
      UIIcon backups = new UIIcon(Icons.REFRESH, button -> this.openBackups()) {
         @Override
         public boolean isEnabled() {
            DataPath selected = UIFilmOverlayPanel.this.namesList.getCurrentFirst();
            return super.isEnabled() && selected != null && !selected.folder;
         }
      };
      backups.tooltip(UIKeys.FILM_BACKUPS_TITLE);
      this.icons.add(backups);
   }

   private void openBackups() {
      DataPath selected = this.namesList.getCurrentFirst();
      UIContext context = this.getContext();
      if (selected != null && !selected.folder) {
         String id = selected.toString();
         IRepository<?> repository = this.panel.getType().getRepository();
         repository.requestBackups(
            id,
            keys -> {
               if (keys.isEmpty()) {
                  context.notifyError(UIKeys.FILM_BACKUPS_EMPTY);
               } else {
                  Map<String, String> versions = new LinkedHashMap<>();
                  String name = id.substring(id.lastIndexOf(47) + 1);
                  keys.stream()
                     .sorted(Comparator.reverseOrder())
                     .forEach(
                        key -> {
                           String date = key.substring(key.lastIndexOf(47) + name.length() + 2);
                           String[] parts = date.split("_");
                           String label = parts.length != 4 && parts.length != 5
                              ? date
                              : parts[0] + "-" + parts[1] + "-" + parts[2] + " " + parts[3] + ":" + (parts.length == 5 ? parts[4] : "00 – " + parts[3] + ":59");
                           versions.put(label, key);
                        }
                     );
                  UIListOverlayPanel list = new UIListOverlayPanel(UIKeys.FILM_BACKUPS_TITLE, null);
                  list.addValues(versions.keySet());
                  list.list.label(UIKeys.GENERAL_SEARCH);
                  list.callback(
                     selection -> {
                        String key = versions.get(selection.get(0));
                        repository.load(
                           key,
                           backup -> {
                              if (backup == null) {
                                 context.notifyError(UIKeys.FILM_BACKUPS_ERROR);
                              } else {
                                 list.close();
                                 String folder = id.substring(0, id.lastIndexOf(47) + 1);
                                 UIPromptOverlayPanel prompt = new UIPromptOverlayPanel(
                                    UIKeys.FILM_BACKUPS_RESTORE,
                                    UIKeys.FILM_BACKUPS_DESCRIPTION,
                                    value -> {
                                       String target = folder + value.trim();
                                       if (value.trim().isEmpty()) {
                                          context.notifyError(UIKeys.PANELS_MODALS_EMPTY);
                                       } else {
                                          repository.requestKeys(
                                             names -> {
                                                if (!names.contains(target)
                                                   && !names.stream().anyMatch(entry -> entry.startsWith(target + "/"))
                                                   && !this.namesList.hasInHierarchy(target)) {
                                                   this.addNewData(context, target, backup.toData().asMap());
                                                   this.panel.getData().stampCreationTimeNow();
                                                   this.panel.save();
                                                   this.panel.requestNames();
                                                } else {
                                                   context.notifyError(UIKeys.FILM_BACKUPS_EXISTS);
                                                }
                                             }
                                          );
                                       }
                                    }
                                 );
                                 prompt.text.filename();
                                 prompt.text.setText(name + "_restored_" + key.substring(key.lastIndexOf(47) + name.length() + 2));
                                 UIOverlay.addOverlay(context, prompt);
                              }
                           }
                        );
                     }
                  );
                  UIOverlay.addOverlay(context, list);
               }
            }
         );
      }
   }

   @Override
   protected void dupeData(String name) {
      super.dupeData(name);
      Film film = this.panel.getData();
      if (film != null) {
         film.stampCreationTimeNow();
         this.panel.save();
      }
   }
}
