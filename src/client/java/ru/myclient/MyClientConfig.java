package ru.myclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.MinecraftClient;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class MyClientConfig {
    public boolean hudPanel=true, esp=true, noShake=false, fullbright=false, hitboxes=true;
    public boolean espPulse=true, auraPulse=true, trailPulse=true, namePulse=true;
    public int playerColor=0xFF7CFC00, mobColor=0xFFFF4444, projectileColor=0xFF4488FF, targetColor=0xFFFF0000;
    public float lineWidth=3.0f;
    public int[] windowPos = {20,20, 180,20, 340,20, 20,120, 180,120, 340,120};

    private static final Path FILE = Path.of(System.getProperty("user.home"),".minecraft","config","myclient.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static MyClientConfig load() {
        try { if (Files.exists(FILE)) { MyClientConfig c = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), MyClientConfig.class);
            if (c!=null && c.windowPos!=null && c.windowPos.length==12) return c; } }
        catch (Exception ignored) {}
        MyClientConfig c = new MyClientConfig(); c.save(); return c;
    }
    public void save() { try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8); } catch (IOException ignored) {} }
    public void reset() { MyClientConfig d = new MyClientConfig();
        hudPanel=d.hudPanel; esp=d.esp; noShake=d.noShake; fullbright=d.fullbright; hitboxes=d.hitboxes;
        espPulse=d.espPulse; auraPulse=d.auraPulse; trailPulse=d.trailPulse; namePulse=d.namePulse;
        playerColor=d.playerColor; mobColor=d.mobColor; projectileColor=d.projectileColor; targetColor=d.targetColor; lineWidth=d.lineWidth;
        System.arraycopy(d.windowPos,0,windowPos,0,12); save(); }

    public void applyToGame(MinecraftClient mc) {
        HudPanel.visible=hudPanel; EspRenderer.enabled=esp;
        Pulse.espPulse=espPulse; Pulse.auraPulse=auraPulse; Pulse.trailPulse=trailPulse; Pulse.namePulse=namePulse;
        HitboxConfig.enabled=hitboxes; HitboxConfig.playerColor=playerColor; HitboxConfig.mobColor=mobColor;
        HitboxConfig.projectileColor=projectileColor; HitboxConfig.targetColor=targetColor; HitboxConfig.lineWidth=lineWidth;
        if (mc.options!=null) { mc.options.viewBobbing.setValue(!noShake); mc.options.gamma().setValue(fullbright?15.0:1.0); }
        for (int i=0;i<WindowManager.INSTANCE.modules.size() && i*2+1<windowPos.length;i++) {
            Module m = WindowManager.INSTANCE.modules.get(i); m.x=windowPos[i*2]; m.y=windowPos[i*2+1]; }
    }
    public void captureWindowPos() {
        for (int i=0;i<WindowManager.INSTANCE.modules.size() && i*2+1<windowPos.length;i++) {
            Module m = WindowManager.INSTANCE.modules.get(i); windowPos[i*2]=m.x; windowPos[i*2+1]=m.y; }
    }
    private MyClientConfig() {}
}
