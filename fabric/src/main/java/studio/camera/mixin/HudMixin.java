package studio.camera.mixin;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.camera.client.CameraSession;
@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void camera$hud(GuiGraphics context,DeltaTracker counter,CallbackInfo ci) {
        if(studio.pose.client.StudioState.INSTANCE.active){studio.pose.overlay.StudioHud.draw(context);ci.cancel();}
        else if(CameraSession.INSTANCE.active){studio.camera.ui.CameraHud.draw(context);ci.cancel();}
    }
}
