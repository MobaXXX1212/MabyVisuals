package ru.myclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MyClient implements ClientModInitializer {
    public static KeyBinding openPanel;

    @Override
    public void onInitializeClient() {
        MyClientConfig cfg = MyClientConfig.load();
        cfg.applyToGame(MinecraftClient.getInstance());

        openPanel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.myclient.panel", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.myclient"));

        HudPanel.register();
        EspRenderer.register();
        Pulse.register();
        Shake.register();
        Fullbright.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.wasPressed()) client.setScreen(new PanelScreen());
        });
    }
}
