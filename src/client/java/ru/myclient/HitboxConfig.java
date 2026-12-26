package ru.myclient;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class HitboxConfig {
    public static boolean enabled=true;
    public static int playerColor=0xFF7CFC00, mobColor=0xFFFF4444, projectileColor=0xFF4488FF, targetColor=0xFFFF0000;
    public static float lineWidth=3.0f;
    public static int colorFor(Entity e) {
        if (e instanceof PlayerEntity) return playerColor;
        if (e instanceof net.minecraft.entity.projectile.Projectile) return projectileColor;
        return mobColor;
    }
    private HitboxConfig() {}
}
