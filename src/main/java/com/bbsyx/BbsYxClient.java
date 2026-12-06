package com.bbsyx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BbsYxClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("bbsyx");
    private static final String CATEGORY = "category.bbsyx";

    private static KeyBinding povKey, nextKey, prevKey, viewKey, menuKey, stopKey;

    @Override
    public void onInitializeClient() {
        SceneStore.load();

        povKey = register("key.bbsyx.pov", GLFW.GLFW_KEY_G);
        nextKey = register("key.bbsyx.next", GLFW.GLFW_KEY_RIGHT_BRACKET);
        prevKey = register("key.bbsyx.prev", GLFW.GLFW_KEY_LEFT_BRACKET);
        viewKey = register("key.bbsyx.view", GLFW.GLFW_KEY_H);
        menuKey = register("key.bbsyx.menu", GLFW.GLFW_KEY_J);
        stopKey = register("key.bbsyx.stop", GLFW.GLFW_KEY_K);

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SceneDirector.stop(client, false);
            PovManager.reset();
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden || client.currentScreen != null) return; // F1 = schoon beeld voor opnames
            Text line = SceneDirector.status();
            if (line == null && PovManager.active()) {
                line = Text.translatable("bbsyx.hud.pov", PovManager.target().getName());
            }
            if (line != null) context.drawTextWithShadow(client.textRenderer, line, 6, 6, 0xFFFFFF);
        });
    }

    private static KeyBinding register(String key, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(key, InputUtil.Type.KEYSYM, code, CATEGORY));
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        while (povKey.wasPressed()) {
            SceneDirector.stop(client, false);
            PovManager.toggle(client);
        }
        while (nextKey.wasPressed()) PovManager.cycle(client, 1);
        while (prevKey.wasPressed()) PovManager.cycle(client, -1);
        while (viewKey.wasPressed()) PovManager.cyclePerspective(client);
        while (stopKey.wasPressed()) SceneDirector.stop(client, true);
        while (menuKey.wasPressed()) {
            Entity aim = PovManager.active() ? PovManager.target() : PovManager.lookedAt(client);
            client.setScreen(new SceneScreen(aim));
        }

        PovManager.tick(client);
        SceneDirector.tick(client);
    }
}
