package studio.pose.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import org.lwjgl.glfw.GLFW;
import studio.pose.network.StudioNetwork;

public final class ClientEvents {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("studiocamera","pose"));
    public static final KeyMapping TOGGLE=new KeyMapping("key.posestudio.toggle",GLFW.GLFW_KEY_F6,CATEGORY);
    public static final KeyMapping EDITOR=new KeyMapping("key.posestudio.editor",GLFW.GLFW_KEY_F7,CATEGORY);
    public static final KeyMapping CAPTURE=new KeyMapping("key.posestudio.capture",GLFW.GLFW_KEY_F8,CATEGORY);
    public static void register(){
        KeyBindingHelper.registerKeyBinding(TOGGLE);KeyBindingHelper.registerKeyBinding(EDITOR);KeyBindingHelper.registerKeyBinding(CAPTURE);
        ClientPlayNetworking.registerGlobalReceiver(StudioNetwork.Reply.TYPE,(r,c)->StudioState.INSTANCE.reply(r));
        ClientPlayNetworking.registerGlobalReceiver(StudioNetwork.BatchReply.TYPE,(r,c)->StudioState.INSTANCE.batchReply(r));
        ClientPlayNetworking.registerGlobalReceiver(StudioNetwork.ScenePropsReply.TYPE,(r,c)->StudioState.INSTANCE.sceneProps(r.actors()));
        ClientTickEvents.END_CLIENT_TICK.register(mc->{
            var s=StudioState.INSTANCE;
            if(mc.level==null||mc.player==null){if(s.active||s.entering())s.exit(false);return;}
            while(TOGGLE.consumeClick())s.toggle();while(EDITOR.consumeClick())s.editor();while(CAPTURE.consumeClick())s.capture();
            if(s.active||s.entering())s.tick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler,mc)->StudioState.INSTANCE.exit(false));
        WorldRenderEvents.END_EXTRACTION.register(VisibleActors::stage);
        WorldRenderEvents.BEFORE_ENTITIES.register(context->{for(var a:StudioState.INSTANCE.actors.values()){a.nodes.clear();a.bentVertices=0;a.skinLayerVertices.clear();a.meshSignatures.clear();a.skinTransformErrors.clear();}});
        WorldRenderEvents.AFTER_ENTITIES.register(studio.pose.overlay.StudioOverlay::stage);
    }
}
