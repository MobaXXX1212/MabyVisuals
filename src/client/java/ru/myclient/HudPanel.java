package ru.myclient;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.MathHelper;

public final class HudPanel {
    public static boolean visible=true; private HudPanel() {}
    public static void register() { HudRenderCallback.EVENT.register((ms,tc)->{
        MinecraftClient mc=MinecraftClient.getInstance(); if(!visible||mc.options.debugEnabled||mc.player==null) return;
        TextRenderer f=mc.textRenderer; Window w=mc.getWindow();
        float fps=MathHelper.floor(1.0/tc.getLastFrameDuration());
        String line="FPS "+(int)fps+"  X "+(int)mc.player.getX()+" Y "+(int)mc.player.getY()+" Z "+(int)mc.player.getZ();
        int width=f.getWidth(line)+8; mc.fill(ms,4,4,4+width,16,0x80000000); f.draw(ms,line,8,6,0xFFFFFFFF); }); }
}
