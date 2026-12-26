package ru.myclient.mixin;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method="renderBackground", at=@At("HEAD"), cancellable=true)
    private void darkBg(DrawContext ctx,int mx,int my,float dt,CallbackInfo ci){
        ctx.fill(0,0,ctx.getScaledWindowWidth(),ctx.getScaledWindowHeight(),0xFF0D0D0D);
        ci.cancel();
    }
}
