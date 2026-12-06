package com.spryxo.studios;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SpryxoStudiosClient implements ClientModInitializer {
    private static KeyBinding openKey;
    private static KeyBinding povKey;

    @Override
    public void onInitializeClient() {
        SceneStore.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spryxo_studios.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O,
                "category.spryxo_studios"));
        povKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spryxo_studios.pov", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P,
                "category.spryxo_studios"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.player != null) client.setScreen(new SceneScreen());
            }
            while (povKey.wasPressed()) {
                PovMode.toggle(client);
            }
        });
    }
}
