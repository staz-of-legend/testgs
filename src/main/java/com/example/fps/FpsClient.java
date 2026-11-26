package com.example.fps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class FpsClient implements ClientModInitializer {
    /** Minimum ticks a bow must be drawn to actually fire (pull progress >= 0.1 at 3 ticks). */
    private static final int MIN_DRAW_TICKS = 3;

    private static boolean enabled = true;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fps.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
                KeyBinding.Category.create(Identifier.of("fps", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientPlayerEntity player = client.player;
            if (player == null) return;

            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                player.sendMessage(Text.literal("fps: " + (enabled ? "ON" : "OFF")), true);
            }

            if (!enabled || client.currentScreen != null || client.interactionManager == null) return;

            if (client.options.useKey.isPressed()
                    && player.isUsingItem()
                    && player.getActiveItem().isOf(Items.BOW)
                    && player.getItemUseTime() >= MIN_DRAW_TICKS) {
                // Release the arrow; right-click is still held, so vanilla starts a new draw next tick.
                client.interactionManager.stopUsingItem(player);
            }
        });
    }
}
