package com.example.watertick;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class WaterTickScreen extends Screen {
    private KeyBinding listeningFor = null;
    private ButtonWidget listeningButton = null;
    private String listeningLabel = "";

    public WaterTickScreen() {
        super(Text.literal("WaterTick"));
    }

    private static Text enabledText() {
        return Text.literal("Enabled: " + (Config.enabled ? "ON" : "OFF"));
    }

    private static Text delayText() {
        return Text.literal("Pick-up delay: " + Config.delay + (Config.delay == 1 ? " tick" : " ticks"));
    }

    private static Text keyText(String label, KeyBinding key) {
        return Text.literal(label + ": ").append(key.getBoundKeyLocalizedText());
    }

    private void addKeyButton(String label, KeyBinding key, int cx, int y) {
        ButtonWidget button = ButtonWidget.builder(keyText(label, key), b -> {
            // Cancel any previous listening and start listening for this binding.
            if (listeningButton != null && listeningFor != null) {
                listeningButton.setMessage(keyText(listeningLabel, listeningFor));
            }
            listeningFor = key;
            listeningButton = b;
            listeningLabel = label;
            b.setMessage(Text.literal(label + ": > press a key <"));
        }).dimensions(cx - 100, y, 200, 20).build();
        addDrawableChild(button);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 70;

        addDrawableChild(ButtonWidget.builder(enabledText(), b -> {
            Config.enabled = !Config.enabled;
            b.setMessage(enabledText());
        }).dimensions(cx - 100, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(delayText(), b -> {
            Config.delay = (Config.delay + 1) % (Config.MAX_DELAY + 1);
            b.setMessage(delayText());
        }).dimensions(cx - 100, y + 24, 200, 20).build());

        addKeyButton("Place & pick up", WaterTickClient.actionKey, cx, y + 54);
        addKeyButton("Toggle mod", WaterTickClient.toggleKey, cx, y + 78);
        addKeyButton("Open menu", WaterTickClient.menuKey, cx, y + 102);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx - 100, y + 132, 200, 20).build());
    }

    @Override
    public void tick() {
        super.tick();
        if (listeningFor == null) return;

        long window = MinecraftClient.getInstance().getWindow().getHandle();

        if (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) {
            finishListening(null, false);
            return;
        }
        if (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_BACKSPACE) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_DELETE) == GLFW.GLFW_PRESS) {
            finishListening(InputUtil.UNKNOWN_KEY, true);
            return;
        }
        for (int code = GLFW.GLFW_KEY_SPACE; code <= GLFW.GLFW_KEY_LAST; code++) {
            if (code == GLFW.GLFW_KEY_ESCAPE) continue;
            if (GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS) {
                finishListening(InputUtil.Type.KEYSYM.createFromCode(code), true);
                return;
            }
        }
    }

    private void finishListening(InputUtil.Key newKey, boolean apply) {
        KeyBinding key = listeningFor;
        ButtonWidget button = listeningButton;
        String label = listeningLabel;
        listeningFor = null;
        listeningButton = null;

        if (apply && newKey != null) {
            key.setBoundKey(newKey);
            KeyBinding.updateKeysByCode();
            MinecraftClient.getInstance().options.write();
        }
        button.setMessage(keyText(label, key));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return listeningFor == null;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 90, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("0 = same tick. Click a key button, then press a key."),
                this.width / 2, this.height / 2 + 90, 0xFFAAAAAA);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Backspace = unbind, Esc = cancel."),
                this.width / 2, this.height / 2 + 102, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
