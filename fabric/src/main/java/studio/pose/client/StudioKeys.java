package studio.pose.client;

import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;


public final class StudioKeys {
    private StudioKeys() {}
    public static boolean mapped(net.minecraft.client.input.KeyEvent event) {return ClientEvents.TOGGLE.matches(event) || ClientEvents.EDITOR.matches(event) || ClientEvents.CAPTURE.matches(event);}
    public static boolean press(net.minecraft.client.input.KeyEvent event) {
        var s=StudioState.INSTANCE;
        if(ClientEvents.TOGGLE.matches(event)) {s.toggle();return true;}
        if(!s.active) return false;
        if(ClientEvents.EDITOR.matches(event)) {s.editor();return true;}
        if(ClientEvents.CAPTURE.matches(event)) {s.capture();return true;}
        if(event.key()==GLFW.GLFW_KEY_ESCAPE && net.minecraft.client.Minecraft.getInstance().screen==null) {s.openEditor();return true;}
        return false;
    }
    public static Component shortcuts(boolean actor) {
        return Component.translatable(actor?"posestudio.ui.actor_shortcuts":"posestudio.ui.shortcuts",ClientEvents.EDITOR.getTranslatedKeyMessage(),ClientEvents.CAPTURE.getTranslatedKeyMessage(),ClientEvents.TOGGLE.getTranslatedKeyMessage());
    }
    public static boolean mousePress(net.minecraft.client.input.MouseButtonInfo button) {
        var s=StudioState.INSTANCE;
        if(ClientEvents.TOGGLE.matchesMouse(new net.minecraft.client.input.MouseButtonEvent(0,0,button))) {s.toggle();return true;}
        if(!s.active) return false;
        if(ClientEvents.EDITOR.matchesMouse(new net.minecraft.client.input.MouseButtonEvent(0,0,button))) {s.editor();return true;}
        if(ClientEvents.CAPTURE.matchesMouse(new net.minecraft.client.input.MouseButtonEvent(0,0,button))) {s.capture();return true;}
        return false;
    }
    public static Component returnHint() {return Component.translatable("posestudio.ui.return_hint",ClientEvents.EDITOR.getTranslatedKeyMessage(),ClientEvents.CAPTURE.getTranslatedKeyMessage(),ClientEvents.TOGGLE.getTranslatedKeyMessage());}
}
