package ru.myclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayList;
import java.util.List;

public final class WindowManager {
    public static final WindowManager INSTANCE = new WindowManager();
    public final List<Module> modules = new ArrayList<>();
    private Module dragging = null;
    private int dragOX, dragOY;

    private WindowManager() {
        modules.add(new Module("HUD Panel",   20,  20));
        modules.add(new Module("ESP",        180,  20));
        modules.add(new Module("Pulse",      340,  20));   // было Cosmetics — теперь Pulse
        modules.add(new Module("No Shake",    20, 120));
        modules.add(new Module("Fullbright", 180, 120));
        modules.add(new Module("Hitboxes",   340, 120));
    }

    public void applyFlags(MinecraftClient mc) {
        for (Module m : modules) switch (m.name) {
            case "No Shake"    -> mc.options.viewBobbing.setValue(m.enabled ? false : true);
            case "Fullbright"  -> mc.options.gamma().setValue(m.enabled ? 15.0 : 1.0);
            case "ESP"         -> EspRenderer.enabled = m.enabled;
            case "Pulse"       -> { Pulse.espPulse=m.enabled; Pulse.auraPulse=m.enabled;
                                    Pulse.trailPulse=m.enabled; Pulse.namePulse=m.enabled; }
            case "HUD Panel"   -> HudPanel.visible = m.enabled;
            case "Hitboxes"    -> HitboxConfig.enabled = m.enabled;
        }
    }

    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        for (Module m : modules) {
            int h = "Pulse".equals(m.name) ? 88 : 34;
            ctx.fill(m.x, m.y, m.x + m.width, m.y + h, 0x80000000);
            int tc = m.enabled ? 0xFF7CFC00 : 0xFFFFFFFF;
            ctx.drawText(font, m.name, m.x + 4, m.y + 4, tc, false);
            if ("Pulse".equals(m.name)) {
                String[] p = {"ESP","Aura","Trail","Name"};
                boolean[] on = {Pulse.espPulse, Pulse.auraPulse, Pulse.trailPulse, Pulse.namePulse};
                for (int i = 0; i < 4; i++) {
                    int yy = m.y + 16 + i * 18;
                    ctx.fill(m.x + 4, yy, m.x + m.width - 4, yy + 14, on[i] ? 0x8032CD32 : 0x80000000);
                    ctx.drawText(font, p[i], m.x + 8, yy + 3, on[i] ? 0xFF7CFC00 : 0xFFFFFFFF, false);
                }
            } else {
                ctx.drawText(font, m.enabled ? "ON" : "OFF", m.x + 4, m.y + 18, 0xFF888888, false);
            }
            // шестерёнка в углу заголовка
            int gx = m.x + m.width - 14, gy = m.y + 3;
            ctx.fill(gx, gy, gx + 12, gy + 12, 0x80333333);
            ctx.drawText(font, "⚙", gx + 3, gy + 2, 0xFF7CFC00, false);
            ctx.drawBorder(m.x, m.y, m.width, h, m.enabled ? 0xFF7CFC00 : 0xFF444444);
        }
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = modules.size() - 1; i >= 0; i--) {
            Module m = modules.get(i);
            if (mx >= m.x && mx <= m.x + m.width && my >= m.y && my <= m.y + ("Pulse".equals(m.name) ? 88 : 34)) {
                // шестерёнка → конфиг-экран (до drag-зоны!)
                if (mx >= m.x + m.width - 14 && mx <= m.x + m.width - 2 && my >= m.y + 3 && my <= m.y + 15) {
                    MinecraftClient.getInstance().setScreen(new ConfigScreen());
                    return true;
                }
                if ("Pulse".equals(m.name) && my >= m.y + 16) {
                    int row = (int) ((my - m.y - 16) / 18);
                    if (row == 0) Pulse.espPulse  = !Pulse.espPulse;
                    if (row == 1) Pulse.auraPulse = !Pulse.auraPulse;
                    if (row == 2) Pulse.trailPulse = !Pulse.trailPulse;
                    if (row == 3) Pulse.namePulse = !Pulse.namePulse;
                    MyClientConfig c = MyClientConfig.load();
                    c.espPulse = Pulse.espPulse; c.auraPulse = Pulse.auraPulse;
                    c.trailPulse = Pulse.trailPulse; c.namePulse = Pulse.namePulse;
                    c.save();
                    return true;
                }
                if (my < m.y + 14) { dragging = m; dragOX = (int)(mx - m.x); dragOY = (int)(my - m.y); }
                else { m.toggle(); applyFlags(MinecraftClient.getInstance()); }
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = (int)(mx - dragOX); dragging.y = (int)(my - dragOY);
        MinecraftClient mc = MinecraftClient.getInstance();
        dragging.x = MathHelper.clamp(dragging.x, 0, mc.getWindow().getScaledWidth()  - dragging.width);
        dragging.y = MathHelper.clamp(dragging.y, 0, mc.getWindow().getScaledHeight() - ("Pulse".equals(dragging.name) ? 88 : 34));
        return true;
    }

    public boolean mouseReleased(double mx, double my, int b) { if (b == 0) dragging = null; return false; }
}
