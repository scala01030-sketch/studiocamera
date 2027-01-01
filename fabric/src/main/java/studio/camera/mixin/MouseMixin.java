package studio.camera.mixin;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import studio.camera.client.*;
import studio.camera.ui.CameraScreen;
@Mixin(MouseHandler.class)
public abstract class MouseMixin {
    @Inject(method="onButton",at=@At("HEAD"),cancellable=true)
    private void camera$buttons(long window,MouseButtonInfo button,int action,CallbackInfo ci) {
        var mc=Minecraft.getInstance();
        if(window==mc.getWindow().handle()&&action==GLFW.GLFW_PRESS&&(mc.screen==null||mc.screen instanceof CameraScreen||mc.screen instanceof studio.pose.ui.StudioScreen)&&(studio.pose.client.StudioKeys.mousePress(button)||CameraKeys.mouse(button)))ci.cancel();
    }
    @ModifyArgs(method="turnPlayer",at=@At(value="INVOKE",target="Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void camera$look(Args arguments) {
        if(studio.pose.client.StudioState.INSTANCE.active) {
            studio.pose.client.StudioState.INSTANCE.camera.lookAdjusted(arguments.get(0),arguments.get(1));arguments.set(0,0.0);arguments.set(1,0.0);
        } else if(CameraSession.INSTANCE.active) {
            CameraSession.INSTANCE.look(arguments.get(0),arguments.get(1));
            arguments.set(0,0.0);arguments.set(1,0.0);
        }
    }
    @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
    private void camera$zoom(long window,double horizontal,double vertical,CallbackInfo ci) {
        var mc=Minecraft.getInstance();
        if(window==mc.getWindow().handle()&&mc.screen==null&&studio.pose.client.StudioState.INSTANCE.active){studio.pose.client.StudioState.INSTANCE.camera.zoom(vertical);ci.cancel();}
        else if(window==mc.getWindow().handle()&&mc.screen==null&&CameraSession.INSTANCE.active){CameraSession.INSTANCE.scroll(vertical);ci.cancel();}
    }
}
