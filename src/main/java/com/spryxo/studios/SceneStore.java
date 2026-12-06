package com.spryxo.studios;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SceneStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<Scene>>() {}.getType();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("spryxo-studios-scenes.json");
    private static final List<Scene> SCENES = new ArrayList<>();

    private SceneStore() {}

    public static List<Scene> all() { return SCENES; }

    public static void add(Scene scene) {
        SCENES.add(scene);
        save();
    }

    public static void remove(int index) {
        if (index >= 0 && index < SCENES.size()) {
            SCENES.remove(index);
            save();
        }
    }

    public static void load() {
        SCENES.clear();
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            List<Scene> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded != null) SCENES.addAll(loaded);
        } catch (Exception exception) {
            System.err.println("[Spryxo Studios] Could not read scenes: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(SCENES, LIST_TYPE, writer);
            }
        } catch (Exception exception) {
            System.err.println("[Spryxo Studios] Could not save scenes: " + exception.getMessage());
        }
    }
}
