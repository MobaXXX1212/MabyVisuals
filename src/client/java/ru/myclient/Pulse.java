package ru.myclient;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.*;

public final class Pulse {
    public static boolean espPulse=true, auraPulse=true, trailPulse=true, namePulse=true;
    private static final long startMs = System.currentTimeMillis();
    private Pulse() {}
    public static void register() { WorldRenderEvents.AFTER_ENTITIES.register(Pulse::render); }

    private static double wave(double speed, double phase) {
        return 0.5 + 0.5 * Math.sin((System.currentTimeMillis()-startMs)/1000.0*speed + phase*Math.PI*2); }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world==null||mc.player==null) return;
        RenderSystem.enableDepthTest();
        MatrixStack s = ctx.matrixStack(); VertexConsumerProvider c = ctx.consumers();
        Vec3d cam = ctx.camera().getPos();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p.isSpectator()) continue;
            Vec3d pos = p.getPos();
            double x=pos.x-cam.x, y=pos.y-cam.y, z=pos.z-cam.z;
            if (espPulse) { double w=1.5+3.0*wave(1.6,0.0);
                drawBox(s,c,x,y,z,p.getWidth(),p.getHeight(),HitboxConfig.playerColor,(float)w); }
            if (auraPulse) { double r=1.0+0.6*wave(1.8,0.25), a=0.35+0.35*wave(1.8,0.25);
                drawRing(s,c,x,0.05,z,r,0x801F1F1F,(float)a); }
            if (trailPulse) { for (int i=0;i<6;i++) { double t=i/6.0;
                drawDot(s,c,x-t*0.15,y+0.2,z,0.08,0xFF7CFC00,0.15f+0.55f*(float)wave(2.0,0.5+t)); } }
            if (namePulse && p!=mc.player) { float lift=2.2f+0.3f*(float)wave(1.4,0.75), scale=0.9f+0.2f*(float)wave(1.4,0.75);
                drawFloatingName(s,c,p,x,y+lift,z,scale); }
        }
    }

    private static void drawBox(MatrixStack s, VertexConsumerProvider c, double x,double y,double z,float w,float h,int argb,float lw) {
        float r=((argb>>16)&0xFF)/255f,g=((argb>>8)&0xFF)/255f,b=(argb&0xFF)/255f,a=((argb>>24)&0xFF)/255f;
        VertexConsumer vc = c.getBuffer(RenderLayer.getLines()); Matrix4f m=s.peek().getPositionMatrix();
        RenderSystem.lineWidth(lw<=0?2:w);
        double hw=w/2;
        // нижнее кольцо (4 ребра)
        line(vc,m,x-hw,y,z-hw, x+hw,y,z-hw, r,g,b,a); line(vc,m,x+hw,y,z-hw, x+hw,y,z+hw, r,g,b,a);
        line(vc,m,x+hw,y,z+hw, x-hw,y,z+hw, r,g,b,a); line(vc,m,x-hw,y,z+hw, x-hw,y,z-hw, r,g,b,a);
        // верхнее кольцо
        line(vc,m,x-hw,y+h,z-hw, x+hw,y+h,z-hw, r,g,b,a); line(vc,m,x+hw,y+h,z-hw, x+hw,y+h,z+hw, r,g,b,a);
        line(vc,m,x+hw,y+h,z+hw, x-hw,y+h,z+hw, r,g,b,a); line(vc,m,x-hw,y+h,z+hw, x-hw,y+h,z-hw, r,g,b,a);
        // 4 вертикальных
        line(vc,m,x-hw,y,z-hw, x-hw,y+h,z-hw, r,g,b,a); line(vc,m,x+hw,y,z-hw, x+hw,y+h,z-hw, r,g,b,a);
        line(vc,m,x+hw,y,z+hw, x+hw,y+h,z+hw, r,g,b,a); line(vc,m,x-hw,y,z+hw, x-hw,y+h,z+hw, r,g,b,a);
    }
    private static void line(VertexConsumer vc, Matrix4f m, double x0,double y0,double z0, double x1,double y1,double z1, float r,float g,float b,float a) {
        vc.vertex(m,(float)x0,(float)y0,(float)z0).color(r,g,b,a); vc.vertex(m,(float)x1,(float)y1,(float)z1).color(r,g,b,a); }

    private static void drawRing(MatrixStack s, VertexConsumerProvider c, double x,double y,double z,double r,int argb,float a) {
        float rr=((argb>>16)&0xFF)/255f,gr=((argb>>8)&0xFF)/255f,bb=(argb&0xFF)/255f;
        VertexConsumer vc=c.getBuffer(RenderLayer.getLines()); Matrix4f m=s.peek().getPositionMatrix();
        for (int i=0;i<16;i++) { double a0=i*Math.PI/8, a1=(i+1)*Math.PI/8;
            vc.vertex(m,(float)(x+Math.cos(a0)*r),(float)y,(float)(z+Math.sin(a0)*r)).color(rr,gr,bb,a);
            vc.vertex(m,(float)(x+Math.cos(a1)*r),(float)y,(float)(z+Math.sin(a1)*r)).color(rr,gr,bb,a); }
    }
    private static void drawDot(MatrixStack s, VertexConsumerProvider c, double x,double y,double z,double r,int argb,float a) {
        float rr=((argb>>16)&0xFF)/255f,gr=((argb>>8)&0xFF)/255f,bb=(argb&0xFF)/255f;
        VertexConsumer vc=c.getBuffer(RenderLayer.getLines()); Matrix4f m=s.peek().getPositionMatrix();
        line(vc,m,x-r,y,z-r, x+r,y,z-r, rr,gr,bb,a); line(vc,m,x+r,y,z-r, x+r,y,z+r, rr,gr,bb,a);
        line(vc,m,x+r,y,z+r, x-r,y,z+r, rr,gr,bb,a); line(vc,m,x-r,y,z+r, x-r,y,z-r, rr,gr,bb,a);
    }
    private static void drawFloatingName(MatrixStack s, VertexConsumerProvider c, PlayerEntity p, double x,double y,double z,float scale) {
        MinecraftClient mc=MinecraftClient.getInstance(); MatrixStack ms=s.copy();
        ms.push(); ms.translate(x,y,z); ms.scale(scale,scale,scale);
        mc.textRenderer.draw(ms.peek().getPositionMatrix(), c, p.getDisplayName().getString(), 0,-8,0xFF7CFC00);
        ms.pop();
    }
}
