package com.bbsyx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Slaat alle scenes op in config/bbsyx/scenes.json. */
public final class SceneStore {
    /** Hoe de camera tijdens een shot kijkt. */
    public enum View { FIRST, BACK, FRONT }

    /** Eén camera-shot: door wiens ogen, hoe lang, en hoe. */
    public static class Shot {
        public boolean self;          // true = je eigen camera (bijv. jouw BBS-camera)
        public String uuid = "";
        public String name = "";
        public String typeId = "";
        public double x, y, z;        // positie bij het opslaan (om acteurs terug te vinden)
        public int ticks = 60;        // 20 ticks = 1 seconde
        public View view = View.FIRST;

        public String label() {
            String who = self ? "[Jij]" : name;
            return who + " - " + String.format("%.1fs", ticks / 20f) + " - " + view.name();
        }
    }

    public static class Scene {
        public String name = "Scene";
        public List<Shot> shots = new ArrayList<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<Scene> scenes = new ArrayList<>();

    private SceneStore() {}

    public static List<Scene> scenes() { return scenes; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("bbsyx").resolve("scenes.json");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) return;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            List<Scene> loaded = GSON.fromJson(reader, new TypeToken<List<Scene>>() {}.getType());
            if (loaded != null) {
                for (Scene s : loaded) if (s.shots == null) s.shots = new ArrayList<>();
                scenes = loaded;
            }
        } catch (Exception e) {
            BbsYxClient.LOGGER.error("Kon scenes.json niet laden", e);
        }
    }

    public static void save() {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(scenes, writer);
            }
        } catch (Exception e) {
            BbsYxClient.LOGGER.error("Kon scenes.json niet opslaan", e);
        }
    }
}
