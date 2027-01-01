package studio.camera.mixin;
import net.minecraft.client.Camera;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.camera.client.CameraSession;
import studio.pose.client.StudioState;
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Shadow private boolean detached;
    @Shadow @Final private Quaternionf rotation;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Inject(method="setup",at=@At("RETURN"))
    private void camera$view(Level level,Entity entity,boolean third,boolean inverse,float delta,CallbackInfo ci){
        var s=StudioState.INSTANCE;var c=CameraSession.INSTANCE.camera;
        if(!s.active&&!CameraSession.INSTANCE.active)return;
        detached=true;
        if(s.active){setPosition(s.camera.x,s.camera.y,s.camera.z);setRotation(s.camera.yaw,s.camera.pitch);rotation.rotateZ((float)-Math.toRadians(s.camera.roll));}
        else {setPosition(c.x,c.y,c.z);setRotation((float)c.yaw,(float)c.pitch);rotation.rotateZ((float)-Math.toRadians(c.roll));}
        forwards.set(0,0,-1).rotate(rotation);up.set(0,1,0).rotate(rotation);left.set(1,0,0).rotate(rotation);
    }
}
