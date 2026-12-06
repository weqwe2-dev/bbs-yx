package com.bbsyx;

import com.google.gson.*;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.utils.UI;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.*;
import java.util.*;

/** Scenes = benoemde tijdstukken (start/eind tick) binnen één BBS-film. */
public final class Scenes {
    public static final IKey TITLE = IKey.raw("Scenes");

    public static final class Scene {
        public String name;
        public int start, end;
        Scene(String n, int s, int e) { name = n; start = s; end = e; }
        String label(int i) { return (i + 1) + ". " + name + "  [" + start + " - " + end + "]"; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Scene playing;
    private static boolean playAll;
    private static List<Scene> queue = new ArrayList<>();

    private Scenes() {}

    private static Path file(String film) {
        String safe = film.replaceAll("[^A-Za-z0-9._-]", "_");
        return FabricLoader.getInstance().getConfigDir().resolve("bbsyx").resolve(safe + ".json");
    }

    public static List<Scene> load(String film) {
        List<Scene> list = new ArrayList<>();
        try {
            Path p = file(film);
            if (Files.exists(p)) {
                JsonArray arr = JsonParser.parseString(Files.readString(p)).getAsJsonArray();
                for (JsonElement e : arr) {
                    JsonObject o = e.getAsJsonObject();
                    list.add(new Scene(o.get("name").getAsString(), o.get("start").getAsInt(), o.get("end").getAsInt()));
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static void save(String film, List<Scene> list) {
        try {
            Path p = file(film);
            Files.createDirectories(p.getParent());
            Files.writeString(p, GSON.toJson(list));
        } catch (Exception ignored) {}
    }

    public static void play(UIFilmPanel panel, List<Scene> scenes) {
        if (scenes.isEmpty()) return;
        queue = new ArrayList<>(scenes);
        startNext(panel);
    }

    private static void startNext(UIFilmPanel panel) {
        if (queue.isEmpty()) { playing = null; return; }
        playing = queue.remove(0);
        panel.setCursor(playing.start);
        if (!panel.isRunning()) panel.togglePlayback();
    }

    public static void stop(UIFilmPanel panel) {
        queue.clear();
        playing = null;
        if (panel.isRunning()) panel.togglePlayback();
    }

    /** Elke frame: einde van de scene bereikt? Dan naar de volgende of pauzeren. */
    public static void tick(UIFilmPanel panel) {
        if (playing == null) return;
        if (!panel.isRunning()) { playing = null; queue.clear(); return; }
        if (panel.getCursor() >= playing.end) {
            if (queue.isEmpty()) { playing = null; panel.togglePlayback(); }
            else startNext(panel);
        }
    }

    public static void open(UIFilmPanel panel) {
        if (panel.getData() == null) return;
        UIContext ctx = panel.getContext();
        UIOverlay.addOverlay(ctx, new ScenesPanel(panel), 300, 0.7F);
    }

    static final class ScenesPanel extends UIOverlayPanel {
        private final UIFilmPanel panel;
        private final String film;
        private final List<Scene> scenes;
        private final UIStringList list;

        ScenesPanel(UIFilmPanel panel) {
            super(TITLE);
            this.panel = panel;
            this.film = panel.getData().getId();
            this.scenes = load(film);
            this.list = new UIStringList(l -> {});
            this.list.background();

            UIButton add = new UIButton(IKey.raw("+ Scene (nu - einde film)"), b -> {
                UIPromptOverlayPanel prompt = new UIPromptOverlayPanel(TITLE, IKey.raw("Naam van de scene"), name -> {
                    int start = panel.getCursor();
                    int end = Math.max(start + 1, panel.getData().camera.calculateDuration());
                    scenes.add(new Scene(name.isBlank() ? "Scene " + (scenes.size() + 1) : name, start, end));
                    persist();
                });
                UIOverlay.addOverlay(getContext(), prompt);
            });
            UIButton setEnd = new UIButton(IKey.raw("Einde = cursor"), b -> {
                int i = list.getIndex();
                if (i >= 0 && i < scenes.size() && panel.getCursor() > scenes.get(i).start) {
                    scenes.get(i).end = panel.getCursor();
                    persist();
                }
            });
            UIButton setStart = new UIButton(IKey.raw("Start = cursor"), b -> {
                int i = list.getIndex();
                if (i >= 0 && i < scenes.size() && panel.getCursor() < scenes.get(i).end) {
                    scenes.get(i).start = panel.getCursor();
                    persist();
                }
            });
            UIButton play = new UIButton(IKey.raw("Speel scene"), b -> {
                int i = list.getIndex();
                if (i >= 0 && i < scenes.size()) Scenes.play(panel, List.of(scenes.get(i)));
            });
            UIButton playAllBtn = new UIButton(IKey.raw("Speel alles"), b -> Scenes.play(panel, scenes));
            UIButton stopBtn = new UIButton(IKey.raw("Stop"), b -> Scenes.stop(panel));
            UIButton up = new UIButton(IKey.raw("Omhoog"), b -> move(-1));
            UIButton down = new UIButton(IKey.raw("Omlaag"), b -> move(1));
            UIButton del = new UIButton(IKey.raw("Verwijder"), b -> {
                int i = list.getIndex();
                if (i >= 0 && i < scenes.size()) { scenes.remove(i); persist(); }
            });

            UIElement controls = UI.column(4, 0,
                add,
                UI.row(4, 0, setStart, setEnd),
                UI.row(4, 0, play, playAllBtn, stopBtn),
                UI.row(4, 0, up, down, del));
            controls.relative(this.content).x(6).y(1F, -6).w(1F, -12).h(100).anchor(0F, 1F);
            this.list.relative(this.content).xy(6, 6).w(1F, -12).hTo(controls.area, -6);
            this.content.add(this.list, controls);
            refresh();
        }

        private void move(int d) {
            int i = list.getIndex(), j = i + d;
            if (i < 0 || j < 0 || j >= scenes.size()) return;
            Collections.swap(scenes, i, j);
            persist();
            list.setIndex(j);
        }

        private void persist() { save(film, scenes); refresh(); }

        private void refresh() {
            int keep = list.getIndex();
            list.getList().clear();
            for (int i = 0; i < scenes.size(); i++) list.getList().add(scenes.get(i).label(i));
            list.update();
            if (keep >= 0 && keep < scenes.size()) list.setIndex(keep);
        }
    }
}
