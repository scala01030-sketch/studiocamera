package studio.pose.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import studio.pose.data.ActorTransform;
import studio.pose.network.StudioNetwork.Entry;
import studio.pose.model.RenderContext;

public final class VisibleActors {
    private static List<Entry> completed=List.of();
    private static Object level;
    private static long frame;
    public static void stage(WorldExtractionContext context){
        var result=new ArrayList<Entry>();
        for(var state:context.worldState().entityRenderStates){var entry=state.getData(RenderContext.ENTRY);if(entry!=null)result.add(entry);}
        completed=List.copyOf(result);level=Minecraft.getInstance().level;frame=System.nanoTime();
    }
    public static List<Entry> snapshot(){
        var mc=Minecraft.getInstance();if(level!=mc.level||System.nanoTime()-frame>3_000_000_000L)return null;
        var result=new LinkedHashMap<UUID,Entry>();
        if(mc.player!=null)result.put(mc.player.getUUID(),new Entry(mc.player.getUUID(),new ActorTransform(mc.player.getX(),mc.player.getY(),mc.player.getZ(),mc.player.getYRot(),mc.player.getXRot())));
        for(var entry:completed)if(StudioState.INSTANCE.entity(entry.actor())!=null)result.put(entry.actor(),entry);
        return List.copyOf(result.values());
    }
}
