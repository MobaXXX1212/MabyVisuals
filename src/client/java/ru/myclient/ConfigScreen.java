package ru.myclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private final MyClientConfig cfg;
    private final String[] names = {"HUD Panel","ESP","No Shake","Fullbright","Hitboxes","Pulse"};
    protected ConfigScreen() { super(Text.literal("MyClient Config")); cfg = MyClientConfig.load(); }

    @Override public void render(DrawContext ctx, int mx, int my, float dt) {
        this.renderBackground(ctx, mx, my, dt);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "MyClient Config", this.width/2, 12, 0xFF7CFC00);
        for (int i=0;i<names.length;i++) { int y=40+i*22; boolean on = flag(i);
            ctx.fill(20,y,160,y+18, on?0x8032CD32:0x80000000);
            ctx.drawText(this.textRenderer,names[i],26,y+5, on?0xFF7CFC00:0xFFFFFFFF,false);
            ctx.drawText(this.textRenderer,on?"ON":"OFF",120,y+5,0xFF888888,false); }
        ctx.fill(20,this.height-40,90,this.height-22,0x80000000); ctx.drawText(this.textRenderer,"Save",38,this.height-35,0xFF7CFC00,false);
        ctx.fill(100,this.height-40,170,this.height-22,0x80000000); ctx.drawText(this.textRenderer,"Load",118,this.height-35,0xFF7CFC00,false);
        ctx.fill(180,this.height-40,250,this.height-22,0x80000000); ctx.drawText(this.textRenderer,"Reset",198,this.height-35,0xFF888888,false);
    }
    private boolean flag(int i) { return switch(i) { case 0->cfg.hudPanel; case 1->cfg.esp; case 2->cfg.noShake;
        case 3->cfg.fullbright; case 4->cfg.hitboxes; case 5->cfg.espPulse&&cfg.auraPulse&&cfg.trailPulse&&cfg.namePulse; default->false; }; }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int i=0;i<names.length;i++) { int y=40+i*22; if (mx>=20&&mx<=160&&my>=y&&my<=y+18) {
            switch(i) { case 0->cfg.hudPanel=!cfg.hudPanel; case 1->cfg.esp=!cfg.esp; case 2->cfg.noShake=!cfg.noShake;
                case 3->cfg.fullbright=!cfg.fullbright; case 4->cfg.hitboxes=!cfg.hitboxes;
                case 5->{ cfg.espPulse=!cfg.espPulse; cfg.auraPulse=cfg.espPulse; cfg.trailPulse=cfg.espPulse; cfg.namePulse=cfg.espPulse; } }
            cfg.applyToGame(MinecraftClient.getInstance()); return true; } }
        if (my>=this.height-40&&my<=this.height-22) {
            if (mx>=20&&mx<=90)  { cfg.save(); this.close(); return true; }
            if (mx>=100&&mx<=170){ MyClientConfig.load(); this.close(); return true; }
            if (mx>=180&&mx<=250){ cfg.reset(); this.close(); return true; } }
        return super.mouseClicked(mx,my,b);
    }
    @Override public boolean shouldPause() { return false; }
}
