package com.bbsyx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Speelt scenes af: loopt de shots één voor één door en zet de camera
 * in de juiste acteur. Meerdere scenes achter elkaar = één doorlopende film.
 */
public final class SceneDirector {
    private record Step(String sceneName, int shotNumber, int shotCount, SceneStore.Shot shot) {}

    private static final List<Step> queue = new ArrayList<>();
    private static int index = -1;
    private static int ticksLeft;
    private static Perspective original;

    private SceneDirector() {}

    public static boolean playing() { return index >= 0; }

    public static void play(MinecraftClient client, List<SceneStore.Scene> scenes) {
        stop(client, false);
        original = client.options.getPerspective();
        for (SceneStore.Scene scene : scenes) {
            for (int i = 0; i < scene.shots.size(); i++) {
                queue.add(new Step(scene.name, i + 1, scene.shots.size(), scene.shots.get(i)));
            }
        }
        if (queue.isEmpty()) {
            PovManager.message(client, Text.translatable("bbsyx.director.empty"));
            return;
        }
        index = -1;
        next(client);
    }

    public static void stop(MinecraftClient client, boolean notify) {
        boolean was = playing();
        queue.clear();
        index = -1;
        PovManager.exit(client);
        if (original != null) client.options.setPerspective(original);
        original = null;
        if (was && notify) PovManager.message(client, Text.translatable("bbsyx.director.stopped"));
    }

    private static void next(MinecraftClient client) {
        // Zoek het volgende shot waarvan de acteur te vinden is
        while (++index < queue.size()) {
            Step step = queue.get(index);
            SceneStore.Shot shot = step.shot();
            Entity e = resolve(client, shot);
            if (e == null && !shot.self) continue; // acteur niet in beeld: shot overslaan
            ticksLeft = Math.max(1, shot.ticks);
            PovManager.enter(client, shot.self ? client.player : e, toPerspective(shot.view));
            if (shot.self && client.player != null) client.options.setPerspective(toPerspective(shot.view));
            return;
        }
        stop(client, false);
        PovManager.message(client, Text.translatable("bbsyx.director.done"));
    }

    public static void tick(MinecraftClient client) {
        if (!playing()) return;
        if (client.player == null || client.world == null) {
            queue.clear();
            index = -1;
            return;
        }
        Step step = queue.get(index);
        // Acteur tussendoor verdwenen? Door naar het volgende shot.
        if (!step.shot().self && !PovManager.active()) {
            next(client);
            return;
        }
        if (--ticksLeft <= 0) next(client);
    }

    /** Tekst voor op het scherm, bijv. "Scene: Intro - shot 2/4 - 1.5s". */
    public static Text status() {
        if (!playing()) return null;
        Step step = queue.get(index);
        return Text.translatable("bbsyx.director.status", step.sceneName(), step.shotNumber(),
                step.shotCount(), String.format("%.1f", ticksLeft / 20f));
    }

    public static Perspective toPerspective(SceneStore.View view) {
        return switch (view) {
            case FIRST -> Perspective.FIRST_PERSON;
            case BACK -> Perspective.THIRD_PERSON_BACK;
            case FRONT -> Perspective.THIRD_PERSON_FRONT;
        };
    }

    /** Maak een shot van een entity (of van jezelf als entity null is). */
    public static SceneStore.Shot capture(Entity entity, int ticks, SceneStore.View view) {
        SceneStore.Shot shot = new SceneStore.Shot();
        shot.ticks = ticks;
        shot.view = view;
        if (entity == null) {
            shot.self = true;
            return shot;
        }
        shot.uuid = entity.getUuidAsString();
        shot.name = entity.getName().getString();
        shot.typeId = Registries.ENTITY_TYPE.getId(entity.getType()).toString();
        shot.x = entity.getX();
        shot.y = entity.getY();
        shot.z = entity.getZ();
        return shot;
    }

    /**
     * Zoek de acteur terug. BBS maakt acteurs bij elke keer afspelen opnieuw aan,
     * dus: eerst op UUID, dan op naam + type, dan het dichtstbijzijnde entity van hetzelfde type.
     */
    public static Entity resolve(MinecraftClient client, SceneStore.Shot shot) {
        if (shot.self) return client.player;
        if (client.world == null) return null;
        Entity byName = null, byType = null;
        double nameDist = Double.MAX_VALUE, typeDist = Double.MAX_VALUE;
        for (Entity e : client.world.getEntities()) {
            if (!PovManager.isCandidate(e, client)) continue;
            if (e.getUuidAsString().equals(shot.uuid)) return e;
            if (!Registries.ENTITY_TYPE.getId(e.getType()).toString().equals(shot.typeId)) continue;
            double d = e.squaredDistanceTo(shot.x, shot.y, shot.z);
            if (!shot.name.isEmpty() && e.getName().getString().equals(shot.name) && d < nameDist) {
                nameDist = d;
                byName = e;
            }
            if (d < typeDist) {
                typeDist = d;
                byType = e;
            }
        }
        if (byName != null) return byName;
        return typeDist <= 128 * 128 ? byType : null;
    }
}
