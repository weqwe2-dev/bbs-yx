package com.spryxo.studios;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SceneScreen extends Screen {
    private int selected = -1;
    private int listTop;

    public SceneScreen() { super(Text.literal("Spryxo Studios")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 90;
        listTop = top + 28;

        addDrawableChild(ButtonWidget.builder(Text.literal("+ Save current scene"), button -> saveCurrent())
                .dimensions(left, top, 300, 20).build());

        int visible = Math.min(SceneStore.all().size(), 5);
        for (int i = 0; i < visible; i++) {
            final int index = i;
            Scene scene = SceneStore.all().get(i);
            String prefix = selected == i ? "▶ " : "";
            addDrawableChild(ButtonWidget.builder(Text.literal(prefix + scene.name), button -> {
                selected = index;
                clearAndInit();
            }).dimensions(left, listTop + i * 23, 300, 20).build());
        }

        int actionsY = listTop + 5 * 23 + 5;
        addDrawableChild(ButtonWidget.builder(Text.literal("Load selected"), button -> loadSelected())
                .dimensions(left, actionsY, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> deleteSelected())
                .dimensions(left + 102, actionsY, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> close())
                .dimensions(left + 204, actionsY, 96, 20).build());
    }

    private void saveCurrent() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        int number = SceneStore.all().size() + 1;
        var player = client.player;
        SceneStore.add(new Scene("Scene " + number, client.world.getRegistryKey().getValue().toString(),
                player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch()));
        selected = SceneStore.all().size() - 1;
        clearAndInit();
    }

    private void loadSelected() {
        if (selected < 0 || selected >= SceneStore.all().size()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        Scene scene = SceneStore.all().get(selected);
        String currentDimension = client.world.getRegistryKey().getValue().toString();
        if (!scene.dimension.equals(currentDimension)) {
            client.player.sendMessage(Text.literal("§cThis scene was saved in another dimension."), false);
            return;
        }
        client.player.setPosition(scene.x, scene.y, scene.z);
        client.player.setYaw(scene.yaw);
        client.player.setPitch(scene.pitch);
        client.player.setHeadYaw(scene.yaw);
        client.setScreen(null);
    }

    private void deleteSelected() {
        if (selected < 0 || selected >= SceneStore.all().size()) return;
        SceneStore.remove(selected);
        selected = -1;
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§dSPR YXO STUDIOS".replace(" ", ""), width / 2, height / 2 - 112, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Save camera positions as reusable scenes", width / 2,
                height / 2 - 98, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
        if (SceneStore.all().isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "No scenes yet — save your first scene above.",
                    width / 2, listTop + 18, 0xBBBBBB);
        } else if (SceneStore.all().size() > 5) {
            context.drawCenteredTextWithShadow(textRenderer, "Showing first 5 scenes", width / 2,
                    listTop + 5 * 23 - 2, 0x888888);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
