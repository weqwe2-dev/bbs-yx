package com.spryxo.studios;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.text.Text;

public final class PovMode {
    private static Perspective previous = Perspective.THIRD_PERSON_BACK;
    private static boolean active = false;

    private PovMode() {}

    public static void toggle(MinecraftClient client) {
        if (client.player == null) return;
        if (!active) {
            previous = client.options.getPerspective();
            client.options.setPerspective(Perspective.FIRST_PERSON);
            active = true;
            client.player.sendMessage(Text.literal("§dPOV mode: §aON"), true);
        } else {
            client.options.setPerspective(previous);
            active = false;
            client.player.sendMessage(Text.literal("§dPOV mode: §cOFF"), true);
        }
    }
}
