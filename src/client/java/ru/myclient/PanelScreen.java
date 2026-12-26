package ru.myclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PanelScreen extends Screen {
    protected PanelScreen() { super(Text.literal("MyClient")); }

    @Override public void render(DrawContext ctx, int mx, int my, float dt) {
        this.renderBackground(ctx, mx, my, dt);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "MyClient", this.width/2, 8, 0xFF7CFC00);
        WindowManager.INSTANCE.render(ctx, mx, my, dt);
    }
    @Override public boolean mouseClicked(double x, double y, int b) { return WindowManager.INSTANCE.mouseClicked(x,y,b) || super.mouseClicked(x,y,b); }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { return WindowManager.INSTANCE.mouseDragged(x,y,b,dx,dy) || super.mouseDragged(x,y,b,dx,dy); }
    @Override public boolean mouseReleased(double x, double y, int b) { return WindowManager.INSTANCE.mouseReleased(x,y,b) || super.mouseReleased(x,y,b); }
    @Override public void close() { MyClientConfig.load().captureWindowPos(); MyClientConfig.load().save(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
