package com.example.actester;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int index;

    public MenuScreen() {
        super(new LiteralText("AC Tester"));
    }

    @Override
    protected void init() {
        index = 0;
        toggle("Speed", () -> Config.speed, () -> Config.speed = !Config.speed);
        toggle("Fly", () -> Config.fly, () -> Config.fly = !Config.fly);
        toggle("Fly jitter", () -> Config.flyJitter, () -> Config.flyJitter = !Config.flyJitter);
        toggle("NoFall", () -> Config.nofall, () -> Config.nofall = !Config.nofall);
        toggle("AntiKB", () -> Config.antiKb, () -> Config.antiKb = !Config.antiKb);
        toggle("Timer", () -> Config.timer, () -> Config.timer = !Config.timer);
        toggle("X-Ray", () -> XRay.enabled, () -> XRay.set(!XRay.enabled));
        toggle("KillAura", () -> Config.killaura, () -> Config.killaura = !Config.killaura);
        toggle("KA players", () -> Config.kaPlayers, () -> Config.kaPlayers = !Config.kaPlayers);
        toggle("KA mobs", () -> Config.kaMobs, () -> Config.kaMobs = !Config.kaMobs);
        toggle("KA rotate", () -> Config.kaRotate, () -> Config.kaRotate = !Config.kaRotate);
        toggle("AutoTotem", () -> PvpModules.totem, () -> PvpModules.totem = !PvpModules.totem);
        toggle("AutoHeal", () -> PvpModules.heal, () -> PvpModules.heal = !PvpModules.heal);

        addButton(new ButtonWidget(width / 2 - 100, 40 + 7 * 22, 200, 20,
                new LiteralText("Выключить всё"), b -> {
            Commands.handle(".off");
            client.openScreen(new MenuScreen());
        }));
    }

    private void toggle(String name, BooleanSupplier state, Runnable flip) {
        int x = width / 2 - 154 + (index % 2) * 158;
        int y = 40 + (index / 2) * 22;
        index++;
        addButton(new ButtonWidget(x, y, 150, 20, label(name, state.getAsBoolean()), b -> {
            flip.run();
            b.setMessage(label(name, state.getAsBoolean()));
        }));
    }

    private static Text label(String name, boolean on) {
        return new LiteralText(name + ": " + (on ? "§aВКЛ" : "§cВЫКЛ"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 20, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
