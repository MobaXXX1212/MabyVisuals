package ru.myclient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
public final class Shake { public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(mc->{ if(mc.options!=null) mc.options.viewBobbing.setValue(!MyClientConfig.load().noShake); }); }
}
