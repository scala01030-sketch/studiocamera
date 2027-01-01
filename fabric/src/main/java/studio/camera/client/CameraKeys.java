package studio.camera.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import studio.camera.ui.CameraScreen;
public final class CameraKeys {
    public static boolean mapped(KeyEvent key) {return CameraClient.TOGGLE.matches(key)||CameraClient.PANEL.matches(key)||CameraClient.CAPTURE.matches(key);}
    public static boolean press(KeyEvent key) {
        var s=CameraSession.INSTANCE;var mc=Minecraft.getInstance();
        if(CameraClient.TOGGLE.matches(key)){s.toggle();return true;}
        if(!s.active)return false;
        if(CameraClient.PANEL.matches(key)){s.togglePanel();return true;}
        if(CameraClient.CAPTURE.matches(key)){s.toggleCapture();return true;}
        if(key.key()==GLFW.GLFW_KEY_ESCAPE&&mc.screen==null){s.panel();return true;}
        if(key.key()==GLFW.GLFW_KEY_Z&&(key.modifiers()&GLFW.GLFW_MOD_CONTROL)!=0&&!(mc.screen instanceof CameraScreen)){s.undo();return true;}
        return false;
    }
    public static boolean mouse(MouseButtonInfo button) {
        var click=new MouseButtonEvent(0,0,button);var s=CameraSession.INSTANCE;
        if(CameraClient.TOGGLE.matchesMouse(click)){s.toggle();return true;}
        if(!s.active)return false;
        if(CameraClient.PANEL.matchesMouse(click)){s.togglePanel();return true;}
        if(CameraClient.CAPTURE.matchesMouse(click)){s.toggleCapture();return true;}
        return false;
    }
    public static Component hint() {return Component.translatable("studiocamera.hint.keys",CameraClient.TOGGLE.getTranslatedKeyMessage(),CameraClient.PANEL.getTranslatedKeyMessage(),CameraClient.CAPTURE.getTranslatedKeyMessage());}
}
