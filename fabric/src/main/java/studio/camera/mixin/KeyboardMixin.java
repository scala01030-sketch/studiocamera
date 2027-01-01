package studio.camera.mixin;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.camera.client.*;
import studio.camera.ui.CameraScreen;
@Mixin(KeyboardHandler.class)
public abstract class KeyboardMixin {
    @Inject(method="keyPress",at=@At("HEAD"),cancellable=true)
    private void camera$keys(long window,int action,KeyEvent key,CallbackInfo ci) {
        var mc=Minecraft.getInstance();if(window!=mc.getWindow().handle()||(mc.screen!=null&&!(mc.screen instanceof CameraScreen)&&!(mc.screen instanceof studio.pose.ui.StudioScreen)))return;
        if(action==GLFW.GLFW_REPEAT&&(CameraKeys.mapped(key)||studio.pose.client.StudioKeys.mapped(key)||(key.key()==GLFW.GLFW_KEY_ESCAPE&&(CameraSession.INSTANCE.active||studio.pose.client.StudioState.INSTANCE.active)))){ci.cancel();return;}
        if(action==GLFW.GLFW_PRESS&&(studio.pose.client.StudioKeys.press(key)||CameraKeys.press(key)))ci.cancel();
    }
}
