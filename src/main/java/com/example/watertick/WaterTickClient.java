package com.example.watertick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class WaterTickClient implements ClientModInitializer {
    static KeyBinding actionKey;
    static KeyBinding toggleKey;
    static KeyBinding menuKey;

    private static boolean waiting = false;
    private static int remaining = 0;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("watertick", "main"));
        actionKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.watertick.action", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.watertick.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.watertick.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(WaterTickClient::onTick);
    }

    private static void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) {
            waiting = false;
            return;
        }

        while (toggleKey.wasPressed()) {
            Config.enabled = !Config.enabled;
            Config.save();
            player.sendMessage(Text.literal("WaterTick: " + (Config.enabled ? "ON" : "OFF")), true);
        }

        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new WaterTickScreen());
        }

        // Finish a pending pick-up.
        if (waiting) {
            remaining--;
            if (remaining <= 0) {
                waiting = false;
                pickUp(client, player);
            }
        }

        while (actionKey.wasPressed()) {
            if (!Config.enabled || client.currentScreen != null || waiting) continue;
            if (!player.getMainHandStack().isOf(Items.WATER_BUCKET)) continue;

            use(client, player); // place water
            if (Config.delay == 0) {
                pickUp(client, player);
            } else {
                waiting = true;
                remaining = Config.delay;
            }
        }
    }

    private static void pickUp(MinecraftClient client, ClientPlayerEntity player) {
        if (player.getMainHandStack().isOf(Items.BUCKET)) {
            use(client, player);
        }
    }

    private static void use(MinecraftClient client, ClientPlayerEntity player) {
        client.interactionManager.interactItem(player, Hand.MAIN_HAND);
        player.swingHand(Hand.MAIN_HAND);
    }
}
