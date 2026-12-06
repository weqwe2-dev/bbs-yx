package com.bbsyx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * POV: kijk door de ogen van een andere entity (BBS-acteur, mob, speler...).
 * Werkt via Minecraft's eigen "camera entity", dus geen BBS-code nodig.
 */
public final class PovManager {
    public static final double RANGE = 96.0;

    private static Entity target;
    private static Perspective savedPerspective;

    private PovManager() {}

    public static Entity target() { return target; }
    public static boolean active() { return target != null; }

    /** Entities waar je POV in kunt: levende wezens + alle modded entities (zoals BBS-acteurs). */
    public static boolean isCandidate(Entity e, MinecraftClient client) {
        if (e == client.player || e.isRemoved()) return false;
        if (e instanceof ItemEntity || e instanceof ExperienceOrbEntity || e instanceof ProjectileEntity) return false;
        if (e instanceof LivingEntity) return true;
        return !Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals("minecraft");
    }

    public static List<Entity> candidates(MinecraftClient client) {
        List<Entity> list = new ArrayList<>();
        if (client.world == null || client.player == null) return list;
        for (Entity e : client.world.getEntities()) {
            if (isCandidate(e, client) && e.squaredDistanceTo(client.player) <= RANGE * RANGE) list.add(e);
        }
        list.sort(Comparator.comparingInt(Entity::getId)); // vaste volgorde voor wisselen
        return list;
    }

    /** De entity waar je (ongeveer) naar kijkt, tot 96 blokken ver. */
    public static Entity lookedAt(MinecraftClient client) {
        if (client.player == null) return null;
        Vec3d eye = client.player.getCameraPosVec(1.0f);
        Vec3d look = client.player.getRotationVec(1.0f);
        Entity best = null;
        double bestDot = Math.cos(Math.toRadians(8)); // binnen 8 graden van je vizier
        for (Entity e : candidates(client)) {
            Vec3d to = e.getBoundingBox().getCenter().subtract(eye);
            double len = to.length();
            if (len < 0.001) continue;
            double dot = to.multiply(1.0 / len).dotProduct(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = e;
            }
        }
        return best;
    }

    /** Ga de POV van een entity in. null of jezelf = terug naar je eigen camera. */
    public static void enter(MinecraftClient client, Entity entity, Perspective perspective) {
        if (entity == null || entity == client.player) {
            exit(client);
            return;
        }
        if (target == null) savedPerspective = client.options.getPerspective();
        target = entity;
        client.setCameraEntity(entity);
        if (perspective != null) client.options.setPerspective(perspective);
    }

    public static void exit(MinecraftClient client) {
        if (target == null) return;
        target = null;
        if (client.player != null) client.setCameraEntity(client.player);
        if (savedPerspective != null) client.options.setPerspective(savedPerspective);
        savedPerspective = null;
    }

    /** Toets G: kijk door de ogen van wat je aankijkt, of stop met POV. */
    public static void toggle(MinecraftClient client) {
        if (active()) {
            exit(client);
            message(client, Text.translatable("bbsyx.pov.off"));
            return;
        }
        Entity e = lookedAt(client);
        if (e == null) {
            List<Entity> list = candidates(client);
            if (!list.isEmpty()) {
                e = list.stream().min(Comparator.comparingDouble(x -> x.squaredDistanceTo(client.player))).orElse(null);
            }
        }
        if (e == null) {
            message(client, Text.translatable("bbsyx.pov.none"));
            return;
        }
        enter(client, e, Perspective.FIRST_PERSON);
    }

    /** Toetsen [ en ]: wissel naar de vorige/volgende acteur. */
    public static void cycle(MinecraftClient client, int dir) {
        List<Entity> list = candidates(client);
        if (list.isEmpty()) {
            message(client, Text.translatable("bbsyx.pov.none"));
            return;
        }
        int index = target == null ? -1 : list.indexOf(target);
        int next;
        if (index < 0) next = dir > 0 ? 0 : list.size() - 1;
        else next = Math.floorMod(index + dir, list.size());
        enter(client, list.get(next), active() ? null : Perspective.FIRST_PERSON);
    }

    /** Toets H: wissel tussen eerste persoon, achter en voor. */
    public static void cyclePerspective(MinecraftClient client) {
        Perspective[] values = Perspective.values();
        Perspective next = values[(client.options.getPerspective().ordinal() + 1) % values.length];
        client.options.setPerspective(next);
    }

    /** Elke tick: als de acteur verdwijnt (film gestopt), netjes terug naar jezelf. */
    public static void tick(MinecraftClient client) {
        if (target == null) return;
        if (client.player == null || client.world == null) {
            target = null;
            savedPerspective = null;
            return;
        }
        if (target.isRemoved() || target.getWorld() != client.world) {
            exit(client);
            message(client, Text.translatable("bbsyx.pov.lost"));
            return;
        }
        if (client.getCameraEntity() != target) client.setCameraEntity(target);
    }

    public static void reset() {
        target = null;
        savedPerspective = null;
    }

    public static void message(MinecraftClient client, Text text) {
        if (client.player != null) client.player.sendMessage(text, true);
    }
}
