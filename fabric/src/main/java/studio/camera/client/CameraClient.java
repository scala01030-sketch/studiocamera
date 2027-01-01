package studio.camera.client;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
public final class CameraClient {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("studiocamera","camera"));
    public static final KeyMapping TOGGLE=new KeyMapping("key.studiocamera.toggle",GLFW.GLFW_KEY_F9,CATEGORY);
    public static final KeyMapping PANEL=new KeyMapping("key.studiocamera.panel",GLFW.GLFW_KEY_F10,CATEGORY);
    public static final KeyMapping CAPTURE=new KeyMapping("key.studiocamera.capture",GLFW.GLFW_KEY_F12,CATEGORY);
    public static void register() {
        KeyBindingHelper.registerKeyBinding(TOGGLE);KeyBindingHelper.registerKeyBinding(PANEL);KeyBindingHelper.registerKeyBinding(CAPTURE);
        ClientTickEvents.END_CLIENT_TICK.register(mc->{
            while(TOGGLE.consumeClick())CameraSession.INSTANCE.toggle();
            while(PANEL.consumeClick())CameraSession.INSTANCE.togglePanel();
            while(CAPTURE.consumeClick())CameraSession.INSTANCE.toggleCapture();
            CameraSession.INSTANCE.tick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler,mc)->CameraSession.INSTANCE.exit());
    }
}
