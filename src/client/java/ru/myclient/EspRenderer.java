package ru.myclient;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;

public final class EspRenderer {
    public static boolean enabled=true; private EspRenderer() {}
    public static void register() { WorldRenderEvents.AFTER_ENTITIES.register(ctx->{
        MinecraftClient mc=MinecraftClient.getInstance(); if(!enabled||mc.world==null||mc.player==null) return;
        MatrixStack s=ctx.matrixStack(); VertexConsumerProvider c=ctx.consumers(); Vec3d cam=ctx.camera().getPos();
        for (PlayerEntity p:mc.world.getPlayers()) { if(p==mc.player||p.isSpectator()) continue;
            boolean vis=isVisible(mc,p); int col=vis?0xFF7CFC00:0xFFFF0000;
            double x=p.getX()-cam.x, y=p.getY()-cam.y, z=p.getZ()-cam.z;
            Pulse.drawBox(s,c,x,y,z,p.getWidth(),p.getHeight(),col,2f); } }); }

    private static boolean isVisible(MinecraftClient mc, PlayerEntity p) {
        Vec3d s=mc.player.getCameraPosVec(1f), e=p.getBoundingBox().getCenter();
        var rc=new net.minecraft.entity.RaycastContext(s,e, net.minecraft.entity.RaycastContext.ShapeType.COLLIDER, net.minecraft.entity.RaycastContext.FluidHandling.NONE,mc.player);
        var h=mc.world.raycast(rc); return h.getType()==HitResult.Type.MISS || h.getPos().distanceTo(s)>=e.distanceTo(s)-0.01; }
}
