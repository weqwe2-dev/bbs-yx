package com.bbsyx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

import java.util.List;

/** Het scene-menu (toets J): scenes beheren, shots toevoegen en afspelen. */
public class SceneScreen extends Screen {
    private static final int ROW = 12;

    private static int selectedScene = 0;
    private static String nameValue = "";
    private static String durationValue = "3";
    private static SceneStore.View viewValue = SceneStore.View.FIRST;

    private final Entity aimTarget; // acteur waar je naar keek (of in POV zat) toen je het menu opende
    private int selectedShot = -1;
    private int scroll = 0;
    private int listTop, listBottom, listLeft, listRight;

    private TextFieldWidget nameField;
    private TextFieldWidget durationField;

    public SceneScreen(Entity aimTarget) {
        super(Text.translatable("bbsyx.screen.title"));
        this.aimTarget = aimTarget;
    }

    private List<SceneStore.Scene> scenes() { return SceneStore.scenes(); }

    private SceneStore.Scene current() {
        List<SceneStore.Scene> list = scenes();
        if (list.isEmpty()) return null;
        selectedScene = Math.floorMod(selectedScene, list.size());
        return list.get(selectedScene);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int left = cx - 160;

        // Rij 1: scene kiezen
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { selectedScene--; selectedShot = -1; scroll = 0; }).dimensions(left, 32, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { selectedScene++; selectedShot = -1; scroll = 0; }).dimensions(left + 300, 32, 20, 20).build());

        // Rij 2: naam + nieuw/hernoem/verwijder
        nameField = new TextFieldWidget(this.textRenderer, left, 58, 130, 20, Text.translatable("bbsyx.screen.name"));
        nameField.setMaxLength(40);
        nameField.setText(nameValue);
        nameField.setPlaceholder(Text.translatable("bbsyx.screen.name"));
        nameField.setChangedListener(s -> nameValue = s);
        addDrawableChild(nameField);
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.new"), b -> newScene()).dimensions(left + 134, 58, 60, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.rename"), b -> renameScene()).dimensions(left + 197, 58, 60, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.delete"), b -> deleteScene()).dimensions(left + 260, 58, 60, 20).build());

        // Lijst met shots
        listLeft = left;
        listRight = left + 320;
        listTop = 86;
        listBottom = Math.max(listTop + ROW * 3, this.height - 84);

        // Shot-knoppen
        int y1 = this.height - 78;
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.up"), b -> moveShot(-1)).dimensions(left, y1, 104, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.down"), b -> moveShot(1)).dimensions(left + 108, y1, 104, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.remove_shot"), b -> removeShot()).dimensions(left + 216, y1, 104, 20).build());

        // Shot toevoegen
        int y2 = this.height - 54;
        durationField = new TextFieldWidget(this.textRenderer, left, y2, 40, 20, Text.translatable("bbsyx.screen.seconds"));
        durationField.setMaxLength(5);
        durationField.setText(durationValue);
        durationField.setTextPredicate(s -> s.matches("[0-9]*[.,]?[0-9]*"));
        durationField.setChangedListener(s -> durationValue = s);
        addDrawableChild(durationField);
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.view." + viewValue.name().toLowerCase()), b -> {
            viewValue = SceneStore.View.values()[(viewValue.ordinal() + 1) % SceneStore.View.values().length];
            b.setMessage(Text.translatable("bbsyx.view." + viewValue.name().toLowerCase()));
        }).dimensions(left + 64, y2, 80, 20).build());
        Text who = aimTarget != null ? aimTarget.getName() : Text.translatable("bbsyx.screen.you");
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.add_shot", who), b -> addShot())
                .dimensions(left + 148, y2, 172, 20).build());

        // Afspelen
        int y3 = this.height - 28;
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.play"), b -> {
            SceneStore.Scene s = current();
            if (s != null) { close(); SceneDirector.play(this.client, List.of(s)); }
        }).dimensions(left, y3, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.play_all"), b -> {
            close();
            SceneDirector.play(this.client, scenes());
        }).dimensions(left + 81, y3, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("bbsyx.screen.stop"), b -> SceneDirector.stop(this.client, true))
                .dimensions(left + 162, y3, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close()).dimensions(left + 243, y3, 77, 20).build());
    }

    private void newScene() {
        SceneStore.Scene s = new SceneStore.Scene();
        s.name = nameValue.isBlank() ? "Scene " + (scenes().size() + 1) : nameValue.trim();
        scenes().add(s);
        selectedScene = scenes().size() - 1;
        selectedShot = -1;
        nameValue = "";
        nameField.setText("");
        SceneStore.save();
    }

    private void renameScene() {
        SceneStore.Scene s = current();
        if (s == null || nameValue.isBlank()) return;
        s.name = nameValue.trim();
        nameValue = "";
        nameField.setText("");
        SceneStore.save();
    }

    private void deleteScene() {
        SceneStore.Scene s = current();
        if (s == null) return;
        scenes().remove(s);
        selectedShot = -1;
        SceneStore.save();
    }

    private void addShot() {
        SceneStore.Scene s = current();
        if (s == null) {
            newScene();
            s = current();
        }
        float seconds;
        try {
            seconds = Float.parseFloat(durationValue.replace(',', '.'));
        } catch (NumberFormatException e) {
            seconds = 3f;
        }
        int ticks = Math.max(1, Math.round(seconds * 20f));
        s.shots.add(SceneDirector.capture(aimTarget, ticks, viewValue));
        selectedShot = s.shots.size() - 1;
        SceneStore.save();
    }

    private void moveShot(int dir) {
        SceneStore.Scene s = current();
        if (s == null || selectedShot < 0 || selectedShot >= s.shots.size()) return;
        int to = selectedShot + dir;
        if (to < 0 || to >= s.shots.size()) return;
        s.shots.add(to, s.shots.remove(selectedShot));
        selectedShot = to;
        SceneStore.save();
    }

    private void removeShot() {
        SceneStore.Scene s = current();
        if (s == null || selectedShot < 0 || selectedShot >= s.shots.size()) return;
        s.shots.remove(selectedShot);
        selectedShot = Math.min(selectedShot, s.shots.size() - 1);
        SceneStore.save();
    }

    private int visibleRows() { return Math.max(1, (listBottom - listTop - 4) / ROW); }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        SceneStore.Scene s = current();
        if (s != null && mouseX >= listLeft && mouseX <= listRight && mouseY >= listTop + 2 && mouseY < listBottom) {
            int row = (int) ((mouseY - listTop - 2) / ROW) + scroll;
            if (row >= 0 && row < s.shots.size()) {
                selectedShot = row;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        SceneStore.Scene s = current();
        if (s != null) {
            int max = Math.max(0, s.shots.size() - visibleRows());
            scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 10, 0xFFFFFF);

        SceneStore.Scene s = current();
        Text sceneLabel = s == null
                ? Text.translatable("bbsyx.screen.no_scenes")
                : Text.literal(s.name + "  (" + (selectedScene + 1) + "/" + scenes().size() + ")");
        context.drawCenteredTextWithShadow(this.textRenderer, sceneLabel, cx, 38, 0xFFD966);

        // Lijst-achtergrond
        context.fill(listLeft, listTop, listRight, listBottom, 0x88000000);
        if (s == null || s.shots.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("bbsyx.screen.no_shots"),
                    cx, listTop + 6, 0xAAAAAA);
        } else {
            int rows = visibleRows();
            scroll = Math.max(0, Math.min(scroll, Math.max(0, s.shots.size() - rows)));
            for (int i = 0; i < rows && i + scroll < s.shots.size(); i++) {
                int idx = i + scroll;
                int y = listTop + 2 + i * ROW;
                if (idx == selectedShot) context.fill(listLeft + 1, y - 1, listRight - 1, y + ROW - 1, 0x66FFFFFF);
                context.drawTextWithShadow(this.textRenderer, Text.literal((idx + 1) + ". " + s.shots.get(idx).label()),
                        listLeft + 4, y + 1, 0xFFFFFF);
            }
        }
        context.drawTextWithShadow(this.textRenderer, Text.translatable("bbsyx.screen.seconds"),
                listLeft, this.height - 64, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() { return false; }
}
