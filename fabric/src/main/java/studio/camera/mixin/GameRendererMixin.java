package studio.camera.mixin;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import studio.camera.client.CameraSession;
import studio.pose.client.StudioState;
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method="render",at=@At("HEAD"))
    private void camera$frame(CallbackInfo ci){if(StudioState.INSTANCE.active)StudioState.INSTANCE.camera.frame();else CameraSession.INSTANCE.frame();}
    @Inject(method={"bobView","bobHurt","renderItemInHand"},at=@At("HEAD"),cancellable=true)
    private void camera$steady(CallbackInfo ci){if(CameraSession.INSTANCE.active||StudioState.INSTANCE.active)ci.cancel();}
    @Inject(method="getFov",at=@At("HEAD"),cancellable=true)
    private void camera$fov(Camera camera,float delta,boolean configured,CallbackInfoReturnable<Float> ci){
        if(configured&&StudioState.INSTANCE.active)ci.setReturnValue((float)StudioState.INSTANCE.camera.fov);
        else if(configured&&CameraSession.INSTANCE.active)ci.setReturnValue((float)CameraSession.INSTANCE.camera.fov);
    }
}
