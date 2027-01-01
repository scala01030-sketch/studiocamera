package studio.camera.mixin;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.camera.client.CameraSession;
@Mixin(KeyboardInput.class)
public abstract class PlayerInputMixin extends ClientInput {
    @Inject(method="tick",at=@At("RETURN"))
    private void camera$input(CallbackInfo ci) {if(CameraSession.INSTANCE.active||studio.pose.client.StudioState.INSTANCE.active){keyPresses=Input.EMPTY;moveVector=Vec2.ZERO;}}
}
